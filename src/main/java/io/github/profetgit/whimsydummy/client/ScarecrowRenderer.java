package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.entity.Scarecrow;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/** The one place that names vanilla's entity render classes, so a port's changes land here. */
public final class ScarecrowRenderer extends LivingEntityRenderer<Scarecrow, LivingEntityRenderState, ScarecrowModel> {
    private static final Identifier TEXTURE = WhimsyDummy.id("textures/entity/scarecrow.png");

    public ScarecrowRenderer(EntityRendererProvider.Context context) {
        super(context, new ScarecrowModel(context.bakeLayer(ScarecrowModel.LAYER)), 0.5F);
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    protected boolean shouldShowName(Scarecrow entity, double distanceToCameraSq) {
        return super.shouldShowName(entity, distanceToCameraSq)
            && (entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }
}
