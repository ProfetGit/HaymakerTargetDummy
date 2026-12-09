package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client entry. */
public final class WhimsyDummyClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("Whimsy Dummy");

    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(ScarecrowModel.LAYER, ScarecrowMesh::create);
        EntityRenderers.register(WhimsyDummy.SCARECROW, ScarecrowRenderer::new);
        LOG.info("Whimsy Dummy client loaded");
    }
}
