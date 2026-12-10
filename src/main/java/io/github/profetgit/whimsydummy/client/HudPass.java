package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
*///?} else {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
//?}
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

/**
 * The one place that names vanilla's HUD and camera classes, so a port's changes land here. A HUD layer draws on the
 * finished picture, so shader packs never darken or recolour what is on it.
 */
final class HudPass {
//? if >=26.4 {
/*    private static final GuiPipeline PIPE = GuiPipeline.TEXTURED;
*///?} else {
    private static final RenderPipeline PIPE = RenderPipelines.GUI_TEXTURED;
//?}
    private final GuiGraphicsExtractor g;
    /** Frame time in seconds, 0 while paused. */
    final double dt;

    private HudPass(GuiGraphicsExtractor g, double dt) {
        this.g = g;
        this.dt = dt;
    }

    static void register(Consumer<HudPass> layer) {
//? if >=26.4 {
/*        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, WhimsyDummy.id("numbers"), g ->
            layer.accept(new HudPass(g, seconds(Minecraft.getInstance().getDeltaTracker()))));
*///?} else {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, WhimsyDummy.id("numbers"), (g, delta) ->
            layer.accept(new HudPass(g, seconds(delta))));
//?}
    }

    private static double seconds(DeltaTracker delta) {
        return Minecraft.getInstance().isPaused() ? 0 : delta.getRealtimeDeltaTicks() / 20.0;
    }

    static Vec3 eye() {
        return Minecraft.getInstance().gameRenderer.mainCamera().position();
    }

    boolean hidden() {
        return Minecraft.getInstance().gui.hud.isHidden();
    }

    /** Screen x, y and pixels per block at that depth; null when the point is off screen. */
    double[] project(Vec3 world) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.mainCamera();
        double distance = world.distanceTo(camera.position());
        if (distance < 0.3) return null;
        Vec3 ndc = mc.gameRenderer.projectPointToScreen(world);
        if (!(Math.abs(ndc.z) < 1) || Math.abs(ndc.x) > 1.3 || Math.abs(ndc.y) > 1.3) return null;
        double height = g.guiHeight();
        return new double[] {(ndc.x * 0.5 + 0.5) * g.guiWidth(), (0.5 - ndc.y * 0.5) * height,
            height / (2 * distance * Math.tan(Math.toRadians(camera.getFov()) / 2))};
    }

    private static final Identifier ICONS = WhimsyDummy.id("textures/gui/number_icons.png");
    private static final Identifier BURST = WhimsyDummy.id("textures/gui/burst_spark.png");
    private static final int ICON = 11, BURST_SIZE = 48, BURST_FRAMES = 6;

    /** An icon (-1 for none) and outlined text centred on (x, y); returns the half width and half height they cover. */
    double[] digits(String text, int icon, double x, double y, double scale, int rgb, double alpha) {
        var font = Minecraft.getInstance().font;
        // the arrow's point reaches the cell's top right, where a white number would crowd it
        int lead = icon < 0 ? 0 : icon == 0 ? ICON + 1 : ICON;
        int width = lead + font.width(text);
        int a = (int) Math.round(alpha * 255);
        if (a >= 8) {
            g.pose().pushMatrix();
            g.pose().translate((float) x, (float) y);
            g.pose().scale((float) scale, (float) scale);
            int x0 = -width / 2 + lead, y0 = -4;
            if (icon >= 0) {
                g.blit(PIPE, ICONS, -width / 2 - 1, -6, icon * ICON, 0, ICON, ICON, ICON * 5, ICON,
                    ARGB.color(a, 0xFFFFFF));
            }
            int outline = ARGB.color(a, 0x1A0E08);
            for (int ox = -1; ox <= 1; ox++) {
                for (int oy = -1; oy <= 1; oy++) if (ox != 0 || oy != 0) g.text(font, text, x0 + ox, y0 + oy, outline, false);
            }
            g.text(font, text, x0, y0, ARGB.color(a, rgb), false);
            g.pose().popMatrix();
        }
        return new double[] {(width / 2.0 + 1) * scale, 5.5 * scale};
    }

    /** The crit starburst, behind its number. */
    void burst(double x, double y, double scale, double age, double alpha) {
        int frame = (int) (age * 20), a = (int) Math.round(alpha * 255);
        if (frame >= BURST_FRAMES || a < 8) return;
        g.pose().pushMatrix();
        g.pose().translate((float) x, (float) y);
        g.pose().scale((float) (scale * 0.6), (float) (scale * 0.6));
        g.blit(PIPE, BURST, -BURST_SIZE / 2, -BURST_SIZE / 2, frame * BURST_SIZE, 0, BURST_SIZE,
            BURST_SIZE, BURST_SIZE * BURST_FRAMES, BURST_SIZE, ARGB.color(a, 0xFFFFFF));
        g.pose().popMatrix();
    }
}
