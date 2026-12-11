package io.github.profetgit.whimsydummy.selftest;

//? if <26.1 {
/*import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.DummyEditor;
import io.github.profetgit.whimsydummy.client.HitNumbers;
import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;

// one scene for 1.x: place it, hit it, arm it, hang it, open its editor
final class OldScenarios {
    private OldScenarios() {}

    static Script build() {
        Script s = new Script();
        int[] at = new int[3];
        s.run(mc -> TestCompat.createWorld(mc, "whimsy_dummytest-" + System.currentTimeMillis()))
            .until("world to load", 2400, mc -> mc.player != null && mc.level != null && mc.screen == null)
            .waitTicks(60)
            .check("world loaded", mc -> mc.player.isAlive() ? null : "player not alive")
            .server(server -> {
                var p = server.getPlayerList().getPlayers().get(0);
                at[0] = p.getBlockX() + 6;
                at[1] = p.getBlockY();
                at[2] = p.getBlockZ() + 6;
                for (String c : new String[] {"gamerule sendCommandFeedback false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "time set 6000",
                    "weather clear", "kill @e[type=!player]"}) command(server, c);
                command(server, "fill " + (at[0] - 8) + " " + (at[1] - 1) + " " + (at[2] - 8) + " " + (at[0] + 8) + " "
                    + (at[1] - 1) + " " + (at[2] + 8) + " minecraft:grass_block");
                command(server, "summon whimsy_dummy:dummy " + (at[0] + 0.5) + " " + at[1] + " " + (at[2] + 0.5));
                command(server, "item replace entity @p weapon.mainhand with minecraft:diamond_sword");
                command(server, "tp @p " + (at[0] + 0.5) + " " + at[1] + " " + (at[2] + 3.0) + " 180 8");
            })
            .waitTicks(60);
        still(s, "idle");
        s.until("a dummy in the client world", 100, mc -> dummy(mc) != null)
            .run(mc -> mc.gameMode.attack(mc.player, dummy(mc)))
            .waitTicks(4)
            .check("the hit shows a number", mc -> HitNumbers.alive() > 0 ? null : "no number");
        still(s, "hit");
        s.waitTicks(50)
            .server(server -> {
                command(server, "item replace entity @e[type=whimsy_dummy:dummy] weapon.mainhand with minecraft:iron_axe");
                command(server, "summon minecraft:arrow " + (at[0] + 0.5) + " " + (at[1] + 1.1) + " " + (at[2] + 2.0)
                    + " {Motion:[0.0,0.0,-1.5]}");
            })
            .waitTicks(40)
            .check("arrow stuck", mc -> dummy(mc).arrows().size() == 1 ? null : dummy(mc).arrows().size() + " arrows")
            .check("held item synced", mc -> !dummy(mc).getMainHandItem().isEmpty() ? null : "empty hand");
        still(s, "armed");
        s.run(mc -> DummyEditor.open(dummy(mc))).waitTicks(30);
        still(s, "editor");
        s.run(mc -> ((DummyEditor) mc.screen).debugClickRow(4))
            .waitTicks(20)
            .check("editor click reaches the server", mc -> dummy(mc).showsTally() ? null : "tally still off")
            .run(mc -> mc.setScreen(null))
            .server(server -> {
                command(server, "kill @e[type=whimsy_dummy:dummy]");
                command(server, "setblock " + (at[0]) + " " + (at[1] + 4) + " " + at[2] + " minecraft:oak_log");
                command(server, "tp @p " + (at[0] + 0.5) + " " + at[1] + " " + (at[2] + 5.5) + " 180 -18");
                command(server, "summon whimsy_dummy:dummy " + (at[0] + 0.5) + " " + (at[1] + 4 - 2.75) + " " + (at[2] + 0.5)
                    + " {Drop:2.75f,NoGravity:1b}");
            })
            .waitTicks(40)
            .server(server -> command(server, "damage @e[type=whimsy_dummy:dummy,limit=1] 7"))
            .waitTicks(5);
        still(s, "hanging");
        return s;
    }

    static Script watch() {
        return new Script();
    }

    private static Dummy dummy(Minecraft mc) {
        for (var e : mc.level.entitiesForRendering()) if (e.getType() == WhimsyDummy.DUMMY && !e.isRemoved()) return (Dummy) e;
        return null;
    }

    private static void still(Script s, String name) {
        s.capture(name, 1).until(name + " frame written", 200, mc -> !SelfTest.capturing()).waitTicks(2);
    }

    private static void command(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }
}
*///?}
