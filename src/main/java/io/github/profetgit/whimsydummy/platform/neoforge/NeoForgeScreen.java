package io.github.profetgit.whimsydummy.platform.neoforge;

// the dummy's renderer and the numbers' HUD layer, which 26.4 registers differently
//? if neoforge && >=26.4 {
/*import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.HudPass;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.registries.RegisterEvent;

final class NeoForgeScreen {
    static void register(IEventBus modBus) {
        modBus.addListener((RegisterEvent e) ->
            e.register(ClientRegistries.ENTITY_RENDERER, WhimsyDummy.id("dummy"), WhimsyDummyClient::renderer));
        modBus.addListener((RegisterHudLayersEvent e) -> e.registerBelow(VanillaHudLayers.CROSSHAIR, WhimsyDummy.id("numbers"),
            g -> HudPass.frame(g, Minecraft.getInstance().getDeltaTracker())));
    }
}
*///?} else if neoforge && >=26.1 {
/*import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.HudPass;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

final class NeoForgeScreen {
    static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) ->
            e.registerEntityRenderer(WhimsyDummy.DUMMY, WhimsyDummyClient.renderer()));
        modBus.addListener((RegisterGuiLayersEvent e) ->
            e.registerBelow(VanillaGuiLayers.CROSSHAIR, WhimsyDummy.id("numbers"), HudPass::frame));
    }
}
*///?}
