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
        // rows: face, reaction, weapon pose, numbers, tally
        s.check("a left click presses the button", mc -> mc.gui.screen() instanceof DummyEditor e && e.debugClickRow(3)
                ? null : "the click did nothing")
            .waitTicks(20)
            .check("the click switched the numbers off", mc -> Stage.dummy(mc).showsNumbers() ? "still on" : null)
            .check("the tally starts off", mc -> Stage.dummy(mc).showsTally() ? "on" : null);
        s.run(mc -> mc.gui.setScreen(null)).waitTicks(5);
        Stage.close(s);
    }
}
