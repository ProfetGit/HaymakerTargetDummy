package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.client.react.Reaction;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client entry. */
public final class WhimsyDummyClient {
    public static final Logger LOG = LoggerFactory.getLogger("Whimsy Dummy");
    /** Self-test: sees every hit as it arrives. */
    public static Consumer<HitPayload> received;

    private static void hooks() {
        Dummy.tallyReset = Tally::reset;
        Dummy.openEditor = DummyEditor::open;
    }

    private static void tick() {
        Config.pollReload();
        HitNumbers.tick();
    }

    private static void left() {
        HitNumbers.clear();
        Tally.clear();
    }

    public static void init() {
        hooks();
    }

    public static void clientTick() {
        tick();
    }

    public static void disconnected() {
        left();
    }

    public static net.minecraft.client.model.geom.ModelLayerLocation layer() {
        return DummyModel.LAYER;
    }

    public static net.minecraft.client.model.geom.builders.LayerDefinition mesh() {
        return DummyMesh.create();
    }

    public static net.minecraft.client.renderer.entity.EntityRendererProvider<Dummy> renderer() {
        return DummyRenderer::new;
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
//? if >=26.1 {
                Reaction.time(dummy.tickCount + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false)));
//?} else if >=1.21 {
/*                Reaction.time(dummy.tickCount + mc.getTimer().getGameTimeDeltaPartialTick(false)));
*///?} else {
/*                Reaction.time(dummy.tickCount + mc.getFrameTime()));
*///?}
        }
    }
}
