/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Locale;

/**
 * 100% clean-room KazeXor Average-Speed Section Control, Target-Arrival Late Guard,
 * Jumbo High-Contrast Turn Banner, Live Open-Meteo Zero-Key Weather Pill,
 * and Pure-Math Offline Solar Azimuth / Sun-Glare Compass.
 */
public final class MapsSectionControlAndWeatherEngine {

    private static final String TAG_WEATHER_PILL = "zaxor_maps_weather_pill";
    private static final String TAG_SECTION_PILL = "zaxor_maps_section_pill";
    private static final long WEATHER_TTL_MS = 20L * 60L * 1000L;
    private static final long WEATHER_MIN_COOLDOWN_MS = 90L * 1000L;
    private static final long WEATHER_STALE_MS = 30L * 60L * 1000L;
    public static final double DEFAULT_WEATHER_INTERVAL_KM = 15.0;

    private static volatile long sectionStartMs = 0L;
    private static volatile double sectionDistanceM = 0.0;
    private static volatile double sectionLimitKmh = 80.0;
    private static volatile double sectionTotalM = 5000.0;
    private static volatile boolean sectionActive = false;

    private static volatile long lastWeatherFetchMs = 0L;
    private static volatile long lastWeatherSuccessMs = 0L;
    private static volatile double lastWeatherLat = Double.NaN;
    private static volatile double lastWeatherLon = Double.NaN;
    private static volatile String cachedWeatherBadge = "";
    private static volatile java.lang.ref.WeakReference<TextView> liveWeatherPillRef =
            new java.lang.ref.WeakReference<>(null);

    private MapsSectionControlAndWeatherEngine() {}

    /** Computes current average speed (km/h) over elapsed distance & time. */
    public static double computeAverageSpeedKmh(double distanceMeters, long elapsedMs) {
        if (distanceMeters <= 0.0 || elapsedMs <= 0L) return 0.0;
        return (distanceMeters / 1000.0) / (elapsedMs / 3_600_000.0);
    }

    /**
     * Computes maximum safe speed (km/h) for the remaining section so total average stays <= limitKmh.
     */
    public static double computeSafeRemainingSpeedKmh(
            double totalSectionMeters, double coveredMeters, long elapsedMs, double limitKmh) {
        if (totalSectionMeters <= coveredMeters || limitKmh <= 0.0) return limitKmh;
        double totalAllowedSec = (totalSectionMeters / 1000.0) / limitKmh * 3600.0;
        double remainingSec = totalAllowedSec - (elapsedMs / 1000.0);
        if (remainingSec <= 1.0) return 0.0;
        double remainingKm = (totalSectionMeters - coveredMeters) / 1000.0;
        return Math.min(limitKmh * 1.25, remainingKm / (remainingSec / 3600.0));
    }

    /** Formats Target-Arrival countdown delta ("Early +6m" or "Late -4m"). */
    public static String formatArrivalDelta(long targetEpochMs, long etaEpochMs, boolean vi) {
        long diffMin = Math.round((targetEpochMs - etaEpochMs) / 60_000.0);
        if (diffMin >= 0) {
            return vi ? ("Sớm +" + diffMin + "p") : ("Early +" + diffMin + "m");
        }
        return vi ? ("Trễ " + diffMin + "p") : ("Late " + diffMin + "m");
    }

    /**
     * Pure-math offline solar elevation & azimuth approximation (degrees) for Sun-Glare warnings.
     * Returns {azimuthDeg [0..360), elevationDeg [-90..90]}.
     */
    public static double[] computeSolarPosition(double latDeg, double lonDeg, int dayOfYear, double utcHour) {
        double declRad = Math.toRadians(23.44 * Math.sin(Math.toRadians((360.0 / 365.0) * (dayOfYear - 81))));
        double latRad = Math.toRadians(latDeg);
        double solarTime = utcHour + (lonDeg / 15.0);
        double hourAngleRad = Math.toRadians(15.0 * (solarTime - 12.0));

        double sinElev = Math.sin(latRad) * Math.sin(declRad)
                + Math.cos(latRad) * Math.cos(declRad) * Math.cos(hourAngleRad);
        sinElev = Math.max(-1.0, Math.min(1.0, sinElev));
        double elevRad = Math.asin(sinElev);

        double cosAz = (Math.sin(declRad) - Math.sin(elevRad) * Math.sin(latRad))
                / Math.max(1e-6, Math.cos(elevRad) * Math.cos(latRad));
        cosAz = Math.max(-1.0, Math.min(1.0, cosAz));
        double azDeg = Math.toDegrees(Math.acos(cosAz));
        if (Math.sin(hourAngleRad) > 0) {
            azDeg = 360.0 - azDeg;
        }
        return new double[]{azDeg, Math.toDegrees(elevRad)};
    }

    /** Returns true when driving heading faces directly into low-angle sun glare (elevation 3°..28°, within ±25°). */
    public static boolean isSunGlareWarning(double headingDeg, double sunAzimuthDeg, double sunElevationDeg) {
        if (sunElevationDeg < 3.0 || sunElevationDeg > 28.0) return false;
        double diff = Math.abs(((headingDeg - sunAzimuthDeg + 540.0) % 360.0) - 180.0);
        return diff <= 25.0;
    }

