package jikui.coordbook.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client to server: "put my current spot on the team board". */
public record SharePayload(String blob) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SharePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.parse("coordbook:share"));

    public static final StreamCodec<FriendlyByteBuf, SharePayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeUtf(payload.blob(), 4096),
            buf -> new SharePayload(buf.readUtf(4096)));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
