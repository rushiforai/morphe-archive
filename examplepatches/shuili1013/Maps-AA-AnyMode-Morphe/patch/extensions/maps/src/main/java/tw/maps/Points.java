package tw.maps;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

import tw.maps.SpeedCameraData.Camera;

/**
 * The points of traffic enforcement as Pamogug has them, one file made by patch/tools/camera_points/phone.py and
 * described in FORMAT.md there. Never changed once read, so any thread may use it.
 *
 * The format only ever grows: fields not known here are passed over, and so is a single point that is of an unknown
 * kind or cannot be read. Only a file of another format, or of a version that means something else, is refused.
 */
final class Points {
    private static final String FORMAT = "tw-enforcement-points";
    private static final int VERSION = 1;
    static final int MAX_BYTES = 4_000_000;
    private static final int MAX_TEXT = 24_000_000, MIN_POINTS = 1000, MAX_POINTS = 50_000;
    private static final double MAX_BROKEN_SHARE = 0.05;
    private static final String NATIONAL = "7320";
    /** The layers read here: what the agencies published, and what users reported. */
    static final String OFFICIAL = "official", COMMUNITY = "community";
    /** Those that are announced. Whatever else a point may be one day, "pending" above all, it is not by itself. */
    private static final Set<String> ANNOUNCED = new HashSet<>(Arrays.asList("official", "confirmed", "maybe_removed"));
    private static final Set<String> ITEMS = new HashSet<>(Arrays.asList("speed", "average", "red", "pedestrian", "wrongway",
            "lane", "turn", "ban", "box", "sidewalk", "belt", "junction"));

    private static final String MADE = "\\d{4}-\\d\\d-\\d\\dT\\d\\d:\\d\\d:\\d\\dZ";
    private static final Pattern MADE_FIRST = Pattern.compile("\"made\":\"(" + MADE + ")\"");

    /** One point: in the national list, in a local one or in both, each of which has a switch of its own. */
    static final class Point {
        /** One for each list it is in; of a zone, every device along it. */
        final List<Camera> cameras;
        /** Or null, also for a zone of which too little is known. */
        final SpeedZone zone;
        /** What it is in the national list, in turns: a row by all of it, and by position and direction alone. */
        final List<String> rows;
        /** When it begins to enforce; 0 for long ago, NEVER while it is out of use. */
        final long since;

        Point(List<Camera> cameras, SpeedZone zone, List<String> rows) { this(cameras, zone, rows, 0); }

        Point(List<Camera> cameras, SpeedZone zone, List<String> rows, long since) {
            this.since = since;
            this.cameras = cameras; this.zone = zone; this.rows = rows;
        }

        /** Those of the local lists, or of the national one. */
        List<Camera> cameras(boolean local) {
            List<Camera> out = new ArrayList<>(1);
            for (Camera c : cameras) if (c.local == local) out.add(c);
            return out;
        }
    }

    private static final long NEVER = Long.MAX_VALUE;

    final List<Point> points;
    /** Those that do not enforce yet, and are left out of all below until [on] their day. */
    final List<Point> later;
    final SpeedCameraData cameras, tech;
    final SpeedZones zones;
    /** When the file was made, as in "2026-12-27T01:02:03Z", so that the later one is the greater; "" if unknown. */
    final String made;
    /** SHA-256 of the file. */
    final String hash;
    /** Rows of the national list not to be taken for new ones, as they are not announced: by position and direction. */
    final Set<String> quiet;
    /** When the national list in it was downloaded, or 0. */
    final long listAt;
    /** For the log: where it came from. */
    final String from;

    Points(List<Point> points, List<Point> later, Set<String> quiet, String made, String hash, long listAt, String from) {
        this.points = Collections.unmodifiableList(points);
        this.later = Collections.unmodifiableList(later); this.quiet = quiet; this.made = made; this.hash = hash; this.listAt = listAt; this.from = from;
        List<Camera> national = new ArrayList<>(), local = new ArrayList<>();
        List<SpeedZone> zones = new ArrayList<>();
        Set<String> devices = new HashSet<>();
        for (Point p : points) {
            for (Camera c : p.cameras) {
                // One device may be of a zone for each way.
                if (c.type == SpeedCameraData.Type.ZONE && !devices.add(c.local + " " + c.lat + " " + c.lng + " " + c.heading)) continue;
                (c.local ? local : national).add(c);
            }
            if (p.zone != null) zones.add(p.zone);
        }
        cameras = new SpeedCameraData(national, national.size(), 0);
        tech = new SpeedCameraData(local, local.size(), 0);
        this.zones = new SpeedZones(zones);
    }

