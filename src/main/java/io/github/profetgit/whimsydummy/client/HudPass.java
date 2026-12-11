package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import java.util.function.Consumer;
//? if <26.1 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
*///?} else if >=26.4 {
/*import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
*///?} else {
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
//?}

/**
 * The one place that names vanilla's HUD and camera classes, so a port's changes land here. A HUD layer draws on the
 * finished picture, so shader packs never darken or recolour what is on it.
 */
public final class HudPass {
//? if <26.1 {
/*    private static final Matrix4f VIEW = new Matrix4f(), PROJECTION = new Matrix4f();
    private final GuiGraphics g;
*///?} else {
    private final GuiGraphicsExtractor g;
//?}
//? if >=26.4 {
/*    private static final GuiPipeline PIPE = GuiPipeline.TEXTURED;
*///?} else if >=26.1 {
    private static final RenderPipeline PIPE = RenderPipelines.GUI_TEXTURED;
//?}
    /** Frame time in seconds, 0 while paused. */
    final double dt;

//? if >=26.1 {
    private HudPass(GuiGraphicsExtractor g, double dt) {
//?} else {
/*    private HudPass(GuiGraphics g, double dt) {
*///?}
        this.g = g;
        this.dt = dt;
    }

//? if <26.1 {
/*    public static void view(org.joml.Matrix4f view, org.joml.Matrix4f projection) {
        VIEW.set(view);
        PROJECTION.set(projection);
    }

*///?}
//? if >=1.21 && <26.1 {
/*    public static void frame(GuiGraphics g, net.minecraft.client.DeltaTracker delta) {
        HudPass pass = new HudPass(g, seconds(delta));
        Tally.draw(pass);
        HitNumbers.draw(pass);
    }
*///?} else if <1.21 {
/*    public static void frame(GuiGraphics g, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        HudPass pass = new HudPass(g, mc.isPaused() ? 0 : mc.getDeltaFrameTime() / 20.0);
        Tally.draw(pass);
        HitNumbers.draw(pass);
    }
*///?}
//? if <26.1 {
/*
*///?} else {
    public static void frame(GuiGraphicsExtractor g, DeltaTracker delta) {
        HudPass pass = new HudPass(g, seconds(delta));
        Tally.draw(pass);
        HitNumbers.draw(pass);
    }
//?}

//? if >=1.21 {
    private static double seconds(net.minecraft.client.DeltaTracker delta) {
        return Minecraft.getInstance().isPaused() ? 0 : delta.getRealtimeDeltaTicks() / 20.0;
    }
//?}

    static Vec3 eye() {
//? if >=26.1 {
        return Minecraft.getInstance().gameRenderer.mainCamera().position();
//?} else {
/*        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
*///?}
    }

    boolean hidden() {
//? if >=26.1 {
        return Minecraft.getInstance().gui.hud.isHidden();
//?} else {
/*        return Minecraft.getInstance().options.hideGui;
*///?}
    }

    // screen x, y and pixels per block at that depth; null when the point is off screen
//? if >=26.1 {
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
//?} else {
/*    double[] project(Vec3 world) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 rel = world.subtract(camera.getPosition());
        double distance = rel.length();
        if (distance < 0.3) return null;
        Vector4f p = PROJECTION.transform(VIEW.transform(new Vector4f((float) rel.x, (float) rel.y, (float) rel.z, 1)));
        if (p.w <= 0) return null;
        double x = p.x / p.w, y = p.y / p.w;
        if (Math.abs(x) > 1.3 || Math.abs(y) > 1.3) return null;
        double height = g.guiHeight();
        return new double[] {(x * 0.5 + 0.5) * g.guiWidth(), (0.5 - y * 0.5) * height,
            height * PROJECTION.m11() / (2 * distance)};
    }
*///?}

//? if >=26.1 {
    private static final Identifier ICONS = WhimsyDummy.id("textures/gui/number_icons.png");
//?} else {
/*    private static final ResourceLocation ICONS = WhimsyDummy.id("textures/gui/number_icons.png");
*///?}
//? if >=26.1 {
    private static final Identifier BURST = WhimsyDummy.id("textures/gui/burst_spark.png");
//?} else {
/*    private static final ResourceLocation BURST = WhimsyDummy.id("textures/gui/burst_spark.png");
*///?}
    private static final int ICON = 11, BURST_SIZE = 48, BURST_FRAMES = 6;

    /** An icon (-1 for none) and outlined text centred on (x, y); returns the half width and half height they cover. */
    double[] digits(String text, int icon, double x, double y, double scale, int rgb, double alpha) {
        var font = Minecraft.getInstance().font;
        // the arrow's point reaches the cell's top right, where a white number would crowd it
        int lead = icon < 0 ? 0 : icon == 0 ? ICON + 1 : ICON;
        int width = lead + font.width(text);
        int a = (int) Math.round(alpha * 255);
        if (a >= 8) {
//? if >=26.1 {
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
//?} else {
/*            g.pose().pushPose();
            g.pose().translate((float) x, (float) y, 0);
            g.pose().scale((float) scale, (float) scale, 1);
            int x0 = -width / 2 + lead, y0 = -4;
            if (icon >= 0) {
                RenderSystem.enableBlend();
                g.setColor(1, 1, 1, (float) alpha);
                g.blit(ICONS, -width / 2 - 1, -6, icon * ICON, 0, ICON, ICON, ICON * 5, ICON);
                g.setColor(1, 1, 1, 1);
            }
            int outline = a << 24 | 0x1A0E08;
            for (int ox = -1; ox <= 1; ox++) {
                for (int oy = -1; oy <= 1; oy++) if (ox != 0 || oy != 0) g.drawString(font, text, x0 + ox, y0 + oy, outline, false);
            }
            g.drawString(font, text, x0, y0, a << 24 | rgb, false);
            g.pose().popPose();
*///?}
        }
        return new double[] {(width / 2.0 + 1) * scale, 5.5 * scale};
    }

    /** The crit starburst, behind its number. */
    void burst(double x, double y, double scale, double age, double alpha) {
        int frame = (int) (age * 20), a = (int) Math.round(alpha * 255);
        if (frame >= BURST_FRAMES || a < 8) return;
//? if >=26.1 {
        g.pose().pushMatrix();
        g.pose().translate((float) x, (float) y);
        g.pose().scale((float) (scale * 0.6), (float) (scale * 0.6));
        g.blit(PIPE, BURST, -BURST_SIZE / 2, -BURST_SIZE / 2, frame * BURST_SIZE, 0, BURST_SIZE,
            BURST_SIZE, BURST_SIZE * BURST_FRAMES, BURST_SIZE, ARGB.color(a, 0xFFFFFF));
        g.pose().popMatrix();
//?} else {
/*        g.pose().pushPose();
        g.pose().translate((float) x, (float) y, 0);
        g.pose().scale((float) (scale * 0.6), (float) (scale * 0.6), 1);
        RenderSystem.enableBlend();
        g.setColor(1, 1, 1, (float) alpha);
        g.blit(BURST, -BURST_SIZE / 2, -BURST_SIZE / 2, frame * BURST_SIZE, 0, BURST_SIZE, BURST_SIZE,
            BURST_SIZE * BURST_FRAMES, BURST_SIZE);
        g.setColor(1, 1, 1, 1);
        g.pose().popPose();
*///?}
    }
}
