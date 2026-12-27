package jikui.coordbook;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Plain-text storage: one bookmark per line, pipe-separated, hand-editable. */
public final class BookmarkStore {

    /** Saved position. Name may be empty, in which case the UI shows the index instead. */
    public record Entry(String dimension, double x, double y, double z, float yaw, String name) {

        public String copyText() {
            return String.format("%s %.1f %.1f %.1f", shortDimension(), x, y, z);
        }

        /** Drops the "minecraft:" prefix and the "dimension_type/" path noise. */
        public String shortDimension() {
            String d = dimension;
            int slash = d.lastIndexOf('/');
            if (slash >= 0) {
                d = d.substring(slash + 1);
            }
            return d;
        }
    }

    private static final String FILE = "coordinatebook.txt";

    private BookmarkStore() {
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE);
    }

    public static List<Entry> load() {
        List<Entry> out = new ArrayList<>();
        Path p = path();
        if (!Files.exists(p)) {
            return out;
        }
        try {
            for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 5) {
                    continue;
                }
                try {
                    out.add(new Entry(parts[0],
                            Double.parseDouble(parts[1]),
                            Double.parseDouble(parts[2]),
                            Double.parseDouble(parts[3]),
                            Float.parseFloat(parts[4]),
                            parts.length > 5 ? parts[5] : ""));
                } catch (NumberFormatException ignored) {
                    // Skip a corrupted line instead of losing the whole file.
                }
            }
        } catch (IOException e) {
            System.out.println("[coordbook] read failed: " + e);
        }
        return out;
    }

    public static void save(List<Entry> entries) {
        StringBuilder sb = new StringBuilder();
        sb.append("# dimension|x|y|z|yaw|name\n");
        for (Entry e : entries) {
            sb.append(e.dimension()).append('|')
                    .append(e.x()).append('|')
                    .append(e.y()).append('|')
                    .append(e.z()).append('|')
                    .append(e.yaw()).append('|')
                    .append(e.name() == null ? "" : e.name().replace('|', '/'))
                    .append('\n');
        }
        try {
            Files.createDirectories(path().getParent());
            Files.writeString(path(), sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("[coordbook] write failed: " + e);
        }
    }
}
