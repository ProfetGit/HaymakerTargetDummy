package io.github.profetgit.whimsydummy.client.react;

import io.github.profetgit.whimsydummy.Sfx;
import static io.github.profetgit.whimsydummy.client.react.DummyPose.*;

import java.util.List;
import java.util.Random;
import net.minecraft.sounds.SoundEvents;

/** One {@link Move}. Straw and the thud come from the dummy's own style. */
final class MoveStyle implements ReactionStyle {
    private static final Curve SLASH = Curve.of(0, 0, 0.08, 1, 0.2, 0.9, 0.45, -0.45, 0.7, 0.18, 0.95, -0.05, 1.15, 0).snap();
    private static final Curve CHOP = Curve.of(0, 0, 0.07, 1, 0.24, 0.85, 0.45, -0.4, 0.66, 0.18, 0.88, -0.05, 1.05, 0).snap();
    private static final Curve FLAT = Curve.of(0, 0, 0.08, 1, 0.38, 0.9, 0.54, -0.55, 0.72, 0.3, 0.92, -0.15, 1.12, 0.06,
        1.32, 0).snap();
    private static final Curve STAB = Curve.of(0, 0, 0.05, 1, 0.3, 0.8, 0.55, -0.2, 0.75, 0.07, 0.95, 0).snap();
    private static final Curve BLOWN = Curve.of(0, 0, 0.1, 1, 0.4, 0.7, 0.75, -0.4, 1.05, 0.2, 1.35, -0.08, 1.55, 0).snap();
    private static final Curve TOSS = Curve.of(0, 0, 0.3, 1, 0.62, 0, 0.76, 0.28, 0.9, 0).snap();
    private static final Curve RISE = Curve.of(0, 0, 0.45, 1, 0.9, 0.8, 1.2, -0.15, 1.45, 0);
    private static final Curve SLUMP = Curve.of(0, 0, 0.35, 1, 0.9, 0.85, 1.35, 0);

    private static final Curve FALL = Curve.of(0, 0, 0.09, 1, 0.15, 1.13, 0.26, 0.82, 0.37, 1, 0.45, 0.93, 0.55, 1,
        0.98, 1.05, 1.3, -0.34, 1.55, 0.14, 1.78, -0.05, 2.0, 0).snap();

    private static final Curve TOSSED = Curve.of(0, 0, 0.11, -25, 0.22, -32, 0.42, 72, 0.6, 80, 0.76, -36, 0.94, 20, 1.14, -9,
        1.4, 0);

    private final Move move;
    private final ReactionStyle base;

    MoveStyle(Move move, ReactionStyle base) {
        this.move = move;
        this.base = base;
    }

    @Override
    public double duration(Impact hit) {
        if (base instanceof Storybook) return move.seconds / FLOAT_SPEED;
        return base instanceof Cartoon ? move.seconds + WIND_UP + 0.2 : move.seconds;
    }

    private static final double FLOAT_SPEED = 0.78, WIND_UP = 0.13;

    @Override
    public void pose(Impact hit, double t, DummyPose out) {
        if (base instanceof Storybook) storybook(hit, t * FLOAT_SPEED, out);
        else if (base instanceof Cartoon) cartoon(hit, t, out);
        else plain(hit, t, out);
    }

    /** The same move as a light toy: slower, softer, floating up, closing circles and little wings. */
    private void storybook(Impact hit, double t, DummyPose out) {
        plain(hit, t, out);
        double s = Math.min(1.2, hit.strength()), h = hit.hand();
        scale(out, 0.65, LEAN_X, LEAN_Z, HEAD_X, HEAD_Z, LEFT_BACK, RIGHT_BACK, TUFT_X, TUFT_Z);
        scale(out, 0.45, SCALE_X, SCALE_Y, SCALE_Z);
        if (move == Move.KNOCKOUT) {
            scale(out, 1.35, LEAN_X, LEAN_Z, HEAD_X, HEAD_Z);
            return;
        }
        double ring = Curve.smooth(0.1, 0.35, t) * Math.exp(-2 * t) * 14 * s;
        out.add(LEAN_X, ring * Math.sin(2 * Math.PI * t / 0.6) * h);
        out.add(LEAN_Z, ring * Math.cos(2 * Math.PI * t / 0.6));
        out.add(HOP, 2.2 * Math.sin(Math.PI * Math.clamp((t - 0.08) / 0.6, 0, 1)));
        double wings = 28 * Math.sin(2 * Math.PI * t / 0.34) * Math.exp(-1.8 * t) * Curve.smooth(0, 0.15, t);
        arms(out, 0, wings, wings);
        out.add(HEAD_Z, 12 * h * wave(t - 0.2, 0.9, 1.5));
    }

