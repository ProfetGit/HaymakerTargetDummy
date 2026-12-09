package io.github.profetgit.whimsydummy.selftest;

import com.mojang.blaze3d.platform.NativeImage;
import io.github.profetgit.whimsydummy.client.HitNumbers;
import io.github.profetgit.whimsydummy.client.Sway;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.entity.Dummy;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;

/** Scenes `sway` (stills of the lean) and `shader` (digit contrast on the finished picture). */
final class LookScenes {
    private LookScenes() {}

    private static void stage(Script s) {
        Arena.open(s, "spectator");
        s.server(server -> {
                Arena.summonDummy(server, "wd_d", 0, 0, 4);
                Arena.cmd(server, "summon minecraft:armor_stand " + Arena.exact(3, 0, 4) + " {Tags:[\"wd_s\"],Invisible:1b,NoGravity:1b}");
                var p = Arena.player(server);
                p.getAbilities().flying = true;
                p.onUpdateAbilities();
                p.connection.teleport(Arena.AT[0] + 0.5, Arena.AT[1] + 0.2, Arena.AT[2] + 7.6, 180, 6);
            })
            .waitTicks(60);
    }

    private static void hit(Script s, String amount) {
        s.server(server -> Arena.cmd(server, "damage @e[tag=wd_d,limit=1] " + amount
            + " minecraft:player_attack by @e[tag=wd_s,limit=1]"));
    }

    private static void shot(Script s, String name) {
        s.capture(name, 1).until(name + " frame written", 200, mc -> !SelfTest.capturing());
    }

    private static Sway sway(Minecraft mc) {
        for (var e : mc.level.entitiesForRendering()) if (e instanceof Dummy d) return Sway.of(d);
        throw new IllegalStateException("no dummy in the client world");
    }

    static void sway(Script s) {
        stage(s);
        double[] seen = new double[3];
        shot(s, "sway_0_rest");
        hit(s, "16");
        s.each(16, mc -> {
            double x = sway(mc).x;
            seen[0] = Math.min(seen[0], x);
            seen[1] = Math.max(seen[1], x);
        });
        s.check("sway: leans away from the attacker, then swings back past upright", mc -> {
            WhimsyDummyClient.LOG.info("[selftest] sway lean min {} max {} degrees", seen[0], seen[1]);
            return seen[0] < -15 && seen[1] > 3 ? null : "lean min " + seen[0] + " max " + seen[1];
        });
        s.waitTicks(30);
        s.check("sway: upright again after about a second", mc ->
            Math.abs(sway(mc).x) < 0.01 && Math.abs(sway(mc).z) < 0.01 ? null : "lean " + sway(mc).x + " " + sway(mc).z);
        hit(s, "16");
        for (int i = 1; i <= 6; i++) {
            s.waitTicks(i == 1 ? 1 : 2);
            shot(s, "sway_" + i);
        }
        s.waitTicks(30);
        shot(s, "sway_7_rest");
    }

    static void shader(Script s, boolean expectShaders) {
        stage(s);
        if (expectShaders) s.check("shader: a shader pack is running", mc -> shadersOn() ? null : "no shader pack in use");
        for (String time : new String[] {"6000", "18000"}) {
            String name = time.equals("6000") ? "shader_day" : "shader_night";
            List<HitNumbers.Box> boxes = new ArrayList<>();
            int[] gui = new int[1];
            s.server(server -> Arena.cmd(server, "time set " + time)).waitTicks(80);
            hit(s, "7");
            hit(s, "12");
            hit(s, "125");
            s.waitTicks(7)
                .run(mc -> {
                    boxes.clear();
                    boxes.addAll(HitNumbers.LAST_DRAWN);
                    gui[0] = mc.getWindow().getGuiScaledWidth();
                });
            shot(s, name);
            s.until(name + " png", 200, mc -> readable(name));
            s.check("shader: numbers from one tick do not cover each other (" + name.substring(7) + ")", mc -> overlap(boxes));
            s.check("shader: digit contrast 3:1 or better (" + name.substring(7) + ")", mc -> contrast(name, boxes, gui[0]));
            s.waitTicks(30);
        }
        s.server(server -> Arena.cmd(server, "time set 6000"));
    }

