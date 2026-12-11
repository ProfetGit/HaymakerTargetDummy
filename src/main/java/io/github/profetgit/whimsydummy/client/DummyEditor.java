package io.github.profetgit.whimsydummy.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.profetgit.profetsettings.Gfx;
import io.github.profetgit.profetsettings.Skin;
import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.client.react.Reaction;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.net.EditPayload;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import io.github.profetgit.whimsydummy.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
//? if >=26.1 {
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//?} else {
/*import net.minecraft.client.gui.screens.inventory.InventoryScreen;
*///?}
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The dummy's editor, in the look of the shared Profet settings screen. Every click is sent at once. */
public final class DummyEditor extends Screen {
    private static final int W = 392, H = 192, LEFT = 128, HEAD = 28, FOOT = 32, ROW = 26, SIZE = 8;

    /** One line: a name and either arrows round a value, or a switch ({@code value} null). */
    private record Line(String name, Supplier<String> value, Supplier<Boolean> on, Runnable back, Runnable next) {}

    private final Dummy dummy;
    private final Gfx gfx = new Gfx();
    private final List<Line> lines = new ArrayList<>();
    private float turn = -20;
    private int left, top;

    private DummyEditor(Dummy dummy) {
        super(Component.translatable("whimsy_dummy.editor.title"));
        this.dummy = dummy;
    }

    public static void open(Dummy dummy) {
        Minecraft.getInstance().gui.setScreen(new DummyEditor(dummy));
    }

    private static String text(String key) {
        return I18n.get("whimsy_dummy.editor." + key);
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        lines.clear();
        choice("face", () -> I18n.get("whimsy_dummy.eyes." + Config.EYES.get(eyes())), this::eyes, Config.EYES.size(),
            EditPayload.Field.EYES);
        String[] grips = {"side", "ahead", "raised", "turned"};
        choice("grip", () -> text("grip." + grips[dummy.grip()]), dummy::grip, Dummy.GRIPS, EditPayload.Field.GRIP);
        choice("monster", () -> text("monster." + Dummy.MONSTERS[dummy.monster()]), dummy::monster, Dummy.MONSTERS.length,
            EditPayload.Field.MONSTER);
        toggle("numbers", dummy::showsNumbers, EditPayload.Field.NUMBERS);
        toggle("tally", dummy::showsTally, EditPayload.Field.TALLY);
    }

    private int eyes() {
        return dummy.eyes() < 0 ? Config.EYES.indexOf(Config.get().eyes) : dummy.eyes();
    }

    private void choice(String key, Supplier<String> value, java.util.function.IntSupplier now, int count, EditPayload.Field field) {
        java.util.function.IntConsumer step = by -> {
            send(field, Math.floorMod(now.getAsInt() + by, count));
        };
        lines.add(new Line(text("label." + key), value, null, () -> step.accept(-1), () -> step.accept(1)));
    }

    private void toggle(String key, Supplier<Boolean> on, EditPayload.Field field) {
        Runnable flip = () -> send(field, on.get() ? 0 : 1);
        lines.add(new Line(text(key), null, on, flip, flip));
    }

    private void send(EditPayload.Field field, int value) {
        Platform.get().sendEdit(new EditPayload(dummy.getId(), field, value));
    }

