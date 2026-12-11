package io.github.profetgit.whimsydummy.platform.forge;

import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import io.github.profetgit.whimsydummy.net.EditPayload;
import io.github.profetgit.whimsydummy.net.HitPayload;
import io.github.profetgit.whimsydummy.platform.Platform;
import java.nio.file.Path;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

@Mod(WhimsyDummy.ID)
public final class ForgeEntry implements Platform {
    private final SimpleChannel channel;

    public ForgeEntry() {
        Platform.set(this);
        Config.load();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener((RegisterEvent e) -> {
            e.register(Registries.ENTITY_TYPE, WhimsyDummy.id("dummy"), () -> WhimsyDummy.DUMMY = WhimsyDummy.dummyType());
            e.register(Registries.ITEM, WhimsyDummy.id("dummy"), () -> WhimsyDummy.DUMMY_ITEM = WhimsyDummy.dummyItem());
            e.register(ForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, WhimsyDummy.id("arrows"), () -> StuckArrow.SERIALIZER);
        });
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(WhimsyDummy.DUMMY, Dummy.attributes().build()));
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) e.accept(WhimsyDummy.DUMMY_ITEM);
        });
        channel = ChannelBuilder.named(WhimsyDummy.id("main")).networkProtocolVersion(1).simpleChannel();
        channel.messageBuilder(EditPayload.class, NetworkDirection.PLAY_TO_SERVER).codec(EditPayload.CODEC.<net.minecraft.network.RegistryFriendlyByteBuf>cast())
            .consumerMainThread((msg, ctx) -> WhimsyDummy.edited(ctx.getSender(), msg)).add();
        channel.messageBuilder(HitPayload.class, NetworkDirection.PLAY_TO_CLIENT).codec(HitPayload.CODEC.<net.minecraft.network.RegistryFriendlyByteBuf>cast())
            .consumerMainThread((msg, ctx) -> ForgeClient.hit(msg)).add();
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent.Post e) -> Config.pollReload());
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(WhimsyDummy.command()));
        if (FMLEnvironment.dist.isClient()) ForgeClient.register(modBus);
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void sendHit(Dummy dummy, HitPayload hit) {
        channel.send(hit, PacketDistributor.TRACKING_ENTITY.with(dummy));
    }

    @Override
    public void sendEdit(EditPayload edit) {
        channel.send(edit, PacketDistributor.SERVER.noArg());
    }
}
