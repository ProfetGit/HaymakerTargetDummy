package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.client.react.Reaction;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.minecraft.world.phys.Vec3;

/** Scene `moves`: every weapon's and damage kind's reaction, 30 frames a second of its own clock. */
final class MovesScene {
    private MovesScene() {}

    static void add(Script s) {
        Stage.open(s);
        Stage.camera(s, 1.9, 2.0, 2.9, 1.3);
        if (System.getProperty("whimsy_dummy.selftest.scene", "").contains("crits")) {
            for (String style : Config.REACTIONS) {
                for (int take = 0; take < 3; take++) {
                    int n = take;
                    s.run(mc -> {
                        Config.get().reaction = style;
                        Reaction.testCrit = n;
                    });
                    clip(s, "crit_" + style + n, HitPayload.Kind.HIT, HitPayload.Weapon.SWORD, true);
                }
            }
            s.run(mc -> {
                Config.get().reaction = "actions";
                Reaction.testCrit = -1;
            });
            Stage.close(s);
            return;
        }
        for (String style : Config.REACTIONS) {
            s.run(mc -> Config.get().reaction = style);
            String p = style + "_";
            for (var weapon : HitPayload.Weapon.values()) {
                if (weapon != HitPayload.Weapon.NONE) clip(s, p + weapon.name(), HitPayload.Kind.HIT, weapon);
            }
            clip(s, p + "ARROW", HitPayload.Kind.PROJECTILE, HitPayload.Weapon.NONE);
            clip(s, p + "BLAST", HitPayload.Kind.EXPLOSION, HitPayload.Weapon.NONE);
            for (var kind : new HitPayload.Kind[] {HitPayload.Kind.FIRE, HitPayload.Kind.MAGIC, HitPayload.Kind.POISON}) {
                clip(s, p + kind.name(), kind, HitPayload.Weapon.NONE);
            }
        }
        s.run(mc -> Config.get().reaction = "actions");
        Stage.close(s);
    }

    private static void clip(Script s, String name, HitPayload.Kind kind, HitPayload.Weapon weapon) {
        clip(s, name, kind, weapon, false);
    }

    private static void clip(Script s, String name, HitPayload.Kind kind, HitPayload.Weapon weapon, boolean crit) {
        double[] start = new double[1];
        s.run(mc -> {
                start[0] = Stage.freshClock();
                SelfTest.nextFrame = frame -> {
                    Reaction.testTime = start[0] + frame / 1.5;
                    if (frame != 3) return;
                    var d = Stage.dummy(mc);
                    var at = d.position().add(0.3, 0.85, 0.45);
                    WhimsyDummyClient.receive(mc, new HitPayload(d.getId(), 12, kind, crit, -1, at, at,
                        new Vec3(-0.8, 0, -0.6).normalize(), weapon));
                };
            })
            .capture("move_" + name.toLowerCase(java.util.Locale.ROOT), crit ? 96 : 66)
            .until(name + " frames", 1200, mc -> !SelfTest.capturing())
            .run(mc -> SelfTest.nextFrame = null)
            .waitTicks(5);
    }
}
