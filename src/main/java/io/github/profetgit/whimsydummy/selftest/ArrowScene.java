package io.github.profetgit.whimsydummy.selftest;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.Tune;
import io.github.profetgit.whimsydummy.client.ArrowPlacer;
import io.github.profetgit.whimsydummy.client.DummyModel;
import io.github.profetgit.whimsydummy.client.DummyRenderer;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.client.react.Reaction;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Scene `arrows`: where arrows stick, that the client has them all, and that they ride the reactions. */
final class ArrowScene {
    private ArrowScene() {}

    /**
     * Shot from a point (from the dummy's feet) toward another. Not from where a tick's flight ends exactly on the
     * hitbox's face (2 blocks at 1.5 a tick): vanilla lets such an arrow through.
     */
    private static void shoot(Script s, String type, String nbt, Vec3 from, Vec3 to) {
        s.server(server -> {
            Vec3 v = to.subtract(from).normalize().scale(1.5);
            Arena.cmd(server, "summon minecraft:" + type + " " + Arena.exact(from.x, from.y, Stage.Z + from.z) + " {Motion:["
                + v.x + "d," + v.y + "d," + v.z + "d]" + nbt + "}");
        }).waitTicks(14);
    }

    private static void shoot(Script s, Vec3 from, Vec3 to) {
        shoot(s, "arrow", "", from, to);
    }

    private static Dummy server(MinecraftServer server) {
        return (Dummy) Arena.tagged(server, "wd_d");
    }

    static void add(Script s) {
        Stage.open(s);
        // head, body, off centre, both sides, the back, from above, past the model's edge
        shoot(s, new Vec3(0.08, 1.75, 2.3), new Vec3(0.08, 1.75, 0));
        shoot(s, new Vec3(-0.05, 0.72, 2.3), new Vec3(-0.05, 0.72, 0));
        shoot(s, new Vec3(0.33, 0.95, 2.3), new Vec3(0.33, 0.95, 0));
        shoot(s, new Vec3(2.3, 0.7, 0.1), new Vec3(0, 0.7, 0.1));
        shoot(s, new Vec3(-2.3, 1.7, -0.05), new Vec3(0, 1.7, -0.05));
        shoot(s, new Vec3(-0.2, 0.8, -2.3), new Vec3(-0.2, 0.8, 0));
        shoot(s, new Vec3(1.2, 2.5, 1.2), new Vec3(0, 1.05, 0));
        shoot(s, new Vec3(0.46, 1.85, 2.3), new Vec3(0.46, 1.85, 0));
        shoot(s, "arrow", ",item:{id:\"minecraft:tipped_arrow\",count:1,components:{\"minecraft:potion_contents\":"
            + "{potion:\"minecraft:fire_resistance\"}}}", new Vec3(-0.32, 0.6, 2.3), new Vec3(-0.32, 0.6, 0));
        shoot(s, "spectral_arrow", "", new Vec3(-1.4, 1.1, 1.4), new Vec3(0, 0.9, 0));
        s.waitTicks(40);

        s.server(server -> {
            int n = server(server).arrows().size();
            SelfTest.record("arrows: the server has all ten stuck", n == 10, n + " stuck");
            List<String> left = new ArrayList<>();
            for (var e : server.overworld().getAllEntities()) if (e instanceof AbstractArrow && !e.isRemoved()) left.add(e.position().subtract(Arena.AT[0] + 0.5, Arena.AT[1], Arena.AT[2] + 0.5 + Stage.Z).toString());
            SelfTest.record("arrows: every arrow was used up", left.isEmpty(), left.size() + " left " + left + " dummy " + server(server).position().subtract(Arena.AT[0] + 0.5, Arena.AT[1], Arena.AT[2] + 0.5 + Stage.Z));
        });
        s.check("arrows: the client has the same ten, with their kinds", mc -> {
            List<StuckArrow> list = Stage.dummy(mc).arrows();
            long tipped = list.stream().filter(a -> a.kind() == StuckArrow.Kind.TIPPED).count();
            long spectral = list.stream().filter(a -> a.kind() == StuckArrow.Kind.SPECTRAL).count();
            return list.size() == 10 && tipped == 1 && spectral == 1 ? null
                : list.size() + " arrows, " + tipped + " tipped, " + spectral + " spectral";
        });
        s.check("arrows: every one is stuck within 1 px of the model's surface", ArrowScene::onSurface);
        // the spectral arrow's glow outline lasts ten seconds
        s.waitTicks(220);
        Stage.camera(s, 0, 1.4, 2.6, 1.0);
        Stage.still(s, "arrows_front");
        Stage.camera(s, 2.6, 1.4, 0, 1.0);
        Stage.still(s, "arrows_left");
        Stage.camera(s, -2.6, 1.4, 0, 1.0);
        Stage.still(s, "arrows_right");
        Stage.camera(s, 0, 1.4, -2.6, 1.0);
        Stage.still(s, "arrows_back");
        Stage.camera(s, 1.7, 2.2, 2.0, 1.0);
        Stage.still(s, "arrows_three_quarter");

        for (String style : Config.REACTIONS) {
            double[] start = new double[1];
            s.run(mc -> {
                Config.get().reaction = style;
                start[0] = Stage.freshClock();
                Stage.hit(mc, 18, false, new Vec3(0.3, 0.85, 0.45), new Vec3(-0.8, 0, -0.6));
            });
            for (double seconds : new double[] {0.16, 0.34, 0.52}) {
                s.run(mc -> Reaction.testTime = start[0] + seconds * 20).waitTicks(2);
                Stage.still(s, "arrows_" + style + "_" + (int) Math.round(seconds * 100));
            }
        }
        s.run(mc -> {
            Config.get().reaction = "actions";
            Reaction.testTime = Double.NaN;
        });

        double[] life = new double[1];
        s.server(server -> {
            life[0] = Tune.get(Tune.ARROW_LIFE);
            Config.set(Tune.ARROW_LIFE, 4);
            server(server).discard();
            Arena.summonDummy(server, "wd_d", 0, 0, Stage.Z);
        }).waitTicks(10);
        for (int i = 0; i < 20; i++) {
            Vec3 from = new Vec3(-0.35 + 0.035 * i, 0.8, 2.3);
            s.server(server -> Arena.cmd(server, "summon minecraft:arrow " + Arena.exact(from.x, from.y, Stage.Z + from.z)
                + " {Motion:[0d,0d,-1.5d]}"));
            s.waitTicks(1);
        }
        s.waitTicks(10).server(server -> {
            int n = server(server).arrows().size();
            SelfTest.record("arrows: at most 16, the oldest drops", n == 16, n + " stuck");
        });
        s.waitTicks(100).server(server -> {
            int n = server(server).arrows().size();
            Config.set(Tune.ARROW_LIFE, life[0]);
            SelfTest.record("arrows: they fall out when their time is up", n == 0, n + " left");
        });
        Stage.close(s);
    }

