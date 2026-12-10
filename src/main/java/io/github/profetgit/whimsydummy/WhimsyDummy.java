package io.github.profetgit.whimsydummy;

//? if >=26.4 {
/*import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.StringArgument;
*///?} else {
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
//?}
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import io.github.profetgit.whimsydummy.item.DummyItem;
import io.github.profetgit.whimsydummy.net.EditPayload;
import io.github.profetgit.whimsydummy.net.HitPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemLore;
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
    public static final Logger LOG = LoggerFactory.getLogger("Haymaker Target Dummy");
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
        DUMMY_ITEM = Registry.register(BuiltInRegistries.ITEM, item, new DummyItem(new Item.Properties().setId(item)
            .component(DataComponents.LORE, new ItemLore(List.of(lore("place"), lore("dress"), lore("pickup"))))));
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
            Identifier.withDefaultNamespace("tools_and_utilities"))).register(output -> output.accept(DUMMY_ITEM));
        PayloadTypeRegistry.clientboundPlay().register(HitPayload.TYPE, HitPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EditPayload.TYPE, EditPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(EditPayload.TYPE, (edit, context) -> context.server().execute(() -> {
            if (context.player().level().getEntity(edit.dummy()) instanceof Dummy dummy) {
                dummy.edit(context.player(), edit.field(), edit.value());
            }
        }));
        ServerTickEvents.END_SERVER_TICK.register(server -> Config.pollReload());
        commands();
        LOG.info("Haymaker Target Dummy loaded");
    }

    private static Component lore(String key) {
        return Component.translatable("whimsy_dummy.lore." + key)
            .withStyle(style -> style.withItalic(false).withColor(ChatFormatting.GRAY));
    }

    private static void commands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> dispatcher.register(
            Commands.literal("whimsydummy").requires(Commands.hasPermission(
                //? if >=26.4 {
                /*net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS
                *///?} else {
                Commands.LEVEL_GAMEMASTERS
                //?}
                ))
                .then(Commands.literal("tune")
                    .executes(c -> {
                        c.getSource().sendSuccess(() -> Component.literal("Haymaker Target Dummy: " + Config.describe()), false);
                        return 1;
                    })
                    //? if >=26.4 {
/*                    .then(Commands.argument("key", StringArgument.word())
                        .then(Commands.argument("value", DoubleArgument.doubleArg(0, 1000)).executes(c -> {
                            String name = StringArgument.getString(c, "key");
                            double value = DoubleArgument.getDouble(c, "value");
                            if (!Config.set(name, value)) {
                                c.getSource().sendFailure(Component.literal("Unknown key " + name + ". " + Config.describe()));
                                return 0;
                            }
                            c.getSource().sendSuccess(() -> Component.literal("Haymaker Target Dummy: " + name + " = " + value), true);
                            return 1;
                        }))))));
*///?} else {
                    .then(Commands.argument("key", StringArgumentType.word())
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0, 1000)).executes(c -> {
                            String name = StringArgumentType.getString(c, "key");
                            double value = DoubleArgumentType.getDouble(c, "value");
                            if (!Config.set(name, value)) {
                                c.getSource().sendFailure(Component.literal("Unknown key " + name + ". " + Config.describe()));
                                return 0;
                            }
                            c.getSource().sendSuccess(() -> Component.literal("Haymaker Target Dummy: " + name + " = " + value), true);
                            return 1;
                        }))))));
                    //?}
    }
}
