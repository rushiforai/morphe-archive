package io.github.forsigh.waze.extension.audioapps.drive;

import android.location.Location;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Weather hazards on the route at the hour the car gets there: ice, snow, fog, hail, thunderstorms,
 * strong wind. Source: Open-Meteo (free, no key, worldwide), one request for points every
 * {@link #STEP_KM} km of the route, each read at its estimated time of arrival.
 */
final class Weather {
    static final int STEP_KM = 20;
    static final int MAX_POINTS = 40;
    static final long REFRESH_MS = 30 * 60_000L;
    static final long RETRY_MS = 2 * 60_000L;
    private static final int AHEAD_SHOW_M = 60_000;

    static final int ICE = 0, HAIL = 1, SNOW = 2, FOG = 3, STORM = 4, WIND = 5;

    /** Hazards: {along m, kind, epoch s, value (gust km/h)}. */
    private static volatile List<double[]> hazards = new ArrayList<>();
    private static RouteTracker.Route fetchedFor;
    private static long fetchedAt;
    private static boolean fetching;

    private Weather() {
    }

    static void onRoute(RouteTracker.Route r) {
        if (r == null) {
            hazards = new ArrayList<>();
            fetchedFor = null;
            Hud.clear("weather");
            return;
        }
        if (DriveConfig.on(DriveConfig.WEATHER)) fetch(r, 0);
    }

    static void onFix(RouteTracker.Route r, RouteTracker.Fit at, Location f) {
        if (!DriveConfig.on(DriveConfig.WEATHER) || r == null) {
            Hud.clear("weather");
            return;
        }
        if (r != fetchedFor || refreshDue(fetchedAt, Drive.now())) fetch(r, at == null ? 0 : at.along);
        if (at == null) return;
        double[] next = null;
        for (double[] h : hazards) {
            if (h[0] >= at.along - 500 && h[0] - at.along <= AHEAD_SHOW_M) {
                next = h;
                break;
            }
        }
        if (next == null) {
            Hud.clear("weather");
            return;
        }
        double d = Math.max(0, next[0] - at.along);
        Hud.set("weather", T.f("%1$s in %2$s (around %3$s)", name((int) next[1], next[3]),
                RadarApi.distance((int) d), clock((long) next[2])), Hud.BLUE, next[1] == ICE ? 65 : 40, 5000);
    }

    private static void fetch(final RouteTracker.Route r, final double fromAlong) {
        if (fetching) return;
        fetching = true;
        fetchedFor = r;
        fetchedAt = Drive.now();
        final double kmh = averageKmh(r);
        Drive.io(new Runnable() {
            @Override
            public void run() {
                List<double[]> found = null;
                try {
                    found = query(r, fromAlong, kmh);
                } catch (Throwable t) {
                    Drive.log("weather: " + t);
                }
                final List<double[]> result = found;
                Drive.MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        fetching = false;
                        if (r != fetchedFor) return;
                        if (result == null) {
                            fetchedAt = failureTimestamp(Drive.now());
                            return;
                        }
                        hazards = result;
                        Drive.log("weather: " + result.size() + " hazards on the route");
                        if (!result.isEmpty()) {
                            double[] h = result.get(0);
                            CarNotice.show(T.t("Weather on the route"), T.f("%1$s in %2$s",
                                    name((int) h[1], h[3]), RadarApi.distance((int) Math.max(0, h[0] - fromAlong))), 8000);
                        }
                    }
                });
            }
        });
    }

    /** Timestamp recorded on a transient fetch failure so the next retry happens in {@link #RETRY_MS}. Pure. */
    static long failureTimestamp(long nowMs) {
        return nowMs - REFRESH_MS + RETRY_MS;
    }

    /** True when the weather forecast for the current route is due for a refresh. Pure. */
    static boolean refreshDue(long lastFetchedAt, long nowMs) {
        return nowMs - lastFetchedAt > REFRESH_MS;
    }

    /** Average speed of the route (km/h) from Waze's answer, else 95 on long trips / 75 otherwise. */
    static double averageKmh(RouteTracker.Route r) {
        double best = 0, diff = Double.MAX_VALUE;
        for (Routes.Alt a : Routes.last()) {
            if (a.seconds <= 0 || a.meters <= 0) continue;
            double d = Math.abs(a.meters - r.length());
            if (d < diff) {
                diff = d;
                best = a.meters / (double) a.seconds * 3.6;
            }
        }
        if (diff > r.length() * 0.25) return r.length() >= 100_000 ? 95 : 75;
        return best > 10 && best < 160 ? best : (r.length() >= 100_000 ? 95 : 75);
    }

    private static List<double[]> query(RouteTracker.Route r, double fromAlong, double kmh) throws Exception {
        double len = r.length();
        double step = Math.max(STEP_KM * 1000.0, (len - fromAlong) / MAX_POINTS);
        List<double[]> pts = new ArrayList<>(); // {along, lat, lon, eta epoch s}
        long now = System.currentTimeMillis() / 1000;
        for (double s = fromAlong; s <= len && pts.size() < MAX_POINTS; s += step) {
            double[] p = RouteTracker.pointAt(r, s);
            pts.add(new double[] {s, p[0], p[1], now + (long) ((s - fromAlong) / (kmh / 3.6))});
        }
        if (pts.isEmpty()) return new ArrayList<>();
        StringBuilder la = new StringBuilder(), lo = new StringBuilder();
        for (double[] p : pts) {
            la.append(la.length() == 0 ? "" : ",").append(String.format(Locale.ROOT, "%.4f", p[1]));
            lo.append(lo.length() == 0 ? "" : ",").append(String.format(Locale.ROOT, "%.4f", p[2]));
        }
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + la + "&longitude=" + lo
                + "&hourly=temperature_2m,precipitation,weather_code,wind_gusts_10m,visibility"
                + "&forecast_days=3&timezone=UTC&timeformat=unixtime";
        String body = Net.get(url, 4_000_000);
        if (body == null) return null;
        List<JSONObject> places = new ArrayList<>();
        String trimmed = body.trim();
        if (trimmed.startsWith("[")) {
            JSONArray arr = new JSONArray(trimmed);
            for (int i = 0; i < arr.length(); i++) places.add(arr.getJSONObject(i));
        } else {
            places.add(new JSONObject(trimmed));
        }
        List<double[]> out = new ArrayList<>();
        int lastKind = -1;
        double lastAlong = -1e9;
        for (int i = 0; i < pts.size() && i < places.size(); i++) {
            JSONObject h = places.get(i).optJSONObject("hourly");
            if (h == null) continue;
            JSONArray time = h.optJSONArray("time");
            if (time == null) continue;
            int idx = nearestHour(time, (long) pts.get(i)[3]);
            if (idx < 0) continue;
            double temp = at(h, "temperature_2m", idx);
            double rain = at(h, "precipitation", idx);
            int code = (int) at(h, "weather_code", idx);
            double gust = at(h, "wind_gusts_10m", idx);
            double vis = at(h, "visibility", idx);
            int kind = classify(code, temp, rain, gust, vis);
            if (kind < 0) continue;
            // one entry per stretch of the same hazard
            if (kind == lastKind && pts.get(i)[0] - lastAlong <= step * 1.5) {
                lastAlong = pts.get(i)[0];
                continue;
            }
            lastKind = kind;
            lastAlong = pts.get(i)[0];
            out.add(new double[] {pts.get(i)[0], kind, time.optLong(idx), gust});
        }
        return out;
    }

    /** The hazard of one forecast hour, or -1 (pure, for tests). */
    static int classify(int code, double temp, double rain, double gust, double visibility) {
        if (code == 56 || code == 57 || code == 66 || code == 67) return ICE;
        if (!Double.isNaN(temp) && temp <= 0.5 && !Double.isNaN(rain) && rain > 0.1 && !isSnow(code)) return ICE;
        if (code == 96 || code == 99) return HAIL;
        if (isSnow(code)) return SNOW;
        if (code == 45 || code == 48 || (!Double.isNaN(visibility) && visibility < 300)) return FOG;
        if (code == 95) return STORM;
        if (!Double.isNaN(gust) && gust >= 70) return WIND;
        return -1;
    }

    private static boolean isSnow(int code) {
        return (code >= 71 && code <= 77) || code == 85 || code == 86;
    }

    private static int nearestHour(JSONArray time, long eta) {
        int best = -1;
        long diff = Long.MAX_VALUE;
        for (int i = 0; i < time.length(); i++) {
            long d = Math.abs(time.optLong(i) - eta);
            if (d < diff) {
                diff = d;
                best = i;
            }
        }
        return diff <= 2 * 3600 ? best : -1;
    }

    private static double at(JSONObject h, String key, int i) {
        JSONArray a = h.optJSONArray(key);
        if (a == null || i >= a.length() || a.isNull(i)) return Double.NaN;
        return a.optDouble(i, Double.NaN);
    }

    static String name(int kind, double gust) {
        switch (kind) {
            case ICE: return T.t("Ice risk");
            case HAIL: return T.t("Hail");
            case SNOW: return T.t("Snow");
            case FOG: return T.t("Fog");
            case STORM: return T.t("Thunderstorm");
            default: return T.f("Strong wind %1$d %2$s", RadarApi.speed((int) Math.round(gust)), RadarApi.speedUnit());
        }
    }

    private static String clock(long epochS) {
        return new SimpleDateFormat("HH:mm", Locale.ROOT).format(new Date(epochS * 1000));
    }
}
