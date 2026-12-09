package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Scene `truth` (PRD pillar 1): 30 hits. Each is first done to a control pig with the same armour, whose health loss
 * is the reference, then to the dummy; the server's number and the one the client received are compared with it.
 */
final class TruthScene {
    private record Ref(String label, float amount, boolean crit) {}

    private static final List<Ref> REFS = Collections.synchronizedList(new ArrayList<>());
    private static final List<HitPayload> GOT = Collections.synchronizedList(new ArrayList<>());
    private static volatile boolean registered;
    private static volatile String sampled;
    private static float last;

    private TruthScene() {}

    private static void sample(MinecraftServer server) {
        if (sampled == null || !(Arena.tagged(server, sampled) instanceof LivingEntity pig)) return;
        float health = pig.getHealth();
        if (last - health > 1e-4F) REFS.add(new Ref("fire tick", last - health, false));
        last = health;
    }

    static void add(Script s) {
        if (!registered) {
            registered = true;
            ServerTickEvents.END_SERVER_TICK.register(TruthScene::sample);
        }
        Arena.open(s, "survival");
        String pig = "{NoAI:1b,Silent:1b,PersistenceRequired:1b,attributes:[{id:\"minecraft:max_health\",base:1024d},"
            + "{id:\"minecraft:knockback_resistance\",base:1d}],Health:1024f,Tags:[\"%s\"]}";
        s.run(mc -> {
                REFS.clear();
                GOT.clear();
                WhimsyDummyClient.received = GOT::add;
            })
            .server(server -> {
                Arena.summonDummy(server, "wd_d", 0, 0, 3);
                Arena.summonDummy(server, "wd_ad", -5, 0, 3);
                Arena.cmd(server, "summon minecraft:pig " + Arena.exact(5, 0, 3) + " " + pig.formatted("wd_c"));
                Arena.cmd(server, "summon minecraft:pig " + Arena.exact(10, 0, 3) + " " + pig.formatted("wd_ac"));
                for (String tag : new String[] {"wd_ad", "wd_ac"}) {
                    for (String[] piece : new String[][] {{"head", "diamond_helmet"},
                        {"chest", "diamond_chestplate[minecraft:enchantments={\"minecraft:protection\":4}]"},
                        {"legs", "diamond_leggings"}, {"feet", "diamond_boots"}}) {
                        Arena.cmd(server, "item replace entity @e[tag=" + tag + ",limit=1] armor." + piece[0]
                            + " with minecraft:" + piece[1]);
                    }
                }
                Arena.cmd(server, "item replace entity @a weapon.mainhand with minecraft:iron_sword");
            })
            .waitTicks(40)
            .server(server -> {
                LivingEntity dummy = (LivingEntity) Arena.tagged(server, "wd_ad");
                LivingEntity control = (LivingEntity) Arena.tagged(server, "wd_ac");
                WhimsyDummyClient.LOG.info("[selftest] truth armour dummy {} control {}", dummy.getArmorValue(),
                    control.getArmorValue());
                SelfTest.record("truth: armoured dummy wears the control's armour",
                    dummy.getArmorValue() == 20 && control.getArmorValue() == 20,
                    "armour " + dummy.getArmorValue() + " / " + control.getArmorValue());
            });
        BiConsumer<MinecraftServer, Entity> sword = (server, e) -> Arena.player(server).attack(e);
        BiConsumer<MinecraftServer, Entity> crit = (server, e) -> {
            var p = Arena.player(server);
            p.setOnGround(false);
            p.fallDistance = 1.5;
            p.attack(e);
            p.setOnGround(true);
            p.fallDistance = 0;
        };
        BiConsumer<MinecraftServer, Entity> arrow = (server, e) -> Arena.cmd(server, "summon minecraft:arrow "
            + e.getX() + " " + (e.getY() + 0.5) + " " + (e.getZ() - 1.5) + " {Motion:[0d,0d,1.5d],damage:2d}");
        for (int i = 0; i < 6; i++) hit(s, "sword", "wd_d", "wd_c", false, sword, 14);
        for (int i = 0; i < 5; i++) hit(s, "crit", "wd_d", "wd_c", true, crit, 14);
        for (int i = 0; i < 5; i++) hit(s, "bow", "wd_d", "wd_c", false, arrow, 10);
        s.server(server -> {
                last = ((LivingEntity) Arena.tagged(server, "wd_c")).getHealth();
                sampled = "wd_c";
                Arena.tagged(server, "wd_c").igniteForSeconds(4);
            })
            .waitTicks(110)
            .server(server -> {
                sampled = null;
                Arena.tagged(server, "wd_d").igniteForSeconds(4);
            })
            .waitTicks(110);
        for (int i = 0; i < 2; i++) {
            s.server(server -> {
                    REFS.add(new Ref("/damage 100000", 100000, false));
                    Arena.cmd(server, "damage @e[tag=wd_d,limit=1] 100000");
                })
                .waitTicks(10);
        }
        hit(s, "armoured sword", "wd_ad", "wd_ac", false, sword, 14);
        hit(s, "armoured sword", "wd_ad", "wd_ac", false, sword, 14);
        hit(s, "armoured crit", "wd_ad", "wd_ac", true, crit, 14);
        hit(s, "armoured bow", "wd_ad", "wd_ac", false, arrow, 10);
        hit(s, "armoured bow", "wd_ad", "wd_ac", false, arrow, 10);
        for (String[] d : new String[][] {{"7", "player_attack"}, {"20", "player_attack"}, {"12", "explosion"}}) {
            hit(s, "armoured /damage " + d[0] + " " + d[1], "wd_ad", "wd_ac", false, (server, e) ->
                Arena.cmd(server, "damage @e[tag=" + e.entityTags().iterator().next() + ",limit=1] " + d[0] + " minecraft:" + d[1]), 14);
        }
        s.waitTicks(20)
            .check("truth: 30 hits within 0.05 of the reference", mc -> compare())
            .check("truth: the client received the server's numbers", mc -> received())
            .check("truth: crits and only crits are marked", mc -> crits())
            .server(server -> {
                for (String tag : new String[] {"wd_d", "wd_ad"}) {
                    Entity e = Arena.tagged(server, tag);
                    boolean full = e instanceof LivingEntity le && le.isAlive() && le.getHealth() == le.getMaxHealth();
                    SelfTest.record("truth: " + tag + " alive at full health", full,
                        full ? "ok" : "gone or hurt: " + e);
                }
            })
            .run(mc -> WhimsyDummyClient.received = null);
    }

