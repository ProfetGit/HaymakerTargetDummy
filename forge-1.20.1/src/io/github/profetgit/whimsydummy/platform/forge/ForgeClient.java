package io.github.profetgit.whimsydummy.platform.forge;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.HudPass;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

final class ForgeClient {
    private ForgeClient() {
    }

    static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) ->
            e.registerLayerDefinition(WhimsyDummyClient.layer(), WhimsyDummyClient::mesh));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) ->
            e.registerEntityRenderer(WhimsyDummy.DUMMY, WhimsyDummyClient.renderer()));
        modBus.addListener((RegisterGuiOverlaysEvent e) ->
            e.registerAboveAll("numbers", (gui, g, partial, width, height) -> HudPass.frame(g, partial)));
        MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
            if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
                HudPass.view(e.getPoseStack().last().pose(), e.getProjectionMatrix());
            }
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) WhimsyDummyClient.clientTick();
        });
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> WhimsyDummyClient.disconnected());
        WhimsyDummyClient.init();
    }

    static void hit(HitPayload hit) {
        WhimsyDummyClient.receive(Minecraft.getInstance(), hit);
    }
}
