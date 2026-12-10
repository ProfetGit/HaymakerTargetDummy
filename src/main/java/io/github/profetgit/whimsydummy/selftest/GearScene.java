package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.client.HitNumbers;
import io.github.profetgit.whimsydummy.client.Tally;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;

/** Scene `gear`: dressed dummies and the tally, then what a player gets back and can craft. */
final class GearScene {
    private GearScene() {}

    static void add(Script s) {
        Stage.open(s);
        // the tally is off unless asked for
        s.server(server -> Arena.cmd(server, "data merge entity @e[tag=wd_d,limit=1] {ShowTally:1b}"));
        Stage.camera(s, 1.5, 1.8, 3.4, 1.2);
        wear(s, "minecraft:iron_sword");
        Stage.still(s, "gear_sword");
        wear(s, "minecraft:diamond_axe");
        Stage.still(s, "gear_axe");
        s.run(mc -> {
                if (mc.gui.hud.isHidden()) mc.gui.hud.toggle();
                Stage.freshClock();
                Stage.hit(mc, 7, false, new Vec3(0.3, 0.85, 0.45), new Vec3(-0.8, 0, -0.6));
                Stage.hit(mc, 9, false, new Vec3(0.3, 0.85, 0.45), new Vec3(-0.8, 0, -0.6));
            })
            .waitTicks(40)
            .check("tally shows the streak", mc -> Tally.lastDrawn != null && Tally.lastDrawn.startsWith("16 damage")
                ? null : String.valueOf(Tally.lastDrawn));
        Stage.still(s, "gear_tally");
        s.server(server -> {
                var p = Arena.player(server);
                var d = server.overworld().getEntitiesOfClass(io.github.profetgit.whimsydummy.entity.Dummy.class,
                    p.getBoundingBox().inflate(20)).getFirst();
                p.getInventory().clearContent();
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                    new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
                p.setShiftKeyDown(false);
                d.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND, Vec3.ZERO);
                if (!d.getItemBySlot(EquipmentSlot.HEAD).isEmpty() || p.getMainHandItem().isEmpty()) {
                    throw new IllegalStateException("the dummy took armour");
                }
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                p.getInventory().clearContent();
                d.pickUp(p);
                var inv = p.getInventory();
                int n = 0;
                for (int i = 0; i < inv.getContainerSize(); i++) n += inv.getItem(i).getCount();
                if (n != 2 || !d.isRemoved()) throw new IllegalStateException("picked up " + n + " items");
                if (server.getRecipeManager().getRecipes().stream()
                    .noneMatch(r -> r.id().identifier().getNamespace().equals("whimsy_dummy"))) {
                    throw new IllegalStateException("no recipe");
                }
            })
            .waitTicks(10);
        Stage.close(s);
    }

    private static void wear(Script s, String held) {
        s.server(server -> Arena.cmd(server, "item replace entity @e[tag=wd_d,limit=1] weapon.mainhand with " + held))
            .waitTicks(20);
    }
}
