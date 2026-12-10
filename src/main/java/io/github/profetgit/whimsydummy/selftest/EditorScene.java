package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.client.DummyEditor;
import io.github.profetgit.whimsydummy.net.EditPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Scene `editor`: the screen, and that a change reaches the server and comes back. */
final class EditorScene {
    private EditorScene() {}

    static void add(Script s) {
        Stage.open(s);
        Stage.camera(s, 0, 1.6, 3.0, 1.2);
        s.server(server -> Arena.cmd(server, "item replace entity @e[tag=wd_d,limit=1] weapon.mainhand with minecraft:iron_sword"))
            .server(server -> Arena.player(server).setGameMode(net.minecraft.world.level.GameType.CREATIVE))
            .waitTicks(20)
            .run(mc -> {
                if (mc.gui.hud.isHidden()) mc.gui.hud.toggle();
                DummyEditor.open(Stage.dummy(mc));
            })
            .waitTicks(20);
        Stage.still(s, "editor");
        s.run(mc -> {
                ClientPlayNetworking.send(new EditPayload(Stage.dummy(mc).getId(), EditPayload.Field.EYES, 2));
                ClientPlayNetworking.send(new EditPayload(Stage.dummy(mc).getId(), EditPayload.Field.GRIP, 0));
            })
            .waitTicks(20)
            .check("the change came back", mc -> Stage.dummy(mc).eyes() == 2 && Stage.dummy(mc).grip() == 0 ? null
                : Stage.dummy(mc).eyes() + " " + Stage.dummy(mc).grip());
        Stage.still(s, "editor_changed");
        // rows: face, weapon pose, counts as, numbers, tally
        s.check("a left click presses the button", mc -> mc.gui.screen() instanceof DummyEditor e && e.debugClickRow(3)
                ? null : "the click did nothing")
            .waitTicks(20)
            .check("the click switched the numbers off", mc -> Stage.dummy(mc).showsNumbers() ? "still on" : null)
            .check("the tally starts off", mc -> Stage.dummy(mc).showsTally() ? "on" : null);
        s.run(mc -> mc.gui.setScreen(null)).waitTicks(5);
        // Smite V from a plain sword hit: nothing on a dummy, +12.5 once it counts as undead
        java.util.List<Float> got = new java.util.ArrayList<>();
        s.run(mc -> io.github.profetgit.whimsydummy.client.WhimsyDummyClient.received = hit -> got.add(hit.amount()))
            .server(server -> Arena.cmd(server, "item replace entity @a weapon.mainhand with minecraft:iron_sword[enchantments={smite:5}]"))
            .waitTicks(30)
            .server(server -> {
                var player = Arena.player(server);
                player.attack(player.level().getEntitiesOfClass(io.github.profetgit.whimsydummy.entity.Dummy.class,
                    player.getBoundingBox().inflate(12)).get(0));
            })
            .waitTicks(30)
            .run(mc -> ClientPlayNetworking.send(new EditPayload(Stage.dummy(mc).getId(), EditPayload.Field.MONSTER, 1)))
            .waitTicks(30)
            .server(server -> {
                var player = Arena.player(server);
                player.attack(player.level().getEntitiesOfClass(io.github.profetgit.whimsydummy.entity.Dummy.class,
                    player.getBoundingBox().inflate(12)).get(0));
            })
            .waitTicks(20)
            .check("Smite counts once it is undead", mc -> got.size() == 2 && Math.abs(got.get(1) - got.get(0) - 12.5F) < 0.05F
                ? null : got.toString());
        Stage.close(s);
    }
}
