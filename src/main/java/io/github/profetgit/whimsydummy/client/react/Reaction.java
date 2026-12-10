package io.github.profetgit.whimsydummy.client.react;

import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.Tune;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.function.DoubleBinaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** What one dummy is doing about the hits it took. Time is the entity's own age in ticks, so it pauses with the game. */
public final class Reaction {
    /** Self-test: when set, the time of every reaction in ticks, so captured frames are exact. */
    public static double testTime = Double.NaN;
    /** Self-test: which crit plays; -1 is by chance. */
    public static int testCrit = -1;
    private static final Random RANDOM = new Random();
    private int lastCrit = -1;

    /** Seconds over which a new hit takes over from the motion it interrupted. */
    private static final double BLEND = 0.12;
    private static final double HANG_BLEND = 0.25;
    private static final double SAMPLE = 0.025;
    private static final Map<Dummy, Reaction> ALL = new WeakHashMap<>();

    private ReactionStyle style;
    private Impact impact;
    private double start;
    /** The rope's pendulum when it was last pushed: angle and speed toward x and z. */
    private final double[] rope = new double[4];
    private double ropeStart;
    /** How torn open it is, 0 to 1, as of the last hit. */
    private double wear, wornAt;
    /** A hit's share of a full fray; seconds of quiet before the seams close, and how long they take. */
    private static final double WEAR = 0.06, QUIET = 4, MEND = 1.8;
    private static final double SWING = 3.5, SETTLE = 0.4, KICK = 2.4, WIDEST = 1.3;
    private final DummyPose offset = new DummyPose();
    private final DummyPose drift = new DummyPose();

    private record Burst(double start, List<Chip> chips) {}

    private final List<Burst> bursts = new ArrayList<>();

    /** A chip and where it is now. */
    public record Piece(Chip chip, Chip.At at) {}

    public static Reaction of(Dummy dummy) {
        return ALL.computeIfAbsent(dummy, d -> new Reaction());
    }

    public static double time(double age) {
        return Double.isNaN(testTime) ? age : testTime;
    }

    public void hit(Dummy dummy, HitPayload hit, double now) {
        DummyPose current = new DummyPose(), before = new DummyPose();
        pose(now, current);
        pose(now - SAMPLE * 20, before);

        this.impact = impact(dummy, hit);
        wear = Math.min(1, wear(now) + WEAR + 0.03 * impact.strength() + (hit.crit() ? 0.06 : 0));
        wornAt = now;
        if (dummy.drop() > 0) push(dummy, now);
        Move move = Move.of(hit);
        if (hit.crit()) {
            // one of three, never the one before: the weapon's own (0), launched, knocked out
            int take = testCrit >= 0 ? testCrit : (lastCrit < 0 ? RANDOM.nextInt(3) : (lastCrit + 1 + RANDOM.nextInt(2)) % 3);
            lastCrit = take;
            if (take > 0) move = take == 1 ? Move.LAUNCH : Move.KNOCKOUT;
        }
        ReactionStyle base = new ActionsStyle();
        this.style = dummy.drop() > 0 ? new HangStyle(move, hit.crit()) : move == null ? base : new MoveStyle(move, base);
        this.start = now;

        DummyPose first = new DummyPose(), second = new DummyPose();
        style.pose(impact, 0, first);
        style.pose(impact, SAMPLE, second);
        for (int i = 0; i < offset.v.length; i++) {
            float gap = current.v[i] - first.v[i];
            // a spin is only ever unwound the short way round
            if (i == DummyPose.SPIN) gap = Mth.wrapDegrees(gap);
            double speed = ((current.v[i] - before.v[i]) - (second.v[i] - first.v[i])) / SAMPLE;
            if (i == DummyPose.SPIN) speed = Mth.wrapDegrees((float) (speed * SAMPLE)) / SAMPLE;
            offset.v[i] = i == DummyPose.DIZZY ? 0 : gap;
            drift.v[i] = i == DummyPose.DIZZY ? 0 : (float) Math.clamp(speed, -500, 500);
        }

        Random random = new Random(impact.seed());
        DoubleBinaryOperator ground = ground(dummy);
        List<Chip> chips = style.chips(impact, random);
        chips.forEach(chip -> chip.over(ground));
        bursts.add(new Burst(now, chips));
        if (bursts.size() > 4) bursts.removeFirst();
        // bigger hits ring higher
        float tier = 0.85F + 0.35F * Math.min(1, hit.amount() / 20.0F);
        style.sounds(impact, (sound, volume, pitch) -> dummy.level().playLocalSound(dummy.getX(), dummy.getY() + 1,
            dummy.getZ(), sound, SoundSource.NEUTRAL, volume, pitch * tier, false));
    }

