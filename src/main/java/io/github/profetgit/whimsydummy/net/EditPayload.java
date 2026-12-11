package io.github.profetgit.whimsydummy.net;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import net.minecraft.network.FriendlyByteBuf;
//? if >=1.21 {
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

/** One change from the editor screen, player to server. */
//? if >=1.21 {
public record EditPayload(int dummy, Field field, int value) implements CustomPacketPayload {
//?} else {
/*public record EditPayload(int dummy, Field field, int value) {
*///?}
    public enum Field { EYES, STYLE, GRIP, NUMBERS, TALLY, PICK_UP, MONSTER }

//? if >=1.21 {
    public static final Type<EditPayload> TYPE = new Type<>(WhimsyDummy.id("edit"));
//?} else {
/*    public static final net.minecraft.resources.Identifier ID = WhimsyDummy.id("edit");
*///?}

//? if >=1.21 {
    public static final StreamCodec<FriendlyByteBuf, EditPayload> CODEC = StreamCodec.of(EditPayload::encode, EditPayload::decode);
//?}

    public static void encode(FriendlyByteBuf buf, EditPayload edit) {
        buf.writeVarInt(edit.dummy);
        buf.writeEnum(edit.field);
        buf.writeInt(edit.value);
    }

    public static EditPayload decode(FriendlyByteBuf buf) {
        return new EditPayload(buf.readVarInt(), buf.readEnum(Field.class), buf.readInt());
    }

//? if >=1.21 {
    @Override
    public Type<EditPayload> type() {
        return TYPE;
    }
//?}
}
