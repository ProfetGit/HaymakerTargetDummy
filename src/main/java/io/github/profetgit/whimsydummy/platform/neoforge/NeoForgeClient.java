package io.github.profetgit.whimsydummy.platform.neoforge;

//? if neoforge && >=26.1 {
/*import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.HudPass;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;

final class NeoForgeClient {
    private NeoForgeClient() {
    }

    static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) ->
            e.registerLayerDefinition(WhimsyDummyClient.layer(), WhimsyDummyClient::mesh));
        NeoForgeScreen.register(modBus);
        modBus.addListener((RegisterClientPayloadHandlersEvent e) -> e.register(HitPayload.TYPE, (p, ctx) -> hit(p)));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> WhimsyDummyClient.clientTick());
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> WhimsyDummyClient.disconnected());
        WhimsyDummyClient.init();
    }

    static void hit(HitPayload hit) {
        WhimsyDummyClient.receive(Minecraft.getInstance(), hit);
    }
}
*///?} else if neoforge {
/*import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.HudPass;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

final class NeoForgeClient {
    private NeoForgeClient() {
    }

    static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) ->
            e.registerLayerDefinition(WhimsyDummyClient.layer(), WhimsyDummyClient::mesh));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) ->
            e.registerEntityRenderer(WhimsyDummy.DUMMY, WhimsyDummyClient.renderer()));
        modBus.addListener((RegisterGuiLayersEvent e) ->
            e.registerBelow(VanillaGuiLayers.CROSSHAIR, WhimsyDummy.id("numbers"), HudPass::frame));
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
            if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) HudPass.view(e.getModelViewMatrix(), e.getProjectionMatrix());
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> WhimsyDummyClient.clientTick());
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> WhimsyDummyClient.disconnected());
        WhimsyDummyClient.init();
    }

    static void hit(HitPayload hit) {
        WhimsyDummyClient.receive(Minecraft.getInstance(), hit);
    }
}
*///?}
