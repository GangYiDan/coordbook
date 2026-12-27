package jikui.coordbook.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server to client: the whole team waypoint board. */
public record TeamSyncPayload(String blob) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TeamSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.parse("coordbook:team_sync"));

    public static final StreamCodec<FriendlyByteBuf, TeamSyncPayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeUtf(payload.blob(), 1_000_000),
            buf -> new TeamSyncPayload(buf.readUtf(1_000_000)));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
