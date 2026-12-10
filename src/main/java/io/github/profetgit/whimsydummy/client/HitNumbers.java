package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.Tune;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The numbers in the air: drawn chunky digits, a colour and an icon per kind. Each pops out, hangs, then flies up and fades. */
public final class HitNumbers {
    /** Where successive numbers start, in spreads sideways and rows up: a row each, since wide numbers meet sideways. */
    private static final int[][] SLOTS = {{0, 0}, {1, 1}, {-1, 2}, {0, 3}, {1, -1}, {-1, -2}};
    private static final double ROW = 0.45;

    private static final class Num {
        HitPayload hit;
        final boolean mine;
        final int[] slot;
        double age;
        boolean visible;

        Num(HitPayload hit, boolean mine, int[] slot) {
            this.hit = hit;
            this.mine = mine;
            this.slot = slot;
        }
    }

    /** A drawn number's box in GUI pixels (self-test). */
    public record Box(String text, int rgb, double x, double y, double halfWidth, double halfHeight, double scale) {}

    private static final List<Num> NUMS = new ArrayList<>();
    public static final List<Box> LAST_DRAWN = new ArrayList<>();
    private static int count;

    /** Self-test: when set, every number is this many seconds old. */
    public static double testTime = Double.NaN;

    private HitNumbers() {}

    /** Seconds in which burn and poison ticks add up into the number already showing. */
    private static final double SUM = 1;

    static void add(HitPayload hit, boolean mine) {
        if (hit.kind() == HitPayload.Kind.FIRE || hit.kind() == HitPayload.Kind.POISON) {
            for (Num n : NUMS) {
                if (n.hit.dummy() != hit.dummy() || n.hit.kind() != hit.kind() || n.age >= SUM) continue;
                n.hit = new HitPayload(hit.dummy(), n.hit.amount() + hit.amount(), hit.kind(), false, hit.attacker(),
                    n.hit.pos(), n.hit.impact(), n.hit.push());
                return;
            }
        }
        Num n = new Num(hit, mine, SLOTS[count++ % SLOTS.length]);
        n.visible = seen(n);
        NUMS.add(n);
        int alive = 0;
        for (int i = NUMS.size() - 1; i >= 0; i--) {
            if (NUMS.get(i).hit.dummy() == hit.dummy() && ++alive > (int) Tune.get(Tune.NUM_CAP)) NUMS.remove(i);
        }
    }

    static void clear() {
        NUMS.clear();
    }

    public static int alive() {
        return NUMS.size();
    }

    /** Once a client tick: walls hide numbers. */
    static void tick() {
        for (Num n : NUMS) n.visible = seen(n);
    }

    private static boolean seen(Num n) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return false;
        Vec3 eye = HudPass.eye();
        return mc.level.clip(new ClipContext(eye, n.hit.pos(), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player))
            .getType() == HitResult.Type.MISS;
    }

    public static String format(float amount) {
        if (amount < 1) return String.format(Locale.ROOT, "%.1f", Math.max(0.1, Math.round(amount * 10) / 10.0));
        return Long.toString(Math.round((double) amount));
    }

    static void draw(HudPass pass) {
        LAST_DRAWN.clear();
        double punch = Tune.get(Tune.NUM_PUNCH), hang = Tune.get(Tune.NUM_HANG);
        double life = Math.max(punch + hang + 0.1, Tune.get(Tune.NUM_LIFE));
        for (Iterator<Num> it = NUMS.iterator(); it.hasNext(); ) {
            Num n = it.next();
            n.age = Double.isNaN(testTime) ? n.age + pass.dt : testTime;
            if (n.age >= life) it.remove();
        }
        if (pass.hidden()) return;
        for (Num n : NUMS) {
            if (!n.visible) continue;
            double[] at = pass.project(n.hit.pos());
            if (at == null) continue;
            double fly = Math.clamp((n.age - punch - hang) / (life - punch - hang), 0, 1);
            double pop = n.age < punch ? 1 + 0.7 * (1 - n.age / punch) : 1;
            double scale = Math.clamp(0.4 * at[2] / 8.0 * Tune.get(Tune.NUM_SIZE), 0.6, 3.0)
                * (n.hit.crit() ? 1.5 : 1) * (n.mine ? 1 : Tune.get(Tune.NUM_OTHERS)) * pop;
            double spread = Tune.get(Tune.NUM_SPREAD);
            double dx = n.slot[0] * spread * (1 + 0.5 * fly);
            double dy = n.slot[1] * ROW + Tune.get(Tune.NUM_RISE) * (1 - (1 - fly) * (1 - fly));
            double alpha = (1 - Math.max(0, (fly - 0.4) / 0.6)) * (n.mine ? 1 : 0.8);
            int rgb = n.hit.crit() ? 0xFFD83D : switch (n.hit.kind()) {
                case HIT, PROJECTILE -> 0xFFFFFF;
                case FIRE -> 0xFF9A2E;
                case MAGIC -> 0xD98CFF;
                case POISON -> 0x7FDB4F;
                case EXPLOSION -> 0xFF5A4A;
                case OTHER -> 0xB8B8B8;
            };
            int icon = switch (n.hit.kind()) {
                case PROJECTILE -> 0;
                case FIRE -> 1;
                case MAGIC -> 2;
                case EXPLOSION -> 3;
                case POISON -> 4;
                default -> -1;
            };
            double x = at[0] + dx * at[2], y = at[1] - dy * at[2];
            String text = format(n.hit.amount());
            if (n.hit.crit()) pass.burst(x, y, scale, n.age, alpha);
            double[] half = pass.digits(text, icon, x, y, scale, rgb, alpha);
            LAST_DRAWN.add(new Box(text, rgb, x, y, half[0], half[1], scale));
        }
    }
}
