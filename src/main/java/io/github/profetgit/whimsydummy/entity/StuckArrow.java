package io.github.profetgit.whimsydummy.entity;

import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
//? if >=1.21 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?}
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.phys.Vec3;

/**
 * One arrow stuck in a dummy. {@code point} and {@code dir} describe the line it flew along, relative to the dummy's
 * feet and turned with its yaw, so every client puts it on its own model.
 */
public record StuckArrow(Vec3 point, Vec3 dir, Kind kind) {
    public enum Kind { PLAIN, TIPPED, SPECTRAL }

    private static void encode(FriendlyByteBuf buf, StuckArrow arrow) {
        write(buf, arrow.point);
        write(buf, arrow.dir);
        buf.writeEnum(arrow.kind);
    }

    private static StuckArrow decode(FriendlyByteBuf buf) {
        return new StuckArrow(read(buf), read(buf), buf.readEnum(Kind.class));
    }

//? if >=1.21 {
    private static final StreamCodec<RegistryFriendlyByteBuf, StuckArrow> CODEC =
        StreamCodec.of((buf, arrow) -> encode(buf, arrow), buf -> decode(buf));

    public static final EntityDataSerializer<List<StuckArrow>> SERIALIZER =
        EntityDataSerializer.forValueType(CODEC.apply(ByteBufCodecs.list()));
//?} else {
/*    public static final EntityDataSerializer<List<StuckArrow>> SERIALIZER = EntityDataSerializer.simple(
        (buf, arrows) -> buf.writeCollection(arrows, StuckArrow::encode), buf -> buf.readList(StuckArrow::decode));
*///?}

    private static void write(FriendlyByteBuf buf, Vec3 v) {
        buf.writeFloat((float) v.x);
        buf.writeFloat((float) v.y);
        buf.writeFloat((float) v.z);
    }

    private static Vec3 read(FriendlyByteBuf buf) {
        return new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
    }

//? if <26.1 {
/*    public static void register() {
        net.minecraft.network.syncher.EntityDataSerializers.registerSerializer(SERIALIZER);
    }
*///?}
}
