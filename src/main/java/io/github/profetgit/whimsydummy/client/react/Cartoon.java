package io.github.profetgit.whimsydummy.client.react;

import static io.github.profetgit.whimsydummy.client.react.DummyPose.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** B: rubber. Squash, hit-stop, slingshot, boing, dizzy shiver. */
final class Cartoon implements ReactionStyle {
    private static final double PERIOD = 0.36;
    /** Share of the swing kept after half a period: the first return is this far to the other side. */
    private static final double KEPT = 0.65;
    private static final double RELEASE = 0.13, PEAK = 0.3;

    /** The squash of the impact, held for the hit-stop, as a share of its full size. */
    private static final Curve SQUASH = Curve.of(0, 0, 0.05, 1, 0.13, 1, 0.2, 0).snap();
    private static final Curve SLING = Curve.of(0, 0, 0.05, 0.1, RELEASE, 0.11, PEAK, 1);
    private static final Curve FLING = Curve.of(RELEASE, 0, 0.215, 0.18, PEAK, 0.13);
    private static final Curve NECK = Curve.of(0, 0, 0.06, -0.6, 0.13, -0.6, 0.27, 2, 0.4, -0.5, 0.52, 1.2, 0.66, -0.3,
        0.8, 0.5, 1.0, 0);
    private static final Curve MILL = Curve.of(0.1, 0, 0.22, 1, 0.55, 0.8, 1.05, 0);

    private static final Curve WIND = Curve.of(0, 0, 0.08, -0.22, 0.17, -0.22, 0.32, 0.18, 1.0, 0.12, 1.2, -0.08, 1.38, 0.03,
        1.55, 0).snap();
    private static final Curve ARMS_OUT = Curve.of(0, 0, 0.1, -15, 0.25, 12, 1.1, 12, 1.3, -20, 1.55, 8, 1.8, 0);

    @Override
    public double duration(Impact hit) {
        return hit.crit() ? 2.2 : 1.45;
    }

    /** The lean along the blow, in degrees: loaded, flung to the peak, then decaying swings. */
    private static double swing(Impact hit, double t) {
        double peak = 55 * hit.strength() * (hit.head() ? 0.8 : 1);
        if (t < PEAK) return peak * SLING.at(t);
        double tau = t - PEAK;
        double fade = 1 - Curve.smooth(0.55, 0.85, tau);
        return peak * Math.cos(2 * Math.PI * tau / PERIOD) * Math.pow(KEPT, tau / (PERIOD / 2)) * fade;
    }

    @Override
    public void pose(Impact hit, double t, DummyPose out) {
        if (hit.crit()) {
            crit(hit, t, out);
            return;
        }
        double s = hit.strength(), small = Math.min(1, s);
        double x = hit.x(), z = hit.z();
        double lean = swing(hit, t);
        out.put(LEAN_X, x * lean);
        out.put(LEAN_Z, z * lean);

        double squash = SQUASH.at(t) * small;
        // along the sack's own faces: split between both axes, a diagonal blow would cancel itself out
        boolean sideways = Math.abs(x) >= Math.abs(z);
        out.put(SCALE_X, squash * (sideways ? -0.22 : 0.18));
        out.put(SCALE_Z, squash * (sideways ? 0.18 : -0.22));
        double tau = t - PEAK;
        double boing = -0.14 * Math.cos(4 * Math.PI * tau / PERIOD) * Math.pow(KEPT, tau / (PERIOD / 2));
        double stretch = tau < 0 ? FLING.at(t)
            : Mth.lerp(Curve.smooth(0, 0.1, tau), FLING.at(PEAK), boing) * (1 - Curve.smooth(0.55, 0.85, tau));
        stretch *= small;
        out.put(SCALE_Y, stretch);
        out.add(SCALE_X, -0.45 * stretch);
        out.add(SCALE_Z, -0.45 * stretch);

        double whip = Math.clamp(0.85 * (swing(hit, t - 0.07) - lean), -32, 32) * (hit.head() ? 1.35 : 1);
        out.put(HEAD_X, x * whip);
        out.put(HEAD_Z, z * whip);
        out.put(HEAD_UP, NECK.at(t) * small);

        double mill = MILL.at(t) * s, turn = 2 * Math.PI * (t - 0.1) / PERIOD;
        out.put(LEFT_LIFT, 60 * mill * Math.sin(turn));
        out.put(LEFT_BACK, 45 * mill * Math.cos(turn));
        out.put(RIGHT_LIFT, -60 * mill * Math.sin(turn));
        out.put(RIGHT_BACK, -45 * mill * Math.cos(turn));

        double flat = Math.clamp(1.1 * (swing(hit, t - 0.07) - lean), -60, 60);
        out.put(TUFT_X, x * flat);
        out.put(TUFT_Z, z * flat);

        double shiver = Curve.smooth(0.95, 1.08, t) * (1 - Curve.smooth(1.2, 1.42, t)) * Math.sin(2 * Math.PI * (t - 0.95) / 0.09);
        out.add(SPIN, 20 * hit.side() * small * SLING.at(t) * Math.cos(2 * Math.PI * Math.max(0, tau) / PERIOD)
            * (1 - Curve.smooth(0.4, 0.85, tau)) + 5 * shiver);
        out.add(HEAD_TURN, -8 * shiver);
        out.add(HEAD_X, 3 * shiver);
        out.put(DIZZY, t < PEAK + PERIOD / 2 ? 1 : 0);
    }

