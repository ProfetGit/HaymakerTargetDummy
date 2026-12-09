package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.Identifier;

/** The one place that names vanilla's entity render classes, so a port's changes land here. */
public final class DummyRenderer extends LivingEntityRenderer<Dummy, DummyRenderState, DummyModel> {
    private static final Identifier STITCHES = WhimsyDummy.id("textures/entity/dummy.png");
    private static final Identifier X_EYES = WhimsyDummy.id("textures/entity/dummy_x.png");
    private static final Identifier LIDS = WhimsyDummy.id("textures/entity/dummy_lids.png");

    public DummyRenderer(EntityRendererProvider.Context context) {
        super(context, new DummyModel(context.bakeLayer(DummyModel.LAYER)), 0.5F);
    }

    @Override
    public Identifier getTextureLocation(DummyRenderState state) {
        return texture();
    }

    /** The chosen face, read every frame so the setting applies at once. */
    static Identifier texture() {
        return switch (Config.get().eyes) {
            case "x" -> X_EYES;
            case "lids" -> LIDS;
            default -> STITCHES;
        };
    }

    @Override
    public DummyRenderState createRenderState() {
        return new DummyRenderState();
    }

    @Override
    public void extractRenderState(Dummy entity, DummyRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        Sway sway = Sway.of(entity);
        sway.at(entity.tickCount + partialTicks);
        state.swayX = (float) sway.x;
        state.swayZ = (float) sway.z;
    }

    @Override
    protected boolean shouldShowName(Dummy entity, double distanceToCameraSq) {
        return super.shouldShowName(entity, distanceToCameraSq)
            && (entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }
}
