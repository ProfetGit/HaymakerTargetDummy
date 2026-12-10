package io.github.profetgit.whimsydummy.net;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

/**
 * One hit on a dummy, server to every player tracking it. {@code attacker} is -1 when nobody dealt it. The number pops
 * at {@code pos}; the reaction goes by where the blow landed ({@code impact}) and its horizontal direction ({@code push}).
 */
public record HitPayload(int dummy, float amount, Kind kind, boolean crit, int attacker, Vec3 pos, Vec3 impact, Vec3 push,
                         Weapon weapon) implements CustomPacketPayload {
    public enum Kind { HIT, PROJECTILE, FIRE, MAGIC, EXPLOSION, OTHER, POISON }
    /** What a melee blow or a thrown trident was dealt with; {@code NONE} for everything else. */
    public enum Weapon { NONE, FIST, SWORD, AXE, MACE, SPEAR, PICKAXE, SHOVEL, HOE }

    public HitPayload(int dummy, float amount, Kind kind, boolean crit, int attacker, Vec3 pos, Vec3 impact, Vec3 push) {
        this(dummy, amount, kind, crit, attacker, pos, impact, push, Weapon.NONE);
    }

    public static final Type<HitPayload> TYPE = new Type<>(WhimsyDummy.id("hit"));

    public static final StreamCodec<FriendlyByteBuf, HitPayload> CODEC = StreamCodec.of(
        (buf, hit) -> {
            buf.writeVarInt(hit.dummy);
            buf.writeFloat(hit.amount);
            buf.writeEnum(hit.kind);
            buf.writeBoolean(hit.crit);
            buf.writeInt(hit.attacker);
            write(buf, hit.pos);
            write(buf, hit.impact);
            write(buf, hit.push);
            buf.writeEnum(hit.weapon);
        },
        buf -> new HitPayload(buf.readVarInt(), buf.readFloat(), buf.readEnum(Kind.class), buf.readBoolean(),
            buf.readInt(), read(buf), read(buf), read(buf), buf.readEnum(Weapon.class)));

    private static void write(FriendlyByteBuf buf, Vec3 v) {
        buf.writeDouble(v.x);
        buf.writeDouble(v.y);
        buf.writeDouble(v.z);
    }

    private static Vec3 read(FriendlyByteBuf buf) {
        return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    @Override
    public Type<HitPayload> type() {
        return TYPE;
    }
}
