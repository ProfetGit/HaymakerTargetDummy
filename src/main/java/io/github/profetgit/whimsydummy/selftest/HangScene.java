package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.client.react.Reaction;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Scene `hang`: placed under a beam it hangs, swings when hit, and drops when the beam goes. */
final class HangScene {
    private HangScene() {}

    private static BlockPos beam() {
        return new BlockPos(Arena.AT[0], Arena.AT[1] + 3, Arena.AT[2] + (int) Stage.Z);
    }

    private static void blow(Minecraft mc, HitPayload.Weapon weapon, boolean crit) {
        Dummy d = Stage.dummy(mc);
        Vec3 point = d.position().add(0, 1.0, 0.45);
        WhimsyDummyClient.receive(mc, new HitPayload(d.getId(), 12, HitPayload.Kind.HIT, crit, -1, point, point,
            new Vec3(0, 0, -1), weapon));
    }

    static void add(Script s) {
        Arena.open(s, "spectator");
        // the arena's centre is only known once it has opened
        s.server(server -> {
                BlockPos beam = beam();
                Arena.cmd(server, "fill " + (beam.getX() - 2) + " " + beam.getY() + " " + beam.getZ() + " " + (beam.getX() + 2)
                    + " " + beam.getY() + " " + beam.getZ() + " minecraft:oak_log[axis=x]");
                var p = Arena.player(server);
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(WhimsyDummy.DUMMY_ITEM));
                Vec3 face = Vec3.atBottomCenterOf(beam);
                WhimsyDummy.DUMMY_ITEM.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND,
                    new BlockHitResult(face, Direction.DOWN, beam, false)));
            })
            .run(mc -> {
                if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle();
            })
            .waitTicks(60);
        Stage.camera(s, 4.6, 1.9, 1.2, 1.6);
        s.check("it hangs", mc -> Stage.dummy(mc).drop() > 2 ? null : "drop " + Stage.dummy(mc).drop());
        double[] start = new double[1];
        int[] arrows = new int[1];
        // the wildest crit: the sack and its head are thrown about the most
        s.run(mc -> Reaction.testCrit = 2);
        s.run(mc -> start[0] = Stage.freshClock());
        // blows that cut into each other, filmed every tick: a pop or a flip shows here
        for (int i = 0; i < 70; i++) {
            int frame = i;
            s.run(mc -> {
                Reaction.testTime = start[0] + frame;
                if (frame == 1) blow(mc, HitPayload.Weapon.SWORD, false);
                if (frame == 11) blow(mc, HitPayload.Weapon.SWORD, true);
                if (frame == 21) blow(mc, HitPayload.Weapon.MACE, false);
                if (frame == 30) blow(mc, HitPayload.Weapon.SWORD, false);
            }).waitTicks(1);
            Stage.still(s, String.format("hang_%02d", i));
        }
        // the DPS line under a hanging dummy
        s.server(server -> {
                var p = Arena.player(server);
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                p.level().getEntitiesOfClass(Dummy.class, new net.minecraft.world.phys.AABB(beam()).inflate(8)).get(0)
                    .edit(p, io.github.profetgit.whimsydummy.net.EditPayload.Field.TALLY, 1);
                p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            })
            .waitTicks(20)
            .run(mc -> {
                Reaction.testTime = Double.NaN;
                if (mc.gui.hud.isHidden()) mc.gui.hud.toggle();
                blow(mc, HitPayload.Weapon.SWORD, false);
            })
            .waitTicks(30);
        Stage.still(s, "hang_tally");
        s.check("the tally is drawn", mc -> io.github.profetgit.whimsydummy.client.Tally.lastDrawn != null ? null : "nothing")
            .run(mc -> mc.gui.hud.toggle());
        // a tipped arrow shot into it comes back out as the same arrow
        s.server(server -> {
                Reaction.testTime = Double.NaN;
                var p = Arena.player(server);
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                p.getInventory().clearContent();
                Arena.cmd(server, "summon minecraft:arrow " + Arena.exact(0, 1.2, Stage.Z + 1.5)
                    + " {Motion:[0.0,0.05,-1.5],pickup:1b,item:{id:\"minecraft:tipped_arrow\",count:1,"
                    + "components:{\"minecraft:potion_contents\":{potion:\"minecraft:slowness\"}}}}");
            })
            .waitTicks(20)
            .check("the arrow is stuck in it", mc -> Stage.dummy(mc).arrows().size() == 1 ? null
                : Stage.dummy(mc).arrows().size() + " stuck")
            .server(server -> {
                var p = Arena.player(server);
                var dummy = p.level().getEntitiesOfClass(Dummy.class, new net.minecraft.world.phys.AABB(beam()).inflate(8)).get(0);
                p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                dummy.interact(p, InteractionHand.MAIN_HAND, dummy.position());
                WhimsyDummy.LOG.info("QUIVER {}", p.getInventory().getItem(p.getInventory().getSelectedSlot()));
                arrows[0] = p.getInventory().countItem(net.minecraft.world.item.Items.TIPPED_ARROW);
                p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            })
            .waitTicks(10)
            .check("the tipped arrow came back", mc -> arrows[0] == 1 && Stage.dummy(mc).arrows().isEmpty() ? null
                : arrows[0] + " in the inventory");
        s.server(server -> Arena.cmd(server, "fill " + (beam().getX() - 2) + " " + beam().getY() + " " + beam().getZ() + " "
                + (beam().getX() + 2) + " " + beam().getY() + " " + beam().getZ() + " minecraft:air"))
            .waitTicks(40)
            .check("it drops with the beam gone", mc -> Stage.dummy(mc).drop() == 0
                && Stage.dummy(mc).getY() < Arena.AT[1] + 0.1 ? null : "drop " + Stage.dummy(mc).drop() + " y " + Stage.dummy(mc).getY());
        s.run(mc -> Reaction.testCrit = -1);
        Stage.close(s);
    }
}