    public static String parseOpenMeteoBadge(String json) {
        return parseOpenMeteoBadge(json, ZaxorMapsPrefs.HUD_IMPERIAL);
    }

    public static String parseOpenMeteoBadge(String json, boolean imperial) {
        if (json == null || json.trim().isEmpty()) return "";
        try {
            JSONObject root = new JSONObject(json);
            JSONObject cur = root.optJSONObject("current_weather");
            if (cur == null) return "";
            double temp = cur.optDouble("temperature", Double.NaN);
            int code = cur.optInt("weathercode", 0);
            if (Double.isNaN(temp)) return "";
            String icon = code >= 51 ? "🌧" : (code >= 2 ? "⛅" : "☀");
            if (imperial) {
                double tempF = temp * 9.0 / 5.0 + 32.0;
                return String.format(Locale.US, "%s %.0f°F", icon, tempF);
            }
            return String.format(Locale.US, "%s %.0f°C", icon, temp);
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Formats Average-Speed Section Control pill respecting Metric (km/h) or Imperial (mph) (#250). */
    public static String formatSectionPillLabel(double avgKmh, boolean active, boolean imperial) {
        if (!active) return "⏱ AVG Zone (Tap)";
        if (imperial) {
            return String.format(Locale.US, "⏱ AVG %.0f mph", avgKmh * 0.621371);
        }
        return String.format(Locale.US, "⏱ AVG %.0f km/h", avgKmh);
    }

    /** Pure Haversine great-circle distance in kilometers (MAP-FR-NEW-01). */
    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        if (Double.isNaN(lat1) || Double.isNaN(lon1) || Double.isNaN(lat2) || Double.isNaN(lon2)) {
            return Double.POSITIVE_INFINITY;
        }
        final double R = 6371.0088;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0.0, 1.0 - a)));
        return R * c;
    }

    /**
     * Pure refresh policy for long-distance Route Weather HUD (MAP-FR-NEW-01):
     * refreshes every 10-20 km traveled (respecting a 90s API rate-limit cooldown) OR after TTL expiry.
     */
    public static boolean shouldRefreshRouteWeather(
            double lastLat, double lastLon,
            double curLat, double curLon,
            long lastFetchMs, long nowMs,
            double intervalKm,
            boolean hasCachedBadge
    ) {
        if (Double.isNaN(curLat) || Double.isNaN(curLon)) return false;
        long elapsed = nowMs - lastFetchMs;
        if (!hasCachedBadge) {
            return lastFetchMs <= 0L || elapsed >= WEATHER_MIN_COOLDOWN_MS;
        }
        if (elapsed < WEATHER_MIN_COOLDOWN_MS) {
            return false;
        }
        double clampedInterval = Math.max(5.0, Math.min(50.0, intervalKm > 0.0 ? intervalKm : DEFAULT_WEATHER_INTERVAL_KM));
        double movedKm = haversineKm(lastLat, lastLon, curLat, curLon);
        return movedKm >= clampedInterval || elapsed >= WEATHER_TTL_MS;
    }

    /** Formats compact corner weather label with stale-data age indicator when older than 30 min. */
    public static String formatRouteWeatherLabel(String badge, long lastSuccessMs, long nowMs) {
        if (badge == null || badge.isEmpty()) {
            return "☁ --";
        }
        if (lastSuccessMs > 0L && (nowMs - lastSuccessMs) > WEATHER_STALE_MS) {
            long mins = Math.max(31L, (nowMs - lastSuccessMs) / 60_000L);
            return badge + " · " + mins + "m";
        }
        return badge;
    }

    public static void fetchWeatherAsync(final double lat, final double lon) {
        if (!ZaxorMapsPrefs.weatherAndSunGlarePatched() || !ZaxorMapsPrefs.LIVE_WEATHER_PILL) return;
        final long now = System.currentTimeMillis();
        double intervalKm = ZaxorMapsPrefs.WEATHER_INTERVAL_KM > 0
                ? ZaxorMapsPrefs.WEATHER_INTERVAL_KM : DEFAULT_WEATHER_INTERVAL_KM;
        if (!shouldRefreshRouteWeather(
                lastWeatherLat, lastWeatherLon, lat, lon, lastWeatherFetchMs, now, intervalKm,
                !cachedWeatherBadge.isEmpty())) {
            return;
        }
        lastWeatherFetchMs = now;
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                try {
                    String u = String.format(Locale.US,
                            "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current_weather=true",
                            lat, lon);
                    conn = (HttpURLConnection) new URL(u).openConnection();
                    conn.setConnectTimeout(4500);
                    conn.setReadTimeout(5000);
                    if (conn.getResponseCode() == 200) {
                        StringBuilder sb = new StringBuilder();
                        try (BufferedReader br = new BufferedReader(
                                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                            String line;
                            while ((line = br.readLine()) != null) sb.append(line);
                        }
                        String badge = parseOpenMeteoBadge(sb.toString());
                        if (!badge.isEmpty()) {
                            cachedWeatherBadge = badge;
                            lastWeatherSuccessMs = System.currentTimeMillis();
                            lastWeatherLat = lat;
                            lastWeatherLon = lon;
                            ZaxorMapsPrefs.recordHit("weather.open_meteo_ok");
                            final TextView pill = liveWeatherPillRef.get();
                            if (pill != null) {
                                final String updated = formatRouteWeatherLabel(badge, lastWeatherSuccessMs, lastWeatherSuccessMs);
                                pill.post(() -> pill.setText(updated));
                            }
                        }
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }
        }, "zaxor-maps-weather");
        t.setDaemon(true);
        t.start();
    }

    public static void toggleSectionControl() {
        sectionActive = !sectionActive;
        if (sectionActive) {
            sectionStartMs = System.currentTimeMillis();
            sectionDistanceM = 0.0;
        }
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        if (ZaxorMapsPrefs.isMasterPaused()) {
            removeByTag(activity, TAG_WEATHER_PILL);
            removeByTag(activity, TAG_SECTION_PILL);
            return;
        }
        if (ZaxorMapsPrefs.weatherAndSunGlarePatched()
                && (ZaxorMapsPrefs.LIVE_WEATHER_PILL || ZaxorMapsPrefs.SUN_GLARE_COMPASS)) {
            attachWeatherAndSunPill(activity);
        } else {
            removeByTag(activity, TAG_WEATHER_PILL);
        }
        if (ZaxorMapsPrefs.sectionControlPatched() && ZaxorMapsPrefs.SECTION_CONTROL_ENABLED) {
            attachSectionPill(activity);
        } else {
            removeByTag(activity, TAG_SECTION_PILL);
        }
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        removeByTag(activity, TAG_WEATHER_PILL);
        removeByTag(activity, TAG_SECTION_PILL);
    }

    private static void attachWeatherAndSunPill(Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            removeByTag(activity, TAG_WEATHER_PILL);

            // MAP-FR-NEW-01: Respect location permissions strictly — never fabricate coordinates or weather data.
            Location loc = MapsLiveHud.resolveBestKnownLocation(activity);
            if (loc != null && ZaxorMapsPrefs.LIVE_WEATHER_PILL) {
                fetchWeatherAsync(loc.getLatitude(), loc.getLongitude());
            }
            String text = formatRouteWeatherLabel(cachedWeatherBadge, lastWeatherSuccessMs, System.currentTimeMillis());
            if (loc != null && ZaxorMapsPrefs.SUN_GLARE_COMPASS) {
                Calendar cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
                double utcHr = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0;
                double[] sun = computeSolarPosition(loc.getLatitude(), loc.getLongitude(), cal.get(Calendar.DAY_OF_YEAR), utcHr);
                text += String.format(Locale.US, " • ☀%.0f°", sun[0]);
            }

            TextView tv = new TextView(activity);
            tv.setTag(TAG_WEATHER_PILL);
            tv.setText(text);
            liveWeatherPillRef = new java.lang.ref.WeakReference<>(tv);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            tv.setTextColor(Color.WHITE);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setPadding(dp(activity, 9), dp(activity, 4), dp(activity, 9), dp(activity, 4));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xD80C4A6E);
            bg.setCornerRadius(dp(activity, 12));
            bg.setStroke(dp(activity, 1), 0x8038BDF8);
            tv.setBackground(bg);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = dp(activity, 154);
            lp.rightMargin = dp(activity, 12);
            root.addView(tv, lp);
        } catch (Throwable ignored) {}
    }

    private static void attachSectionPill(final Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            removeByTag(activity, TAG_SECTION_PILL);

            final TextView tv = new TextView(activity);
            tv.setTag(TAG_SECTION_PILL);
            double avgKmh = sectionActive
                    ? computeAverageSpeedKmh(sectionDistanceM, Math.max(1000L, System.currentTimeMillis() - sectionStartMs))
                    : 0.0;
            tv.setText(formatSectionPillLabel(avgKmh, sectionActive, ZaxorMapsPrefs.HUD_IMPERIAL));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            tv.setTextColor(Color.WHITE);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setPadding(dp(activity, 9), dp(activity, 4), dp(activity, 9), dp(activity, 4));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(sectionActive ? 0xE07C2D12 : 0xD81F2937);
            bg.setCornerRadius(dp(activity, 12));
            bg.setStroke(dp(activity, 1), 0x99F59E0B);
            tv.setBackground(bg);
            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleSectionControl();
                    attachSectionPill(activity);
                    ZaxorMapsPrefs.recordHit("section.toggled");
                }
            });

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.START;
            lp.topMargin = dp(activity, 190);
            lp.leftMargin = dp(activity, 12);
            root.addView(tv, lp);
        } catch (Throwable ignored) {}
    }

    private static void removeByTag(Activity activity, String tag) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            View v = root.findViewWithTag(tag);
            if (v != null) root.removeView(v);
        } catch (Throwable ignored) {}
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }
}
