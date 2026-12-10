package io.github.profetgit.whimsydummy.client.react;

import static io.github.profetgit.whimsydummy.client.react.DummyPose.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** C: solid blocks on joints. A snap, one overshoot, one settle, each part a beat behind the last. No scaling. */
final class ActionsStyle implements ReactionStyle {
    private static final double TWIST_LAG = 0.03, HEAD_LAG = 0.07, ARM_LAG = 0.09, TUFT_LAG = 0.14;

    /** One tick to 70% of the peak, hold, then 40% over and 12% back. */
    private static final Curve SWING = Curve.of(0, 0, 0.05, 0.7, 0.15, 1, 0.21, 0.97, 0.43, -0.4, 0.66, 0.12, 0.86, -0.03,
        1.0, 0).snap();
    private static final Curve NECK = Curve.of(0, 0, 0.05, 0.8, 0.11, 1, 0.3, -0.34, 0.5, 0.15, 0.7, -0.05, 0.88, 0).snap();
    private static final Curve DROP = Curve.of(0, 0, 0.13, 0, 0.24, -1, 0.47, 0.2, 0.7, 0);

    private static final Curve CRIT_SWING = Curve.of(0, 0, 0.05, -0.3, 0.11, 0.8, 0.17, 1, 0.34, 0.35, 0.55, 0.2, 0.7, -0.35,
        0.87, 0.12, 1.02, -0.03, 1.12, 0);
    private static final Curve PIROUETTE = Curve.of(0.05, 0, 0.6, 360).snap();
    private static final Curve CRIT_HOP = Curve.of(0, 0, 0.05, -0.5, 0.3, 3, 0.52, 1.5, 0.62, -2, 0.76, 0.5, 0.9, -0.3, 1.0, 0);
    private static final Curve FLARE = Curve.of(0.05, 0, 0.18, 38, 0.45, 32, 0.66, -22, 0.82, 9, 0.98, -3, 1.1, 0);

    @Override
    public double duration(Impact hit) {
        return hit.crit() ? 1.2 : 1.1;
    }

    private static double peak(Impact hit) {
        return 28 * hit.strength() * (hit.head() ? 0.7 : 1);
    }

    /** A pendulum struck at 0: starts moving at full speed and dies away. */
    private static double pendulum(double t, double period, double decay) {
        if (t <= 0) return 0;
        return Math.sin(2 * Math.PI * t / period) * Math.exp(-decay * t) * (1 - Curve.smooth(0.65, 0.9, t));
    }

    @Override
    public void pose(Impact hit, double t, DummyPose out) {
        double s = hit.strength(), x = hit.x(), z = hit.z();
        boolean crit = hit.crit();
        double lean = peak(hit) * (crit ? CRIT_SWING.at(t) : SWING.at(t));
        out.put(LEAN_X, x * lean);
        out.put(LEAN_Z, z * lean);

        // every hit turns the post a little; one off the middle turns it a lot
        double twist = (25 * hit.side() + 4 * hit.hand()) * Math.min(1, s) * SWING.at(t - TWIST_LAG);
        out.put(SPIN, crit ? PIROUETTE.at(t) * hit.hand() : Math.clamp(twist, -25, 25));
        out.put(HOP, crit ? CRIT_HOP.at(t) : DROP.at(t) * Math.min(1, s));

        double neck = (hit.head() ? 28 : 18) * s * NECK.at(t - HEAD_LAG - (crit ? 0.05 : 0));
        out.put(HEAD_X, x * neck);
        out.put(HEAD_Z, z * neck);
        out.put(HEAD_TURN, -0.45 * twist * (crit ? 0 : 1));

        // the arms stay behind when the sack goes: back from the blow, and the far one down while the near one rises
        double left = pendulum(t - ARM_LAG, 0.4, 3.2), right = pendulum(t - ARM_LAG - 0.02, 0.34, 3.8);
        out.put(LEFT_BACK, -35 * s * z * left);
        out.put(RIGHT_BACK, -35 * s * z * right * 0.85);
        out.put(LEFT_LIFT, 35 * s * x * left - 14 * s * pendulum(t - ARM_LAG, 0.46, 3));
        out.put(RIGHT_LIFT, -35 * s * x * right * 0.9 - 11 * s * pendulum(t - ARM_LAG - 0.03, 0.4, 3.4));
        out.put(LEFT_ROLL, 20 * s * left);
        out.put(RIGHT_ROLL, -16 * s * right);
        if (crit) {
            out.add(LEFT_LIFT, FLARE.at(t - 0.02));
            out.add(RIGHT_LIFT, FLARE.at(t - 0.05));
            out.add(TUFT_TURN, (PIROUETTE.at(t - 0.1) - PIROUETTE.at(t)) * hit.hand() * 0.35);
            out.add(TUFT_Z, FLARE.at(t - TUFT_LAG));
        }

        double flick = 34 * s * pendulum(t - TUFT_LAG, 0.28, 3.4);
        out.add(TUFT_X, x * flick);
        out.add(TUFT_Z, z * flick);
    }

    @Override
    public List<Chip> chips(Impact hit, Random random) {
        List<Chip> chips = new ArrayList<>();
        int count = hit.crit() ? 6 : 4 + (hit.strength() > 0.8 ? 1 : 0);
        for (int i = 0; i < count; i++) {
            // thrown wide to both sides, so they never hang in front of the sack looking like parts of it
            double across = (i % 2 == 0 ? 1 : -1) * (1.7 + 0.6 * (i / 2) + random.nextDouble() * 0.5);
            Vec3 v = hit.away(0.8 + random.nextDouble() * 0.8, across, 2.4 + random.nextDouble() * 1.6);
            boolean thick = i % 3 == 0;
            chips.add(Chip.of(thick ? 2 : 1, 1, thick ? 3 : 4, hit.at(), v, random).fall(18, 0.4, 1.4 + random.nextDouble() * 0.3)
                .spin(9 + random.nextDouble() * 9).bounce(0.34).settle());
        }
        return chips;
    }

    @Override
    public void sounds(Impact hit, Sounds sounds) {
        sounds.play(SoundEvents.GRASS_BREAK, 0.9F, 0.95F);
        sounds.play(SoundEvents.WOOD_HIT, 0.8F, 0.6F);
    }
}
