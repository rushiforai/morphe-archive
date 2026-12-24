package io.github.forsigh.waze.extension.audioapps.drive;

import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;

/**
 * The part of the trip Waze does not draw: Waze routes to one stop at a time, so the queued stops
 * get their road path, real leg durations and distances on the map (phone and car) from the public
 * keyless OSRM router; a straight line is shown when it cannot be reached, and failed fetches can
 * be retried after a short cooldown.
 */
final class StopLegs {
    private static final String ROUTER = "https://router.project-osrm.org/route/v1/driving/";
    private static final String TABLE = "https://router.project-osrm.org/table/v1/driving/";
    /** Places per {@link #fetchDetours} call: the router takes 100 points. */
    static final int DETOURS_PER_CALL = 30;
    private static final long RETRY_COOLDOWN_MS = 15_000L;
    private static final int DETOUR_TIMEOUT_MS = 2_500;

    static final class LegData {
        final String key;
        final String[] legKeys;
        final double[] legSec;
        final double[] legMeters;
        final double totalSec;
        final double totalMeters;
        final int[] polyline;

        LegData(String key, String[] legKeys, double[] legSec, double[] legMeters,
                double totalSec, double totalMeters, int[] polyline) {
            this.key = key;
            this.legKeys = legKeys;
            this.legSec = legSec;
            this.legMeters = legMeters;
            this.totalSec = totalSec;
            this.totalMeters = totalMeters;
            this.polyline = polyline;
        }

        /** Seconds for the exact segment (la1,lo1)->(la2,lo2), or -1 if absent. */
        double secFor(double la1, double lo1, double la2, double lo2) {
            if (legKeys == null || legSec == null) return -1;
            String k = segmentKey(la1, lo1, la2, lo2);
            for (int i = 0; i < legKeys.length && i < legSec.length; i++) {
                if (k.equals(legKeys[i])) return legSec[i];
            }
            return -1;
        }
    }

    private static volatile String requestedKey = "";
    private static volatile String shownKey = "";
    private static volatile String failedKey = "";
    private static volatile long failedAt;
    private static volatile LegData latest;

    private StopLegs() {
    }

    static LegData latest() {
        return latest;
    }

    /** Seconds for leg (la1,lo1)->(la2,lo2) from the latest OSRM response, or -1 if unavailable. */
    static double legDurationSec(double la1, double lo1, double la2, double lo2) {
        LegData data = latest;
        return data == null ? -1 : data.secFor(la1, lo1, la2, lo2);
    }