    private static void hit(Script s, String label, String target, String control, boolean isCrit,
                            BiConsumer<MinecraftServer, Entity> action, int wait) {
        float[] before = new float[1];
        s.server(server -> {
                LivingEntity pig = (LivingEntity) Arena.tagged(server, control);
                pig.setHealth(pig.getMaxHealth());
                pig.damageCooldownTime = 0;
                before[0] = pig.getHealth();
                action.accept(server, pig);
            })
            .waitTicks(wait)
            .server(server -> {
                LivingEntity pig = (LivingEntity) Arena.tagged(server, control);
                REFS.add(new Ref(label, before[0] - pig.getHealth(), isCrit));
                action.accept(server, Arena.tagged(server, target));
            })
            .waitTicks(wait);
    }

    private static String compare() {
        List<Ref> refs = List.copyOf(REFS);
        List<HitPayload> sent = List.copyOf(Arena.SENT);
        int good = 0;
        StringBuilder bad = new StringBuilder();
        StringBuilder table = new StringBuilder();
        for (int i = 0; i < refs.size(); i++) {
            Ref r = refs.get(i);
            float dealt = i < sent.size() ? sent.get(i).amount() : -1;
            table.append(String.format(" %s %.3f/%.3f;", r.label, r.amount, dealt));
            if (r.amount > 0 && Math.abs(r.amount - dealt) <= 0.05) good++;
            else bad.append(String.format(" #%d %s reference %.3f dummy %.3f;", i, r.label, r.amount, dealt));
        }
        WhimsyDummyClient.LOG.info("[selftest] truth reference/dummy:{}", table);
        String summary = good + "/" + refs.size() + " right, " + sent.size() + " numbers sent";
        WhimsyDummyClient.LOG.info("[selftest] truth {}", summary);
        return good == 30 && refs.size() == 30 && sent.size() == 30 ? null : summary + bad;
    }

    private static String received() {
        List<HitPayload> sent = List.copyOf(Arena.SENT), got = List.copyOf(GOT);
        if (got.size() != sent.size() || got.size() != 30) return "sent " + sent.size() + ", received " + got.size();
        for (int i = 0; i < got.size(); i++) {
            HitPayload a = sent.get(i), b = got.get(i);
            if (a.amount() != b.amount() || a.dummy() != b.dummy() || a.crit() != b.crit() || a.kind() != b.kind()) {
                return "#" + i + " sent " + a + " received " + b;
            }
        }
        return null;
    }

    private static String crits() {
        List<Ref> refs = List.copyOf(REFS);
        List<HitPayload> sent = List.copyOf(Arena.SENT);
        for (int i = 0; i < Math.min(refs.size(), sent.size()); i++) {
            if (refs.get(i).crit != sent.get(i).crit()) {
                return "#" + i + " " + refs.get(i).label + " crit=" + sent.get(i).crit();
            }
        }
        return refs.size() == sent.size() ? null : "count mismatch";
    }
}
