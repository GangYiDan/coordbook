package jikui.coordbook;

import jikui.coordbook.net.SharePayload;
import jikui.coordbook.net.TeamSyncPayload;
import jikui.coordbook.net.TeamWaypoint;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Server side of the team board: keeps the list, hands it to everyone, saves it next to the server jar.
 * The client only ever sends its own position; the server decides what becomes a waypoint.
 */
public class CoordBookServer implements ModInitializer {

    private static final int MAX_POINTS = 500;
    private static final String FILE = "coordbook-team.txt";

    private final List<TeamWaypoint> points = new ArrayList<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(SharePayload.TYPE, SharePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TeamSyncPayload.TYPE, TeamSyncPayload.CODEC);

        load();

        ServerPlayNetworking.registerGlobalReceiver(SharePayload.TYPE, (payload, context) -> {
            MinecraftServer server = context.server();
            ServerPlayer player = context.player();
            server.execute(() -> handleShare(server, player, payload.blob()));
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                server.execute(() -> ServerPlayNetworking.send(handler.player, snapshot())));
    }

    private void handleShare(MinecraftServer server, ServerPlayer player, String blob) {
        TeamWaypoint incoming = TeamWaypoint.decode(blob);
        if (incoming == null) {
            return;
        }
        if (!Double.isFinite(incoming.x()) || !Double.isFinite(incoming.y()) || !Double.isFinite(incoming.z())) {
            return;
        }
        String name = clamp(incoming.name().isBlank() ? "waypoint" : incoming.name(), 32);

        // Same spot + same owner replaces the old entry, so re-sharing updates the name instead of piling up.
        points.removeIf(w -> w.owner().equals(player.getGameProfile().name())
                && Math.abs(w.x() - incoming.x()) < 1.0
                && Math.abs(w.y() - incoming.y()) < 1.0
                && Math.abs(w.z() - incoming.z()) < 1.0
                && w.dimension().equals(incoming.dimension()));

        points.add(new TeamWaypoint(player.getGameProfile().name(), name, incoming.dimension(),
                incoming.x(), incoming.y(), incoming.z()));
        while (points.size() > MAX_POINTS) {
            points.remove(0);
        }
        save();

        broadcast(server);
        server.getPlayerList().broadcastSystemMessage(
                Component.literal("\u00a7b[路点] \u00a7f" + player.getGameProfile().name()
                        + " 分享了「" + name + "」 " + incoming.pretty()), false);
    }

    private void broadcast(MinecraftServer server) {
        TeamSyncPayload packet = snapshot();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(p, packet);
        }
    }

    private TeamSyncPayload snapshot() {
        return new TeamSyncPayload(TeamWaypoint.encodeAll(points));
    }

    private static String clamp(String s, int max) {
        String t = s.trim();
        return t.length() <= max ? t : t.substring(0, max);
    }

    private Path path() {
        return FabricLoader.getInstance().getGameDir().resolve(FILE);
    }

    private void load() {
        Path p = path();
        if (!Files.exists(p)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                TeamWaypoint w = TeamWaypoint.decode(line.trim());
                if (w != null) {
                    points.add(w);
                }
            }
        } catch (IOException e) {
            System.out.println("[coordbook] team board read failed: " + e);
        }
    }

    private void save() {
        StringBuilder sb = new StringBuilder();
        for (TeamWaypoint w : points) {
            sb.append(w.encode()).append('\n');
        }
        try {
            Files.writeString(path(), sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("[coordbook] team board write failed: " + e);
        }
    }
}