    /** Points {lat, lon} in visiting order; fewer than 2 takes the path away. Main thread. */
    static void show(final List<double[]> points) {
        if (points == null || points.size() < 2) {
            if (!requestedKey.isEmpty() || !shownKey.isEmpty() || latest != null) {
                requestedKey = "";
                shownKey = "";
                failedKey = "";
                latest = null;
                RadarApi.mapLines("stops", null);
            }
            return;
        }
        final String key = key(points);
        if (key.equals(shownKey)) return;
        if (key.equals(requestedKey)) return;
        if (key.equals(failedKey) && SystemClock.elapsedRealtime() - failedAt < RETRY_COOLDOWN_MS) return;
        requestedKey = key;
        final List<double[]> copy = new ArrayList<>(points);
        Drive.fastIo(new Runnable() {
            @Override
            public void run() {
                String body = Net.get(ROUTER + key + "?overview=full&geometries=polyline", 2_000_000);
                LegData data = parseOsrm(key, body);
                if (!key.equals(requestedKey)) return; // the stops changed meanwhile
                int[] path;
                if (data != null) {
                    latest = data;
                    shownKey = key;
                    failedKey = "";
                    path = data.polyline;
                    Drive.log("stops: path to the queued stops drawn (" + path.length / 2 + " pts, "
                            + Math.round(data.totalSec / 60.0) + " min)");
                } else {
                    requestedKey = "";
                    failedKey = key;
                    failedAt = SystemClock.elapsedRealtime();
                    path = straight(copy);
                    Drive.log("stops: OSRM unreachable, straight line drawn (retry allowed after cooldown)");
                }
                List<int[]> lines = new ArrayList<>();
                lines.add(path);
                RadarApi.mapLines("stops", lines);
                if (data != null) {
                    Drive.MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            StopsEtaUi.refresh();
                        }
                    });
                }
            }
        });
    }

    /**
     * Parses an OSRM route JSON response into geometry and per-leg durations/distances.
     * Returns null when the JSON is invalid or has fewer than 2 polyline points. Pure.
     */
    static LegData parseOsrm(String key, String json) {
        if (json == null || json.isEmpty()) return null;
        try {
            JSONObject root = new JSONObject(json);
            JSONArray routes = root.optJSONArray("routes");
            if (routes == null || routes.length() == 0) return null;
            JSONObject route = routes.getJSONObject(0);
            int[] path = decode(route.getString("geometry"));
            if (path.length < 4) return null;

            String[] segKeys = buildSegmentKeys(key);
            JSONArray legs = route.optJSONArray("legs");
            int n = legs == null ? 0 : legs.length();
            double[] legSec = new double[n];
            double[] legMeters = new double[n];
            double totalSec = 0;
            double totalMeters = 0;
            for (int i = 0; i < n; i++) {
                JSONObject leg = legs.getJSONObject(i);
                double sec = leg.optDouble("duration", -1);
                double dist = leg.optDouble("distance", -1);
                legSec[i] = sec;
                legMeters[i] = dist;
                if (sec > 0) totalSec += sec;
                if (dist > 0) totalMeters += dist;
            }
            if (totalSec <= 0) totalSec = route.optDouble("duration", 0);
            if (totalMeters <= 0) totalMeters = route.optDouble("distance", 0);
            return new LegData(key, segKeys, legSec, legMeters, totalSec, totalMeters, path);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String[] buildSegmentKeys(String key) {
        if (key == null || key.isEmpty()) return new String[0];
        String[] pts = key.split(";");
        if (pts.length < 2) return new String[0];
        String[] out = new String[pts.length - 1];
        for (int i = 0; i < pts.length - 1; i++) {
            out[i] = pts[i] + ";" + pts[i + 1];
        }
        return out;
    }

    /**
     * Real detours {seconds, metres} of places near the route, from one call to the router: three
     * points {lat, lon} per place (on the route before it, the place, on the route after it). A null
     * entry is a place the router cannot reach; null when it did not answer. IO thread.
     */
    static int[][] fetchDetours(List<double[]> points) {
        return parseDetours(Net.get(TABLE + key(points) + "?annotations=duration,distance", 2_000_000,
                DETOUR_TIMEOUT_MS, 2 * DETOUR_TIMEOUT_MS), points.size() / 3);
    }

    /** {seconds, metres} for {@code n} places from an OSRM table answer, see {@link #fetchDetours}. Pure. */
    static int[][] parseDetours(String json, int n) {
        if (json == null || json.isEmpty()) return null;
        try {
            JSONObject o = new JSONObject(json);
            JSONArray sec = o.getJSONArray("durations"), m = o.getJSONArray("distances");
            int[][] out = new int[n][];
            for (int i = 0; i < n; i++) {
                double s = extra(sec, 3 * i), d = extra(m, 3 * i);
                if (!Double.isNaN(s) && !Double.isNaN(d)) {
                    out[i] = new int[] {Math.max(0, (int) Math.round(s)), Math.max(0, (int) Math.round(d))};
                }
            }
            return out;
        } catch (Throwable t) {
            return null;
        }
    }

    /** What going through point i + 1 adds between points i and i + 2; NaN when one is unreachable. */
    private static double extra(JSONArray table, int i) throws Exception {
        return table.getJSONArray(i).optDouble(i + 1) + table.getJSONArray(i + 1).optDouble(i + 2)
                - table.getJSONArray(i).optDouble(i + 2);
    }

    static String segmentKey(double la1, double lo1, double la2, double lo2) {
        return String.format(Locale.US, "%.5f,%.5f;%.5f,%.5f", lo1, la1, lo2, la2);
    }

    /** "lon,lat;lon,lat;…" with 5 decimals (about 1 m): the router's coordinates, and the cache key. Pure. */
    static String key(List<double[]> points) {
        StringBuilder sb = new StringBuilder();
        for (double[] p : points) {
            if (sb.length() > 0) sb.append(';');
            sb.append(String.format(Locale.US, "%.5f,%.5f", p[1], p[0]));
        }
        return sb.toString();
    }

    /** {latE6, lonE6, …} through the points. Pure. */
    static int[] straight(List<double[]> points) {
        int[] out = new int[points.size() * 2];
        for (int i = 0; i < points.size(); i++) {
            out[2 * i] = (int) Math.round(points.get(i)[0] * 1e6);
            out[2 * i + 1] = (int) Math.round(points.get(i)[1] * 1e6);
        }
        return out;
    }

    /** An encoded polyline (precision 5) as {latE6, lonE6, …}. Pure. */
    static int[] decode(String s) {
        List<Integer> out = new ArrayList<>();
        int i = 0, lat = 0, lon = 0;
        while (i < s.length()) {
            int[] r = next(s, i);
            lat += r[0];
            r = next(s, r[1]);
            lon += r[0];
            i = r[1];
            out.add(lat * 10);
            out.add(lon * 10);
        }
        int[] a = new int[out.size()];
        for (int k = 0; k < a.length; k++) a[k] = out.get(k);
        return a;
    }

    private static int[] next(String s, int i) {
        int result = 0, shift = 0, b;
        do {
            b = s.charAt(i++) - 63;
            result |= (b & 0x1f) << shift;
            shift += 5;
        } while (b >= 0x20);
        return new int[] {(result & 1) != 0 ? ~(result >> 1) : result >> 1, i};
    }
}
