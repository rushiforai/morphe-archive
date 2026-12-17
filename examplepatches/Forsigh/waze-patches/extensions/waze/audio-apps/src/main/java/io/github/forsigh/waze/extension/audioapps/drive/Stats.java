package io.github.forsigh.waze.extension.audioapps.drive;

import android.content.SharedPreferences;
import android.location.Location;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Personal driving statistics, per month, kept on the phone only (never sent): distance, driving
 * time, time lost in traffic, trips, cameras passed, sections driven, time over the limit, top speed.
 *
 * <p>Time in traffic: seconds below {@link #JAM_KMH} km/h within {@link #JAM_WINDOW_MS} of having
 * gone faster than {@link #FAST_KMH} km/h (a slowdown on a fast road, not a town street).
 */
public final class Stats {
    static final String KEY = "drv_stats_data";
    static final int JAM_KMH = 20;
    static final int FAST_KMH = 60;
    static final long JAM_WINDOW_MS = 5 * 60_000L;
    private static final long SAVE_MS = 60_000;
    private static final long TRIP_GAP_MS = 20 * 60_000L;

    static final String KM = "m", DRIVE = "drive", JAM = "jam", TRIPS = "trips", CAMS = "cams", SECTIONS = "sections",
            OVER = "over", TOP = "top";

    private static JSONObject data = new JSONObject();
    private static boolean loaded;
    private static long savedAt;
    private static long fastAt = -JAM_WINDOW_MS;
    private static long lastMovingAt = -TRIP_GAP_MS;
    private static boolean dirty;
    // Current route trip counters for brief end-of-trip summary pill
    private static double tripMeters;
    private static double tripDriveSec;
    private static int tripCams;
    private static boolean tripActive;

    private Stats() {
    }

    static void load() {
        if (loaded) return;
        SharedPreferences p = DriveConfig.prefs();
        if (p == null) return;
        try {
            data = new JSONObject(p.getString(KEY, "{}"));
        } catch (Throwable t) {
            data = new JSONObject();
        }
        loaded = true;
    }

    private static void save() {
        SharedPreferences p = DriveConfig.prefs();
        if (p == null || !dirty) return;
        p.edit().putString(KEY, data.toString()).apply();
        dirty = false;
        savedAt = Drive.now();
    }

    static String month(long epochMs) {
        return new SimpleDateFormat("yyyy-MM", Locale.ROOT).format(new Date(epochMs));
    }

    private static JSONObject current() {
        String m = month(System.currentTimeMillis());
        JSONObject o = data.optJSONObject(m);
        if (o == null) {
            o = new JSONObject();
            try {
                data.put(m, o);
            } catch (Throwable ignored) {
            }
        }
        return o;
    }

    private static void add(String key, double v) {
        if (!DriveConfig.on(DriveConfig.STATS)) return;
        load();
        try {
            JSONObject o = current();
            o.put(key, o.optDouble(key, 0) + v);
            dirty = true;
        } catch (Throwable ignored) {
        }
    }

    static void onFix(Location f, Location prev, float sp) {
        if (!DriveConfig.on(DriveConfig.STATS)) return;
        load();
        long now = Drive.now();
        int kmh = Math.round(sp * 3.6f);
        if (prev != null) {
            long dt = f.getTime() - prev.getTime();
            if (dt > 0 && dt <= 5000) {
                float d = prev.distanceTo(f);
                if (d < dt / 1000.0 * 70) { // no jumps (70 m/s)
                    if (kmh >= 3) {
                        add(KM, d);
                        add(DRIVE, dt / 1000.0);
                        if (tripActive) {
                            tripMeters += d;
                            tripDriveSec += dt / 1000.0;
                        }
                    }
                    if (kmh < JAM_KMH && now - fastAt <= JAM_WINDOW_MS) add(JAM, dt / 1000.0);
                    int lim = Speedo.limitKmh();
                    if (lim > 0 && kmh > lim) add(OVER, dt / 1000.0);
                }
            }
        }
        if (kmh >= FAST_KMH) fastAt = now;
        if (kmh >= 10) {
            if (now - lastMovingAt > TRIP_GAP_MS) add(TRIPS, 1);
            lastMovingAt = now;
        }
        try {
            JSONObject o = current();
            if (kmh > o.optInt(TOP, 0) && kmh < 300 && (!f.hasAccuracy() || f.getAccuracy() < 20)) {
                o.put(TOP, kmh);
                dirty = true;
            }
        } catch (Throwable ignored) {
        }
        if (now - savedAt > SAVE_MS) save();
    }

    /** Called when Waze's route starts or ends: shows a brief 10 s trip recap pill when finishing a >= 2 km drive. */
    static void onRoute(io.github.forsigh.waze.extension.audioapps.radars.RouteTracker.Route r) {
        if (r != null) {
            if (!tripActive) {
                tripActive = true;
                tripMeters = 0;
                tripDriveSec = 0;
                tripCams = 0;
            }
            return;
        }
        if (tripActive && DriveConfig.on(DriveConfig.STATS) && tripMeters >= 2000) {
            String recap = T.f("Trip summary · %1$s · %2$s",
                    io.github.forsigh.waze.extension.audioapps.radars.RadarApi.distance((int) tripMeters),
                    Routes.duration((long) tripDriveSec));
            if (tripCams > 0) recap += " · " + T.n(tripCams, "1 radar", "%1$d radars");
            Hud.set("stats", recap, Hud.GREEN, 25, 10_000);
        }
        tripActive = false;
        tripMeters = 0;
        tripDriveSec = 0;
        tripCams = 0;
    }

    /** A camera was passed (called by the camera feed when an alert ends at the camera). */
    public static void onCamera() {
        add(CAMS, 1);
        if (tripActive) tripCams++;
    }

    static void onSection() {
        add(SECTIONS, 1);
    }

    /** Months with data, newest first. */
    static List<String> months() {
        load();
        List<String> out = new ArrayList<>();
        for (Iterator<String> it = data.keys(); it.hasNext(); ) out.add(it.next());
        Collections.sort(out, Collections.<String>reverseOrder());
        return out;
    }

    static double value(String month, String key) {
        load();
        JSONObject o = data.optJSONObject(month);
        return o == null ? 0 : o.optDouble(key, 0);
    }

    static void reset() {
        data = new JSONObject();
        dirty = true;
        save();
    }

    /** Flushes on screen exit. */
    static void flush() {
        save();
    }
}
