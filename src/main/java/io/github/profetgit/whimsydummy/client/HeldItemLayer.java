package io.github.profetgit.whimsydummy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** The item at the end of the right arm. */
final class HeldItemLayer extends RenderLayer<DummyRenderState, DummyModel> {
    private static final float SIZE = 1.15F;
    /** Out to the side, pointing ahead, ahead and up, half turned: yaw, roll, depth in pixels. */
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
        float[] grip = GRIPS[state.grip];
        pose.translate(-8 / 16.0F, 0, grip[2] / 16.0F);
        pose.rotateDegrees(Axis.XP, 180);
        pose.rotateDegrees(Axis.YP, grip[0]);
        pose.rotateDegrees(Axis.ZP, grip[1]);
        pose.scale(SIZE, SIZE, SIZE);
        // a flat tool's grip sits down and to the dummy's inner side of its middle
        pose.translate(-0.28F, 0.28F, 0);
        state.hand.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
    }
}