    /** The same move as rubber: winds up, then too far, boings and sees stars. */
    private void cartoon(Impact hit, double t, DummyPose out) {
        double u = Math.max(0, t - WIND_UP);
        plain(hit, u, out);
        if (move == Move.KNOCKOUT) {
            scale(out, 1.2, LEAN_X, LEAN_Z, HEAD_X, HEAD_Z, HEAD_TURN, LEFT_LIFT, RIGHT_LIFT);
            double wind = Math.sin(Math.PI * Math.clamp(t / (WIND_UP * 1.6), 0, 1));
            lean(out, hit, -12 * wind);
            double boing = 0.2 * wave(u - 0.1, 0.26, 4) - 0.18 * wind;
            out.add(SCALE_Y, boing);
            out.add(SCALE_X, -0.5 * boing);
            out.add(SCALE_Z, -0.5 * boing);
            out.add(HEAD_UP, 1.5 * wave(u - 0.12, 0.3, 4));
            return;
        }
        if (move == Move.LAUNCH) {
            // already high and stretched: more of everything but the height
            scale(out, 1.35, LEAN_X, LEAN_Z, HEAD_X, HEAD_Z, SCALE_X, SCALE_Y, SCALE_Z, LEFT_LIFT, RIGHT_LIFT);
            scale(out, 1.1, HOP);
            out.v[SCALE_Y] = Math.clamp(out.v[SCALE_Y], -0.55F, 0.5F);
            return;
        }
        scale(out, 1.45, LEAN_X, LEAN_Z, HEAD_X, HEAD_Z, HEAD_UP, HOP, LEFT_LIFT, RIGHT_LIFT, LEFT_BACK, RIGHT_BACK, SCALE_Y);
        if (move == Move.SWORD || move == Move.PICKAXE || move == Move.ARROW) scale(out, 1.4, SPIN);
        double wind = Math.sin(Math.PI * Math.clamp(t / (WIND_UP * 1.6), 0, 1));
        out.add(SCALE_Y, -0.2 * wind);
        lean(out, hit, -14 * wind);
        double boing = 0.22 * wave(u - 0.18, 0.28, 3);
        out.add(SCALE_Y, boing);
        out.v[SCALE_Y] = Math.clamp(out.v[SCALE_Y], -0.55F, 0.6F);
        out.add(SCALE_X, -0.5 * (boing - 0.2 * wind));
        out.add(SCALE_Z, -0.5 * (boing - 0.2 * wind));
        if (move != Move.LAUNCH) out.add(HEAD_UP, 2.5 * wave(u - 0.22, 0.3, 3.5));
        out.add(TUFT_X, 35 * wave(u - 0.1, 0.22, 3));
        out.put(DIZZY, u < 0.55 && move != Move.POISON && move != Move.MAGIC ? 1 : 0);
    }

    private static void scale(DummyPose out, double by, int... channels) {
        for (int channel : channels) out.v[channel] *= (float) by;
    }

    private static double wave(double t, double period, double decay) {
        return t <= 0 ? 0 : Math.sin(2 * Math.PI * t / period) * Math.exp(-decay * t);
    }

    /** One hump from {@code from} to {@code to}, like a thrown thing's height. */
    private static double arc(double t, double from, double to, double height) {
        double x = Math.clamp((t - from) / (to - from), 0, 1);
        return 4 * height * x * (1 - x);
    }

    private static void lean(DummyPose out, Impact hit, double degrees) {
        out.add(LEAN_X, hit.x() * degrees);
        out.add(LEAN_Z, hit.z() * degrees);
    }

    private static void neck(DummyPose out, Impact hit, double degrees) {
        out.add(HEAD_X, hit.x() * degrees);
        out.add(HEAD_Z, hit.z() * degrees);
    }

