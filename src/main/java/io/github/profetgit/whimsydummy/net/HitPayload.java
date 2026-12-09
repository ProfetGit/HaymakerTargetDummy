package io.github.profetgit.whimsydummy.net;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

/** One hit on a dummy, server to every player tracking it. {@code attacker} is -1 when nobody dealt it. */
public record HitPayload(int dummy, float amount, Kind kind, boolean crit, int attacker, Vec3 pos)
    implements CustomPacketPayload {
    public enum Kind { HIT, PROJECTILE, FIRE, MAGIC, EXPLOSION, OTHER }

    public static final Type<HitPayload> TYPE = new Type<>(WhimsyDummy.id("hit"));

    public static final StreamCodec<FriendlyByteBuf, HitPayload> CODEC = StreamCodec.of(
        (buf, hit) -> {
            buf.writeVarInt(hit.dummy);
            buf.writeFloat(hit.amount);
            buf.writeEnum(hit.kind);
            buf.writeBoolean(hit.crit);
            buf.writeInt(hit.attacker);
            buf.writeDouble(hit.pos.x);
            buf.writeDouble(hit.pos.y);
            buf.writeDouble(hit.pos.z);
        },
        buf -> new HitPayload(buf.readVarInt(), buf.readFloat(), buf.readEnum(Kind.class), buf.readBoolean(),
            buf.readInt(), new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble())));

    @Override
    public Type<HitPayload> type() {
        return TYPE;
    }
}