    /** These and those of another layer. What tells one file from the next stays that of this one. */
    Points with(Points other) {
        if (other == null || other.points.isEmpty() && other.later.isEmpty()) return this;
        List<Point> points = new ArrayList<>(this.points), later = new ArrayList<>(this.later);
        points.addAll(other.points);
        later.addAll(other.later);
        return new Points(points, later, quiet, made, hash, listAt, from);
    }

    /** Those that only users reported. */
    private int reported() {
        int n = 0;
        for (Point p : points) if (!p.cameras.isEmpty() && !p.cameras.get(0).national && !p.cameras.get(0).county) n++;
        return n;
    }

    /** These with what begins by [now], or the same if nothing does. */
    Points on(long now) {
        List<Point> points = new ArrayList<>(this.points), later = new ArrayList<>();
        for (Point p : this.later) (p.since <= now ? points : later).add(p);
        return later.size() == this.later.size() ? this : new Points(points, later, quiet, made, hash, listAt, from);
    }

    @Override public String toString() {
        return from + ", made " + made + ": " + points.size() + " points, " + cameras.cameras.size() + " in the national list, "
                + tech.cameras.size() + " in local ones, " + zones.zones.size() + " zones, " + reported() + " reported by users, " + later.size() + " not in use yet";
    }

    // ---- reading -------------------------------------------------------------------------

    /** Throws whenever the file is not to be used: cut off, damaged, of an unknown version, or too little in it. */
    static Points read(byte[] file, String from) throws IOException { return read(file, from, System.currentTimeMillis()); }

    static Points read(byte[] file, String from, long now) throws IOException { return read(file, from, OFFICIAL, now); }

    /** The file of one layer. */
    static Points read(byte[] file, String from, String layer, long now) throws IOException {
        boolean official = layer.equals(OFFICIAL);
        if (file.length > MAX_BYTES) throw new IOException("too large");
        String text;
        try (InputStream in = new GZIPInputStream(new ByteArrayInputStream(file))) {
            text = new String(bytes(in, MAX_TEXT), StandardCharsets.UTF_8);
        }
        try {
            JSONObject o = new JSONObject(text);
            if (!FORMAT.equals(o.optString("format")) || o.optInt("version") != VERSION) {
                throw new IOException("version " + o.optString("version") + " of " + o.optString("format"));
            }
            if (!layer.equals(o.optString("layer", OFFICIAL))) throw new IOException("the layer " + o.optString("layer") + ", not " + layer);
            JSONArray all = o.getJSONArray("points");
            if (all.length() > MAX_POINTS) throw new IOException(all.length() + " points");
            List<Point> points = new ArrayList<>(all.length()), later = new ArrayList<>();
            Set<String> quiet = new HashSet<>();
            int broken = 0;
            for (int i = 0; i < all.length(); i++) {
                try {
                    Point p = point(all.getJSONObject(i), !official);
                    if (p != null) (p.since <= now ? points : later).add(p);
                    else for (String[] row : rows(all.getJSONObject(i).optJSONArray("rows"))) quiet.add(row[1]);
                } catch (JSONException | RuntimeException e) {
                    broken++;
                }
            }
            // Of reports there may be few, or none.
            if (official ? points.size() < MIN_POINTS || broken > all.length() * MAX_BROKEN_SHARE : broken > 0 && points.isEmpty() && later.isEmpty()) {
                throw new IOException(points.size() + " points, " + broken + " broken");
            }
            JSONObject sources = o.optJSONObject("sources"), list = sources == null ? null : sources.optJSONObject(NATIONAL);
            // At another place than they say, and nobody knows where.
            for (String[] row : rows(o.optJSONArray("unplaced"))) quiet.add(row[1]);
            String made = o.optString("made");
            return new Points(points, later, quiet, made.matches(MADE) ? made : "", hash(file),
                    list == null ? 0 : day(list.optString("fetched")), from);
        } catch (JSONException | StackOverflowError e) {
            throw new IOException("not readable: " + e.getClass().getSimpleName());
        }
    }

