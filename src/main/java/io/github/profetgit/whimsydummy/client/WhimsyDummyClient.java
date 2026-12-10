package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.react.Reaction;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.util.function.Consumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
//? if <26.4
import net.minecraft.client.renderer.entity.EntityRenderers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client entry. */
public final class WhimsyDummyClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("Whimsy Dummy");
    /** Self-test: sees every hit as it arrives. */
    public static Consumer<HitPayload> received;

    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(DummyModel.LAYER, DummyMesh::create);
//? if >=26.4 {
/*        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER,
            WhimsyDummy.id("dummy"), (net.minecraft.client.renderer.entity.EntityRendererProvider<io.github.profetgit.whimsydummy.entity.Dummy>) DummyRenderer::new);
*///?} else {
        EntityRenderers.register(WhimsyDummy.DUMMY, DummyRenderer::new);
//?}
        HudPass.register(pass -> {
            Tally.draw(pass);
            HitNumbers.draw(pass);
        });
        Dummy.tallyReset = Tally::reset;
        Dummy.openEditor = DummyEditor::open;
        ClientPlayNetworking.registerGlobalReceiver(HitPayload.TYPE, (hit, context) -> receive(context.client(), hit));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Config.pollReload();
            HitNumbers.tick();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> {
            HitNumbers.clear();
            Tally.clear();
        });
        LOG.info("Whimsy Dummy client loaded");
    }

    /** A hit arriving from the server (the self-test also calls it with hits of its own). */
    public static void receive(Minecraft mc, HitPayload hit) {
        if (received != null) received.accept(hit);
        if (mc.level == null || mc.player == null) return;
        // only another player's hit is "theirs": dispensers, mobs and commands count as yours
        if (!(mc.level.getEntity(hit.dummy()) instanceof Dummy d && !d.showsNumbers())) HitNumbers.add(hit, hit.attacker() == mc.player.getId() || !(mc.level.getEntity(hit.attacker()) instanceof Player));
        Tally.add(hit);
        if (mc.level.getEntity(hit.dummy()) instanceof Dummy dummy) {
            Reaction.of(dummy).hit(dummy, hit,
                Reaction.time(dummy.tickCount + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false)));
        }
    }
}
