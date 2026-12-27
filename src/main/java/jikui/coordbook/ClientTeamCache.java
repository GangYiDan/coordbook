package jikui.coordbook;

import jikui.coordbook.net.TeamWaypoint;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Client-side mirror of the board the server sends, kept on disk so the list survives a restart. */
public final class ClientTeamCache {

    private static final String FILE = "coordbook-team-cache.txt";
    private static List<TeamWaypoint> points = new ArrayList<>();

    private ClientTeamCache() {
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE);
    }

    public static List<TeamWaypoint> get() {
        return points;
    }

    public static void replace(String blob) {
        points = TeamWaypoint.decodeAll(blob);
        StringBuilder sb = new StringBuilder();
        for (TeamWaypoint w : points) {
            sb.append(w.encode()).append('\n');
        }
        try {
            Files.createDirectories(path().getParent());
            Files.writeString(path(), sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("[coordbook] team cache write failed: " + e);
        }
    }

    public static void loadFromDisk() {
        Path p = path();
        if (!Files.exists(p)) {
            return;
        }
        try {
            StringBuilder sb = new StringBuilder();
            for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                sb.append(line).append('\n');
            }
            points = TeamWaypoint.decodeAll(sb.toString());
        } catch (IOException e) {
            System.out.println("[coordbook] team cache read failed: " + e);
        }
    }
}
