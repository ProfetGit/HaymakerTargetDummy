package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.Tune;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.net.EditPayload;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Scene `rules`: it never dies or moves, the world's own damage shows nothing, and the item places and picks up. */
final class RulesScene {
    private static int mark;

    private RulesScene() {}

    private static void check(Script s, String name, Function<MinecraftServer, String> check) {
        s.server(server -> {
            String fail = check.apply(server);
            SelfTest.record("rules: " + name, fail == null, fail == null ? "ok" : fail);
        });
    }

    private static List<HitPayload> since() {
        synchronized (Arena.SENT) {
            return List.copyOf(Arena.SENT.subList(mark, Arena.SENT.size()));
        }
    }

    private static Dummy dummy(MinecraftServer server) {
        return (Dummy) Arena.tagged(server, "wd_d");
    }

    private static void damage(MinecraftServer server, String amount) {
        Arena.cmd(server, "damage @e[tag=wd_d,limit=1] " + amount);
    }

    private static List<Dummy> dummies(MinecraftServer server) {
        var out = new java.util.ArrayList<Dummy>();
        for (Entity e : server.overworld().getAllEntities()) if (e instanceof Dummy d && !d.isRemoved()) out.add(d);
        return out;
    }

    static void add(Script s) {
        Arena.open(s, "survival");
        s.server(server -> Arena.summonDummy(server, "wd_d", 0, 0, 3)).waitTicks(20);

        s.server(server -> {
            mark = Arena.SENT.size();
            damage(server, "6");
            damage(server, "4");
        });
        check(s, "two hits in one tick both show", server -> since().size() == 2 ? null : since().size() + " numbers");
        s.waitTicks(20).server(server -> {
            Config.set("iframes", 1);
            mark = Arena.SENT.size();
            damage(server, "6");
            damage(server, "4");
            Config.set("iframes", 0);
        });
        check(s, "iframes on drops the weaker second hit", server -> since().size() == 1 ? null : since().size() + " numbers");

        s.waitTicks(20).server(server -> {
            mark = Arena.SENT.size();
            for (String type : new String[] {"fall", "in_fire", "campfire", "lava", "hot_floor", "cactus", "drown", "in_wall",
                "freeze", "sweet_berry_bush"}) {
                damage(server, "5 minecraft:" + type);
            }
        });
        check(s, "environment damage types show nothing", server -> since().isEmpty() ? null : since().toString());
        for (String[] block : new String[][] {{"lava", "0"}, {"fire", "0"}, {"stone", "1"}, {"water", "1"}}) {
            s.server(server -> {
                    mark = Arena.SENT.size();
                    Arena.cmd(server, "setblock " + Arena.pos(0, Integer.parseInt(block[1]), 3) + " minecraft:" + block[0]);
                })
                .waitTicks(50)
                .server(server -> {
                    Arena.cmd(server, "fill " + Arena.pos(-3, 0, 0) + " " + Arena.pos(3, 3, 6) + " minecraft:air");
                    Arena.cmd(server, "fill " + Arena.pos(-3, -1, 0) + " " + Arena.pos(3, -1, 6) + " minecraft:grass_block");
                })
                .waitTicks(60);
            check(s, "standing in " + block[0] + " shows nothing", server ->
                since().isEmpty() && dummy(server) != null && dummy(server).getRemainingFireTicks() <= 0
                    ? null : since() + " fire " + dummy(server).getRemainingFireTicks());
        }

        double[] stood = new double[3];
        s.server(server -> {
                mark = Arena.SENT.size();
                stood[0] = dummy(server).getX();
                stood[2] = dummy(server).getZ();
                Arena.cmd(server, "item replace entity @a weapon.mainhand with minecraft:iron_sword[minecraft:enchantments={\"minecraft:fire_aspect\":2,\"minecraft:knockback\":2}]");
            })
            .waitTicks(30)
            .server(server -> Arena.player(server).attack(dummy(server)))
            .waitTicks(200);
        check(s, "weapon fire ticks show", server -> {
            long fire = since().stream().filter(h -> h.kind() == HitPayload.Kind.FIRE).count();
            return fire >= 3 ? null : fire + " fire numbers: " + since();
        });
        check(s, "hitting it does not wear the sword", server -> {
            ItemStack held = Arena.player(server).getMainHandItem();
            return held.isEmpty() || held.getDamageValue() == 0 ? null : "durability lost: " + held.getDamageValue();
        });
        check(s, "a knockback sword does not move it", server -> moved(dummy(server), stood));
        check(s, "mobs do not target it", server -> {
            Arena.cmd(server, "summon minecraft:iron_golem " + Arena.exact(6, 0, 6) + " {NoAI:1b,Tags:[\"wd_z\"]}");
            LivingEntity zombie = (LivingEntity) Arena.tagged(server, "wd_z");
            boolean targets = zombie != null && zombie.canAttack(dummy(server));
            if (zombie != null) zombie.discard();
            return zombie == null ? "no zombie" : targets ? "a zombie may attack it" : null;
        });
        s.server(server -> {
                mark = Arena.SENT.size();
                Arena.cmd(server, "summon minecraft:tnt " + Arena.exact(2, 0, 3) + " {fuse:1}");
            })
            .waitTicks(40);
        check(s, "an explosion shows a number and does not shove it", server ->
            since().size() == 1 && since().getFirst().kind() == HitPayload.Kind.EXPLOSION
                ? moved(dummy(server), stood) : since().toString());

        s.server(server -> {
                Arena.cmd(server, "kill @e[type=!player]");
                Arena.cmd(server, "fill " + Arena.pos(-8, -4, -8) + " " + Arena.pos(8, -1, 8) + " minecraft:grass_block");
                mark = Arena.SENT.size();
                Arena.summonDummy(server, "wd_d", 0, 5, 3);
            })
            .waitTicks(60);
        check(s, "falls to the ground without a number", server -> {
            Dummy d = dummy(server);
            return d != null && Math.abs(d.getY() - Arena.AT[1]) < 0.01 && since().isEmpty()
                ? null : (d == null ? "gone" : "y " + d.getY()) + " " + since();
        });
        s.server(server -> Arena.cmd(server, "kill @e[tag=wd_d]")).waitTicks(5);
        check(s, "/kill removes it", server -> dummies(server).isEmpty() ? null : "still there");
        s.server(server -> Arena.summonDummy(server, "wd_d", 0, 0, 3))
            .waitTicks(5)
            .server(server -> Arena.cmd(server, "tp @e[tag=wd_d] " + Arena.exact(0, -300, 3)))
            .waitTicks(20);
        check(s, "the void removes it", server -> dummies(server).isEmpty() ? null : "still there at " + dummies(server).getFirst().getY());

        s.server(server -> {
                Arena.cmd(server, "clear @a");
                Arena.cmd(server, "give @a whimsy_dummy:dummy 2");
                Arena.player(server).connection.teleport(Arena.AT[0] + 0.5, Arena.AT[1], Arena.AT[2] + 0.5, 30, 30);
            })
            .waitTicks(20)
            .server(server -> {
                ServerPlayer p = Arena.player(server);
                BlockPos floor = new BlockPos(Arena.AT[0] - 2, Arena.AT[1] - 1, Arena.AT[2] + 3);
                p.gameMode.useItemOn(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false));
            })
            .waitTicks(10);
        check(s, "the item places one, facing the player in 22.5 degree steps", server -> {
            if (dummies(server).size() != 1) return dummies(server).size() + " dummies";
            Dummy d = dummies(server).getFirst();
            ServerPlayer p = Arena.player(server);
            float yaw = d.getYRot();
            float facing = (float) Math.toDegrees(Math.atan2(-(p.getX() - d.getX()), p.getZ() - d.getZ()));
            float expected = Mth.wrapDegrees(p.getYRot() + 180);
            if (Math.abs(Mth.positiveModulo(yaw, 22.5F)) > 0.01F) return "yaw " + yaw;
            if (Math.abs(Mth.wrapDegrees(yaw - expected)) > 11.3F) return "yaw " + yaw + " expected " + expected + " (to player " + facing + ")";
            return p.getMainHandItem().getCount() == 1 ? null : "item count " + p.getMainHandItem().getCount();
        });
        s.server(server -> {
                ServerPlayer p = Arena.player(server);
                p.getInventory().clearContent();
                dummies(server).getFirst().edit(p, EditPayload.Field.PICK_UP, 0);
            })
            .waitTicks(10);
        check(s, "pick up from the editor returns the item", server -> {
            int items = Arena.player(server).getInventory().countItem(WhimsyDummy.DUMMY_ITEM);
            return dummies(server).isEmpty() && items == 1 ? null : dummies(server).size() + " dummies, " + items + " items";
        });
        s.server(server -> {
                Arena.cmd(server, "gamemode creative @a");
                Arena.cmd(server, "clear @a");
                Arena.summonDummy(server, "wd_d", 0, 0, 3);
            })
            .waitTicks(10)
            .server(server -> {
                ServerPlayer p = Arena.player(server);
                dummy(server).edit(p, EditPayload.Field.PICK_UP, 0);
            })
            .waitTicks(10);
        check(s, "creative pick-up just removes it", server -> {
            int items = Arena.player(server).getInventory().countItem(WhimsyDummy.DUMMY_ITEM);
            return dummies(server).isEmpty() && items == 0 ? null : dummies(server).size() + " dummies, " + items + " items";
        });
        s.check("rules: in the creative tools tab", mc -> {
            CreativeModeTabs.tryRebuildTabContents(mc.player.connection.enabledFeatures(), false, mc.level.registryAccess());
            var tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("tools_and_utilities")));
            return tab.contains(new ItemStack(WhimsyDummy.DUMMY_ITEM)) ? null : "not in the tab";
        });
        s.server(server -> Arena.cmd(server, "whimsydummy tune react.cap 2"));
        check(s, "/whimsydummy tune changes a value", server -> {
            double cap = Tune.get(Tune.REACT_CAP);
            Config.set(Tune.REACT_CAP, 1.25);
            return cap == 2 ? null : "react.cap " + cap;
        });
        s.server(server -> Arena.cmd(server, "gamemode survival @a"));
    }

    private static String moved(Dummy d, double[] stood) {
        if (d == null) return "gone";
        double by = Math.hypot(d.getX() - stood[0], d.getZ() - stood[2]);
        return by < 0.01 ? null : "moved " + by;
    }
}
