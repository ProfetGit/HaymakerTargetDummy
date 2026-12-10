package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.client.react.Reaction;
import io.github.profetgit.whimsydummy.net.HitPayload;
import io.github.profetgit.whimsydummy.client.HitNumbers;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.profetsettings.ProfetSettings;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.Config;
import java.util.ArrayList;
import java.util.List;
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
        if (only.equals("all") || only.contains("truth")) TruthScene.add(s);
        if (only.equals("all") || only.contains("rules")) RulesScene.add(s);
        if (only.equals("all") || only.contains("arrows")) ArrowScene.add(s);
        if (only.equals("all") || only.contains("reactions")) ReactionScene.add(s);
        if (only.contains("moves") || only.contains("crits")) MovesScene.add(s);
        if (only.equals("all") || only.contains("kinds")) kinds(s);
        if (only.equals("all") || only.contains("extras")) ExtrasScene.add(s);
        if (only.equals("all") || only.contains("editor")) EditorScene.add(s);
        if (only.equals("all") || only.contains("gear")) GearScene.add(s);
        if (only.equals("all") || only.contains("shader")) LookScenes.shader(s, only.contains("shader"));
        return s;
    }

    /** Multiplayer (dev/modtest.json case `hits`): the server console hits a dummy, every client must get the numbers. */
    static Script watch() {
        List<Float> got = new ArrayList<>();
        WhimsyDummyClient.received = hit -> got.add(hit.amount());
        Script s = new Script();
        s.until("two hits from the server", 20 * 600, mc -> got.size() >= 2)
            .check("the server's numbers arrived", mc -> got.subList(0, 2).equals(List.of(7.0F, 100000.0F)) ? null : got.toString())
            .until("the stuck arrow in this client's copy", 20 * 60, mc -> {
                for (var e : mc.level.entitiesForRendering()) if (e instanceof Dummy d && d.arrows().size() == 1) return true;
                return false;
            })
            .check("the arrow list arrived", mc -> null)
            .waitTicks(100);
        return s;
    }

    /** One number of each kind and a crit, 60 frames a second of their own time. */
    private static void kinds(Script s) {
        Stage.open(s);
        Stage.camera(s, 0, 1.55, 4.2, 1.35);
        s.run(mc -> {
                mc.gui.hud.toggle();
                HitNumbers.testTime = 0;
                var d = Stage.dummy(mc);
                var kinds = HitPayload.Kind.values();
                for (int i = 0; i < kinds.length; i++) {
                    var at = d.position().add((i % 3 - 1) * 1.8, i < 3 ? 2.35 : i < 6 ? 0.7 : 1.5, 0.6);
                    WhimsyDummyClient.receive(mc, new HitPayload(d.getId(), 4 + 3 * i, kinds[i], false, -1, at, at,
                        new net.minecraft.world.phys.Vec3(0, 0, -1)));
                }
                var at = d.position().add(0, 1.5, 0.8);
                WhimsyDummyClient.receive(mc, new HitPayload(d.getId(), 18, HitPayload.Kind.HIT, true, -1, at, at,
                    new net.minecraft.world.phys.Vec3(0, 0, -1)));
                Reaction.testTime = Stage.freshClock();
                SelfTest.nextFrame = frame -> HitNumbers.testTime = frame / 60.0;
            })
            .capture("kinds", 75)
            .until("kinds frames", 1200, mc -> !SelfTest.capturing())
            .run(mc -> HitNumbers.testTime = Double.NaN);
        Stage.close(s);
    }

    private static void smoke(Script s) {
        s.check("mod loaded", mc -> FabricLoader.getInstance().isModLoaded("whimsy_dummy") ? null : "whimsy_dummy not loaded")
            .check("player alive", mc -> mc.player.isAlive() ? null : "player not alive")
            .capture("smoke", 1)
            .until("smoke frame written", 200, mc -> !SelfTest.capturing())
            .waitTicks(10);
    }

    /** Stills of the dummy on the flat test world, for the art review; origin is the block it stands in. */
    private static void model(Script s) {
        int[] at = new int[3];
        boolean[] hudToggled = new boolean[1];
        int[] scale = new int[1];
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
                command(server, "summon whimsy_dummy:dummy " + (at[0] + 0.5) + " " + at[1] + " " + (at[2] + 0.5));
            });
        // Camera spots relative to the dummy's feet; it faces +z (south).
        shot(s, at, "model_side", 3.4, 1.5, 0, 1.2);
        s.server(server -> {
            command(server, "setblock " + (at[0] - 2) + " " + at[1] + " " + (at[2] - 1) + " minecraft:hay_block");
            command(server, "summon minecraft:armor_stand " + (at[0] + 2.5) + " " + at[1] + " " + (at[2] + 0.2)
                + " {ShowArms:1b}");
        });
        shot(s, at, "model_front", 0, 1.5, 2.5, 1.2);
        shot(s, at, "model_back", 0, 1.5, -2.5, 1.2);
        shot(s, at, "model_three_quarter", 1.6, 2.1, 1.95, 1.15);
        shot(s, at, "model_three_quarter_left", -1.6, 2.1, 1.95, 1.15);
        shot(s, at, "model_ten_blocks", 3.5, 1.9, 9.4, 1.2);
        for (String eyes : Config.EYES) {
            s.run(mc -> Config.get().eyes = eyes);
            shot(s, at, "model_face_" + eyes, 0.25, 1.85, 1.05, 1.72);
        }
        s.run(mc -> {
                Config.get().eyes = "cross";
                mc.gui.setScreen(ProfetSettings.screen(null, WhimsyDummy.ID));
            })
            .waitTicks(30)
            .check("settings screen opens", mc -> mc.gui.screen() != null && ProfetSettings.isScreen(mc.gui.screen())
                ? null : "screen " + mc.gui.screen())
            .capture("model_settings", 1)
            .until("model_settings frame written", 200, mc -> !SelfTest.capturing())
            .run(mc -> {
                scale[0] = mc.options.guiScale().get();
                mc.options.guiScale().set(1);
                mc.resizeGui();
            })
            .waitTicks(30)
            .capture("model_settings_preview", 1)
            .until("model_settings_preview frame written", 200, mc -> !SelfTest.capturing())
            .run(mc -> {
                mc.gui.setScreen(null);
                mc.options.guiScale().set(scale[0]);
                mc.resizeGui();
            });
        s.server(server -> command(server, "time set 11500")).waitTicks(40);
        shot(s, at, "model_golden", -1.6, 1.7, 2.2, 1.2);
        shot(s, at, "model_golden_front", 0, 1.5, 2.5, 1.2);
        s.check("one dummy in the client world", mc -> {
                int n = 0;
                for (var e : mc.level.entitiesForRendering()) if (e.getType() == WhimsyDummy.DUMMY) n++;
                return n == 1 ? null : n + " dummys";
            })
            .run(mc -> {
                if (hudToggled[0]) mc.gui.hud.toggle();
            });
    }

    /** Puts the spectator's eye at (x, y, z) from the dummy's feet, looking at height {@code lookY} on its post. */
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

    static void command(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }
}
