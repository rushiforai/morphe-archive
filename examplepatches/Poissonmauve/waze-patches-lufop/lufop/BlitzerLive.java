package io.github.forsigh.waze.extension.audioapps.radars;

import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicBoolean;

import io.github.forsigh.waze.extension.audioapps.DebugLog;

/**
 * Live mobile speed cameras from Blitzer.de, used with its operator's agreement, next to Radarbot's and
 * Lufop's.
 *
 * Paused in the countries of exceptions.txt and in those the driver adds in {@link BlitzerSettings}: nothing
 * is asked of the server there, and points on their side of a border are dropped.
 */
final class BlitzerLive {
    private static final String TAG = "ForsighRadars";
    /** Address and headers of v1rtu0s/morphe-googlemaps-blitzer: apply.py fills them in from blitzer.txt. */
    private static final String API = "@API@";
    private static final String AGENT = "@AGENT@";
    private static final String REFERER = "@REFERER@";
    /** Mobile checks only: the fixed cameras are Radarbot's and Lufop's. */
    private static final String KINDS = "ts,0,1,2,3,4,5,6,7";

    /** While standing still, the server is left alone for longer: nobody nears a camera. */
    private static final long PARKED_MS = 15 * 60_000L;
    private static final long REFRESH_MS = 4 * 60_000L, RETRY_MS = 2 * 60_000L, REFUSED_MS = 60 * 60_000L;
    /** Reports older than this without a successful refresh are no longer shown. */
    private static final long STALE_MS = 30 * 60_000L;
    private static final double HALF_LAT = 0.15, MOVED = 0.08;
    /** A group's cameras lie up to 0.04 away from its centre; from 0.08 on, the server groups them again. */
    private static final double GROUP_HALF_LAT = 0.05;
    private static final int MAX_CLUSTERS = 9, MAX_BYTES = 2_000_000;
    private static final int RED_LIGHT = 1, TEMPORARY = 2; // indexes in Radars.TYPES: "S", "FT"

    private static final AtomicBoolean BUSY = new AtomicBoolean();
    private static volatile List<int[]> points = Collections.emptyList();
    private static volatile long okAt, nextAt;
    private static volatile double atLat = Double.NaN, atLon = Double.NaN;
    private static volatile boolean paused, off, failing;
    private static boolean loaded;

    private BlitzerLive() {
    }

    /** From Radars.rebuild(): the live points Radarbot does not already have within 45 m. Lufop comes after. */
    static void addTo(Map<String, List<int[]>> all) {
        try {
            List<int[]> extra = LufopImportActivity.notIn(points, all.values());
            if (!extra.isEmpty()) all.put("blitzer", extra);
        } catch (Throwable t) { // never at the expense of the other cameras, or of Waze
            DebugLog.log(TAG, "blitzer: left out: " + t.getClass().getSimpleName());
        }
    }

    /** The driver's choice in {@link BlitzerSettings}: applied at once, on the next GPS fix at the latest. */
    static void choose(Set<String> countries) {
        loaded = true;
        off = countries.contains(BlitzerSettings.EVERYWHERE);
        NoWarnZones.add(countries);
        nextAt = 0;
        atLat = Double.NaN;
        if (!points.isEmpty()) publish(Collections.<int[]>emptyList());
    }

    /** How it is going, for the settings row. */
    static String status() {
        if (off) return BlitzerSettings.text("Off", "Coupé");
        if (paused) return BlitzerSettings.text("Paused in this country", "En pause dans ce pays");
        if (failing) return BlitzerSettings.text("No answer from the server, trying again", "Le serveur ne répond pas, nouvel essai bientôt");
        if (okAt == 0) return BlitzerSettings.text("Waiting for your position", "En attente de ta position");
        long min = (SystemClock.elapsedRealtime() - okAt) / 60_000;
        return points.size() + BlitzerSettings.text(" live cameras around you, updated " + min + " min ago",
                " radars en direct autour de toi, mis à jour il y a " + min + " min");
    }

