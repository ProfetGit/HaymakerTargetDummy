package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** A flat grass patch for the gameplay scenes; positions are relative to its centre, where the player stands. */
final class Arena {
    /** Every hit the server sent since {@link #open}. */
    static final List<HitPayload> SENT = Collections.synchronizedList(new ArrayList<>());
    static final int[] AT = new int[3];

    private Arena() {}

    static void open(Script s, String gamemode) {
        s.run(mc -> {
                SENT.clear();
                Dummy.sentListener = SENT::add;
            })
            .server(server -> {
                ServerPlayer p = player(server);
                AT[0] = p.getBlockX() + 40;
                AT[1] = p.getBlockY();
                AT[2] = p.getBlockZ();
                if (p.getY() > AT[1] + 0.5) AT[1] = p.getBlockY() - 1;
                cmd(server, "gamerule send_command_feedback false");
                cmd(server, "gamerule advance_time false");
                cmd(server, "gamerule advance_weather false");
                cmd(server, "gamerule spawn_mobs false");
                cmd(server, "time set 6000");
                cmd(server, "weather clear");
                cmd(server, "gamemode " + gamemode + " @a");
                cmd(server, "clear @a");
                p.connection.teleport(AT[0] + 0.5, AT[1], AT[2] + 0.5, 0, 0);
            })
            .waitTicks(40)
            .server(server -> {
                cmd(server, "fill " + pos(-20, -1, -20) + " " + pos(20, -1, 20) + " minecraft:grass_block");
                cmd(server, "fill " + pos(-20, 0, -20) + " " + pos(20, 8, 20) + " minecraft:air");
                cmd(server, "kill @e[type=!player]");
                player(server).connection.teleport(AT[0] + 0.5, AT[1], AT[2] + 0.5, 0, 0);
            })
            .waitTicks(20);
    }

    static String pos(double x, double y, double z) {
        return (AT[0] + (int) x) + " " + (AT[1] + (int) y) + " " + (AT[2] + (int) z);
    }

    static String exact(double x, double y, double z) {
        return (AT[0] + 0.5 + x) + " " + (AT[1] + y) + " " + (AT[2] + 0.5 + z);
    }

    static void cmd(MinecraftServer server, String command) {
        Scenarios.command(server, command);
    }

    static ServerPlayer player(MinecraftServer server) {
        return server.getPlayerList().getPlayers().getFirst();
    }

    static Entity tagged(MinecraftServer server, String tag) {
        for (Entity e : server.overworld().getAllEntities()) if (e.entityTags().contains(tag) && !e.isRemoved()) return e;
        return null;
    }

    static void summonDummy(MinecraftServer server, String tag, double x, double y, double z) {
        cmd(server, "summon whimsy_dummy:dummy " + exact(x, y, z) + " {Tags:[\"" + tag + "\"]}");
    }
}
