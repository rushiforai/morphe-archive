package io.github.forsigh.waze.extension.audioapps.radars;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Which Radarbot cameras Waze already knows, learned while driving. Waze draws its own camera icons
 * in its native map and never hands the list to Java, but it announces each of its cameras ahead
 * (alert type CAMERA in its banner arbiter). So:
 * <ul>
 * <li>a Waze camera alert whose distance fits a Radarbot camera ahead marks that camera "in Waze";</li>
 * <li>a Radarbot camera driven past with no Waze camera alert on the way marks it "missing in Waze"
 * (also when Waze dropped a camera it had before).</li>
 * </ul>
 * The map shows icons for missing cameras only. A camera not driven past yet follows its country:
 * hidden where most of the cameras learned there are in Waze (Spain, Italy...), shown elsewhere
 * (France and other countries where Waze shows zones, or where Waze lacks cameras). Kept in a small
 * file, so it carries over restarts; every drive past a camera updates it. Only the
 * {@value #MAX_CAMERAS} cameras met most recently are kept (about 22 KB): the oldest are forgotten.
 */
public final class WazeCameras {
    private static final String TAG = "ForsighRadars";
    private static final String FILE = "radarmod_waze_cameras.txt";
    /** A camera counts as driven past when the car came this close. */
    private static final int PASSED_M = 80;
    /** A Waze alert counts for the drive past when it came this recently. */
    private static final long ALERT_FRESH_MS = 5 * 60_000L;
    /** Learned cameras a country needs before its unknown cameras follow it. */
    private static final int COUNTRY_MIN = 5;
    /** Countries where Waze never draws individual fixed speed-camera signs on the map. */
    private static final java.util.Set<String> NO_WAZE_MAP_PINS =
            new java.util.HashSet<>(java.util.Arrays.asList("fr", "ch"));
    /** Waze Alerter$Subtype values for speed cameras: 0 = SPEED, 7 = RED_LIGHT_AND_SPEED. */
    static boolean isSpeedCameraSubtype(long subType) {
        return subType == 0L || subType == 7L;
    }
    /** Cameras kept, most recently met first to stay. */
    static final int MAX_CAMERAS = 1000;

    private static final Object LOCK = new Object();
    /** "lat6,lon6" -> true (in Waze) / false (missing in Waze), least recently met first. */
    private static final java.util.LinkedHashMap<String, Boolean> known = new java.util.LinkedHashMap<>();
    /** The camera met last: meeting it again changes nothing. */
    private static String lastKey;
    /** "lat6,lon6" -> country code, for the per-country tallies. */
    private static final HashMap<String, String> countryOf = new HashMap<>();
    /** Country -> {in Waze, missing}. */
    private static final HashMap<String, int[]> tally = new HashMap<>();
    /** "lat6,lon6" -> when Waze last announced it (LOCK). */
    private static final HashMap<String, Long> alertedAt = new HashMap<>();
    private static File file;
    private static boolean saveQueued;
    private static boolean firstSeen;
    private static volatile Handler mainHandler;

    private static Handler main() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    private WazeCameras() {
    }

    private static String key(int[] cam) {
        return cam[0] + "," + cam[1];
    }

    /** Loads what was learned before. Called once, off the main thread. */
    static void load(Context context) {
        File dir = context.getNoBackupFilesDir();
        if (dir == null) dir = context.getFilesDir();
        if (!dir.exists()) dir.mkdirs();
        File f = new File(dir, FILE);
        File old = new File(context.getFilesDir(), FILE);
        if (!f.exists() && old.exists() && !old.equals(f)) {
            try {
                byte[] legacy = java.nio.file.Files.readAllBytes(old.toPath());
                try (FileOutputStream out = new FileOutputStream(f)) {
                    out.write(legacy);
                }
                //noinspection ResultOfMethodCallIgnored
                old.delete();
            } catch (Throwable t) {
                Log.w(TAG, "map icons: learned cameras migration failed", t);
            }
        }
        synchronized (LOCK) {
            file = f;
            if (!f.exists()) return;
            try {
                byte[] bytes = java.nio.file.Files.readAllBytes(f.toPath());
                for (String line : new String(bytes, StandardCharsets.UTF_8).split("\n")) {
                    String[] p = line.split(";");
                    if (p.length != 3) continue;
                    put(p[0], p[1], "1".equals(p[2]));
                }
                Log.i(TAG, "map icons: " + known.size() + " cameras learned so far");
            } catch (Throwable t) {
                Log.w(TAG, "map icons: learned cameras unreadable", t);
            }
        }
    }

    /**
     * Records one camera's state as the most recently met (LOCK held), forgetting the oldest past
     * {@link #MAX_CAMERAS}; true when something is to be saved.
     */
    private static boolean put(String key, String cc, boolean inWaze) {
        if (key.equals(lastKey) && Boolean.valueOf(inWaze).equals(known.get(key))) return false;
        lastKey = key;
        Boolean before = known.remove(key); // re-inserted last: the most recent
        known.put(key, inWaze);
        if (before != null) forget(key, before);
        countryOf.put(key, cc);
        int[] t = tally.get(cc);
        if (t == null) tally.put(cc, t = new int[2]);
        t[inWaze ? 0 : 1]++;
        while (known.size() > MAX_CAMERAS) {
            Map.Entry<String, Boolean> oldest = known.entrySet().iterator().next();
            known.remove(oldest.getKey());
            forget(oldest.getKey(), oldest.getValue());
            countryOf.remove(oldest.getKey());
        }
        return true;
    }

    /** Takes a camera's old state out of its country's tally (LOCK held). */
    private static void forget(String key, boolean inWaze) {
        String cc = countryOf.get(key);
        int[] t = cc == null ? null : tally.get(cc);
        if (t != null) t[inWaze ? 0 : 1]--;
    }

    private static void learn(int[] cam, boolean inWaze) {
        String key = key(cam);
        List<String> countries = Radars.countryAt(cam[0] / 1e6, cam[1] / 1e6);
        String cc = countries.isEmpty() ? "?" : countries.get(0);
        Boolean before;
        boolean save;
        synchronized (LOCK) {
            before = known.get(key);
            save = put(key, cc, inWaze);
        }
        if (save) queueSave(); // a new order to keep, at least
        if (before != null && before == inWaze) return;
        Log.i(TAG, "map icons: camera " + key + " (" + cc + ") " + (inWaze ? "is in Waze" : "is missing in Waze"));
        MapIcons.invalidate();
    }

    /**
     * Hook: the alerts Waze's banner arbiter weighs (entry of its pick). Each camera alert is matched
     * to the Radarbot camera at its distance ahead. Never throws.
     */
    public static void seen(List<?> alerts) {
        try {
            if (alerts == null || alerts.isEmpty()) return;
            if (!firstSeen) {
                firstSeen = true;
                Log.i(TAG, "map icons: Waze's alerts are watched");
            }
            int nearestWazeOnly = Integer.MAX_VALUE;
            for (Object item : alerts.toArray()) {
                Object info = alertInfo(item);
                String kind = alertKindFromInfo(info);
                if ("CAMERA".equals(kind)) {
                    long subType = parseSubType(info);
                    if (!isSpeedCameraSubtype(subType)) continue;
                    Integer d = distanceLeft(item);
                    if (d == null || d <= 0 || d > Radars.MAX_WARN_M) continue;
                    int[] cam = Radars.aheadAt(d);
                    if (cam == null) {
                        // Only spawn a stand-in when the driver's country DB is loaded, within warn range,
                        // and no Radarbot camera or warning zone already sits near this distance.
                        if (Radars.currentCountryLoaded()
                                && d <= Radars.currentWarnM()
                                && !Radars.hasAnyCameraAheadAt(d, 250)) {
                            nearestWazeOnly = Math.min(nearestWazeOnly, d);
                        }
                        continue;
                    }
                    synchronized (LOCK) {
                        alertedAt.put(key(cam), System.currentTimeMillis());
                    }
                    learn(cam, true);
                } else if ("POLICE".equals(kind)) {
                    Integer d = distanceLeft(item);
                    if (d == null || d < 0) continue;
                    long[] meta = parseAlerterPolice(info == null ? null : String.valueOf(info));
                    try {
                        io.github.forsigh.waze.extension.audioapps.drive.Drive.onLivePolice(
                                d, meta[0], meta[1], (int) meta[2]);
                    } catch (Throwable ignored) {
                    }
                }
            }
            // one report per pass: two cameras in turn would never confirm each other
            if (nearestWazeOnly != Integer.MAX_VALUE) Radars.onWazeOnlyCamera(nearestWazeOnly);
        } catch (Throwable t) {
            Log.w(TAG, "map icons: Waze alert check failed", t);
        }
    }

    /** Extracts {reportId, subType, thumbsUp} from Waze Alerter.toString(). Pure. */
    static long[] parseAlerterPolice(String text) {
        if (text == null || text.isEmpty()) return new long[] {0L, 0L, 0L};
        return new long[] {
                extractLongField(text, "reportId="),
                extractLongField(text, "subType="),
                extractLongField(text, "numThumbsUp=")
        };
    }

    /** Extracts Waze Alerter subType from toString(), or Long.MIN_VALUE when missing (fail-closed). Pure. */
    static long parseSubType(Object info) {
        if (info == null) return Long.MIN_VALUE;
        return extractLongFieldOrDefault(String.valueOf(info), "subType=", Long.MIN_VALUE);
    }

    private static long extractLongField(String text, String marker) {
        return extractLongFieldOrDefault(text, marker, 0L);
    }

    private static long extractLongFieldOrDefault(String text, String marker, long fallback) {
        int idx = text.indexOf(marker);
        if (idx < 0) return fallback;
        int start = idx + marker.length();
        int end = start;
        if (end < text.length() && text.charAt(end) == '-') end++;
        while (end < text.length() && Character.isDigit(text.charAt(end))) end++;
        if (end == start || (end == start + 1 && text.charAt(start) == '-')) return fallback;
        try {
            return Long.parseLong(text.substring(start, end));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static Object alertInfo(Object item) {
        try {
            Object flow = item.getClass().getMethod("b").invoke(item);
            java.lang.reflect.Method value = flow.getClass().getMethod("d");
            value.setAccessible(true);
            return value.invoke(flow);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String alertKindFromInfo(Object info) {
        if (info == null) return null;
        try {
            for (java.lang.reflect.Method m : info.getClass().getMethods()) {
                if (m.getParameterTypes().length == 0 && m.getReturnType().isEnum()
                        && m.getReturnType().getName().endsWith("Alerter$Type")) {
                    return ((Enum<?>) m.invoke(info)).name();
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Waze's alerter type of a banner arbiter item ("CAMERA", "POLICE"...), or null. */
    private static String alertKind(Object item) {
        return alertKindFromInfo(alertInfo(item));
    }

    /** The meters left to an arbiter item ({@code a()}), or null when it has none. */
    private static Integer distanceLeft(Object item) throws ReflectiveOperationException {
        java.lang.reflect.Method a;
        try {
            a = item.getClass().getMethod("a");
        } catch (NoSuchMethodException e) {
            return null;
        }
        Object value = a.invoke(item);
        return value instanceof Integer ? (Integer) value : null;
    }

    /** The car left a camera behind, having come {@code closest} meters from it. */
    static void passed(int[] cam, int closest) {
        if (Radars.isWazeOnly(cam)) return; // a stand-in, not a Radarbot camera to learn
        if (!Radars.isCamera(cam)) return; // a warning zone: Waze has no icon of its own for it
        Long at;
        synchronized (LOCK) {
            at = alertedAt.remove(key(cam));
        }
        if (closest > PASSED_M) return;
        // announced on the way: already learned as "in Waze"
        if (at != null && System.currentTimeMillis() - at < ALERT_FRESH_MS) return;
        learn(cam, false);
    }

    /** True when the map should show this camera: Waze does not, as far as the mod knows. */
    static boolean missingInWaze(int[] cam) {
        if (!Radars.isCamera(cam)) return true; // warning zones: Waze never shows them
        List<String> countries = Radars.countryAt(cam[0] / 1e6, cam[1] / 1e6);
        for (String cc : countries) {
            if (NO_WAZE_MAP_PINS.contains(cc)) return true;
        }
        String key = key(cam);
        synchronized (LOCK) {
            Boolean state = known.get(key);
            if (state != null) return !state;
        }
        synchronized (LOCK) {
            for (String cc : countries) {
                int[] t = tally.get(cc);
                if (t == null || t[0] + t[1] < COUNTRY_MIN) continue;
                // Hide unknown cameras only when at least 2/3 of learned cameras in the country are in Waze.
                return t[0] * 3 < (t[0] + t[1]) * 2;
            }
        }
        return true; // nothing learned around here yet: show it
    }

    /** Short diagnostic summary for Forsigh Patches Logs report. */
    static String diagnosticState() {
        int total;
        List<String> suppressed = new ArrayList<>();
        synchronized (LOCK) {
            total = known.size();
            for (Map.Entry<String, int[]> e : tally.entrySet()) {
                String cc = e.getKey();
                if (NO_WAZE_MAP_PINS.contains(cc)) continue;
                int[] t = e.getValue();
                if (t != null && t[0] + t[1] >= COUNTRY_MIN && t[0] * 3 >= (t[0] + t[1]) * 2) {
                    suppressed.add(cc);
                }
            }
        }
        java.util.Collections.sort(suppressed);
        return "learned=" + total + ", suppressed=" + suppressed;
    }

    private static void queueSave() {
        synchronized (LOCK) {
            if (saveQueued || file == null) return;
            saveQueued = true;
        }
        main().postDelayed(() -> new Thread(WazeCameras::save, "RadarmodSave").start(), 5000);
    }

    private static void save() {
        StringBuilder text = new StringBuilder();
        File f;
        synchronized (LOCK) {
            saveQueued = false;
            f = file;
            for (Map.Entry<String, Boolean> e : known.entrySet()) {
                text.append(e.getKey()).append(';').append(countryOf.get(e.getKey())).append(';')
                        .append(e.getValue() ? '1' : '0').append('\n');
            }
        }
        try {
            File tmp = new File(f.getPath() + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(text.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (!tmp.renameTo(f)) Log.w(TAG, "map icons: learned cameras not saved");
        } catch (Throwable t) {
            Log.w(TAG, "map icons: learned cameras not saved", t);
        }
    }
}
