package io.github.profetgit.whimsydummy.client.react;

import io.github.profetgit.whimsydummy.Sfx;
import static io.github.profetgit.whimsydummy.client.react.DummyPose.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** A: a light toy that floats. A soft push, a weeble's closing circles, little wing arms. */
final class Storybook implements ReactionStyle {
    private static final double PERIOD = 0.7;
    private static final double SPEED = 1.6;

    private static final Curve HOP_UP = Curve.of(0, 0, 0.18, 1.5, 0.42, 0);
    private static final Curve STRETCH = Curve.of(0, 0, 0.14, 0.03, 0.46, -0.04, 0.68, 0.015, 0.9, 0);
    private static final Curve TWIRL = Curve.of(0.25, 0, 0.95, 1, 1.55, -0.34, 2.1, 0);
    private static final Curve HEAD_TILT = Curve.of(0, 0, 0.28, 10, 0.72, -6, 1.12, 4, 1.52, -1.8, 1.95, 0);
    private static final Curve WINGS = Curve.of(0, 0, 0.3, 25, 0.55, 11, 0.8, 22, 1.05, 6, 1.36, 14, 1.72, -3, 2.05, 0);

    private static final Curve PIROUETTE = Curve.of(0.05, 0, 0.95, 360);
    private static final Curve CRIT_HOP = Curve.of(0, 0, 0.1, 0, 0.5, 4, 0.9, 0);
    private static final Curve CRIT_STRETCH = Curve.of(0, 0, 0.3, 0.04, 0.78, 0.02, 0.98, -0.06, 1.2, 0.02, 1.4, 0);
    private static final Curve CRIT_ARMS = Curve.of(0, 0, 0.3, 30, 0.8, 30, 1.0, -8, 1.25, 12, 1.55, -3, 1.9, 0);

    @Override
    public double duration(Impact hit) {
        return (hit.crit() ? 2.4 : 2.2) / SPEED;
    }

    /** How far the top is pushed, along the blow and across it, in degrees. */
    private static double[] sway(Impact hit, double t) {
        double peak = 20 * hit.strength() * (hit.head() ? 0.8 : 1);
        if (hit.crit()) peak *= 0.55;
        if (t <= 0) return new double[] {0, 0};
        if (t < 0.2) return new double[] {peak * Math.sin(t / 0.2 * Math.PI / 2), 0};
        double tau = t - 0.2, left = Math.max(0, 1 - tau / 1.8);
        double radius = peak * Math.pow(left, 1.5), angle = 2 * Math.PI * tau / PERIOD;
        return new double[] {radius * Math.cos(angle),
            radius * 0.9 * Math.sin(angle) * Curve.smooth(0, 0.35, tau) * hit.hand()};
    }

    @Override
    public void pose(Impact hit, double time, DummyPose out) {
        double t = time * SPEED;
        double s = hit.strength();
        double[] lean = sway(hit, t), late = sway(hit, t - 0.12);
        double x = hit.x(), z = hit.z();
        out.put(LEAN_X, x * lean[0] - z * lean[1]);
        out.put(LEAN_Z, z * lean[0] + x * lean[1]);
        double headX = x * late[0] - z * late[1], headZ = z * late[0] + x * late[1];
        double curious = HEAD_TILT.at(t - 0.12) * hit.hand() * s * (hit.head() ? 1.5 : 1);
        out.put(HEAD_X, 0.3 * headX + curious);
        out.put(HEAD_Z, 0.3 * headZ + (hit.head() ? 0.5 * late[0] * z : 0));
        out.put(HEAD_TURN, -0.6 * curious);

        double tuft = 24 * s * Math.sin(2 * Math.PI * Math.max(0, t - 0.2) / PERIOD) * Math.exp(-Math.max(0, t - 0.2) * 0.9)
            * Curve.smooth(0.2, 0.4, t);
        out.put(TUFT_X, x * tuft - z * tuft * 0.5 * hit.hand());
        out.put(TUFT_Z, z * tuft + x * tuft * 0.5 * hit.hand());

        if (hit.crit()) {
            double spin = PIROUETTE.at(t) * hit.hand();
            out.put(SPIN, spin);
            out.put(HOP, CRIT_HOP.at(t));
            squash(out, CRIT_STRETCH.at(t));
            arms(out, CRIT_ARMS.at(t), CRIT_ARMS.at(t - 0.05));
            out.add(TUFT_TURN, (PIROUETTE.at(t - 0.12) * hit.hand() - spin) * 0.5);
            out.add(TUFT_X, (CRIT_ARMS.at(t - 0.15) - CRIT_ARMS.at(t - 0.05)) * 0.6);
        } else {
            out.put(SPIN, TWIRL.at(t) * 15 * s * hit.hand());
            out.put(HOP, HOP_UP.at(t) * Math.min(1, s));
            squash(out, STRETCH.at(t) * Math.min(1, s));
            arms(out, WINGS.at(t) * s, WINGS.at(t - 0.05) * s);
        }
    }

    private static void squash(DummyPose out, double stretch) {
        out.put(SCALE_Y, stretch);
        out.put(SCALE_X, -stretch * 0.6);
        out.put(SCALE_Z, -stretch * 0.6);
    }

    private static void arms(DummyPose out, double left, double right) {
        out.put(LEFT_LIFT, left);
        out.put(RIGHT_LIFT, right);
        out.put(LEFT_BACK, left * 0.2);
        out.put(RIGHT_BACK, right * 0.2);
    }

    @Override
    public List<Chip> chips(Impact hit, Random random) {
        List<Chip> chips = new ArrayList<>();
        int count = hit.crit() ? 5 : 3 + (hit.strength() > 0.8 ? 1 : 0);
        for (int i = 0; i < count; i++) {
            // out to both sides, so they drift down beside the sack and not across its face
            double across = (i % 2 == 0 ? 1 : -1) * (3.0 + 1.2 * (i / 2) + random.nextDouble());
            Vec3 speed = hit.away(2.5, across, 2.8 + random.nextDouble() * 1.4);
            chips.add(Chip.of(2, 1, 4 + random.nextInt(2), hit.at(), speed, random)
                .fall(3.3, 6, 2.3 + random.nextDouble() * 0.3).rock(0.09, 0.7 + random.nextDouble() * 0.3).settle());
        }
        return chips;
    }

    @Override
    public void sounds(Impact hit, Sounds sounds) {
        sounds.play(Sfx.GRASS_HIT, 0.9F, 1.5F);
        if (hit.crit()) sounds.play(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.2F);
    }
}