    private static void arms(DummyPose out, int channel, double left, double right) {
        out.add(LEFT_LIFT + channel, left);
        out.add(RIGHT_LIFT + channel, right);
    }

    /** Volume kept, near enough: what it loses in height it gains around. */
    private static void squash(DummyPose out, double by) {
        out.add(SCALE_Y, -by);
        out.add(SCALE_X, by * 0.65);
        out.add(SCALE_Z, by * 0.65);
    }

    private void plain(Impact hit, double t, DummyPose out) {
        double s = Math.clamp(hit.strength(), 0.7, 1.2) * (hit.crit() ? 1.2 : 1), h = hit.hand();
        switch (move) {
            case FIST -> {
                // a bobblehead: the sack hardly notices
                lean(out, hit, 6 * s * wave(t, 0.5, 5));
                neck(out, hit, 34 * s * wave(t, 0.26, 4));
                out.add(TUFT_X, hit.x() * 25 * wave(t - 0.08, 0.24, 4));
                out.add(TUFT_Z, hit.z() * 25 * wave(t - 0.08, 0.24, 4));
            }
            case SWORD -> {
                // sliced round: a big twist and a sideways roll
                out.add(SPIN, 85 * h * s * SLASH.at(t));
                out.add(LEAN_X, 22 * h * s * SLASH.at(t));
                out.add(LEAN_Z, hit.z() * 10 * s * SLASH.at(t));
                out.add(HEAD_TURN, -45 * h * SLASH.at(t - 0.08));
                arms(out, 0, 50 * SLASH.at(t - 0.06), 50 * SLASH.at(t - 0.1));
                arms(out, 1, -40 * h * SLASH.at(t - 0.1), 40 * h * SLASH.at(t - 0.14));
            }
            case AXE -> {
                // chopped like a log: down hard, doubled over, arms thrown up
                squash(out, 0.24 * s * CHOP.at(t));
                lean(out, hit, 30 * s * CHOP.at(t));
                neck(out, hit, 30 * s * CHOP.at(t - 0.07));
                arms(out, 0, 65 * CHOP.at(t - 0.06), 65 * CHOP.at(t - 0.1));
                out.add(HOP, -2 * CHOP.at(t));
            }
            case MACE -> {
                // flattened, then springs back up past its height
                squash(out, 0.45 * Math.min(1, s) * FLAT.at(t));
                out.add(HEAD_UP, -2.5 * FLAT.at(t - 0.04));
                arms(out, 0, 40 * FLAT.at(t - 0.05), 40 * FLAT.at(t - 0.08));
                out.add(HOP, 3 * Math.max(0, -FLAT.at(t - 0.06)));
                out.add(HEAD_X, 14 * h * wave(t - 0.5, 0.3, 3));
            }
            case SPEAR -> {
                // run through: folds around the point and quivers
                lean(out, hit, 36 * s * STAB.at(t));
                neck(out, hit, -30 * s * STAB.at(t - 0.05));
                arms(out, 1, -45 * hit.z() * STAB.at(t - 0.06), -45 * hit.z() * STAB.at(t - 0.08));
                lean(out, hit, 5 * wave(t - 0.15, 0.14, 4));
            }
            case PICKAXE -> {
                // clink: the whole sack rattles
                double buzz = wave(t, 0.13, 3.5);
                out.add(LEAN_X, 11 * s * buzz);
                out.add(HEAD_X, -22 * s * wave(t - 0.03, 0.13, 3.5));
                out.add(SPIN, 14 * h * wave(t, 0.17, 4));
                arms(out, 0, 25 * buzz, -25 * buzz);
                lean(out, hit, 10 * s * wave(t, 0.5, 4));
            }
            case SHOVEL -> {
                // bonk on the noggin: head sinks in, then pops
                out.add(HEAD_UP, -4 * CHOP.at(t) + 3 * Math.max(0, -CHOP.at(t - 0.12)));
                squash(out, 0.15 * CHOP.at(t - 0.05));
                out.add(HOP, 4 * TOSS.at(t - 0.18));
                out.add(HEAD_X, 20 * h * wave(t - 0.2, 0.36, 2.5));
                arms(out, 0, 40 * TOSS.at(t - 0.22), 40 * TOSS.at(t - 0.26));
            }
            case HOE -> {
                // hooked and sent round like a spinning top
                out.add(SPIN, 360 * h * Curve.smooth(0, 0.85, t));
                arms(out, 0, 70 * RISE.at(t * 1.2), 70 * RISE.at(t * 1.2 - 0.05));
                out.add(LEAN_X, 9 * wave(t - 0.1, 0.4, 2));
                out.add(LEAN_Z, 9 * wave(t - 0.2, 0.4, 2));
            }
            case LAUNCH -> {
                // crouches, shoots up, turns once at the top, slams down flat and bounces twice
                double air = Math.clamp((t - 0.1) / 0.62, 0, 1);
                out.add(HOP, 34 * air * (1 - air) + arc(t, 0.82, 1.08, 2.2) + arc(t, 1.12, 1.28, 0.7));
                out.add(SPIN, 360 * h * Curve.smooth(0.12, 0.68, t));
                double slam = 0.28 * wave(t - 0.72, 0.36, 6) + 0.14 * wave(t - 1.08, 0.28, 8);
                squash(out, 0.24 * arc(t, 0, 0.13, 1) - 0.2 * arc(t, 0.1, 0.34, 1) - 0.13 * arc(t, 0.52, 0.73, 1) + slam);
                lean(out, hit, 14 * arc(t, 0.08, 0.55, 1) + 12 * wave(t - 0.76, 0.5, 3.5));
                neck(out, hit, -14 * arc(t, 0.12, 0.45, 1) + 28 * wave(t - 0.75, 0.32, 4));
                out.add(HEAD_UP, 1.2 * arc(t, 0.3, 0.66, 1) - 1.8 * arc(t, 0.73, 0.92, 1));
                arms(out, 0, TOSSED.at(t), TOSSED.at(t - 0.04));
                out.add(TUFT_TURN, -60 * h * arc(t, 0.2, 0.75, 1));
                out.add(TUFT_X, 32 * wave(t - 0.74, 0.22, 3.5));
                out.put(DIZZY, t > 0.74 && t < 1.45 ? 1 : 0);
            }
            case KNOCKOUT -> {
                // laid out with a bounce, head lolling to one side, then heaves up, shakes it off and settles
                double fall = FALL.at(t), sideX = -hit.z() * h, sideZ = hit.x() * h;
                lean(out, hit, 30 * fall);
                out.add(LEAN_X, sideX * 17 * FALL.at(t - 0.03));
                out.add(LEAN_Z, sideZ * 17 * FALL.at(t - 0.03));
                squash(out, 0.15 * wave(t - 0.08, 0.28, 7));
                out.add(HOP, 2 * Math.sin(Math.PI * Math.clamp(t / 0.18, 0, 1)));
                // the neck trails the sack, so it whips through every change of direction
                neck(out, hit, 4 * fall + 24 * (FALL.at(t - 0.07) - fall));
                double loll = Curve.smooth(0.18, 0.5, t) * (1 - Curve.smooth(0.95, 1.2, t));
                double roll = 7 * Math.sin(2 * Math.PI * t / 0.7);
                out.add(HEAD_X, sideX * (30 + roll) * loll);
                out.add(HEAD_Z, sideZ * (30 + roll) * loll);
                double shake = Curve.smooth(1.32, 1.42, t) * (1 - Curve.smooth(1.62, 1.82, t));
                out.add(HEAD_TURN, 30 * Math.sin(2 * Math.PI * (t - 1.32) / 0.22) * shake);
                arms(out, 0, 68 * FALL.at(t - 0.06) - 16 * loll, 52 * FALL.at(t - 0.11) - 22 * loll);
                arms(out, 1, 18 * (FALL.at(t - 0.12) - fall), -18 * (FALL.at(t - 0.16) - fall));
                double flick = 38 * (FALL.at(t - 0.11) - fall);
                out.add(TUFT_X, hit.x() * flick + sideX * 16 * loll);
                out.add(TUFT_Z, hit.z() * flick + sideZ * 16 * loll);
                out.put(DIZZY, t > 0.25 && t < 1.55 ? 1 : 0);
            }
            case ARROW -> {
                // thunk and twang: a small, fast quiver
                lean(out, hit, 13 * s * wave(t, 0.18, 4));
                neck(out, hit, 16 * s * wave(t - 0.04, 0.18, 4));
                out.add(SPIN, 18 * hit.side() * wave(t, 0.3, 4));
                out.add(TUFT_X, 28 * wave(t - 0.05, 0.12, 4));
            }
            case BLAST -> {
                // blown up off its post, two turns in the air
                out.add(HOP, 9 * TOSS.at(t));
                lean(out, hit, 40 * BLOWN.at(t));
                out.add(SPIN, 720 * h * Curve.smooth(0, 1.15, t));
                neck(out, hit, 25 * BLOWN.at(t - 0.1));
                arms(out, 0, 80 * BLOWN.at(t - 0.04), 80 * BLOWN.at(t - 0.08));
                squash(out, -0.12 * TOSS.at(t) + 0.2 * Math.max(0, wave(t - 0.62, 0.4, 4)));
            }
            case FIRE -> {
                // hot foot: hops from side to side, arms flapping
                double calm = 1 - Curve.smooth(0.6, 1.05, t);
                out.add(HOP, 3.5 * Math.abs(Math.sin(Math.PI * t / 0.24)) * calm);
                out.add(LEAN_X, 14 * Math.sin(Math.PI * t / 0.24) * calm);
                out.add(HEAD_TURN, 28 * Math.sin(2 * Math.PI * t / 0.32) * calm);
                double flap = Math.sin(2 * Math.PI * t / 0.22) * calm;
                arms(out, 0, 40 * calm + 35 * flap, 40 * calm - 35 * flap);
            }
            case MAGIC -> {
                // hypnotised: slow woozy circles, head rolling behind
                double on = Curve.smooth(0, 0.12, t) * (1 - Curve.smooth(1.0, 1.4, t));
                double turn = 2 * Math.PI * t / 0.8;
                out.add(LEAN_X, 20 * Math.sin(turn) * on);
                out.add(LEAN_Z, 20 * Math.cos(turn) * on);
                out.add(HEAD_X, 22 * Math.sin(turn - 1.3) * on);
                out.add(HEAD_Z, 22 * Math.cos(turn - 1.3) * on);
                arms(out, 0, 20 * Math.sin(turn - 2) * on, -20 * Math.sin(turn - 2) * on);
            }
            case POISON -> {
                // queasy: slumps and rolls its head
                double slump = SLUMP.at(t);
                squash(out, 0.13 * slump);
                out.add(LEAN_X, 13 * h * Math.sin(2 * Math.PI * t / 0.9) * slump);
                out.add(HEAD_Z, -22 * slump);
                out.add(HEAD_X, 18 * Math.sin(2 * Math.PI * t / 0.7) * slump);
                arms(out, 0, -18 * slump, -18 * slump);
            }
        }
    }

