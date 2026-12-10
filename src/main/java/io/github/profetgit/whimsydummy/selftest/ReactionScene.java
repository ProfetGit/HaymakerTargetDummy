package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.client.react.DummyPose;
import io.github.profetgit.whimsydummy.client.react.Reaction;
import net.minecraft.world.phys.Vec3;

/**
 * Scene `reactions`: every style, one ordinary hit and one crit from a three-quarter camera and one hit from the front,
 * a frame every 1/60 s of the reaction's own clock (dev/clips.py makes the clips from them).
 */
final class ReactionScene {
    private static final int LEAD = 6;
    /** Snappy is the only style left in the game. */
    private static final String[] STYLES = {"actions"};

    private ReactionScene() {}

    static void add(Script s) {
        Stage.open(s);
        Stage.camera(s, 1.85, 1.9, 2.35, 1.17);
        for (String style : STYLES) {
            clip(s, style, "hit", 144, false, new Vec3(0.3, 0.85, 0.45), new Vec3(-0.8, 0, -0.6));
            clip(s, style, "crit", 156, true, new Vec3(0.3, 0.85, 0.45), new Vec3(-0.8, 0, -0.6));
        }
        Stage.camera(s, 0, 1.55, 3.05, 1.15);
        for (String style : STYLES) {
            clip(s, style, "front", 144, false, new Vec3(0.4, 0.85, 0.45), new Vec3(-0.92, 0, -0.4));
        }
        reHit(s);
        smooth(s);
        s.run(mc -> Config.get().reaction = "actions");
        Stage.close(s);
    }

    private static void clip(Script s, String style, String kind, int frames, boolean crit, Vec3 at, Vec3 push) {
        String name = style + "_" + kind;
        double[] start = new double[1];
        s.run(mc -> {
                Config.get().reaction = style;
                start[0] = Stage.freshClock();
                SelfTest.nextFrame = frame -> {
                    Reaction.testTime = start[0] + frame / 3.0;
                    if (frame == LEAD) Stage.hit(mc, 12, crit, at, push);
                };
            })
            .capture(name, frames)
            .until(name + " frames", 1200, mc -> !SelfTest.capturing())
            .run(mc -> SelfTest.nextFrame = null)
            .check(name + ": back to rest", mc -> {
                Reaction.testTime = start[0] + frames / 3.0;
                DummyPose pose = new DummyPose();
                return Reaction.of(Stage.dummy(mc)).pose(Reaction.testTime, pose) ? "still moving" : null;
            })
            .waitTicks(5);
    }

    /** Sampled at 60 fps, no angle turns more than 25 degrees (a spin 40) and nothing jumps in one frame. */
    private static void smooth(Script s) {
        for (String style : STYLES) {
            // a plain hit, then each of the three crits
            for (int take = -1; take < 3; take++) {
                boolean crit = take >= 0;
                int which = take;
                String label = style + (crit ? " crit " + take : " hit");
                s.check(label + ": every channel moves without a jump", mc -> {
                    Reaction.testCrit = which;
                    Config.get().reaction = style;
                    double start = Stage.freshClock();
                    Stage.hit(mc, 18, crit, new Vec3(0.3, 0.85, 0.45), new Vec3(-0.8, 0, -0.6));
                    Reaction reaction = Reaction.of(Stage.dummy(mc));
                    DummyPose last = new DummyPose(), now = new DummyPose();
                    double[] most = new double[last.v.length];
                    for (int frame = 0; frame <= 180; frame++) {
                        reaction.pose(start + frame / 3.0, now);
                        for (int i = 0; frame > 0 && i < now.v.length; i++) {
                            float step = now.v[i] - last.v[i];
                            if (i == DummyPose.SPIN) step = net.minecraft.util.Mth.wrapDegrees(step);
                            most[i] = Math.max(most[i], Math.abs(step));
                        }
                        last.set(now);
                    }
                    Reaction.testCrit = -1;
                    for (int i = 0; i < most.length; i++) {
                        boolean scale = i >= DummyPose.SCALE_X && i <= DummyPose.SCALE_Z;
                        double limit = i == DummyPose.DIZZY ? 1 : i == DummyPose.SPIN ? 40 : scale ? 0.1 : 25;
                        if (most[i] > limit) return "channel " + i + " moved " + most[i] + " in one frame";
                    }
                    WhimsyDummyClient.LOG.info("[selftest] {} largest step per frame {}", label,
                        java.util.Arrays.toString(most));
                    return null;
                });
            }
        }
    }

    /** A second hit in the middle of a swing, from the other side: no channel may jump between two samples. */
    private static void reHit(Script s) {
        for (String style : STYLES) {
            s.check(style + ": a hit mid-reaction carries on from the pose it interrupts", mc -> {
                Config.get().reaction = style;
                double start = Stage.freshClock();
                Stage.hit(mc, 12, false, new Vec3(0.3, 0.85, 0.45), new Vec3(-0.8, 0, -0.6));
                Reaction reaction = Reaction.of(Stage.dummy(mc));
                DummyPose before = new DummyPose(), after = new DummyPose();
                for (double at : new double[] {1.5, 4, 7, 14}) {
                    Reaction.testTime = start + at;
                    reaction.pose(Reaction.testTime, before);
                    Stage.hit(mc, 12, false, new Vec3(-0.3, 1.2, 0.45), new Vec3(0.8, 0, -0.6));
                    reaction.pose(Reaction.testTime, after);
                    for (int i = 0; i < before.v.length; i++) {
                        if (i == DummyPose.DIZZY) continue;
                        float gap = after.v[i] - before.v[i];
                        if (i == DummyPose.SPIN) gap = net.minecraft.util.Mth.wrapDegrees(gap);
                        if (Math.abs(gap) > 0.05F) return "channel " + i + " jumped " + gap + " at tick " + at;
                    }
                    start = Reaction.testTime;
                }
                return null;
            });
        }
    }
}