    /** Worst share of one number's box covered by another's, at most a quarter (PRD pillar 3). */
    private static String overlap(List<HitNumbers.Box> boxes) {
        for (HitNumbers.Box a : boxes) {
            for (HitNumbers.Box b : boxes) {
                if (a == b) continue;
                double w = Math.min(a.x() + a.halfWidth(), b.x() + b.halfWidth()) - Math.max(a.x() - a.halfWidth(), b.x() - b.halfWidth());
                double h = Math.min(a.y() + a.halfHeight(), b.y() + b.halfHeight()) - Math.max(a.y() - a.halfHeight(), b.y() - b.halfHeight());
                double share = Math.max(0, w) * Math.max(0, h) / (4 * a.halfWidth() * a.halfHeight());
                if (share > 0.25) return a.text() + " is " + Math.round(share * 100) + "% under " + b.text();
            }
        }
        return null;
    }

    private static boolean shadersOn() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object iris = api.getMethod("getInstance").invoke(null);
            return (Boolean) api.getMethod("isShaderPackInUse").invoke(iris);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    private static boolean readable(String name) {
        try (InputStream in = Files.newInputStream(SelfTest.frame(name)); NativeImage image = NativeImage.read(in)) {
            return image.getWidth() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Fill pixels of each number against the pixels right next to them, and against the scene around the number. */
    private static String contrast(String name, List<HitNumbers.Box> boxes, int guiWidth) {
        if (boxes.size() < 3) return boxes.size() + " numbers drawn";
        try (InputStream in = Files.newInputStream(SelfTest.frame(name)); NativeImage image = NativeImage.read(in)) {
            double k = image.getWidth() / (double) guiWidth;
            StringBuilder out = new StringBuilder();
            double worst = 99;
            for (HitNumbers.Box box : boxes) {
                int x0 = (int) ((box.x() - box.halfWidth()) * k), x1 = (int) ((box.x() + box.halfWidth()) * k);
                int y0 = (int) ((box.y() - box.halfHeight()) * k), y1 = (int) ((box.y() + box.halfHeight()) * k);
                int step = Math.max(1, (int) Math.round(box.scale() * k));
                List<Double> fill = new ArrayList<>(), edge = new ArrayList<>(), scene = new ArrayList<>();
                for (int x = x0; x <= x1; x++) {
                    for (int y = y0; y <= y1; y++) {
                        if (!isFill(image, x, y, box.rgb())) continue;
                        fill.add(luminance(image.getPixel(x, y)));
                        for (int[] d : new int[][] {{step, 0}, {-step, 0}, {0, step}, {0, -step}}) {
                            int nx = x + d[0], ny = y + d[1];
                            if (inside(image, nx, ny) && !isFill(image, nx, ny, box.rgb())) {
                                edge.add(luminance(image.getPixel(nx, ny)));
                            }
                        }
                    }
                }
                int ring = 3 * step;
                for (int x = x0 - ring; x <= x1 + ring; x++) {
                    for (int y = y0 - ring; y <= y1 + ring; y++) {
                        if (inside(image, x, y) && (x < x0 || x > x1 || y < y0 || y > y1)) {
                            scene.add(luminance(image.getPixel(x, y)));
                        }
                    }
                }
                if (fill.size() < 20) return "number " + box.text() + ": only " + fill.size() + " pixels in its own colour";
                double text = median(fill), near = ratio(text, median(edge)), far = ratio(text, median(scene));
                worst = Math.min(worst, near);
                out.append(String.format(" %s: %.1f:1 to its outline, %.1f:1 to the scene, %d px;", box.text(), near, far,
                    fill.size()));
            }
            WhimsyDummyClient.LOG.info("[selftest] contrast {}:{}", name, out);
            SelfTest.record(name + " contrast values", true, out.toString().trim());
            return worst >= 3 ? null : "worst " + worst + ":" + out;
        } catch (Exception e) {
            return e.toString();
        }
    }

    private static boolean inside(NativeImage image, int x, int y) {
        return x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight();
    }

    private static boolean isFill(NativeImage image, int x, int y, int rgb) {
        if (!inside(image, x, y)) return false;
        int p = image.getPixel(x, y);
        for (int shift = 0; shift <= 16; shift += 8) {
            if (Math.abs((p >> shift & 255) - (rgb >> shift & 255)) > 24) return false;
        }
        return true;
    }

    private static double luminance(int p) {
        return 0.2126 * linear(p >> 16 & 255) + 0.7152 * linear(p >> 8 & 255) + 0.0722 * linear(p & 255);
    }

    private static double linear(int channel) {
        double c = channel / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static double ratio(double a, double b) {
        return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
    }

    private static double median(List<Double> values) {
        if (values.isEmpty()) return 0;
        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        return sorted.get(sorted.size() / 2);
    }
}