    @Override
    public List<Chip> chips(Impact hit, Random random) {
        return move == Move.POISON || move == Move.MAGIC ? List.of() : base.chips(hit, random);
    }

    @Override
    public void sounds(Impact hit, Sounds sounds) {
        if (move != Move.POISON && move != Move.MAGIC && move != Move.FIRE) base.sounds(hit, sounds);
        switch (move) {
            case LAUNCH -> sounds.play(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.0F, 0.8F);
            case KNOCKOUT -> sounds.play(SoundEvents.NOTE_BLOCK_BELL.value(), 0.8F, 0.7F);
            case SWORD -> sounds.play(SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F, 1.0F);
            case AXE -> sounds.play(SoundEvents.AXE_STRIP.value(), 0.8F, 0.9F);
            case MACE -> sounds.play(SoundEvents.ANVIL_LAND, 0.3F, 0.7F);
            case PICKAXE -> sounds.play(Sfx.CHAIN_HIT, 0.8F, 1.2F);
            case SHOVEL -> sounds.play(SoundEvents.NOTE_BLOCK_COW_BELL.value(), 0.7F, 0.8F);
            case HOE, BLAST -> sounds.play(Sfx.WOOL_BREAK, 0.9F, 0.7F);
            case FIRE -> sounds.play(SoundEvents.FIRE_EXTINGUISH, 0.4F, 1.4F);
            case MAGIC -> sounds.play(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.0F);
            case POISON -> sounds.play(Sfx.SLIME_BLOCK_HIT, 0.8F, 0.7F);
            default -> {
            }
        }
    }
}
