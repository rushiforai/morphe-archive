package tw.maps;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import tw.maps.Points.Point;
import tw.maps.SpeedCameraData.Camera;

/**
 * Brings the points up to a national list downloaded later than the one in them. Only the rows that differ count: a
 * row that is new becomes a camera, one that is gone takes its camera along, and one of which only the limit or the
 * address has changed keeps the point it was, with the direction and the position known better than the list has them.
 */
final class NationalList {
    private static final double SAME_PLACE_M = 300;

    private NationalList() {}

    /** Throws IllegalArgumentException when [csv] is not such a list. Returns [base] when nothing in it differs. */
    static Points on(Points base, byte[] csv) {
        List<String[]> table = SpeedCameraData.csv(SpeedCameraData.decode(csv));
        if (table.isEmpty()) throw new IllegalArgumentException("empty file");
        String[] header = table.get(0);
        List<String> names = new ArrayList<>();
        for (String name : header) names.add(name.trim());
        int[] where = columns(names, "Longitude", "Latitude", "direct"), rest = columns(names, "limit", "Address");
        int most = 0;
        for (int i : where) most = Math.max(most, i);
        for (int i : rest) most = Math.max(most, i);

        Set<String> known = new HashSet<>(), listed = new HashSet<>(), quiet = new HashSet<>(base.quiet);
        for (Point p : base.later) for (int i = 1; i < p.rows.size(); i += 2) quiet.add(p.rows.get(i));
        for (Point p : base.points) for (int i = 0; i < p.rows.size(); i += 2) known.add(p.rows.get(i));
        // The rows not known, by where they are.
        Map<String, List<String[]>> fresh = new HashMap<>();
        int differing = 0;
        for (int i = 1; i < table.size(); i++) {
            String[] row = table.get(i);
            if (row.length <= most || row[where[0]].trim().equals("經度")) continue;
            String at = text(row, where), all = key(at + "|" + text(row, rest));
            if (!listed.add(all) || known.contains(all) || quiet.contains(key(at))) continue;
            fresh.computeIfAbsent(key(at), k -> new ArrayList<>()).add(row);
            differing++;
        }
        boolean gone = false;
        for (String row : known) gone |= !listed.contains(row);
        if (differing == 0 && !gone) return base;

        List<Point> points = new ArrayList<>();
        Set<String[]> placed = new HashSet<>();
        boolean zones = false;
        for (Point p : base.points) {
            boolean still = p.rows.isEmpty();
            for (int i = 0; i < p.rows.size(); i += 2) still |= listed.contains(p.rows.get(i));
            List<Camera> national = p.cameras(false), left = p.cameras(true);
            if (still || national.isEmpty()) {
                points.add(p);
                continue;
            }
            // A zone is reckoned anew below, unless a local list has it as well.
            for (int i = 1; i < p.rows.size() && p.zone == null && national.size() == 1; i += 2) {
                for (String[] row : fresh.getOrDefault(p.rows.get(i), Collections.emptyList())) {
                    Camera now = like(national.get(0), read(header, row));
                    if (now == null) continue;
                    placed.add(row);
                    national = Collections.emptyList();
                    left.add(now);
                    break;
                }
            }
            if (!left.isEmpty()) points.add(new Point(left, p.zone, p.rows));
        }
        for (List<String[]> rows : fresh.values()) {
            for (String[] row : rows) {
                if (placed.contains(row)) continue;
                for (Camera c : read(header, row)) {
                    points.add(new Point(Collections.singletonList(c), null, Collections.emptyList()));
                    zones |= c.type == SpeedCameraData.Type.ZONE;
                }
            }
        }
        if (zones) addZones(points, csv);
        return new Points(points, base.later, base.quiet, base.made, base.hash, base.listAt, base.from + " with the newer national list, " + differing + " rows new or changed");
    }

    /** What the row is now if it is still this camera: all of the row, but the place and the direction it had. */
    private static Camera like(Camera was, List<Camera> now) {
        for (Camera c : now) {
            // A row with a limit for each way is two.
            if (c.type != was.type || now.size() > 1 && c.heading != was.heading) continue;
            return new Camera(was.id, false, true, was.county, was.reported, was.lat, was.lng, was.heading, was.width, c.limit,
                    c.limit == was.limit ? was.slow : 0, c.road, c.level, c.kinds);
        }
        return null;
    }

    private static List<Camera> read(String[] header, String[] row) { return SpeedCameraData.parse(Arrays.asList(header, row)).cameras; }

    /** The zones of rows that are new, by the national list alone, where there is none yet. */
    private static void addZones(List<Point> points, byte[] csv) {
        List<Point> zones = new ArrayList<>();
        for (SpeedZone z : SpeedZones.parse(csv, null).zones) {
            boolean covers = false, there = false;
            for (Point p : points) {
                covers |= p.zone == null && p.rows.isEmpty() && p.cameras.size() == 1 && z.covers(p.cameras.get(0));
                there |= p.zone != null && Math.abs(((p.zone.heading - z.heading) % 360 + 540) % 360 - 180) < 90
                        && (near(z.lat, z.lng, p.zone.lat, p.zone.lng) || near(z.lat, z.lng, p.zone.farLat, p.zone.farLng));
            }
            if (covers && !there) zones.add(new Point(Collections.emptyList(), z, Collections.emptyList()));
        }
        points.addAll(zones);
    }

    private static boolean near(double lat, double lng, double toLat, double toLng) {
        return SpeedZones.metres(new double[] {lat, lng}, new double[] {toLat, toLng}) <= SAME_PLACE_M;
    }

    private static int[] columns(List<String> names, String... wanted) {
        int[] at = new int[wanted.length];
        for (int i = 0; i < at.length; i++) {
            at[i] = names.indexOf(wanted[i]);
            if (at[i] < 0) throw new IllegalArgumentException("unexpected columns");
        }
        return at;
    }

    private static String text(String[] row, int[] columns) {
        String[] cells = new String[columns.length];
        for (int i = 0; i < cells.length; i++) cells[i] = trim(row[columns[i]]);
        return String.join("|", cells);
    }

    /** Of the wide spaces as well, as Python does. */
    private static String trim(String s) {
        int from = 0, to = s.length();
        while (from < to && space(s.charAt(from))) from++;
        while (to > from && space(s.charAt(to - 1))) to--;
        return s.substring(from, to);
    }

    private static boolean space(char c) { return Character.isWhitespace(c) || Character.isSpaceChar(c); }

    /** As phone.py makes them. */
    private static String key(String text) { return Points.hash(text.getBytes(StandardCharsets.UTF_8)).substring(0, 10); }
}