    private void crit(Impact hit, double t, DummyPose out) {
        double x = hit.x(), z = hit.z(), hand = hit.hand();
        double go = Math.clamp((t - 0.18) / 1.2, 0, 1);
        double spin = 1080 * (1 - Math.pow(1 - go, 2.2)) * hand;
        out.put(SPIN, spin);
        double wind = WIND.at(t);
        out.put(SCALE_Y, wind);
        out.put(SCALE_X, -0.6 * wind);
        out.put(SCALE_Z, -0.6 * wind);
        out.put(HOP, 2.5 * Curve.smooth(0.18, 0.4, t) * (1 - Curve.smooth(1.05, 1.38, t)));

        double wobble = 15 * Curve.smooth(1.05, 1.3, t) * (1 - Curve.smooth(1.35, 2.1, t));
        double angle = 2 * Math.PI * (t - 0.95) / 0.36 * hand;
        double knock = 14 * Curve.smooth(0, 0.07, t) * (1 - Curve.smooth(0.18, 0.5, t));
        out.put(LEAN_X, x * knock + wobble * Math.cos(angle));
        out.put(LEAN_Z, z * knock + wobble * Math.sin(angle));
        out.put(HEAD_X, wobble * Math.cos(angle - 1.3) * 1.2);
        out.put(HEAD_Z, wobble * Math.sin(angle - 1.3) * 1.2);
        out.put(HEAD_UP, 0.8 * Curve.smooth(0.18, 0.35, t) * (1 - Curve.smooth(0.9, 1.15, t)));
        // the rest arms droop or lift a little; 12 degrees takes them dead level
        double arms = ARMS_OUT.at(t);
        out.put(LEFT_LIFT, -arms);
        out.put(RIGHT_LIFT, -arms);
        double flung = 70 * Curve.smooth(0.18, 0.35, t) * (1 - Curve.smooth(0.7, 1.2, t));
        out.put(TUFT_Z, flung);
        out.put(TUFT_TURN, -25 * Curve.smooth(0.18, 0.3, t) * (1 - Curve.smooth(0.9, 1.3, t)) * hand);
        out.put(DIZZY, t < 1.75 ? 1 : 0);
    }

    @Override
    public List<Chip> chips(Impact hit, Random random) {
        List<Chip> chips = new ArrayList<>();
        int count = hit.crit() ? 10 : 8;
        for (int i = 0; i < count; i++) {
            double around = 2 * Math.PI * (i + 0.5 * random.nextDouble()) / count;
            // a ring flat on the struck side, popping straight out
            double speed = 5 + random.nextDouble() * 1.5;
            Vec3 v = hit.away(2.2, Math.cos(around) * speed, Math.sin(around) * speed + 1.2);
            chips.add(Chip.of(1, 1, 5, hit.at(), v, random).fall(11, 6, 0.9 + random.nextDouble() * 0.25)
                .spin(18 + random.nextDouble() * 10).settle());
        }
        return chips;
    }

    @Override
    public void sounds(Impact hit, Sounds sounds) {
        sounds.play(SoundEvents.GRASS_HIT, 1.0F, 1.0F);
        sounds.play(SoundEvents.SLIME_JUMP_SMALL, 0.8F, 1.25F);
        if (hit.crit()) sounds.play(SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 1.0F);
    }
}
