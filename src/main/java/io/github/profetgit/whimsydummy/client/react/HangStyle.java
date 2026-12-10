package io.github.profetgit.whimsydummy.client.react;

import static io.github.profetgit.whimsydummy.client.react.DummyPose.*;

import java.util.List;
import java.util.Random;

/**
 * A hit on the hanging bag. The rope's swing is {@link Reaction#swing}; this is what the sack and its loose parts do on
 * top of it: it dents, twirls on the rope and flails.
 */
final class HangStyle implements ReactionStyle {
    private enum Kind { THUD, SLICE, SMASH, STAB, TWIRL, SHIVER, DIZZY }

    private static final Curve DENT = Curve.of(0, 0, 0.05, 1, 0.16, -0.5, 0.3, 0.25, 0.46, -0.1, 0.65, 0).snap();
    /** Twists the rope one way, which then winds back past rest. */
    private static final Curve SLICE = Curve.of(0, 0, 0.18, 130, 0.55, -60, 0.95, 28, 1.3, -10, 1.6, 0).snap();
    private static final Curve TWIRL = Curve.of(0, 0, 0.75, 760, 1.15, 700, 1.5, 732, 1.85, 720).snap();
    private static final Curve FLING = Curve.of(0, 0, 0.12, 1, 0.8, 0.75, 1.15, -0.15, 1.45, 0.05, 1.7, 0).snap();

    private final Kind kind;
    private final ActionsStyle base = new ActionsStyle();

    HangStyle(Move move, boolean crit) {
        this.kind = move == null ? crit ? Kind.TWIRL : Kind.THUD : switch (move) {
            case SWORD, HOE -> Kind.SLICE;
            case AXE, MACE, BLAST -> Kind.SMASH;
            case SPEAR, ARROW -> Kind.STAB;
            case LAUNCH, KNOCKOUT -> Kind.TWIRL;
            case FIRE, POISON -> Kind.SHIVER;
            case MAGIC -> Kind.DIZZY;
            case FIST, PICKAXE, SHOVEL -> Kind.THUD;
        };
    }

    @Override
    public double duration(Impact hit) {
        return switch (kind) {
            case THUD, STAB -> 1.1;
            case SMASH, SHIVER -> 1.4;
            case SLICE, DIZZY -> 1.8;
            case TWIRL -> 2.0;
        };
    }

    /** A loose part swinging on its own, dying away. */
    private static double flop(double t, double period, double decay) {
        return t <= 0 ? 0 : Math.sin(2 * Math.PI * t / period) * Math.exp(-decay * t);
    }

    private static void squash(DummyPose out, double by) {
        out.add(SCALE_Y, by);
        out.add(SCALE_X, -0.6 * by);
        out.add(SCALE_Z, -0.6 * by);
    }

    private static void arms(DummyPose out, double left, double right) {
        out.add(LEFT_LIFT, left);
        out.add(RIGHT_LIFT, right);
    }

    @Override
    public void pose(Impact hit, double t, DummyPose out) {
        double s = Math.min(1.3, hit.strength()), x = hit.x(), z = hit.z(), h = hit.hand();
        double loll = 16 * s * flop(t - 0.07, 0.55, 2.8);
        out.add(HEAD_X, x * loll);
        out.add(HEAD_Z, z * loll);
        out.add(TUFT_X, x * 30 * s * flop(t - 0.14, 0.3, 3));
        out.add(TUFT_Z, z * 30 * s * flop(t - 0.14, 0.3, 3));
        switch (kind) {
            case THUD -> {
                squash(out, -0.16 * s * DENT.at(t));
                out.add(SPIN, 18 * s * h * flop(t, 0.8, 2.2));
                double flail = 45 * s * flop(t - 0.08, 0.42, 3);
                arms(out, flail, flail);
            }
            case SLICE -> {
                out.add(SPIN, SLICE.at(t) * h * s);
                squash(out, -0.1 * s * DENT.at(t));
                // thrown outwards by the twirl
                double out_ = 50 * s * Math.exp(-1.6 * t) * Math.abs(Math.sin(Math.PI * t / 0.45));
                arms(out, out_, out_);
                out.add(HEAD_TURN, -35 * h * s * flop(t - 0.1, 0.8, 2));
            }
            case SMASH -> {
                squash(out, -0.34 * s * DENT.at(t * 0.8));
                double up = 95 * s * FLING.at(t - 0.06);
                arms(out, up, up);
                out.add(HEAD_UP, 3 * s * flop(t - 0.1, 0.4, 3));
                out.add(SPIN, 25 * s * h * flop(t - 0.2, 0.9, 1.8));
            }
            case STAB -> {
                squash(out, 0.18 * s * DENT.at(t));
                double trail = -55 * s * FLING.at(t * 1.5);
                out.add(LEFT_BACK, trail * z);
                out.add(RIGHT_BACK, trail * z);
                out.add(SPIN, 40 * s * hit.side() * flop(t, 0.7, 2));
            }
            case TWIRL -> {
                out.add(SPIN, TWIRL.at(t) * h);
                squash(out, 0.16 * FLING.at(t) - 0.2 * DENT.at(t));
                double wide = 80 * FLING.at(t - 0.05);
                arms(out, wide, wide);
                out.add(TUFT_TURN, -120 * h * flop(t - 0.2, 1.4, 1.2));
                out.add(DIZZY, t < 1.85 ? 1 : 0);
            }
            case SHIVER -> {
                double shake = Math.exp(-1.7 * t) * Math.sin(2 * Math.PI * t / 0.14);
                out.add(SPIN, 22 * s * shake);
                squash(out, 0.07 * shake);
                arms(out, 60 * s * Math.abs(shake), 60 * s * Math.abs(flop(t - 0.07, 0.14, 1.7)));
                out.add(HEAD_TURN, -25 * s * shake);
            }
            case DIZZY -> {
                double fade = Curve.smooth(0, 0.3, t) * (1 - Curve.smooth(1.3, 1.7, t));
                out.add(SPIN, 55 * fade * Math.sin(2 * Math.PI * t / 1.1) * h);
                out.add(HEAD_X, 20 * fade * Math.sin(2 * Math.PI * t / 0.6));
                out.add(HEAD_Z, 20 * fade * Math.cos(2 * Math.PI * t / 0.6));
                arms(out, 35 * fade, 35 * fade);
                out.add(DIZZY, fade > 0.3 ? 1 : 0);
            }
        }
    }

    @Override
    public List<Chip> chips(Impact hit, Random random) {
        return base.chips(hit, random);
    }

    @Override
    public void sounds(Impact hit, Sounds sounds) {
        base.sounds(hit, sounds);
    }
}
