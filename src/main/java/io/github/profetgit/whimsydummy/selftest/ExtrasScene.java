package io.github.profetgit.whimsydummy.selftest;

import io.github.profetgit.whimsydummy.client.HitNumbers;
import io.github.profetgit.whimsydummy.client.WhimsyDummyClient;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Scene `extras`: the target block's signal, and poison ticks adding up into one number. */
final class ExtrasScene {
    private ExtrasScene() {}

    static void add(Script s) {
        List<HitPayload> got = new ArrayList<>();
        Stage.open(s);
        Stage.camera(s, 0, 1.6, 3.4, 1.3);
        s.server(server -> {
                var d = Arena.tagged(server, "wd_d");
                server.overworld().setBlockAndUpdate(d.blockPosition().below(), Blocks.TARGET.defaultBlockState());
                Arena.cmd(server, "summon minecraft:armor_stand " + Arena.exact(3, 0, 4) + " {Tags:[\"wd_s\"],Invisible:1b}");
            })
            .waitTicks(20)
            .server(server -> Arena.cmd(server,
                "damage @e[tag=wd_d,limit=1] 7 minecraft:player_attack by @e[tag=wd_s,limit=1]"))
            .waitTicks(2)
            .server(server -> {
                var d = Arena.tagged(server, "wd_d");
                int power = server.overworld().getBlockState(d.blockPosition().below()).getValue(BlockStateProperties.POWER);
                if (power != 4) throw new IllegalStateException("target power " + power);
            })
            .waitTicks(30)
            .server(server -> {
                var d = Arena.tagged(server, "wd_d");
                int power = server.overworld().getBlockState(d.blockPosition().below()).getValue(BlockStateProperties.POWER);
                if (power != 0) throw new IllegalStateException("target still " + power);
            })
            .waitTicks(40)
            .run(mc -> {
                if (mc.gui.hud.isHidden()) mc.gui.hud.toggle();
                WhimsyDummyClient.received = got::add;
            })
            .server(server -> Arena.cmd(server, "effect give @e[tag=wd_d,limit=1] minecraft:poison 10 3"))
            .until("four poison ticks", 400, mc -> got.size() >= 3)
            .waitTicks(2)
            .check("poison ticks are one number", mc -> got.stream().allMatch(h -> h.kind() == HitPayload.Kind.POISON)
                && HitNumbers.alive() <= 2 ? null : got.size() + " hits, " + HitNumbers.alive() + " numbers " + got);
        Stage.still(s, "poison");
        s.run(mc -> WhimsyDummyClient.received = null);
        s.server(server -> {
                Arena.cmd(server, "effect clear @e[tag=wd_d,limit=1]");
                Arena.tagged(server, "wd_d").igniteForSeconds(5);
            })
            .waitTicks(30)
            .check("burning shows", mc -> Stage.dummy(mc).displayFireAnimation() ? null : "no flames");
        Stage.still(s, "burning");
        Stage.close(s);
    }
}