    private void testHit() {
        Vec3 facing = Vec3.directionFromRotation(0, dummy.getYRot());
        Vec3 point = dummy.position().add(facing.scale(0.45)).add(0, 0.9, 0);
        Reaction.of(dummy).hit(dummy, new HitPayload(dummy.getId(), 12, HitPayload.Kind.HIT, false, -1, point, point,
            //? if >=26.1 {
facing.scale(-1)), Reaction.time(dummy.tickCount + minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false)));
//?} else if >=1.21 {
/*facing.scale(-1)), Reaction.time(dummy.tickCount + minecraft.getTimer().getGameTimeDeltaPartialTick(false)));
*///?} else {
/*facing.scale(-1)), Reaction.time(dummy.tickCount + minecraft.getFrameTime()));
*///?}
    }

    @Override
    public void tick() {
        if (dummy.isRemoved() || minecraft.player.distanceToSqr(dummy) > 64) {
            onClose();
            return;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

//? if <1.21 {
/*    @Override
    public void renderBackground(GuiGraphicsExtractor g) {
        g.fill(0, 0, width, height, 0xB0101216);
    }
*///?} else if <26.1 {
/*    @Override
    public void renderBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        g.fill(0, 0, width, height, 0xB0101216);
    }
*///?} else if >=26.4 {
/*    @Override
    public void extractBackground(GuiGraphicsExtractor g) {
        g.fill(0, 0, width, height, 0xB0101216);
    }
*///?} else {
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        g.fill(0, 0, width, height, 0xB0101216);
    }
//?}

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

//? if >=26.1 {
    /** Self-test: a left click on the "next" side of row {@code i}, as the game would deliver it. */
    public boolean debugClickRow(int i) {
        return mouseClicked(new MouseButtonEvent(left + W - 18, rowY(i) + 12,
            new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
    }
//?} else {
/*    public boolean debugClickRow(int i) {
        return mouseClicked(left + W - 18, rowY(i) + 12, 0);
    }
*///?}

    private int rowY(int i) {
        return top + HEAD + i * ROW;
    }

    private int footY() {
        return top + H - FOOT + 7;
    }

//? if <26.1 {
/*    @Override
    public boolean mouseClicked(double mx, double my, int button) {
*///?} else {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int button = event.button();
//?}
        Runnable hit = null;
        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
            for (int i = 0; i < lines.size(); i++) {
                Line line = lines.get(i);
                if (!in(mx, my, left + LEFT, rowY(i), W - LEFT, ROW)) continue;
                if (line.value == null) {
                    if (mx >= left + W - 40) hit = line.next;
                } else if (in(mx, my, left + W - 130, rowY(i) + 5, 16, 16)) {
                    hit = line.back;
                } else if (mx >= left + W - 112) {
                    hit = line.next;
                }
            }
            if (in(mx, my, left + 8, footY(), LEFT - 16, 18)) hit = this::testHit;
            if (in(mx, my, left + W - 152, footY(), 68, 18)) {
                hit = () -> {
                    send(EditPayload.Field.PICK_UP, 0);
                    onClose();
                };
            }
            if (in(mx, my, left + W - 78, footY(), 68, 18)) hit = this::onClose;
        }
//? if <26.1 {
/*        if (hit == null) return super.mouseClicked(mx, my, button);
*///?} else {
        if (hit == null) return super.mouseClicked(event, doubleClick);
//?}
        minecraft.getSoundManager().play(
//? if >=26.4 {
/*            SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F, 0.25F));
*///?} else {
            SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
//?}
        hit.run();
        return true;
    }

//? if >=26.1 {
    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (event.x() < left + LEFT) {
            turn += (float) dx * 2;
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }
//?} else {
/*    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (x < left + LEFT) {
            turn += (float) dx * 2;
            return true;
        }
        return super.mouseDragged(x, y, button, dx, dy);
    }
*///?}

    private void button(int x, int y, int w, int h, boolean copper, boolean hover) {
        Skin.Accent c = Skin.accent;
        int face = copper ? c.af() : Skin.FACE, hl = copper ? c.ah() : Skin.HL, sh = copper ? c.as() : Skin.SH;
        if (hover) face = Skin.mix(face, hl, 0.45F);
        gfx.raised(x, y, w, h, face, hl, sh, Skin.LIP);
        gfx.rim(x, y, w, h - Skin.LIP);
    }

    private void label(String s, int x, int y, int w, int colour) {
        gfx.text(Gfx.Face.FIVE_B, s, x + (w - gfx.width(Gfx.Face.FIVE_B, s, SIZE)) / 2, y, SIZE, colour, true);
    }

    private void arrow(int x, int y, boolean right, boolean hover) {
        button(x, y, 16, 16, false, hover);
        for (int i = 0; i < 4; i++) {
            int col = right ? x + 6 + i : x + 9 - i;
            gfx.rect(col, y + 3 + i, 1, 7 - 2 * i, Skin.WHITE);
        }
    }

//? if >=26.4 {
/*    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int mouseX = g.mouseX(), mouseY = g.mouseY();
*///?} else if >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
//?} else {
/*    @Override
    public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
*///?}
//? if >=1.21 && <26.1 {
/*        renderBackground(g, mouseX, mouseY, a);
*///?} else if <1.21 {
/*        renderBackground(g);
*///?}
        gfx.begin(g);
        gfx.rect(left + 3, top + 3, W, H, 0x66000000);
        gfx.frame(left, top, W, H, Skin.OL);
        gfx.rect(left, top, W, H, Skin.PANE);
        gfx.rect(left, top, LEFT, H - FOOT, Skin.LEFT);
        gfx.rect(left + LEFT - 2, top, 2, H - FOOT, Skin.LEFT_EDGE);
        gfx.rect(left + LEFT, top, W - LEFT, HEAD - 2, Skin.HEAD);
        gfx.rect(left + LEFT, top + HEAD - 2, W - LEFT, 2, Skin.ROW_LINE_DARK);
        gfx.rect(left, top + H - FOOT, W, 2, Skin.ROW_LINE_DARK);
        gfx.rect(left, top + H - FOOT + 2, W, FOOT - 2, Skin.HEAD);

        gfx.text(Gfx.Face.FIVE_B, "Haymaker", left + 10, top + 10, SIZE, Skin.TXT, true);
        gfx.text(Gfx.Face.TEN, text("title"), left + LEFT + 12, top + 8, 11, Skin.TXT, true);
        int sx = left + 8, sy = top + 24, sw = LEFT - 18, sh = H - FOOT - 32;
        gfx.recessed(sx, sy, sw, sh);

        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            int x = left + LEFT, y = rowY(i), w = W - LEFT;
            boolean hover = in(mouseX, mouseY, x, y, w, ROW);
            if (hover) {
                gfx.rect(x, y, w, ROW - 1, Skin.mix(Skin.PANE, Skin.SEL_BG, 0.7F));
                gfx.rect(x, y, 2, ROW - 1, Skin.accent.ah());
            }
            gfx.rect(x, y + ROW - 2, w, 1, Skin.ROW_LINE_DARK);
            gfx.rect(x, y + ROW - 1, w, 1, Skin.ROW_LINE_LIGHT);
            gfx.text(Gfx.Face.FIVE_B, line.name, x + 12, y + 9, SIZE, Skin.TXT, true);
            if (line.value != null) {
                arrow(left + W - 130, y + 5, false, in(mouseX, mouseY, left + W - 130, y + 5, 16, 16));
                gfx.recessed(left + W - 111, y + 5, 82, 15);
                label(line.value.get(), left + W - 111, y + 9, 82, Skin.VAL);
                arrow(left + W - 26, y + 5, true, in(mouseX, mouseY, left + W - 26, y + 5, 16, 16));
            } else {
                boolean on = line.on.get();
                gfx.recessed(left + W - 40, y + 6, 30, 13);
                if (on) gfx.rect(left + W - 40, y + 6, 30, 13, Skin.accent.af());
                int kx = on ? left + W - 22 : left + W - 40;
                gfx.raised(kx, y + 5, 12, 15, Skin.KNOB, Skin.KNOB_HL, Skin.KNOB_SH, 2);
            }
        }

        int fy = footY();
        button(left + 8, fy, LEFT - 16, 18, false, in(mouseX, mouseY, left + 8, fy, LEFT - 16, 18));
        label(text("test_hit"), left + 8, fy + 5, LEFT - 16, Skin.TXT);
        button(left + W - 152, fy, 68, 18, false, in(mouseX, mouseY, left + W - 152, fy, 68, 18));
        label(text("pick_up"), left + W - 152, fy + 5, 68, Skin.TXT);
        button(left + W - 78, fy, 68, 18, true, in(mouseX, mouseY, left + W - 78, fy, 68, 18));
        label(text("done"), left + W - 78, fy + 5, 68, Skin.TXT);

//? if >=26.1 {
        LivingEntityRenderState state = (LivingEntityRenderState) minecraft.getEntityRenderDispatcher().getRenderer(dummy)
            .createRenderState(dummy, minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        state.shadowPieces.clear();
        ((DummyRenderState) state).drop = 0;
        ((DummyRenderState) state).wear = 0;
        state.nameTag = null;
        state.outlineColor = 0;
        state.bodyRot = 180 + turn;
        state.yRot = 0;
        state.xRot = 0;
        Quaternionf tilt = new Quaternionf().rotateX(-0.12F);
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(tilt);
        g.entity(state, 42, new Vector3f(0, 1.12F, 0), rotation, tilt, sx + 8, sy + 2, sx + sw + 2, sy + sh - 2);
//?} else if >=1.21 {
/*        float body = dummy.yBodyRot, bodyOld = dummy.yBodyRotO;
        dummy.yBodyRot = dummy.yBodyRotO = 180 + turn;
        Quaternionf tilt = new Quaternionf().rotateX(-0.12F);
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(tilt);
        g.enableScissor(sx + 8, sy + 2, sx + sw + 2, sy + sh - 2);
        DummyRenderer.preview = true;
        InventoryScreen.renderEntityInInventory(g, sx + sw / 2.0F + 5, sy + sh / 2.0F, 42, new Vector3f(0, 1.12F, 0),
            rotation, tilt, dummy);
        DummyRenderer.preview = false;
        g.disableScissor();
        dummy.yBodyRot = body;
        dummy.yBodyRotO = bodyOld;
*///?} else {
/*        float body = dummy.yBodyRot, bodyOld = dummy.yBodyRotO;
        dummy.yBodyRot = dummy.yBodyRotO = 180 + turn;
        Quaternionf tilt = new Quaternionf().rotateX(-0.12F);
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(tilt);
        g.enableScissor(sx + 8, sy + 2, sx + sw + 2, sy + sh - 2);
        DummyRenderer.preview = true;
        InventoryScreen.renderEntityInInventory(g, sx + sw / 2 + 5, sy + sh / 2 + 47, 42, rotation, tilt, dummy);
        DummyRenderer.preview = false;
        g.disableScissor();
        dummy.yBodyRot = body;
        dummy.yBodyRotO = bodyOld;
*///?}

//? if >=26.4 {
/*        super.extractRenderState(g);
*///?} else if >=26.1 {
        super.extractRenderState(g, mouseX, mouseY, a);
//?} else {
/*        for (var child : this.children()) if (child instanceof net.minecraft.client.gui.components.Renderable r) r.render(g, mouseX, mouseY, a);
*///?}
    }
}