    /** A blow adds to whatever the swing is doing, so one timed well sends it further. */
    private void push(Dummy dummy, double now) {
        double[] s = state(now);
        System.arraycopy(s, 0, rope, 0, 4);
        ropeStart = now;
        // the renderer's frame has x the other way round from the model's
        rope[2] -= impact.x() * KICK * impact.strength();
        rope[3] += impact.z() * KICK * impact.strength();
        // only the speed is held back: moving the angle would make the bag jump
        double angle = Math.hypot(rope[0], rope[1]), speed = Math.hypot(rope[2], rope[3]);
        if (Math.hypot(angle, speed / SWING) > WIDEST) {
            double keep = SWING * Math.sqrt(Math.max(0, WIDEST * WIDEST - angle * angle)) / speed;
            rope[2] *= keep;
            rope[3] *= keep;
        }
    }

    private double[] state(double now) {
        double t = Math.max(0, (now - ropeStart) / 20.0), fade = Math.exp(-SETTLE * t);
        double cos = Math.cos(SWING * t), sin = Math.sin(SWING * t);
        double[] out = new double[4];
        for (int i = 0; i < 2; i++) {
            double b = (rope[i + 2] + SETTLE * rope[i]) / SWING;
            out[i] = fade * (rope[i] * cos + b * sin);
            out[i + 2] = fade * ((b * SWING - SETTLE * rope[i]) * cos - (rope[i] * SWING + SETTLE * b) * sin);
        }
        return out;
    }

    /**
     * How high the ground is under a spot beside the dummy, from its feet. Holds no reference to the dummy, which
     * would keep it in {@link #ALL} for ever.
     */
    public static DoubleBinaryOperator ground(Dummy dummy) {
        Level level = dummy.level();
        double px = dummy.getX(), py = dummy.getY(), pz = dummy.getZ();
        return (x, z) -> {
            BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
            at.set(Mth.floor(px + x), Mth.floor(py + 0.5), Mth.floor(pz + z));
            for (int i = 0; i < 32; i++, at.move(Direction.DOWN)) {
                VoxelShape shape = level.getBlockState(at).getCollisionShape(level, at);
                if (shape.isEmpty()) continue;
                double top = at.getY() + shape.max(Direction.Axis.Y) - py;
                if (top <= 0.6) return top;
            }
            return -32;
        };
    }

    /** How torn it is now: it holds while the blows keep coming, then stitches itself back up. */
    public float wear(double now) {
        double quiet = (now - wornAt) / 20.0;
        return (float) (wear * (1 - Curve.smooth(QUIET, QUIET + MEND, quiet)));
    }

    /** Where the rope stands now: radians toward x and z. */
    public float[] swing(double now) {
        double[] s = state(now);
        return new float[] {(float) s[0], (float) s[1]};
    }

    private static Impact impact(Dummy dummy, HitPayload hit) {
        double turn = dummy.getYRot() * Mth.DEG_TO_RAD - Math.PI;
        Vec3 at = hit.impact().subtract(dummy.position());
        Vec3 push = hit.push();
        Vec3 d = push.yRot((float) turn), o = at.yRot((float) turn);
        double x = -d.x, z = d.z, ox = -o.x, oz = o.z;
        double side = Math.clamp((oz * x - ox * z) / 0.4, -1, 1);
        double strength = Math.clamp(Math.sqrt(hit.amount() / Tune.get(Tune.REACT_FULL)), 0.3, Tune.get(Tune.REACT_CAP));
        long seed = Double.hashCode(at.x * 31 + at.y * 961 + at.z * 29791) * 31L + Float.floatToIntBits(hit.amount())
            + (hit.crit() ? 1 : 0);
        return new Impact(x, z, at.y > 1.3, side, strength, hit.crit(), seed, at, push);
    }

    /** False when it is standing still, and {@code out} is left cleared. */
    public boolean pose(double now, DummyPose out) {
        out.clear();
        if (style == null) return false;
        double t = Math.max(0, (now - start) / 20.0), duration = style.duration(impact);
        if (t >= duration) return false;
        style.pose(impact, t, out);
        float rest = (float) (1 - Curve.smooth(duration - 0.2, duration, t));
        for (int i = 0; i < out.v.length; i++) {
            // spins end on whole turns by themselves
            if (i != DummyPose.SPIN && i != DummyPose.DIZZY) out.v[i] *= rest;
        }
        double blend = style instanceof HangStyle ? HANG_BLEND : BLEND;
        if (t < blend) {
            float weight = (float) (1 - Curve.smooth(0, blend, t));
            for (int i = 0; i < out.v.length; i++) out.v[i] += (offset.v[i] + drift.v[i] * (float) t) * weight;
        }
        return true;
    }

    public List<Piece> pieces(double now) {
        if (bursts.isEmpty()) return List.of();
        List<Piece> out = new ArrayList<>();
        for (Burst burst : bursts) {
            double t = (now - burst.start) / 20.0;
            if (t < 0) continue;
            for (Chip chip : burst.chips) if (!chip.over(t)) out.add(new Piece(chip, chip.at(t)));
        }
        bursts.removeIf(burst -> burst.chips.stream().allMatch(chip -> chip.over((now - burst.start) / 20.0)));
        return out;
    }
}
