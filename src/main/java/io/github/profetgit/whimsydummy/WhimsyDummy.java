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
import java.util.List;
import net.minecraft.ChatFormatting;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemLore;
//?}
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common entry. Before 26.1 each loader's entry class (platform package) calls the helpers. */
public final class WhimsyDummy {
    /** Self-test: sees the end of every server tick. */
    public static java.util.function.Consumer<net.minecraft.server.MinecraftServer> ticked;

    public static final String ID = "whimsy_dummy";
    public static final Logger LOG = LoggerFactory.getLogger("Haymaker Target Dummy");
    public static EntityType<Dummy> DUMMY;
    public static Item DUMMY_ITEM;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    public static EntityType<Dummy> dummyType() {
        return EntityType.Builder.<Dummy>of(Dummy::new, MobCategory.MISC)
//? if >=26.1
            .noLootTable()
            .sized(1.0F, 2.2F)
            .clientTrackingRange(4)
//? if >=26.1 {
            .build(ResourceKey.create(Registries.ENTITY_TYPE, id("dummy")));
//?} else {
/*            .build("dummy");
*///?}
    }

    public static Item dummyItem() {
        Item.Properties properties = new Item.Properties()
//? if >=26.1
            .setId(ResourceKey.create(Registries.ITEM, id("dummy")))
//? if >=1.21
            .component(DataComponents.LORE, new ItemLore(List.of(lore("place"), lore("dress"), lore("pickup"))))
            ;
        return new DummyItem(properties);
    }

    public static void edited(ServerPlayer player, EditPayload edit) {
        if (player.level().getEntity(edit.dummy()) instanceof Dummy dummy) dummy.edit(player, edit.field(), edit.value());
    }

    public static void serverTick(net.minecraft.server.MinecraftServer server) {
        Config.pollReload();
        if (ticked != null) ticked.accept(server);
    }

    public static Component lore(String key) {
        return Component.translatable("whimsy_dummy.lore." + key)
            .withStyle(style -> style.withItalic(false).withColor(ChatFormatting.GRAY));
    }

    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return
//? if <26.1 {
/*            Commands.literal("whimsydummy").requires(source -> source.hasPermission(2))
*///?} else {
            Commands.literal("whimsydummy").requires(Commands.hasPermission(
                //? if >=26.4 {
                /*net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS
                *///?} else {
                Commands.LEVEL_GAMEMASTERS
                //?}
                ))
//?}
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
                        }))));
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
                        }))));
                    //?}
    }
}
