package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.client.react.Reaction;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** One dummy on the arena, a spectator camera, and hits on a clock the test controls. */
final class Stage {
    /** Where the dummy stands, from the arena's centre; it faces +z. */
    static final double Z = 4;
    private static double clock = 100000;

    private Stage() {}

    static void open(Script s) {
        Arena.open(s, "spectator");
        s.server(server -> Arena.summonDummy(server, "wd_d", 0, 0, Z))
            .run(mc -> {
                if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle();
                mc.options.cloudStatus().set(CloudStatus.OFF);
            })
            .waitTicks(60);
    }

    static void close(Script s) {
        s.run(mc -> {
            Reaction.testTime = Double.NaN;
            SelfTest.nextFrame = null;
            if (mc.gui.hud.isHidden()) mc.gui.hud.toggle();
        });
    }

    /** Puts the eye at (x, y, z) from the dummy's feet, looking at height {@code lookY} on its post. */
    static void camera(Script s, double x, double y, double z, double lookY) {
        s.server(server -> {
                var p = Arena.player(server);
                p.getAbilities().flying = true;
                p.onUpdateAbilities();
                p.connection.teleport(Arena.AT[0] + 0.5 + x, Arena.AT[1] + y - p.getEyeHeight(), Arena.AT[2] + 0.5 + Z + z,
                    (float) Math.toDegrees(Math.atan2(x, -z)),
                    (float) Math.toDegrees(Math.atan2(y - lookY, Math.hypot(x, z))));
            })
            .waitTicks(30);
    }

    static Dummy dummy(Minecraft mc) {
        for (var e : mc.level.entitiesForRendering()) if (e instanceof Dummy d && !d.isRemoved()) return d;
        throw new IllegalStateException("no dummy in the client world");
    }

    /** Moves on to a time long after every earlier hit and returns it. */
    static double freshClock() {
        clock += 10000;
        Reaction.testTime = clock;
        return clock;
    }

    /** A hit from the front, as the client would get it: {@code from} is the way it pushes, {@code at} where it lands. */
    static void hit(Minecraft mc, float amount, boolean crit, Vec3 at, Vec3 push) {
        Dummy d = dummy(mc);
        Vec3 point = d.position().add(at);
        WhimsyDummyClient.receive(mc, new HitPayload(d.getId(), amount, HitPayload.Kind.HIT, crit, -1, point, point,
            push.normalize()));
    }

    static void still(Script s, String name) {
        s.capture(name, 1).until(name + " frame written", 200, mc -> !SelfTest.capturing()
            && java.nio.file.Files.exists(SelfTest.frame(name))).waitTicks(2);
    }
}
