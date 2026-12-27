package jikui.coordbook.net;

import java.util.ArrayList;
import java.util.List;

/** One shared waypoint plus the tiny wire format used by both payloads. */
public record TeamWaypoint(String owner, String name, String dimension, double x, double y, double z) {

    private static final String FIELD = "\u001f";
    private static final String ROW = "\n";

    public String shortDimension() {
        String d = dimension == null ? "" : dimension;
        int slash = d.lastIndexOf('/');
        return slash >= 0 ? d.substring(slash + 1) : d;
    }

    public String pretty() {
        return String.format("%s %.1f %.1f %.1f", shortDimension(), x, y, z);
    }

    public String encode() {
        return clean(owner) + FIELD + clean(name) + FIELD + clean(dimension) + FIELD
                + x + FIELD + y + FIELD + z;
    }

    public static TeamWaypoint decode(String line) {
        String[] p = line.split(FIELD, -1);
        if (p.length < 6) {
            return null;
        }
        try {
            return new TeamWaypoint(p[0], p[1], p[2],
                    Double.parseDouble(p[3]), Double.parseDouble(p[4]), Double.parseDouble(p[5]));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String encodeAll(List<TeamWaypoint> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(ROW);
            }
            sb.append(list.get(i).encode());
        }
        return sb.toString();
    }

    public static List<TeamWaypoint> decodeAll(String blob) {
        List<TeamWaypoint> out = new ArrayList<>();
        if (blob == null || blob.isEmpty()) {
            return out;
        }
        for (String row : blob.split(ROW)) {
            TeamWaypoint w = decode(row);
            if (w != null) {
                out.add(w);
            }
        }
        return out;
    }

    /** Keeps the separators out of user text so the wire format cannot be broken. */
    private static String clean(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\u001f", " ").replace("\n", " ");
    }
}