    /**
     * From Radars.listen(): Forsigh waits for satellites, which can take minutes, or forever indoors. Until
     * they are there, the phone's own last position (Wi-Fi, masts) will do.
     */
    static void begin(final LocationManager lm) {
        Handler main = new Handler(Looper.getMainLooper());
        for (long delay : new long[] {500, 10_000, 30_000, 60_000}) {
            main.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        Location l = lm.getLastKnownLocation("fused");
                        if (l == null) l = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                        if (l != null && System.currentTimeMillis() - l.getTime() < 5 * 60_000L) onFix(l);
                    } catch (Throwable t) {
                        DebugLog.log(TAG, "blitzer: no position yet: " + t.getClass().getSimpleName());
                    }
                }
            }, delay);
        }
    }

    /** From Radars.onFix(), main thread: at most one small background request every few minutes. */
    static void onFix(Location fix) {
        try {
            look(fix);
        } catch (Throwable t) { // Waze and the other cameras go on without us
            DebugLog.log(TAG, "blitzer: " + t);
        }
    }

    private static void look(Location fix) {
        Context context = Contexts.app();
        if (context == null) return;
        if (!loaded) choose(BlitzerSettings.chosen(context));
        if (off) return;
        final double lat = fix.getLatitude(), lon = fix.getLongitude();
        long now = SystemClock.elapsedRealtime();
        if (fix.hasAccuracy() && fix.getAccuracy() > 1000) return;
        if (NoWarnZones.contains(lat, lon)) {
            if (!paused) {
                paused = true;
                DebugLog.log(TAG, "blitzer: paused in this country");
                nextAt = 0;
                atLat = Double.NaN;
                publish(Collections.<int[]>emptyList());
            }
            return;
        }
        paused = false;
        if (!points.isEmpty() && now - okAt > STALE_MS) publish(Collections.<int[]>emptyList());
        boolean moved = Double.isNaN(atLat) || Math.abs(lat - atLat) > MOVED
                || Math.abs(lon - atLon) * Math.cos(Math.toRadians(lat)) > MOVED;
        if (now < nextAt && !(moved && okAt > 0 && nextAt - now <= REFRESH_MS)) return;
        if (!moved && !failing && fix.hasSpeed() && fix.getSpeed() < 1 && okAt > 0 && now - okAt < PARKED_MS) return;
        if (!BUSY.compareAndSet(false, true)) return;
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    refresh(lat, lon);
                } finally {
                    BUSY.set(false);
                }
            }
        }, "forsigh-blitzer");
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    private static void refresh(double lat, double lon) {
        try {
            // the server sees a rounded area, not the exact position
            double cLat = Math.rint(lat * 20) / 20, cLon = Math.rint(lon * 20) / 20;
            List<double[]> clusters = new ArrayList<>();
            List<int[]> found = new ArrayList<>();
            parse(get(cLat, cLon, HALF_LAT, 14), found, clusters);
            for (int i = 0; i < clusters.size() && i < MAX_CLUSTERS; i++) {
                Thread.sleep(250);
                parse(get(clusters.get(i)[0], clusters.get(i)[1], GROUP_HALF_LAT, 15), found, new ArrayList<double[]>());
            }
            List<int[]> fresh = distinct(found);
            atLat = lat;
            atLon = lon;
            boolean first = okAt == 0;
            okAt = SystemClock.elapsedRealtime();
            nextAt = okAt + REFRESH_MS;
            failing = false;
            if (paused || off) return; // crossed a border or switched off meanwhile
            boolean changed = !keys(fresh).equals(keys(points));
            if (changed || first) DebugLog.log(TAG, "blitzer: " + fresh.size() + " live cameras around");
            if (changed) {
                publish(fresh);
            }
        } catch (Refused r) {
            failing = true;
            nextAt = SystemClock.elapsedRealtime() + REFUSED_MS;
            DebugLog.log(TAG, "blitzer: server says no (" + r.getMessage() + "), next try in an hour");
        } catch (Throwable t) {
            failing = true;
            nextAt = SystemClock.elapsedRealtime() + RETRY_MS;
            atLat = lat; // or every fix would look like a move, and retry
            atLon = lon;
            DebugLog.log(TAG, "blitzer: update failed: " + t.getClass().getSimpleName());
        }
    }

    private static void publish(final List<int[]> fresh) {
        points = fresh;
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                synchronized (BUSY) { // one merge at a time, so the last one has the latest points
                    Radars.rebuild();
                }
            }
        }, "forsigh-blitzer-merge");
        t.start();
    }

    private static final class Refused extends Exception {
        Refused(int code) {
            super("HTTP " + code);
        }
    }

    private static String get(double lat, double lon, double half, int zoom) throws Exception {
        double wide = half / Math.max(0.3, Math.cos(Math.toRadians(lat)));
        String box = String.format(Locale.ROOT, "%.4f,%.4f,%.4f,%.4f", lat - half, lon - wide, lat + half, lon + wide);
        HttpURLConnection c = (HttpURLConnection) new URL(API + "?type=" + KINDS + "&z=" + zoom + "&box=" + box)
                .openConnection();
        try {
            c.setConnectTimeout(8000);
            c.setReadTimeout(10000);
            c.setRequestProperty("User-Agent", AGENT);
            c.setRequestProperty("Accept", "application/json");
            c.setRequestProperty("Referer", REFERER);
            int code = c.getResponseCode();
            if (code == 401 || code == 403 || code == 429) throw new Refused(code);
            if (code != 200) throw new java.io.IOException("HTTP " + code);
            try (InputStream in = c.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                for (int n; (n = in.read(buf)) > 0; ) {
                    out.write(buf, 0, n);
                    if (out.size() > MAX_BYTES) throw new java.io.IOException("too long");
                }
                return new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            c.disconnect();
        }
    }

    /** Adds the answer's cameras to {@code out} as Radars rows, and its groups (type 1000) to {@code clusters}. */
    static void parse(String json, List<int[]> out, List<double[]> clusters) throws Exception {
        JSONObject answer = new JSONObject(json);
        if (!answer.has("pois")) throw new java.io.IOException("unknown answer"); // null: nothing around
        JSONArray pois = answer.optJSONArray("pois");
        int known = 0;
        for (int i = 0; pois != null && i < pois.length(); i++) {
            JSONObject p = pois.optJSONObject(i);
            if (p == null) continue;
            double lat = p.optDouble("lat", Double.NaN), lon = p.optDouble("lng", Double.NaN);
            if (!(Math.abs(lat) <= 90 && Math.abs(lon) <= 180) || (lat == 0 && lon == 0)) continue;
            String kind = p.optString("type", "").trim();
            if (!kind.equals("1000") && !kind.equals("ts") && !kind.matches("[0-7]")) continue;
            known++;
            if (kind.equals("1000")) {
                clusters.add(new double[]{lat, lon});
                continue;
            }
            if (NoWarnZones.contains(lat, lon)) continue;
            String limit = p.optString("vmax", "").trim();
            boolean red = kind.equals("2") || limit.equalsIgnoreCase("rot");
            int kmh = !red && limit.matches("\\d{2,3}") ? Integer.parseInt(limit) : 0;
            out.add(new int[]{(int) Math.round(lat * 1e6), (int) Math.round(lon * 1e6),
                    kmh <= 150 ? kmh : 0, red ? RED_LIGHT : TEMPORARY, RadarExtras.BLITZER, -1});
        }
        if (pois != null && pois.length() > 0 && known == 0) throw new java.io.IOException("unknown cameras");
    }

    private static List<int[]> distinct(List<int[]> rows) {
        TreeSet<String> seen = new TreeSet<>();
        List<int[]> out = new ArrayList<>();
        for (int[] r : rows) if (seen.add(r[0] + "," + r[1])) out.add(r);
        return out;
    }

    private static TreeSet<String> keys(List<int[]> rows) {
        TreeSet<String> k = new TreeSet<>();
        for (int[] r : rows) k.add(r[0] + "," + r[1] + "," + r[2] + "," + r[3]);
        return k;
    }
}
