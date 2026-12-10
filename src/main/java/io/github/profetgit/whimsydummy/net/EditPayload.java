package io.github.profetgit.whimsydummy.net;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** One change from the editor screen, player to server. */
public record EditPayload(int dummy, Field field, int value) implements CustomPacketPayload {
    public enum Field { EYES, STYLE, GRIP, NUMBERS, TALLY, PICK_UP, MONSTER }

    public static final Type<EditPayload> TYPE = new Type<>(WhimsyDummy.id("edit"));

    public static final StreamCodec<FriendlyByteBuf, EditPayload> CODEC = StreamCodec.of(
        (buf, edit) -> {
            buf.writeVarInt(edit.dummy);
            buf.writeEnum(edit.field);
            buf.writeInt(edit.value);
        },
        buf -> new EditPayload(buf.readVarInt(), buf.readEnum(Field.class), buf.readInt()));

    @Override
    public Type<EditPayload> type() {
        return TYPE;
    }
}
