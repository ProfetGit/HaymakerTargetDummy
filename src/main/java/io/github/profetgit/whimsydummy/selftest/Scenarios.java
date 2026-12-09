package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;

final class Scenarios {
    private Scenarios() {}

    static Script build() {
        Script s = new Script();
        s.run(mc -> TestCompat.createWorld(mc, "whimsy_dummytest-" + System.currentTimeMillis()))
            .until("world to load", 2400, mc -> mc.player != null && mc.level != null && mc.gui.screen() == null)
            .waitTicks(40)
            .check("world loaded", mc -> mc.player.isAlive() ? null : "player not alive");
        String only = System.getProperty("whimsy_dummy.selftest.scene", "all");
        if (only.equals("all") || only.contains("smoke")) smoke(s);
        if (only.equals("all") || only.contains("model")) model(s);
        return s;
    }

    private static void smoke(Script s) {
        s.check("mod loaded", mc -> FabricLoader.getInstance().isModLoaded("whimsy_dummy") ? null : "whimsy_dummy not loaded")
            .check("player alive", mc -> mc.player.isAlive() ? null : "player not alive")
            .capture("smoke", 1)
            .until("smoke frame written", 200, mc -> !SelfTest.capturing())
            .waitTicks(10);
    }

    /** Stills of the scarecrow on the flat test world, for the art review; origin is the block it stands in. */
    private static void model(Script s) {
        int[] at = new int[3];
        boolean[] hudToggled = new boolean[1];
        s.run(mc -> {
                if (!mc.gui.hud.isHidden()) {
                    mc.gui.hud.toggle();
                    hudToggled[0] = true;
                }
            })
            .server(server -> {
                var p = server.getPlayerList().getPlayers().getFirst();
                at[0] = p.getBlockX() + 8;
                at[1] = p.getBlockY();
                at[2] = p.getBlockZ() + 8;
                command(server, "gamerule advance_time false");
                command(server, "gamerule advance_weather false");
                command(server, "gamerule spawn_mobs false");
                command(server, "time set 6000");
                command(server, "weather clear");
                command(server, "gamemode spectator @a");
                command(server, "kill @e[type=!player]");
                command(server, "fill " + (at[0] - 24) + " " + (at[1] - 1) + " " + (at[2] - 24) + " " + (at[0] + 24) + " "
                    + (at[1] - 1) + " " + (at[2] + 24) + " minecraft:grass_block");
                command(server, "summon whimsy_dummy:scarecrow " + (at[0] + 0.5) + " " + at[1] + " " + (at[2] + 0.5));
            });
        // Camera spots relative to the scarecrow's feet; it faces +z (south).
        shot(s, at, "model_side", 2.6, 1.3, 0, 1.15);
        s.server(server -> {
            command(server, "setblock " + (at[0] - 2) + " " + at[1] + " " + (at[2] - 1) + " minecraft:hay_block");
            command(server, "summon minecraft:armor_stand " + (at[0] + 2.5) + " " + at[1] + " " + (at[2] + 0.2)
                + " {ShowArms:1b}");
        });
        shot(s, at, "model_front", 0, 1.3, 2.7, 1.15);
        shot(s, at, "model_back", 0, 1.3, -2.7, 1.15);
        shot(s, at, "model_three_quarter", 1.8, 1.9, 2.1, 1.1);
        shot(s, at, "model_three_quarter_left", -1.8, 1.9, 2.1, 1.1);
        shot(s, at, "model_face", 0.35, 1.7, 1.3, 1.65);
        shot(s, at, "model_ten_blocks", 3.5, 1.9, 9.4, 1.1);
        s.server(server -> command(server, "time set 11500")).waitTicks(40);
        shot(s, at, "model_golden", -1.8, 1.5, 2.4, 1.15);
        s.check("one scarecrow in the client world", mc -> {
                int n = 0;
                for (var e : mc.level.entitiesForRendering()) if (e.getType() == WhimsyDummy.SCARECROW) n++;
                return n == 1 ? null : n + " scarecrows";
            })
            .run(mc -> {
                if (hudToggled[0]) mc.gui.hud.toggle();
            });
    }

    /** Puts the spectator's eye at (x, y, z) from the scarecrow's feet, looking at height {@code lookY} on its post. */
    private static void shot(Script s, int[] at, String name, double x, double y, double z, double lookY) {
        s.server(server -> {
                var p = server.getPlayerList().getPlayers().getFirst();
                float yaw = (float) Math.toDegrees(Math.atan2(x, -z));
                float pitch = (float) Math.toDegrees(Math.atan2(y - lookY, Math.hypot(x, z)));
                p.getAbilities().flying = true;
                p.onUpdateAbilities();
                p.connection.teleport(at[0] + 0.5 + x, at[1] + y - p.getEyeHeight(), at[2] + 0.5 + z, yaw, pitch);
            })
            .waitTicks(40)
            .capture(name, 1)
            .until(name + " frame written", 200, mc -> !SelfTest.capturing())
            .waitTicks(2);
    }

    private static void command(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }
}
