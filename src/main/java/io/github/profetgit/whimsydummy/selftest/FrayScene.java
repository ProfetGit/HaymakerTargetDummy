package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.client.react.Reaction;
import net.minecraft.world.phys.Vec3;

/** Scene `fray`: a long combo tears it open and drops straw; quiet seconds stitch it back. */
final class FrayScene {
    private FrayScene() {}

    static void add(Script s) {
        Stage.open(s);
        Stage.camera(s, 1.5, 2.1, 2.8, 0.8);
        double[] start = new double[1];
        s.run(mc -> start[0] = Stage.freshClock());
        // fourteen blows in five seconds, then quiet
        for (int i = 0; i < 84; i++) {
            int frame = i, tick = i * 3;
            s.run(mc -> {
                Reaction.testTime = start[0] + tick;
                if (frame % 3 == 1 && frame < 42) {
                    Stage.hit(mc, 9, false, new Vec3(frame % 2 == 0 ? 0.2 : -0.2, 1.0, 0.45), new Vec3(0, 0, -1));
                }
            }).waitTicks(1);
            Stage.still(s, String.format("fray_%02d", i));
            if (i == 41) {
                s.check("torn right open", mc -> wear(mc) > 0.9F ? null : "wear " + wear(mc));
            }
        }
        s.check("stitched up again", mc -> wear(mc) == 0 ? null : "wear " + wear(mc));
        // hung high over uneven ground: every blade has to reach it
        s.server(server -> {
                Reaction.testTime = Double.NaN;
                int x = Arena.AT[0], y = Arena.AT[1] + 5, z = Arena.AT[2] + (int) Stage.Z;
                Arena.cmd(server, "kill @e[type=whimsy_dummy:dummy]");
                Arena.cmd(server, "fill " + (x - 2) + " " + y + " " + z + " " + (x + 2) + " " + y + " " + z + " minecraft:oak_log[axis=x]");
                Arena.cmd(server, "setblock " + x + " " + Arena.AT[1] + " " + (z + 1) + " minecraft:stone_slab");
                var p = Arena.player(server);
                var beam = new net.minecraft.core.BlockPos(x, y, z);
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                    new net.minecraft.world.item.ItemStack(io.github.profetgit.whimsydummy.WhimsyDummy.DUMMY_ITEM));
                io.github.profetgit.whimsydummy.WhimsyDummy.DUMMY_ITEM.useOn(new net.minecraft.world.item.context.UseOnContext(
                    p, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(
                        Vec3.atBottomCenterOf(beam), net.minecraft.core.Direction.DOWN, beam, false)));
            })
            .waitTicks(60);
        Stage.camera(s, 2.2, 2.0, 4.0, 1.4);
        s.run(mc -> start[0] = Stage.freshClock());
        for (int i = 0; i < 24; i++) {
            int frame = i;
            s.run(mc -> {
                Reaction.testTime = start[0] + frame * 3;
                if (frame % 2 == 0 && frame < 18) {
                    Stage.hit(mc, 9, false, new Vec3(0.1, 1.0, 0.45), new Vec3(0, 0, -1));
                }
            }).waitTicks(1);
            Stage.still(s, String.format("high_%02d", i));
        }
        Stage.close(s);
    }

    private static float wear(net.minecraft.client.Minecraft mc) {
        return Reaction.of(Stage.dummy(mc)).wear(Reaction.testTime);
    }
}
