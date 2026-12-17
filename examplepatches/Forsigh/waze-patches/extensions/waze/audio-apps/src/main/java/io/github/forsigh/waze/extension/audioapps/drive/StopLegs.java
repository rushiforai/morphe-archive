package io.github.forsigh.waze.extension.audioapps.drive;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;

/**
 * The part of the trip Waze does not draw: Waze routes to one stop at a time, so the queued stops
 * get their road path on the map (phone and car) from Waze's stop through each queued stop to the
 * destination, like a single route. Road geometry from the public keyless OSRM router; a straight
 * line when it cannot be reached.
 */
final class StopLegs {
    private static final String ROUTER = "https://router.project-osrm.org/route/v1/driving/";
    private static volatile String shownKey = "";

    private StopLegs() {
    }

    /** Points {lat, lon} in visiting order; fewer than 2 takes the path away. Main thread. */
    static void show(final List<double[]> points) {
        if (points.size() < 2) {
            if (!shownKey.isEmpty()) {
                shownKey = "";
                RadarApi.mapLines("stops", null);
            }
            return;
        }
        final String key = key(points);
        if (key.equals(shownKey)) return;
        shownKey = key;
        Drive.fastIo(new Runnable() {
            @Override
            public void run() {
                int[] path = null;
                String body = Net.get(ROUTER + key + "?overview=full&geometries=polyline", 2_000_000);
                try {
                    if (body != null) {
                        JSONArray routes = new JSONObject(body).optJSONArray("routes");
                        if (routes != null && routes.length() > 0) {
                            path = decode(routes.getJSONObject(0).getString("geometry"));
                        }
                    }
                } catch (Throwable t) {
                    Drive.log("stops: path unreadable " + t);
                }
                if (path == null || path.length < 4) path = straight(points);
                if (!key.equals(shownKey)) return; // the stops changed meanwhile
                List<int[]> lines = new ArrayList<>();
                lines.add(path);
                RadarApi.mapLines("stops", lines);
                Drive.log("stops: path to the queued stops drawn (" + path.length / 2 + " points)");
            }
        });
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
