package io.github.profetgit.whimsydummy;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import io.github.profetgit.whimsydummy.item.DummyItem;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common entry. */
public final class WhimsyDummy implements ModInitializer {
    public static final String ID = "whimsy_dummy";
    public static final Logger LOG = LoggerFactory.getLogger("Whimsy Dummy");
    public static EntityType<Dummy> DUMMY;
    public static Item DUMMY_ITEM;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    @Override
    public void onInitialize() {
        Config.load();
        StuckArrow.register();
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id("dummy"));
        DUMMY = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
            EntityType.Builder.<Dummy>of(Dummy::new, MobCategory.MISC)
                .noLootTable()
                .sized(1.0F, 2.2F)
                .clientTrackingRange(4)
                .build(key));
        FabricDefaultAttributeRegistry.register(DUMMY, Dummy.attributes());
        ResourceKey<Item> item = ResourceKey.create(Registries.ITEM, id("dummy"));
        DUMMY_ITEM = Registry.register(BuiltInRegistries.ITEM, item, new DummyItem(new Item.Properties().setId(item)));
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
            Identifier.withDefaultNamespace("tools_and_utilities"))).register(output -> output.accept(DUMMY_ITEM));
        PayloadTypeRegistry.clientboundPlay().register(HitPayload.TYPE, HitPayload.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(server -> Config.pollReload());
        commands();
        LOG.info("Whimsy Dummy loaded");
    }

    private static void commands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> dispatcher.register(
            Commands.literal("whimsydummy").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("tune")
                    .executes(c -> {
                        c.getSource().sendSuccess(() -> Component.literal("Whimsy Dummy: " + Config.describe()), false);
                        return 1;
                    })
                    .then(Commands.argument("key", StringArgumentType.word())
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0, 1000)).executes(c -> {
                            String name = StringArgumentType.getString(c, "key");
                            double value = DoubleArgumentType.getDouble(c, "value");
                            if (!Config.set(name, value)) {
                                c.getSource().sendFailure(Component.literal("Unknown key " + name + ". " + Config.describe()));
                                return 0;
                            }
                            c.getSource().sendSuccess(() -> Component.literal("Whimsy Dummy: " + name + " = " + value), true);
                            return 1;
                        }))))));
    }
}
