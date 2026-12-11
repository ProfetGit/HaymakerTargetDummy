package io.github.profetgit.whimsydummy.client;

//? if >=26.1 {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

// The item at the end of the right arm.
final class HeldItemLayer extends RenderLayer<DummyRenderState, DummyModel> {
    private static final float SIZE = 1.15F;
    // The diagonal a tool's handle is drawn on, as the item model comes out here.
    private static final Axis HANDLE = Axis.of(new org.joml.Vector3f(-1, 1, 0).normalize());
    // Out to the side, pointing ahead, ahead and up, half turned: yaw, roll, depth in pixels.
    private static final float[][] GRIPS = {{0, 0, -3}, {90, 25, 0}, {90, -5, 0}, {40, -10, -2}};

    HeldItemLayer(RenderLayerParent<DummyRenderState, DummyModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, DummyRenderState state, float yRot,
        float xRot) {
        if (state.hand.isEmpty()) return;
        DummyModel model = getParentModel();
        pose.pushPose();
        for (ModelPart part : new ModelPart[] {model.rootBone, model.body, model.rightArm}) part.translateAndRotate(pose);
        if (state.kind == DummyRenderState.Held.SHIELD) {
            // a shield is strapped over the hand, not gripped by a handle
            pose.translate(-7.5F / 16.0F, 2 / 16.0F, -4 / 16.0F);
            pose.rotateDegrees(Axis.XP, 180);
            pose.rotateDegrees(Axis.YP, 180);
            pose.scale(SIZE, SIZE, SIZE);
            state.hand.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            pose.popPose();
            return;
        }
        float[] grip = GRIPS[state.grip];
        boolean ranged = state.kind == DummyRenderState.Held.BOW || state.kind == DummyRenderState.Held.CROSSBOW;
        // a bow is wide at the grip, so it is held further out to clear the sack
        pose.translate((ranged ? -11 : -8) / 16.0F, 0, (grip[2] - (ranged ? 2 : 0)) / 16.0F);
        pose.rotateDegrees(Axis.XP, 180);
        pose.rotateDegrees(Axis.YP, grip[0]);
        // each picture is drawn on its own diagonal: stand the bow's string up, point the crossbow up
        float roll = switch (state.kind) {
            case BOW -> 135;
            case CROSSBOW -> 40;
            default -> grip[1];
        };
        pose.rotateDegrees(Axis.ZP, roll);
        pose.scale(SIZE, SIZE, SIZE);
        switch (state.kind) {
            // held by the middle of the wood
            case BOW -> pose.translate(-0.17F, -0.17F, 0);
            // held by the stock
            case CROSSBOW -> pose.translate(0.15F, 0.15F, 0);
            // a flat tool's grip sits down and to the dummy's inner side of its middle
            default -> pose.translate(-0.28F, 0.28F, 0);
        }
        // an axe or hoe is turned over on its handle, blade the other way
        if (state.kind == DummyRenderState.Held.TURNED) pose.rotateDegrees(HANDLE, 180);
        state.hand.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
    }
}
//?}