    /** Null for one that is not to be announced, or of a kind not known. */
    private static Point point(JSONObject p, boolean community) throws JSONException {
        String kind = p.getString("kind"), id = p.getString("id");
        boolean zone = kind.equals("zone"), speed = kind.equals("speed");
        if (!zone && !speed && !kind.equals("enforcement")) return null;
        if (!ANNOUNCED.contains(p.optString("status", "official"))) return null;
        if (id.isEmpty()) throw new JSONException("id");
        double[] at = {p.getDouble("lat"), p.getDouble("lng")};
        int limit = SpeedCameraData.limit(p.optDouble("limit"));
        JSONObject dir = p.optJSONObject("dir"), road = p.optJSONObject("road"), lists = p.optJSONObject("lists"), z = p.optJSONObject("zone");
        String name = road == null ? "" : road.optString("name");
        CameraRoad level = SpeedCameraData.level(p.optString("address"));
        String own = zone ? "average" : speed ? "speed" : "junction";

        // A county's own announcement may be behind what the national list says there, or be all there is.
        boolean county = p.optBoolean("county"), reported = community || p.optBoolean("reported");
        // Not that of a car or a lorry: the slow lane's, which is always below the other.
        int slow = SpeedCameraData.limit(p.optDouble("limit_slow"));
        if (slow >= limit) slow = 0;

        List<Camera> cameras = new ArrayList<>(2);
        JSONArray poles = z == null ? null : z.optJSONArray("poles");
        for (int i = 0; zone && poles != null && i < poles.length(); i++) {
            JSONObject pole = poles.getJSONObject(i);
            boolean local = !"npa".equals(pole.optString("list"));
            cameras.add(camera(id + (local ? "/local" : "") + "/" + i, local, !local, local || county, reported, new double[] {pole.getDouble("lat"), pole.getDouble("lng")}, pole,
                    SpeedCameraData.limit(pole.optDouble("limit")), 0, pole.optString("road"), SpeedCameraData.level(pole.optString("address")), items(pole, own)));
        }
        for (String list : new String[] {"npa", "local"}) {
            JSONObject in = lists == null ? null : lists.optJSONObject(list);
            if (in == null || poles != null && zone) continue;
            boolean local = list.equals("local");
            cameras.add(camera(id + (local ? "/local" : ""), local, !local, local || county, reported, at, in.has("to") ? in : one(dir), limit, slow, name, level,
                    items(in, local ? own : zone ? "average" : "speed")));
        }
        if (cameras.isEmpty()) {
            // Of neither list, as what only users reported: it goes with those it is like.
            boolean local = !zone && !speed;
            cameras.add(camera(id + (local ? "/local" : ""), local, !community && !local && !county, !community && (local || county), reported, at, one(dir), limit, slow, name, level, items(p, own)));
        }
        List<String> rows = new ArrayList<>();
        for (String[] row : rows(p.optJSONArray("rows"))) Collections.addAll(rows, row);
        return new Point(cameras, zone ? zone(z, id, heading(one(dir)), limit, cameras) : null, rows, since(p.optJSONObject("active")));
    }

    /** What cannot be read counts as in use: too early is better than not at all. */
    private static long since(JSONObject active) {
        if (active == null) return 0;
        return active.optBoolean("suspended") ? NEVER : day(active.optString("from"));
    }

