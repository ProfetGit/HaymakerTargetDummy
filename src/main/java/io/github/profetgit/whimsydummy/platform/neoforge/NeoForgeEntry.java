package io.github.profetgit.whimsydummy.platform.neoforge;

//? if neoforge && >=26.1 {
/*import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import io.github.profetgit.whimsydummy.net.EditPayload;
import io.github.profetgit.whimsydummy.net.HitPayload;
import io.github.profetgit.whimsydummy.platform.Platform;
import java.nio.file.Path;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(WhimsyDummy.ID)
public final class NeoForgeEntry implements Platform {
    public NeoForgeEntry(IEventBus modBus) {
        Platform.set(this);
        Config.load();
        modBus.addListener((RegisterEvent e) -> {
            e.register(Registries.ENTITY_TYPE, WhimsyDummy.id("dummy"), () -> WhimsyDummy.DUMMY = WhimsyDummy.dummyType());
            e.register(Registries.ITEM, WhimsyDummy.id("dummy"), () -> WhimsyDummy.DUMMY_ITEM = WhimsyDummy.dummyItem());
            e.register(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, WhimsyDummy.id("arrows"), () -> StuckArrow.SERIALIZER);
        });
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(WhimsyDummy.DUMMY, Dummy.attributes().build()));
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) e.accept(WhimsyDummy.DUMMY_ITEM);
        });
        modBus.addListener((RegisterPayloadHandlersEvent e) -> {
            PayloadRegistrar r = e.registrar("1");
            r.playToServer(EditPayload.TYPE, EditPayload.CODEC, (p, ctx) -> WhimsyDummy.edited((ServerPlayer) ctx.player(), p));
            r.playToClient(HitPayload.TYPE, HitPayload.CODEC);
        });
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> WhimsyDummy.serverTick(e.getServer()));
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(WhimsyDummy.command()));
        if (FMLEnvironment.getDist() == Dist.CLIENT) NeoForgeClient.register(modBus);
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void sendHit(Dummy dummy, HitPayload hit) {
        PacketDistributor.sendToPlayersTrackingEntity(dummy, hit);
    }

    @Override
    public void sendEdit(EditPayload edit) {
        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(edit);
    }
}
*///?} else if neoforge {
/*import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import io.github.profetgit.whimsydummy.net.EditPayload;
import io.github.profetgit.whimsydummy.net.HitPayload;
import io.github.profetgit.whimsydummy.platform.Platform;
import java.nio.file.Path;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(WhimsyDummy.ID)
public final class NeoForgeEntry implements Platform {
    public NeoForgeEntry(IEventBus modBus) {
        Platform.set(this);
        Config.load();
        modBus.addListener((RegisterEvent e) -> {
            e.register(Registries.ENTITY_TYPE, WhimsyDummy.id("dummy"), () -> WhimsyDummy.DUMMY = WhimsyDummy.dummyType());
            e.register(Registries.ITEM, WhimsyDummy.id("dummy"), () -> WhimsyDummy.DUMMY_ITEM = WhimsyDummy.dummyItem());
            e.register(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, WhimsyDummy.id("arrows"), () -> StuckArrow.SERIALIZER);
        });
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(WhimsyDummy.DUMMY, Dummy.attributes().build()));
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) e.accept(WhimsyDummy.DUMMY_ITEM);
        });
        modBus.addListener((RegisterPayloadHandlersEvent e) -> {
            PayloadRegistrar r = e.registrar("1");
            r.playToServer(EditPayload.TYPE, EditPayload.CODEC, (p, ctx) -> WhimsyDummy.edited((ServerPlayer) ctx.player(), p));
            r.playToClient(HitPayload.TYPE, HitPayload.CODEC, (p, ctx) -> NeoForgeClient.hit(p));
        });
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> WhimsyDummy.serverTick(e.getServer()));
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(WhimsyDummy.command()));
        if (FMLEnvironment.dist == Dist.CLIENT) NeoForgeClient.register(modBus);
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void sendHit(Dummy dummy, HitPayload hit) {
        PacketDistributor.sendToPlayersTrackingEntity(dummy, hit);
    }

    @Override
    public void sendEdit(EditPayload edit) {
        PacketDistributor.sendToServer(edit);
    }
}
*///?}
