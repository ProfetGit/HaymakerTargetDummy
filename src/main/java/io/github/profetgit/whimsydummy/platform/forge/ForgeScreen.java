package io.github.profetgit.whimsydummy.platform.forge;

// the dummy's renderer and the numbers' HUD layer, which 26.4 registers differently
//? if forge && >=26.4 {
/*import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.HudPass;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

final class ForgeScreen {
    static void register(FMLJavaModLoadingContext context) {
        RegisterEvent.getBus(context.getModBusGroup()).addListener(e ->
            e.register(ClientRegistries.ENTITY_RENDERER, WhimsyDummy.id("dummy"), WhimsyDummyClient::renderer));
        AddGuiOverlayLayersEvent.BUS.addListener(e -> e.getLayeredDraw().add(WhimsyDummy.id("numbers"), HudPass::frame));
    }
}
*///?} else if forge && >=26.1 {
/*import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.HudPass;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

final class ForgeScreen {
    static void register(FMLJavaModLoadingContext context) {
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(e ->
            e.registerEntityRenderer(WhimsyDummy.DUMMY, WhimsyDummyClient.renderer()));
        AddGuiOverlayLayersEvent.BUS.addListener(e -> e.getLayeredDraw().add(WhimsyDummy.id("numbers"), HudPass::frame));
    }
}
*///?}
