package io.github.profetgit.whimsydummy.client;

//? if <26.1 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

// the item at the end of the right arm
final class OldHeldItemLayer extends RenderLayer<Dummy, DummyModel> {
    private static final float SIZE = 1.15F;
    private static final Axis HANDLE = Axis.of(new org.joml.Vector3f(-1, 1, 0).normalize());
    private static final float[][] GRIPS = {{0, 0, -3}, {90, 25, 0}, {90, -5, 0}, {40, -10, -2}};

    OldHeldItemLayer(RenderLayerParent<Dummy, DummyModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, Dummy dummy, float limbSwing,
        float limbSwingAmount, float partial, float age, float yRot, float xRot) {
        DummyModel model = getParentModel();
        DummyRenderState state = model.state;
        if (state.hand.isEmpty()) return;
        pose.pushPose();
        for (ModelPart part : new ModelPart[] {model.rootBone, model.body, model.rightArm}) part.translateAndRotate(pose);
        if (state.kind == DummyRenderState.Held.SHIELD) {
            pose.translate(-7.5F / 16.0F, 2 / 16.0F, -4 / 16.0F);
            pose.mulPose(Axis.XP.rotationDegrees(180));
            pose.mulPose(Axis.YP.rotationDegrees(180));
            pose.scale(SIZE, SIZE, SIZE);
            held(dummy, state, pose, buffers, light);
            pose.popPose();
            return;
        }
        float[] grip = GRIPS[state.grip];
        boolean ranged = state.kind == DummyRenderState.Held.BOW || state.kind == DummyRenderState.Held.CROSSBOW;
        pose.translate((ranged ? -11 : -8) / 16.0F, 0, (grip[2] - (ranged ? 2 : 0)) / 16.0F);
        pose.mulPose(Axis.XP.rotationDegrees(180));
        pose.mulPose(Axis.YP.rotationDegrees(grip[0]));
        float roll = switch (state.kind) {
            case BOW -> 135;
            case CROSSBOW -> 40;
            default -> grip[1];
        };
        pose.mulPose(Axis.ZP.rotationDegrees(roll));
        pose.scale(SIZE, SIZE, SIZE);
        switch (state.kind) {
            case BOW -> pose.translate(-0.17F, -0.17F, 0);
            case CROSSBOW -> pose.translate(0.15F, 0.15F, 0);
            default -> pose.translate(-0.28F, 0.28F, 0);
        }
        if (state.kind == DummyRenderState.Held.TURNED) pose.mulPose(HANDLE.rotationDegrees(180));
        held(dummy, state, pose, buffers, light);
        pose.popPose();
    }

    private static void held(Dummy dummy, DummyRenderState state, PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft.getInstance().getItemRenderer().renderStatic(dummy, state.hand, ItemDisplayContext.FIXED, false, pose,
            buffers, dummy.level(), light, OverlayTexture.NO_OVERLAY, dummy.getId());
    }
}
*///?}