    /** Measured on a freshly baked model, apart from the code that placed them. */
    private static String onSurface(Minecraft mc) {
        Dummy dummy = Stage.dummy(mc);
        DummyRenderer renderer = (DummyRenderer) (Object) mc.getEntityRenderDispatcher().getRenderer(dummy);
        DummyModel rest = new DummyModel(mc.getEntityModels().bakeLayer(DummyModel.LAYER));
        List<String> bad = new ArrayList<>();
        int i = 0;
        for (StuckArrow arrow : dummy.arrows()) {
            ArrowPlacer.Placement placement = renderer.placement(arrow);
            PoseStack chain = new PoseStack();
            var part = rest.root();
            for (String name : placement.path()) {
                part = part.getChild(name);
                part.translateAndRotate(chain);
            }
            Vector3f at = chain.last().pose().transformPosition(new Vector3f(placement.at()));
            double[] nearest = {Double.MAX_VALUE};
            rest.root().visit(new PoseStack(), (pose, path, index, cube) -> {
                if (path.contains("straw_")) return;
                Vector3f p = new Matrix4f(pose.pose()).invert().transformPosition(new Vector3f(at)).mul(16);
                double dx = Math.max(cube.minX - p.x, p.x - cube.maxX), dy = Math.max(cube.minY - p.y, p.y - cube.maxY),
                    dz = Math.max(cube.minZ - p.z, p.z - cube.maxZ);
                double outside = Math.sqrt(sq(Math.max(dx, 0)) + sq(Math.max(dy, 0)) + sq(Math.max(dz, 0)));
                nearest[0] = Math.min(nearest[0], outside + Math.min(Math.max(dx, Math.max(dy, dz)), 0));
            });
            WhimsyDummyClient.LOG.info("[selftest] arrow {} on {} at {} {} {} (model px), surface {} px, line missed by {} px",
                i, String.join("/", placement.path()), at.x * 16, at.y * 16, at.z * 16, nearest[0], placement.miss() * 16);
            if (Math.abs(nearest[0]) > 1) bad.add("arrow " + i + " is " + nearest[0] + " px off");
            i++;
        }
        return bad.isEmpty() ? null : String.join(", ", bad);
    }

    private static double sq(double v) {
        return v * v;
    }
}
