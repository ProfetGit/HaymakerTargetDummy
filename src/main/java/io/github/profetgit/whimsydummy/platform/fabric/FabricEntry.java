package io.github.profetgit.whimsydummy.platform.fabric;

//? if fabric && >=26.1 {
import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import io.github.profetgit.whimsydummy.net.EditPayload;
import io.github.profetgit.whimsydummy.net.HitPayload;
import io.github.profetgit.whimsydummy.platform.Platform;
import java.nio.file.Path;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;

public final class FabricEntry implements ModInitializer, Platform {
    @Override
    public void onInitialize() {
        Platform.set(this);
        Config.load();
        FabricEntityDataRegistry.register(WhimsyDummy.id("arrows"), StuckArrow.SERIALIZER);
        WhimsyDummy.DUMMY = Registry.register(BuiltInRegistries.ENTITY_TYPE, WhimsyDummy.id("dummy"), WhimsyDummy.dummyType());
        FabricDefaultAttributeRegistry.register(WhimsyDummy.DUMMY, Dummy.attributes());
        WhimsyDummy.DUMMY_ITEM = Registry.register(BuiltInRegistries.ITEM, WhimsyDummy.id("dummy"), WhimsyDummy.dummyItem());
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(WhimsyDummy.DUMMY_ITEM));
        PayloadTypeRegistry.clientboundPlay().register(HitPayload.TYPE, HitPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EditPayload.TYPE, EditPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(EditPayload.TYPE,
            (edit, context) -> context.server().execute(() -> WhimsyDummy.edited(context.player(), edit)));
        ServerTickEvents.END_SERVER_TICK.register(WhimsyDummy::serverTick);
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> dispatcher.register(WhimsyDummy.command()));
        WhimsyDummy.LOG.info("Haymaker Target Dummy loaded");
    }

    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public void sendHit(Dummy dummy, HitPayload hit) {
        for (ServerPlayer player : PlayerLookup.tracking(dummy)) ServerPlayNetworking.send(player, hit);
    }

    @Override
    public void sendEdit(EditPayload edit) {
        ClientPlayNetworking.send(edit);
    }
}
//?} else if fabric && >=1.21 {
/*import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import io.github.profetgit.whimsydummy.net.EditPayload;
import io.github.profetgit.whimsydummy.net.HitPayload;
import io.github.profetgit.whimsydummy.platform.Platform;
import java.nio.file.Path;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;

public final class FabricEntry implements ModInitializer, Platform {
    @Override
    public void onInitialize() {
        Platform.set(this);
        Config.load();
        StuckArrow.register();
        WhimsyDummy.DUMMY = Registry.register(BuiltInRegistries.ENTITY_TYPE, WhimsyDummy.id("dummy"), WhimsyDummy.dummyType());
        FabricDefaultAttributeRegistry.register(WhimsyDummy.DUMMY, Dummy.attributes());
        WhimsyDummy.DUMMY_ITEM = Registry.register(BuiltInRegistries.ITEM, WhimsyDummy.id("dummy"), WhimsyDummy.dummyItem());
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(WhimsyDummy.DUMMY_ITEM));
        PayloadTypeRegistry.playS2C().register(HitPayload.TYPE, HitPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(EditPayload.TYPE, EditPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(EditPayload.TYPE,
            (edit, context) -> context.server().execute(() -> WhimsyDummy.edited(context.player(), edit)));
        ServerTickEvents.END_SERVER_TICK.register(WhimsyDummy::serverTick);
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> dispatcher.register(WhimsyDummy.command()));
        WhimsyDummy.LOG.info("Haymaker Target Dummy loaded");
    }

    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public void sendHit(Dummy dummy, HitPayload hit) {
        for (ServerPlayer player : PlayerLookup.tracking(dummy)) ServerPlayNetworking.send(player, hit);
    }

    @Override
    public void sendEdit(EditPayload edit) {
        ClientPlayNetworking.send(edit);
    }
}
*///?} else if fabric && <1.21 {
/*import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import io.github.profetgit.whimsydummy.net.EditPayload;
import io.github.profetgit.whimsydummy.net.HitPayload;
import io.github.profetgit.whimsydummy.platform.Platform;
import java.nio.file.Path;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;

public final class FabricEntry implements ModInitializer, Platform {
    @Override
    public void onInitialize() {
        Platform.set(this);
        Config.load();
        StuckArrow.register();
        WhimsyDummy.DUMMY = Registry.register(BuiltInRegistries.ENTITY_TYPE, WhimsyDummy.id("dummy"), WhimsyDummy.dummyType());
        FabricDefaultAttributeRegistry.register(WhimsyDummy.DUMMY, Dummy.attributes());
        WhimsyDummy.DUMMY_ITEM = Registry.register(BuiltInRegistries.ITEM, WhimsyDummy.id("dummy"), WhimsyDummy.dummyItem());
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(WhimsyDummy.DUMMY_ITEM));
        ServerPlayNetworking.registerGlobalReceiver(EditPayload.ID, (server, player, handler, buf, sender) -> {
            EditPayload edit = EditPayload.decode(buf);
            server.execute(() -> WhimsyDummy.edited(player, edit));
        });
        ServerTickEvents.END_SERVER_TICK.register(WhimsyDummy::serverTick);
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> dispatcher.register(WhimsyDummy.command()));
        WhimsyDummy.LOG.info("Haymaker Target Dummy loaded");
    }

    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public void sendHit(Dummy dummy, HitPayload hit) {
        for (ServerPlayer player : PlayerLookup.tracking(dummy)) {
            var buf = PacketByteBufs.create();
            HitPayload.encode(buf, hit);
            ServerPlayNetworking.send(player, HitPayload.ID, buf);
        }
    }

    @Override
    public void sendEdit(EditPayload edit) {
        var buf = PacketByteBufs.create();
        EditPayload.encode(buf, edit);
        ClientPlayNetworking.send(EditPayload.ID, buf);
    }
}
*///?}
