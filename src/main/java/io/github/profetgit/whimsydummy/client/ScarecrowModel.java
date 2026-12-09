package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** The mesh in its rest pose ({@link ScarecrowMesh}). */
public final class ScarecrowModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(WhimsyDummy.id("scarecrow"), "main");

    public ScarecrowModel(ModelPart root) {
        super(root);
    }
}
