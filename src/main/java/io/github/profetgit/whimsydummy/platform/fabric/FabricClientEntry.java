package io.github.profetgit.whimsydummy.platform.fabric;

//? if fabric && >=26.4 {
/*import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.HudPass;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(WhimsyDummyClient.layer(), WhimsyDummyClient::mesh);
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER,
            WhimsyDummy.id("dummy"), WhimsyDummyClient.renderer());
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, WhimsyDummy.id("numbers"), g ->
            HudPass.frame(g, net.minecraft.client.Minecraft.getInstance().getDeltaTracker()));
        WhimsyDummyClient.init();
        ClientPlayNetworking.registerGlobalReceiver(HitPayload.TYPE, (hit, context) -> WhimsyDummyClient.receive(context.client(), hit));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> WhimsyDummyClient.clientTick());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> WhimsyDummyClient.disconnected());
    }
}
*///?} else if fabric && >=26.1 {
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.HudPass;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(WhimsyDummyClient.layer(), WhimsyDummyClient::mesh);
        net.minecraft.client.renderer.entity.EntityRenderers.register(WhimsyDummy.DUMMY, WhimsyDummyClient.renderer());
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, WhimsyDummy.id("numbers"), HudPass::frame);
        WhimsyDummyClient.init();
        ClientPlayNetworking.registerGlobalReceiver(HitPayload.TYPE, (hit, context) -> WhimsyDummyClient.receive(context.client(), hit));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> WhimsyDummyClient.clientTick());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> WhimsyDummyClient.disconnected());
    }
}
//?} else if fabric && >=1.21 {
/*import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.HudPass;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(WhimsyDummyClient.layer(), WhimsyDummyClient::mesh);
        EntityRendererRegistry.register(WhimsyDummy.DUMMY, WhimsyDummyClient.renderer());
        WorldRenderEvents.LAST.register(context -> HudPass.view(context.positionMatrix(), context.projectionMatrix()));
        HudRenderCallback.EVENT.register(HudPass::frame);
        WhimsyDummyClient.init();
        ClientPlayNetworking.registerGlobalReceiver(HitPayload.TYPE, (hit, context) -> WhimsyDummyClient.receive(context.client(), hit));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> WhimsyDummyClient.clientTick());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> WhimsyDummyClient.disconnected());
    }
}
*///?} else if fabric && <1.21 {
/*import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.HudPass;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(WhimsyDummyClient.layer(), WhimsyDummyClient::mesh);
        EntityRendererRegistry.register(WhimsyDummy.DUMMY, WhimsyDummyClient.renderer());
        WorldRenderEvents.LAST.register(context -> HudPass.view(context.matrixStack().last().pose(), context.projectionMatrix()));
        HudRenderCallback.EVENT.register(HudPass::frame);
        WhimsyDummyClient.init();
        ClientPlayNetworking.registerGlobalReceiver(HitPayload.ID, (client, handler, buf, sender) -> {
            HitPayload hit = HitPayload.decode(buf);
            client.execute(() -> WhimsyDummyClient.receive(client, hit));
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> WhimsyDummyClient.clientTick());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> WhimsyDummyClient.disconnected());
    }
}
*///?}
