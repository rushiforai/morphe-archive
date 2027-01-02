package org.ungoogled.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Radarbot's and Lufop's cameras for Google Maps, next to Blitzer.de's: the same lists as in our Waze.
 *
 * The one door is {@link #addTo}: every list of cameras Maps draws or warns about goes through it. Radarbot's
 * country files and Lufop's zip are read as in Forsigh's Radars.java and in ../lufop/LufopImportActivity.java.
 * Named classes only: D8 turns lambdas into classes whose names can collide with Maps' own.
 */
final class MoreCameras {
    /** MobileCamera.origin, after Blitzer.de 0, OpenStreetMap 1 and Waze 2. */
    static final int RADARBOT = 3, LUFOP = 4;
    /** startActivityForResult() of the settings page. */
    static final int PICK_LUFOP = 7021;

    private static final String TAG = "UA";
    static String feed = "https://d2vll7dn69h3vz.cloudfront.net/radars_v3/radars_%s.db";
    private static final String KEY_RADARBOT = "more_cameras_radarbot", KEY_CHECKED = "more_cameras_checked_",
            KEY_ETAG = "more_cameras_etag_";
    private static final long CHECK_MS = 6 * 3600_000L, RETRY_MS = 2 * 60_000L;
    private static final int MAX_BYTES = 40_000_000, MAX_POINTS = 500_000, MAX_SHOWN = 1500;
    /** Two cameras closer than this are one. */
    private static final double SAME_M = 45;
    /** How far around the driver, or the middle of the map, cameras are handed to Maps (degrees of latitude). */
    private static final double REACH = 0.5;
    /** A driver heading more than this away from a camera's direction is not on its way. */
    private static final double HEADING_TOL = 60;

    /** Radarbot's type letters; a row holds the index. */
    private static final String[] TYPES = {
            "F", "S", "FT", "SC", "ME", "R", "TT", "C", "AR", "U", "IU", "TC", "PN", "CC",
            "SB", "CM", "ZC", "CP", "AS", "IP", "B", "RB", "RV", "FU",
    };

    /**
     * Rows: latitude and longitude (1e-6), limit in km/h (0 none), type, direction of travel it checks
     * (-1 all, 0..359 one way, 360..719 both ways along direction - 360).
     */
    static final Map<String, List<int[]>> RADARBOT_ROWS = new ConcurrentHashMap<>();
    static volatile List<int[]> lufopRows = Collections.emptyList();
    private static final Map<String, Long> TRIED = new ConcurrentHashMap<>();
    static volatile boolean loading, loaded, radarbotOn = true;
    static volatile int generation;

    // the last answer of addTo(), which Maps asks for several times a second
    private static List<MobileSpeedCameras.MobileCamera> lastBase, lastOut;
    private static long lastLat, lastLng;
    private static int lastGeneration = -1;
    private static long wokenAt;

    private MoreCameras() {
    }

    // --- Maps asks for its cameras ---

    /** {@code base} and, where it has none within 45 m, Radarbot's then Lufop's cameras around the point. */
    static synchronized List<MobileSpeedCameras.MobileCamera> addTo(
            List<MobileSpeedCameras.MobileCamera> base, double lat, double lng) {
        try {
            if (Double.isNaN(lat) || Double.isNaN(lng) || (lat == 0 && lng == 0)) return base;
            long at = SystemClock.elapsedRealtime();
            if (generation != lastGeneration || at - wokenAt >= 15_000 || at < wokenAt) {
                wokenAt = at;
                wake(lat, lng);
            }
            long qLat = Math.round(lat * 20), qLng = Math.round(lng * 20);
            if (base == lastBase && qLat == lastLat && qLng == lastLng && generation == lastGeneration) return lastOut;
            int now = generation;
            List<MobileSpeedCameras.MobileCamera> out = merge(base, lat, lng);
            lastBase = base;
            lastLat = qLat;
            lastLng = qLng;
            lastGeneration = now;
            lastOut = out;
            return out;
        } catch (Throwable t) { // never at the expense of the other cameras, or of Maps
            Log.w(TAG, "more cameras left out", t);
            return base;
        }
    }

    private static List<MobileSpeedCameras.MobileCamera> merge(
            List<MobileSpeedCameras.MobileCamera> base, double lat, double lng) {
        List<int[]> near = new ArrayList<>();
        if (radarbotOn) for (List<int[]> rows : RADARBOT_ROWS.values()) around(rows, lat, lng, RADARBOT, near);
        around(lufopRows, lat, lng, LUFOP, near);
        boolean paused = !NoWarnZones.none();
        if (near.isEmpty() && !paused) return base;
        Collections.sort(near, new Nearest(lat, lng));

        List<MobileSpeedCameras.MobileCamera> out = new ArrayList<>(base.size() + near.size());
        Map<Long, List<int[]>> taken = new HashMap<>();
        for (MobileSpeedCameras.MobileCamera c : base) {
            if (paused && c.origin == MobileSpeedCameras.ORIGIN_BLITZER && NoWarnZones.contains(c.lat, c.lng)) continue;
            out.add(c);
            take(taken, new int[] {e6(c.lat), e6(c.lng), 0, 0, -1});
        }
        long now = System.currentTimeMillis();
        int added = 0;
        for (int[] r : near) {
            if (added >= MAX_SHOWN) break;
            if (isTaken(taken, r)) continue;
            take(taken, r);
            out.add(camera(r, now));
            added++;
        }
        return Collections.unmodifiableList(out);
    }

    private static void around(List<int[]> rows, double lat, double lng, int origin, List<int[]> out) {
        int y = e6(lat), x = e6(lng), dy = e6(REACH), dx = e6(REACH / Math.max(0.2, Math.cos(Math.toRadians(lat))));
        for (int[] r : rows) {
            if (Math.abs(r[0] - y) <= dy && Math.abs(r[1] - x) <= dx) {
                out.add(new int[] {r[0], r[1], r[2], r[3], r[4], origin});
            }
        }
    }

    /** Radarbot's before Lufop's, then the nearest first. */
    private static final class Nearest implements Comparator<int[]> {
        private final double lat, lng, cos;

        Nearest(double lat, double lng) {
            this.lat = lat * 1e6;
            this.lng = lng * 1e6;
            this.cos = Math.cos(Math.toRadians(lat));
        }

        private double far(int[] r) {
            double north = r[0] - lat, east = (r[1] - lng) * cos;
            return north * north + east * east;
        }

        @Override
        public int compare(int[] a, int[] b) {
            return a[5] != b[5] ? Integer.compare(a[5], b[5]) : Double.compare(far(a), far(b));
        }
    }

    private static final int CELL = 2000; // 1e-6 degrees, 220 m of latitude

    private static long cell(int y, int x) {
        return ((long) y << 32) ^ (x & 0xffffffffL);
    }

    private static void take(Map<Long, List<int[]>> taken, int[] r) {
        long k = cell(Math.floorDiv(r[0], CELL), Math.floorDiv(r[1], CELL));
        List<int[]> l = taken.get(k);
        if (l == null) taken.put(k, l = new ArrayList<>(2));
        l.add(r);
    }

    private static boolean isTaken(Map<Long, List<int[]>> taken, int[] r) {
        double cos = Math.max(0.05, Math.cos(Math.toRadians(r[0] / 1e6)));
        int reach = (int) Math.ceil(SAME_M / (CELL * 0.11132 * cos));
        int y = Math.floorDiv(r[0], CELL), x = Math.floorDiv(r[1], CELL);
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -reach; dx <= reach; dx++) {
                List<int[]> l = taken.get(cell(y + dy, x + dx));
                if (l == null) continue;
                for (int[] t : l) {
                    double north = (t[0] - r[0]) * 0.11132, east = (t[1] - r[1]) * 0.11132 * cos;
                    if (north * north + east * east <= SAME_M * SAME_M && sameWay(t[4], r[4])) return true;
                }
            }
        }
        return false;
    }

    /** Two cameras at one place, one for each direction, stay two. */
    private static boolean sameWay(int a, int b) {
        return a < 0 || b < 0 || a >= 360 || b >= 360 || between(a, b) <= 90;
    }

    private static double between(double a, double b) {
        return Math.abs(((a - b) % 360 + 540) % 360 - 180);
    }

    private static MobileSpeedCameras.MobileCamera camera(int[] r, long now) {
        String type = TYPES[r[3]], limit = r[2] > 0 ? r[2] + " km/h" : "";
        int kind = type.equals("S") ? MobileSpeedCameras.KIND_MOBILE_REDLIGHT
                : type.equals("FT") ? MobileSpeedCameras.KIND_TRAILER
                : type.equals("F") || type.equals("SC") || type.equals("U") || type.equals("C") || type.equals("AR")
                || type.equals("CM") ? MobileSpeedCameras.KIND_FIXED_SPEED : MobileSpeedCameras.KIND_MOBILE_SPEED;
        // the direction and the type travel in the id: MobileCamera has no field for them
        String id = (r[5] == LUFOP ? "lufop:" : "radarbot:") + r[0] + ":" + r[1] + ":" + type + ":" + r[4];
        return new MobileSpeedCameras.MobileCamera(id, r[0] / 1e6, r[1] / 1e6, kind, limit, r[2],
                "", 3, now, now, "", r[5], now);
    }

    static boolean ours(MobileSpeedCameras.MobileCamera cam) {
        return cam.origin == RADARBOT || cam.origin == LUFOP;
    }

    private static String part(MobileSpeedCameras.MobileCamera cam, int i) {
        String[] p = cam.id.split(":");
        return i < p.length ? p[i] : "";
    }

    /** False when the camera is known to look at another direction of travel than the driver's. */
    static boolean facing(MobileSpeedCameras.MobileCamera cam, double heading) {
        if (!ours(cam) || Double.isNaN(heading)) return true;
        int way;
        try {
            way = Integer.parseInt(part(cam, 4));
        } catch (NumberFormatException e) {
            return true;
        }
        if (way < 0) return true;
        double off = between(way % 360, heading);
        return off <= HEADING_TOL || (way >= 360 && off >= 180 - HEADING_TOL);
    }

    // --- words ---

    static String text(String en, String fr) {
        return "fr".equals(Locale.getDefault().getLanguage()) ? fr : en;
    }

    static String name(MobileSpeedCameras.MobileCamera cam) {
        return cam.origin == LUFOP ? "Lufop" : "Radarbot";
    }

    /** What it is and its limit: the title of a tapped camera. */
    static String label(MobileSpeedCameras.MobileCamera cam) {
        return what(cam) + (cam.vmax.isEmpty() ? "" : " · " + cam.vmax) + " · " + name(cam);
    }

    static String distance(double metres) {
        if (metres >= 995) return String.format(Locale.getDefault(), "%.1f km", metres / 1000);
        return Math.max(0, Math.round(metres / 10) * 10) + " m";
    }

    static String what(MobileSpeedCameras.MobileCamera cam) {
        if (!ours(cam)) switch (cam.kind) {
            case MobileSpeedCameras.KIND_FIXED_SPEED: return text("Fixed speed camera", "Radar fixe");
            case MobileSpeedCameras.KIND_MOBILE_REDLIGHT: return text("Red-light camera", "Radar de feu rouge");
            case MobileSpeedCameras.KIND_MOBILE_DISTANCE: return text("Distance check", "Contrôle de distance");
            case MobileSpeedCameras.KIND_POLICE: return text("Police check", "Contrôle de police");
            case MobileSpeedCameras.KIND_TRAILER: return text("Trailer camera", "Radar remorque");
            default: return text("Mobile speed camera", "Radar mobile");
        }
        switch (part(cam, 3)) {
            case "F": return text("Fixed speed camera", "Radar fixe");
            case "S": return text("Red-light camera", "Radar de feu rouge");
            case "SC": return text("Average speed camera", "Radar tronçon");
            case "FT": return text("Temporary speed camera", "Radar temporaire");
            case "U": return text("Tunnel speed camera", "Radar de tunnel");
            case "ME": return text("Usual place of mobile cameras", "Zone de radars mobiles");
            case "PN": return text("Dangerous place", "Point dangereux");
            case "AR": return text("Restricted access camera", "Caméra d'accès réservé");
            case "CM": return text("Seat belt or phone camera", "Caméra ceinture ou téléphone");
            case "C": return text("Traffic camera", "Caméra de contrôle");
            default: return text("Possible camera", "Radar possible");
        }
    }

    // --- settings ---

    static String radarbotStatus() {
        if (!radarbotOn) return text("Off. Tap to switch on.", "Coupé. Touche pour activer.");
        if (RADARBOT_ROWS.isEmpty()) return text("No cameras yet: they come with your position. Tap to switch off.",
                "Pas encore de radars : ils arrivent avec ta position. Touche pour couper.");
        int n = 0;
        long checked = 0;
        for (Map.Entry<String, List<int[]>> e : RADARBOT_ROWS.entrySet()) {
            n += e.getValue().size();
            checked = Math.max(checked, prefs(Shapes.appContext()).getLong(KEY_CHECKED + e.getKey(), 0));
        }
        return number(n) + text(" cameras, last checked ", " radars, vérifiés le ") + day(checked) + " "
                + new java.util.TreeSet<>(RADARBOT_ROWS.keySet()).toString().toUpperCase(Locale.ROOT)
                + text(". Tap to switch off.", ". Touche pour couper.");
    }

    static void toggleRadarbot(Context c) {
        radarbotOn = !radarbotOn;
        prefs(c).edit().putBoolean(KEY_RADARBOT, radarbotOn).apply();
        changed();
    }

    static String lufopStatus() {
        File f = file(Shapes.appContext(), "lufop.txt");
        if (f == null || f.length() == 0) return text(
                "Nothing imported yet. Tap to add its zones.", "Rien d'importé. Touche pour ajouter ses zones.");
        return number(lufopRows.size()) + text(" zones of ", " zones du ") + day(f.lastModified())
                + text(". Tap to update.", ". Touche pour mettre à jour.");
    }

    /** The tap on the Lufop row: its page in here, or a file chosen by hand. */
    static void askLufop(final android.app.Activity activity) {
        final Context app = activity.getApplicationContext();
        LufopPage.ask(activity, lufopStatus(), new Runnable() {
            @Override
            public void run() {
                activity.startActivityForResult(pickLufop(), PICK_LUFOP);
            }
        }, new LufopPage.Taker() {
            @Override
            public void take(InputStream zip) {
                toast(text("Lufop: reading the file…", "Lufop : lecture du fichier…"));
                new Import(app, zip).start();
            }
        });
    }

    private static final class Nothing implements Runnable {
        @Override
        public void run() {
        }
    }

    /** The page writes it again every second. */
    static String updateStatus() {
        Updates.check(new Nothing());
        return Updates.status(Shapes.appContext());
    }

    static Intent pickLufop() {
        return new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
    }

    /** From the settings page, with the file chosen there. */
    static void picked(Context context, Intent data) {
        Uri uri = data == null ? null : data.getData();
        if (uri == null) return;
        toast(text("Lufop: reading the file…", "Lufop : lecture du fichier…"));
        try {
            new Import(context.getApplicationContext(), context.getContentResolver().openInputStream(uri)).start();
        } catch (Throwable t) {
            toast(text("Lufop: no file received", "Lufop : aucun fichier reçu"));
        }
    }

    private static final class Import extends Thread {
        private final Context context;
        private final InputStream zip;

        Import(Context context, InputStream zip) {
            super("MoreCameras-import");
            this.context = context;
            this.zip = zip;
        }

        @Override
        public void run() {
            try (InputStream in = zip) {
                TreeMap<String, Integer> countries = new TreeMap<>();
                long[] made = {0};
                List<int[]> rows = readLufop(in, countries, made);
                if (rows.isEmpty()) {
                    toast(text("Lufop: no cameras in this file. It takes the zip \"Zones de danger EU ASC\".",
                            "Lufop : aucun radar dans ce fichier. Il faut le zip « Zones de danger EU ASC »."));
                    return;
                }
                save(context, rows, made[0]);
                lufopRows = rows;
                changed();
                toast("Lufop: " + number(rows.size()) + text(" zones imported ", " zones importées ") + countries.keySet());
            } catch (Throwable t) {
                Log.w(TAG, "lufop import", t);
                toast(text("Lufop: the file could not be read (", "Lufop : fichier illisible (")
                        + t.getClass().getSimpleName() + ")");
            }
        }
    }

    private static void save(Context c, List<int[]> rows, long made) throws java.io.IOException {
        File out = file(c, "lufop.txt"), tmp = file(c, "lufop.tmp");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(tmp), StandardCharsets.UTF_8)) {
            for (int[] r : rows) w.write(r[0] + ";" + r[1] + ";" + r[2] + ";" + r[3] + "\n");
        }
        if (!tmp.renameTo(out)) throw new java.io.IOException("rename failed");
        //noinspection ResultOfMethodCallIgnored
        if (made > 0) out.setLastModified(made); // the row gives the age of Lufop's data, not of the import
    }

    /** A zip left by the computer (ordi/) in Maps' folder of Android/data: imported at the next start, then deleted. */
    static void takeDropped(Context c) {
        try {
            File[] dirs = c.getExternalFilesDirs(null);
            File zip = dirs.length == 0 || dirs[0] == null ? null : new File(dirs[0], "lufop.zip");
            if (zip == null || !zip.isFile()) return;
            try (InputStream in = new FileInputStream(zip)) {
                long[] made = {0};
                List<int[]> rows = readLufop(in, new TreeMap<String, Integer>(), made);
                if (!rows.isEmpty()) save(c, rows, made[0]);
            } finally {
                //noinspection ResultOfMethodCallIgnored
                zip.delete();
            }
        } catch (Throwable t) { // the zones already there stay
            Log.w(TAG, "dropped lufop zip not imported", t);
        }
    }

    private static String number(int n) {
        return NumberFormat.getIntegerInstance().format(n);
    }

    private static String day(long at) {
        return DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(at));
    }

    private static void toast(String words) {
        new Handler(Looper.getMainLooper()).post(new Say(words));
    }

    private static final class Say implements Runnable {
        private final String words;

        Say(String words) {
            this.words = words;
        }

        @Override
        public void run() {
            Context c = Shapes.appContext();
            if (c != null) Toast.makeText(c, words, Toast.LENGTH_LONG).show();
        }
    }

    // --- loading ---

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE);
    }

    private static File file(Context c, String name) {
        if (c == null) return null;
        File dir = new File(c.getFilesDir(), "more_cameras");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        return new File(dir, name);
    }

    /** Has the files read once, and the countries around the point fetched. Returns at once. */
    private static void wake(double lat, double lng) {
        if (!loaded) {
            if (loading || Shapes.appContext() == null) return;
            loading = true;
            new Load(null).start();
            return;
        }
        if (!radarbotOn) return;
        long now = System.currentTimeMillis();
        for (String cc : countriesAt(lat, lng)) {
            Long tried = TRIED.get(cc);
            if (tried != null && now - tried < (RADARBOT_ROWS.containsKey(cc) ? CHECK_MS : RETRY_MS)) continue;
            TRIED.put(cc, now);
            new Load(cc).start();
        }
    }

    /** Reads what the phone has (no country), or asks Radarbot for one country. */
    private static final class Load extends Thread {
        private final String country;

        Load(String country) {
            super("MoreCameras-" + country);
            this.country = country;
        }

        @Override
        public void run() {
            Context c = Shapes.appContext();
            try {
                if (country != null) {
                    fetch(c, country);
                    return;
                }
                radarbotOn = prefs(c).getBoolean(KEY_RADARBOT, true);
                takeDropped(c);
                File[] files = file(c, "").listFiles();
                for (File f : files == null ? new File[0] : files) {
                    String n = f.getName();
                    try {
                        if (n.equals("lufop.txt")) {
                            lufopRows = readSaved(f);
                        } else if (n.matches("rb_[a-z]{2}\\.txt")) {
                            String cc = n.substring(3, 5);
                            List<int[]> rows = readRadarbot(new String(bytes(new FileInputStream(f)), StandardCharsets.UTF_8), cc);
                            if (rows != null) RADARBOT_ROWS.put(cc, rows);
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "more cameras: " + n + " unreadable", t);
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "more cameras: " + (country == null ? "not loaded" : country + " not updated") + ": " + t);
                return;
            } finally {
                if (country == null) loaded = true;
            }
            changed();
        }
    }

    private static void changed() {
        generation++;
        new Handler(Looper.getMainLooper()).post(new Redraw());
    }

    private static final class Redraw implements Runnable {
        @Override
        public void run() {
            try {
                MobileSpeedCameras.invalidateMemoizedLists();
                MobileSpeedCameras.refreshMapIfNeeded(MobileSpeedCameras.isNavigating());
            } catch (Throwable t) {
                Log.w(TAG, "more cameras: not redrawn", t);
            }
        }
    }

    private static void fetch(Context c, String cc) throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(String.format(Locale.ROOT, feed, cc)).openConnection();
        try {
            h.setConnectTimeout(15_000);
            h.setReadTimeout(45_000);
            String etag = prefs(c).getString(KEY_ETAG + cc, null);
            if (etag != null && RADARBOT_ROWS.containsKey(cc)) h.setRequestProperty("If-None-Match", etag);
            int code = h.getResponseCode();
            if (code == HttpURLConnection.HTTP_NOT_MODIFIED) {
                prefs(c).edit().putLong(KEY_CHECKED + cc, System.currentTimeMillis()).apply();
                return;
            }
            if (code != HttpURLConnection.HTTP_OK) throw new java.io.IOException("HTTP " + code);
            String text = decode(bytes(h.getInputStream()));
            List<int[]> rows = readRadarbot(text, cc);
            if (rows == null) throw new java.io.IOException("not a camera list");
            File tmp = file(c, "rb_" + cc + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(text.getBytes(StandardCharsets.UTF_8));
            }
            if (!tmp.renameTo(file(c, "rb_" + cc + ".txt"))) throw new java.io.IOException("rename failed");
            prefs(c).edit().putLong(KEY_CHECKED + cc, System.currentTimeMillis())
                    .putString(KEY_ETAG + cc, h.getHeaderField("ETag")).apply();
            RADARBOT_ROWS.put(cc, rows);
            Log.i(TAG, "more cameras: Radarbot " + cc + ", " + rows.size());
            changed();
        } finally {
            h.disconnect();
        }
    }

    private static byte[] bytes(InputStream from) throws java.io.IOException {
        try (InputStream in = from) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            for (int n; (n = in.read(buf)) > 0; ) {
                out.write(buf, 0, n);
                if (out.size() > MAX_BYTES) throw new java.io.IOException("too long");
            }
            return out.toByteArray();
        }
    }

    // --- formats ---

    /** Every byte of a country file is shifted by 0x10. */
    static String decode(byte[] raw) {
        byte[] out = new byte[raw.length];
        for (int i = 0; i < raw.length; i++) out[i] = (byte) (raw[i] - 0x10);
        return new String(out, StandardCharsets.UTF_8);
    }

    private static int e6(double degrees) {
        return (int) Math.round(degrees * 1e6);
    }

    private static int type(String letters) {
        for (int i = 0; i < TYPES.length; i++) if (TYPES[i].equals(letters)) return i;
        return TYPES.length - 1; // unknown: "possible camera"
    }

    /** "CC;version;date;count;flag", then id;lat;lon;type;limit;road;_;both ways;direction;... Null when it is not that. */
    static List<int[]> readRadarbot(String text, String cc) {
        String[] lines = text.split("\n");
        String[] head = lines[0].split(";");
        if (head.length < 4 || !head[0].trim().equalsIgnoreCase(cc)) return null;
        boolean mph = " gb us im je pr bs bz ".contains(" " + cc + " ");
        List<int[]> out = new ArrayList<>(lines.length);
        for (int n = 1; n < lines.length; n++) {
            String[] f = lines[n].split(";", -1);
            if (f.length < 6) continue;
            try {
                double lat = Double.parseDouble(f[1].trim()), lng = Double.parseDouble(f[2].trim());
                String type = f[3].trim(), lim = f[4].trim();
                if (!(Math.abs(lat) <= 90 && Math.abs(lng) <= 180) || type.equals("TT")) continue; // TT: truck tolls
                int limit = lim.matches("\\d{1,3}") ? Integer.parseInt(lim) : 0;
                if (mph) limit = (int) Math.round(limit * 1.60934);
                String ways = f.length > 7 ? f[7].trim() : "1";
                int way = -1;
                if (!ways.equals("0") && f.length > 8 && f[8].trim().matches("\\d+(\\.\\d+)?")) {
                    double angle = Double.parseDouble(f[8].trim()); // from the east, counterclockwise
                    if (angle <= 360) way = ((90 - (int) Math.round(angle)) % 360 + 360) % 360 + (ways.equals("2") ? 360 : 0);
                }
                out.add(new int[] {e6(lat), e6(lng), limit <= 200 ? limit : 0, type(type), way});
            } catch (NumberFormatException ignored) {
            }
        }
        return out.size() >= 5 ? out : null;
    }

    private static List<int[]> readSaved(File f) throws Exception {
        List<int[]> out = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) {
                String[] p = line.split(";");
                if (p.length == 4) out.add(new int[] {Integer.parseInt(p[0]), Integer.parseInt(p[1]),
                        Integer.parseInt(p[2]), Integer.parseInt(p[3]), -1});
            }
        }
        return out;
    }

    /** One .asc file for each country, category and limit, such as FRFixeFR50.asc; lines "lon, lat, "name"". {@code made}: the newest one's date. */
    static List<int[]> readLufop(InputStream raw, Map<String, Integer> countries, long[] made) throws Exception {
        List<int[]> out = new ArrayList<>();
        ZipInputStream zip = new ZipInputStream(raw);
        for (ZipEntry e; (e = zip.getNextEntry()) != null && out.size() < MAX_POINTS; ) {
            String name = e.getName().substring(e.getName().lastIndexOf('/') + 1);
            if (e.isDirectory() || !name.toLowerCase(Locale.ROOT).endsWith(".asc") || name.length() < 7) continue;
            String cc = name.substring(0, 2).toUpperCase(Locale.ROOT), base = name.substring(2, name.length() - 4);
            String type = lufopType(base.toLowerCase(Locale.ROOT));
            if (type == null) continue;
            made[0] = Math.max(made[0], e.getTime());
            String digits = base.replaceFirst("^.*?(\\d*)$", "$1");
            int limit = digits.matches("\\d{1,3}") ? Integer.parseInt(digits) : 0;
            if (limit < 5 || limit > 200) limit = 0;
            BufferedReader r = new BufferedReader(new InputStreamReader(zip, StandardCharsets.ISO_8859_1)); // not closed: the zip goes on
            for (String line; (line = r.readLine()) != null && out.size() < MAX_POINTS; ) {
                String[] f = line.split(",", 3);
                if (f.length < 2) continue;
                try {
                    double lng = Double.parseDouble(f[0].trim()), lat = Double.parseDouble(f[1].trim());
                    if (!(Math.abs(lat) <= 90 && Math.abs(lng) <= 180) || (lat == 0 && lng == 0)) continue;
                    out.add(new int[] {e6(lat), e6(lng), limit, type(type), -1});
                    Integer n = countries.get(cc);
                    countries.put(cc, n == null ? 1 : n + 1);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return out;
    }

    /** Null for cameras that only watch trucks. */
    private static String lufopType(String b) {
        if (b.contains("poidlourd") || b.contains("poidslourd")) return null;
        if (b.contains("feurouge")) return "S";
        if (b.contains("troncon")) return "SC";
        if (b.contains("tunnel")) return "U";
        if (b.contains("passageniveau")) return "PN";
        if (b.contains("mobile")) return "ME";
        if (b.contains("chantier") || b.contains("temporaire")) return "FT";
        return "F";
    }

    static List<String> countriesAt(double lat, double lng) {
        List<String> out = new ArrayList<>(3);
        for (String box : BOXES) {
            String[] p = box.split(" ");
            if (lat >= Double.parseDouble(p[1]) && lat <= Double.parseDouble(p[2])
                    && lng >= Double.parseDouble(p[3]) && lng <= Double.parseDouble(p[4])) out.add(p[0]);
        }
        return out;
    }

    /** The countries Radarbot has a file for: south, north, west, east of its cameras, with a margin. From Forsigh. */
    private static final String[] BOXES = {
        "ad 42.0910 42.9299 1.1275 2.0385", "ae 22.5936 26.3390 51.2953 56.7106", "af 31.4046 37.0806 64.4049 69.5432",
        "al 40.1046 42.0472 19.1123 21.1358", "am 38.8534 41.5772 43.4470 46.8015", "ao -9.3908 -5.0251 11.8639 13.9269",
        "ar -54.1239 -23.2117 -72.0313 -53.3026", "at 46.1752 49.3283 9.2289 17.4482", "au -43.2608 -12.0354 114.2749 153.8963",
        "az 38.3472 42.0403 44.8920 50.6841", "ba 42.3453 45.5684 15.4505 19.7857", "bb 12.7490 13.4681 -59.9686 -59.2680",
        "bd 21.6107 25.2872 88.9780 92.3064", "be 49.1738 51.8275 2.2363 6.6027", "bf 10.5450 13.9208 -4.6741 -1.0932",
        "bg 41.0566 44.4547 22.2034 28.9060", "bh 25.5164 26.6447 49.9633 51.0131", "bi -3.7373 -2.5306 28.7681 29.7389",
        "bj 6.0012 11.7010 1.4966 3.4116", "bn 4.5948 5.2948 114.5975 115.2975", "bo -18.3431 -17.1988 -67.4619 -62.7585",
        "br -33.0259 4.8288 -69.0410 -34.4458", "bs 24.7079 25.4079 -77.6778 -76.9778", "bw -25.0389 -24.2560 25.5321 26.3103",
        "by 51.5574 56.1350 23.2815 32.5631", "bz 16.9271 17.6272 -89.0026 -88.2873", "ca 41.9009 57.0832 -130.6788 -52.4330",
        "cf 4.0264 4.7264 18.2121 18.9121", "cg -5.1583 -0.9268 11.5509 16.2487", "ch 45.4936 48.0738 5.6256 10.7700",
        "ci 4.4309 9.9100 -8.0460 -2.4621", "cl -39.1179 -32.6433 -73.1070 -70.1701", "cm 3.4190 10.9516 9.2185 14.7092",
        "cn 21.7781 40.3391 103.4411 121.8349", "co 0.8465 11.8602 -77.6289 -72.1294", "cr 9.5280 11.2079 -86.1551 -83.5330",
        "cu 22.7095 23.4903 -82.7387 -82.0325", "cv 15.6889 16.3889 -23.2411 -22.5411", "cy 34.3128 35.9433 32.0476 34.7185",
        "cz 48.3741 51.3306 12.0133 18.9711", "de 47.0496 55.1484 5.6861 15.3339", "dk 54.4646 57.7831 8.0471 13.1031",
        "do 18.1045 19.6573 -71.1786 -68.0442", "dz 24.1720 37.2676 -2.5518 9.8402", "ec -4.3227 1.3203 -81.3104 -77.5220",
        "ee 57.7958 59.8043 23.3917 28.5061", "eg 23.8446 31.9293 26.2455 35.0104", "es 27.3916 44.0799 -18.2696 4.6185",
        "et 7.3265 11.8653 36.4906 42.4194", "fi 59.5157 67.1585 21.1562 30.6744", "fj -18.6015 -17.0937 176.9753 178.8950",
        "fr 41.0678 51.3983 -4.9350 9.8990", "gb 49.7601 58.9246 -7.9246 2.0780", "gd 11.8162 12.5162 -62.0803 -61.3803",
        "ge 40.8959 43.7430 39.6646 46.2092", "gf 4.4620 5.8415 -54.3877 -51.9654", "gh 4.5418 6.0369 -2.2992 0.3376",
        "gi 35.7816 36.4980 -5.7079 -4.9937", "gn 9.1573 9.8857 -14.0654 -13.3377", "gp 15.6377 16.7590 -62.0356 -60.9379",
        "gr 34.7533 41.7566 19.9089 26.8863", "gt 13.9473 17.2802 -91.1499 -90.0513", "gw 11.5365 12.2365 -15.9984 -15.2984",
        "gy 6.2202 7.1620 -58.5164 -57.4476", "hk 21.8939 22.8729 113.5712 114.6223", "hn 13.6395 16.1426 -89.1255 -85.5460",
        "hr 42.1664 46.8768 13.1711 19.7401", "ht 18.8800 19.5800 -72.8677 -72.1677", "hu 45.4466 48.8098 15.9632 23.1127",
        "id -9.0199 5.5746 96.6253 120.0452", "ie 51.4833 55.3944 -10.0248 -5.7105", "il 30.7121 33.3706 34.2238 35.8938",
        "im 53.8115 54.6599 -4.8915 -4.1345", "in 7.7711 34.8831 68.7719 95.7870", "iq 30.0690 37.5181 41.7771 48.1416",
        "ir 24.8327 40.0598 44.3435 61.4791", "is 63.4022 66.4933 -23.5740 -13.8232", "it 36.3724 47.2710 6.3633 18.7859",
        "je 48.8172 49.5866 -2.5333 -1.6939", "jm 17.6089 18.8428 -78.6890 -76.4382", "jo 29.2008 33.0518 34.6776 37.3399",
        "jp 25.9359 43.4546 127.4266 142.1684", "ke -4.0913 0.9565 33.7872 39.4115", "kg 39.8309 43.3552 71.3109 78.7319",
        "kh 10.2809 14.1323 102.6013 106.4904", "km -12.6397 -11.9397 43.3979 44.0979", "kr 32.9141 38.5298 125.8859 129.8994",
        "kw 28.1939 30.3516 46.3788 48.7388", "kz 40.4316 55.2698 50.7607 83.0943", "la 14.4891 21.8171 101.4717 106.2989",
        "lb 33.0043 34.4736 35.0296 36.0033", "li 46.7681 47.5581 9.1522 9.8737", "lk 5.6865 10.1500 79.4968 80.9830",
        "lt 53.6593 56.7049 20.7400 26.8006", "lu 49.1230 50.4399 5.3939 6.8336", "lv 55.5582 58.0525 20.7136 27.6781",
        "ly 24.4768 33.2142 12.2185 21.7584", "ma 22.8593 36.2137 -16.4438 -1.5165", "md 45.7701 48.6147 26.4339 30.0743",
        "me 41.6592 43.7016 18.3234 20.2048", "mg -21.8128 -18.5394 46.7551 47.9213", "mk 40.7281 42.5494 20.1798 22.8462",
        "ml 10.8663 14.8414 -12.5337 -3.8413", "mm 16.4204 22.3832 95.6145 96.9149", "mn 47.5075 48.3711 106.4360 107.3506",
        "mq 14.0849 15.1675 -61.5577 -60.5227", "mr 16.3165 20.3993 -16.5116 -13.3289", "mt 35.4885 36.3028 14.0493 14.8683",
        "mu -20.8663 -19.6571 57.0054 58.1002", "mv 3.8228 4.5690 73.1369 73.8955", "mw -16.7166 -13.5028 33.4534 35.5102",
        "mx 16.3920 33.0107 -117.3581 -86.4416", "my 1.1084 6.7734 99.4459 116.4644", "mz -26.3229 -12.6732 32.1005 40.8829",
        "na -23.3267 -20.6167 14.1326 17.4319", "ne 13.1743 13.8744 1.7187 2.4281", "ng 6.2391 11.5986 3.0027 8.7498",
        "ni 10.9962 14.3831 -87.4727 -83.0434", "nl 50.4616 53.6153 3.0152 7.5763", "no 57.6874 70.3158 4.6819 26.1789",
        "np 27.3089 28.5598 83.6354 85.7546", "nz -46.7524 -34.7794 167.9486 177.1724", "om 16.6430 25.6550 53.6428 59.7722",
        "pa 7.7495 9.3613 -83.1675 -79.1697", "pe -13.4422 -4.8223 -81.0344 -76.0823", "pf -17.8963 -17.1921 -149.9331 -149.1944",
        "ph 5.7772 16.7659 118.3811 126.3291", "pk 24.5363 34.7799 66.7010 74.7471", "pl 49.0870 55.1561 13.8922 24.2316",
        "pr 17.7728 18.7964 -67.3950 -65.6154", "ps 31.4475 32.5660 34.6564 35.7621", "pt 32.2891 41.9631 -27.5432 -6.7249",
        "py -27.7572 -22.3967 -57.9903 -53.9630", "qa 24.4277 26.4772 50.4324 51.9673", "re -21.7209 -20.5302 54.9022 56.1501",
        "ro 43.6327 48.1466 20.2944 29.1518", "rs 41.8893 46.4745 18.6278 22.8821", "ru 41.6565 69.7219 19.5806 159.0124",
        "rw -2.9932 -0.8392 28.5331 31.1122", "sa 16.1822 32.0295 34.4195 56.1490", "sd 12.3707 19.6635 30.1554 33.7752",
        "se 55.0378 68.1931 10.8587 24.4387", "sg 0.8978 1.8021 103.2762 104.3787", "si 45.1587 47.1712 13.1316 16.8080",
        "sk 47.5303 49.7182 16.6388 22.4271", "sm 43.5529 44.3329 12.0567 12.8569", "sn 12.0404 16.3976 -17.8191 -15.0714",
        "so 1.6819 9.9127 43.7048 45.6638", "sr 5.5017 6.2017 -57.2271 -56.5271", "ss 4.4652 5.1959 31.2240 31.9617",
        "sv 13.1128 14.5099 -90.1906 -87.5436", "sy 33.1597 37.5260 35.9194 42.4916", "td 10.2401 10.9401 15.2243 15.9243",
        "tg 5.8120 7.8535 0.8051 1.9889", "th 6.0322 20.7691 97.6335 105.7338", "tj 36.9209 40.6478 67.2266 71.0621",
        "tl -9.5890 -8.8890 123.8755 124.5755", "tm 37.5348 42.1824 52.5826 64.0679", "tn 33.4878 37.5819 8.5075 11.2051",
        "tr 35.5446 42.3726 25.5512 44.8551", "tt 10.2594 10.9817 -61.8004 -60.9406", "tw 21.6152 25.6438 119.7817 122.2149",
        "tz -11.0144 -1.3973 31.3585 39.5796", "ua 44.0765 51.8928 21.9219 38.2047", "ug -0.4146 0.6665 31.6291 32.8701",
        "us 18.0966 61.5308 -158.2202 -65.6841", "uy -35.3095 -29.8939 -58.6727 -53.0538", "uz 36.8752 43.4052 58.4946 73.3461",
        "ve 7.8824 11.0087 -71.9866 -62.4775", "vn 8.8262 23.1803 104.6237 109.5659", "ye 12.5262 17.2990 42.5958 47.3660",
        "za -34.7625 -23.5736 17.7678 31.8419", "zm -16.0254 -9.3334 26.3006 33.0519", "zw -18.1759 -17.4335 30.7003 31.4317",
    };
}