    private static List<String[]> rows(JSONArray keys) {
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; keys != null && i < keys.length(); i++) {
            JSONArray row = keys.optJSONArray(i);
            if (row != null && row.length() >= 2) rows.add(new String[] {row.optString(0), row.optString(1)});
        }
        return rows;
    }

    /** The direction if it is a single one. Of both ways, and of one that is not known, all are warned. */
    private static JSONObject one(JSONObject dir) { return dir != null && "one".equals(dir.optString("way")) ? dir : null; }

    private static int heading(JSONObject dir) throws JSONException {
        JSONArray to = dir == null ? null : dir.optJSONArray("to");
        if (to == null || to.length() == 0) return -1;
        int heading = (int) Math.round(to.getDouble(0));
        if (heading < 0 || heading > 360) throw new JSONException("heading");
        return heading % 360;
    }

    private static Camera camera(String id, boolean local, boolean national, boolean county, boolean reported, double[] at, JSONObject dir, int limit, int slow,
                                 String road, CameraRoad level, List<String> items) throws JSONException {
        if (!SpeedCameraData.inTaiwan(at[0], at[1])) throw new JSONException("position");
        int heading = heading(dir), width = heading < 0 ? 0 : Math.max(30, Math.min(180, dir.optInt("width", 90)));
        return new Camera(id, local, national, county, reported, at[0], at[1], heading, width, limit, slow, road, level, items);
    }

    /** The words known here, and [own], which its kind stands for, whatever they are. */
    private static List<String> items(JSONObject of, String own) {
        JSONArray from = of.optJSONArray("items");
        List<String> out = new ArrayList<>();
        for (int i = 0; from != null && i < from.length(); i++) {
            String item = from.optString(i);
            if (ITEMS.contains(item) && !out.contains(item)) out.add(item);
        }
        if (out.isEmpty() || !own.equals("junction") && !out.contains(own)) out.add(0, own);
        return out;
    }

    private static SpeedZone zone(JSONObject z, String id, int heading, int limit, List<Camera> cameras) throws JSONException {
        JSONArray known = z == null ? null : z.optJSONArray("known");
        if (known == null || known.length() == 0 || heading < 0) return null;
        double[] here = position(known.getJSONArray(0)), far = null;
        double at = known.getJSONArray(0).getDouble(2), length = z.optDouble("length"), farAt = Double.NaN;
        if (known.length() > 1) {
            far = position(known.getJSONArray(1));
            farAt = known.getJSONArray(1).getDouble(2);
        } else if (Double.isNaN(length) && z.optJSONArray("end") != null) {
            // Both ends, and nobody knows how far apart: the route tells.
            far = position(z.getJSONArray("end"));
        }
        if (Double.isNaN(length) && far == null || length <= 0 || length > 50_000) return null;
        List<double[]> spots = new ArrayList<>();
        spots.add(here);
        for (Camera c : cameras) spots.add(new double[] {c.lat, c.lng});
        return new SpeedZone(id, z.optString("road"), length, limit, heading, here, at, far, farAt, z.optBoolean("ends_checked"), spots);
    }

    private static double[] position(JSONArray a) throws JSONException {
        double[] p = {a.getDouble(0), a.getDouble(1)};
        if (!SpeedCameraData.inTaiwan(p[0], p[1])) throw new JSONException("position");
        return p;
    }

    // ---- helpers -------------------------------------------------------------------------

    /** When a file was made, from its first few letters: the same as [made] of all of it, or "". */
    static String made(byte[] file) {
        try (InputStream in = new GZIPInputStream(new ByteArrayInputStream(file))) {
            byte[] first = new byte[512];
            int n = 0;
            for (int more; n < first.length && (more = in.read(first, n, first.length - n)) > 0; ) n += more;
            Matcher m = MADE_FIRST.matcher(new String(first, 0, n, StandardCharsets.UTF_8));
            return m.find() ? m.group(1) : "";
        } catch (IOException e) {
            return "";
        }
    }

    /** The start of a day in Taiwan, as in "2026-12-27", or 0. */
    static long day(String date) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
            format.setTimeZone(TimeZone.getTimeZone("Asia/Taipei"));
            return format.parse(date).getTime();
        } catch (ParseException e) {
            return 0;
        }
    }

    static byte[] bytes(InputStream in, int most) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[16384];
        for (int n; (n = in.read(buffer)) > 0; ) {
            out.write(buffer, 0, n);
            if (out.size() > most) throw new IOException("too large");
        }
        return out.toByteArray();
    }

    static String hash(byte[] of) {
        try {
            StringBuilder hex = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(of)) hex.append(Character.forDigit(b >> 4 & 15, 16)).append(Character.forDigit(b & 15, 16));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);  // every Android has it
        }
    }
}
