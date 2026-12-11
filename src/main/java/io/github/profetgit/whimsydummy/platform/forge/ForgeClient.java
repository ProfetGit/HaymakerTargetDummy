package io.github.profetgit.whimsydummy.platform.forge;

//? if forge && >=26.1 {
/*import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;

final class ForgeClient {
    private ForgeClient() {
    }

    static void register(FMLJavaModLoadingContext context) {
        EntityRenderersEvent.RegisterLayerDefinitions.BUS.addListener(e ->
            e.registerLayerDefinition(WhimsyDummyClient.layer(), WhimsyDummyClient::mesh));
        ForgeScreen.register(context);
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> WhimsyDummyClient.clientTick());
        ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(e -> WhimsyDummyClient.disconnected());
        WhimsyDummyClient.init();
    }

    static void hit(HitPayload hit) {
        WhimsyDummyClient.receive(Minecraft.getInstance(), hit);
    }
}
*///?}
