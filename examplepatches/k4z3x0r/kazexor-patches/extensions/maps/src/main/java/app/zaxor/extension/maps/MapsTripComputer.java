/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * 100% offline Trip Computer & Fuel / EV Energy Cost Estimator.
 * Tracks distance (Haversine), moving duration, average/max speed, and estimated fuel (L/100km)
 * or EV energy (kWh/100km) consumption & cost in VND, USD, or EUR. Zero network calls.
 * Works both when Live GPS HUD is active AND standalone via its own lightweight LocationListener.
 */
public final class MapsTripComputer {
    private static final double EARTH_RADIUS_M = 6_371_000.0;
    private static final double MIN_STEP_M = 3.0;
    private static final double MAX_PLAUSIBLE_SPEED_MS = 85.0; // ~306 km/h glitch rejection
    private static final double MAX_TOTAL_METERS = 1_000_000_000.0;
    private static final long MAX_MOVING_MS = Long.MAX_VALUE / 2L;
    private static final long MAX_STEP_DT_MS = 30_000L;
    private static final int REANCHOR_REJECT_STREAK = 3;

    private static final Object LISTENER_LOCK = new Object();
    private static LocationManager standaloneLm;
    private static LocationListener standaloneListener;
    private static WeakReference<Activity> listenerHost = new WeakReference<>(null);

    private static volatile boolean active = false;
    private static double totalMeters = 0.0;
    private static long movingMs = 0L;
    private static float maxSpeedMs = 0f;
    private static boolean hasPrev = false;
    private static double prevLat = 0.0;
    private static double prevLng = 0.0;
    private static long prevElapsedMs = 0L;
    private static int consecutiveGlitchRejects = 0;

    private MapsTripComputer() {}

    /** Registers a lightweight GPS/Network listener on MapsActivity when running without Live GPS HUD. */
    public static void onActivityResume(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            if (MapsAppLock.isLockedOrUnauthenticated(activity) || !isActive() || ZaxorMapsPrefs.LIVE_HUD) {
                stopStandaloneListener();
                return;
            }
            boolean hasFine = activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
            boolean hasCoarse = activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
            if (!hasFine && !hasCoarse) return;

            stopStandaloneListener();
            Context appCtx = activity.getApplicationContext();
            LocationManager lm = (LocationManager) (appCtx != null ? appCtx : activity).getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return;

            LocationListener locListener = new LocationListener() {
                @Override public void onLocationChanged(Location loc) {
                    if (loc == null) return;
                    Location effective = MapsVirtualLocation.transform(loc);
                    Location used = effective != null ? effective : loc;
                    onLocationFix(used);
                    MapsElevationAndSlopeHud.onLocationFix(used);
                    MapsDrivingGuard.onLocationFix(used);
                }
                @Override public void onStatusChanged(String p, int s, Bundle e) {}
                @Override public void onProviderEnabled(String p) {}
                @Override public void onProviderDisabled(String p) {}
            };
            boolean registered = false;
            if (hasFine && lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000L, 2f, locListener, Looper.getMainLooper());
                registered = true;
            } else if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 4000L, 5f, locListener, Looper.getMainLooper());
                registered = true;
            }
            if (registered) {
                synchronized (LISTENER_LOCK) {
                    standaloneLm = lm;
                    standaloneListener = locListener;
                    listenerHost = new WeakReference<>(activity);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void onActivityPause(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        synchronized (LISTENER_LOCK) {
            Activity host = listenerHost.get();
            if (host != null && host != activity) return;
        }
        stopStandaloneListener();
    }

    private static void stopStandaloneListener() {
        LocationManager lm;
        LocationListener l;
        synchronized (LISTENER_LOCK) {
            lm = standaloneLm;
            l = standaloneListener;
            standaloneLm = null;
            standaloneListener = null;
            listenerHost = new WeakReference<>(null);
        }
        try {
            if (lm != null && l != null) {
                lm.removeUpdates(l);
            }
        } catch (Throwable ignored) {}
    }

    public static int clampConsumptionX10(int x10) {
        if (x10 < 10) return 10;     // 1.0 L or kWh / 100km
        if (x10 > 400) return 400;   // 40.0 L or kWh / 100km
        return x10;
    }

    public static int clampUnitPrice(int price) {
        if (price < 0) return 0;
        if (price > 200_000) return 200_000;
        return price;
    }

    public static boolean isValidCurrency(String raw) {
        return "VND".equalsIgnoreCase(raw) || "USD".equalsIgnoreCase(raw) || "EUR".equalsIgnoreCase(raw);
    }

    public static String normalizeCurrency(String raw) {
        if ("USD".equalsIgnoreCase(raw)) return "USD";
        if ("EUR".equalsIgnoreCase(raw)) return "EUR";
        return "VND";
    }

    public static synchronized void start() {
        active = true;
        hasPrev = false;
        consecutiveGlitchRejects = 0;
        ZaxorMapsPrefs.recordHit("trip_computer.started");
    }

    public static synchronized void stop() {
        active = false;
        hasPrev = false;
        consecutiveGlitchRejects = 0;
        stopStandaloneListener();
    }

    public static synchronized void reset() {
        totalMeters = 0.0;
        movingMs = 0L;
        maxSpeedMs = 0f;
        hasPrev = false;
        consecutiveGlitchRejects = 0;
    }

    public static boolean isActive() {
        return active && ZaxorMapsPrefs.tripComputerPatched() && !ZaxorMapsPrefs.isMasterPaused();
    }

    public static void onLocationFix(Location loc) {
        if (loc == null || !isActive()) return;
        double lat = loc.getLatitude();
        double lng = loc.getLongitude();
        if (!MapsParkingSpot.isValidLatLng(lat, lng)) return;
        long now = SystemClock.elapsedRealtime();
        float rawSpeed = loc.hasSpeed() ? loc.getSpeed() : 0f;
        float speed = (Float.isFinite(rawSpeed) && rawSpeed > 0f) ? rawSpeed : 0f;
        recordSample(lat, lng, now, speed);
    }

    /** Pure-Java deterministic sampler for unit tests and live GPS fixes. */
    public static synchronized void recordSample(double lat, double lng, long elapsedMs, float speedMs) {
        if (!active || !MapsParkingSpot.isValidLatLng(lat, lng)) return;
        float safeSpeed = (Float.isFinite(speedMs) && speedMs >= 0f && speedMs <= MAX_PLAUSIBLE_SPEED_MS) ? speedMs : 0f;
        if (!hasPrev) {
            prevLat = lat;
            prevLng = lng;
            prevElapsedMs = elapsedMs;
            hasPrev = true;
            consecutiveGlitchRejects = 0;
            return;
        }
        long dtMs = elapsedMs - prevElapsedMs;
        if (dtMs <= 0L) return;
        if (dtMs > MAX_STEP_DT_MS) {
            // Re-anchor cleanly after long pause without adding teleport distance or inflating avgSpeed.
            prevLat = lat;
            prevLng = lng;
            prevElapsedMs = elapsedMs;
            consecutiveGlitchRejects = 0;
            return;
        }
        double dist = haversineMeters(prevLat, prevLng, lat, lng);
        double impliedSpeed = dist / (dtMs / 1000.0);
        if (dist >= MIN_STEP_M && Double.isFinite(impliedSpeed) && impliedSpeed <= MAX_PLAUSIBLE_SPEED_MS) {
            totalMeters = Math.min(MAX_TOTAL_METERS, totalMeters + dist);
            movingMs = Math.min(MAX_MOVING_MS, movingMs + dtMs);
            if (safeSpeed > maxSpeedMs) maxSpeedMs = safeSpeed;
            if ((float) impliedSpeed > maxSpeedMs) maxSpeedMs = (float) impliedSpeed;
            prevLat = lat;
            prevLng = lng;
            prevElapsedMs = elapsedMs;
            consecutiveGlitchRejects = 0;
            ZaxorMapsPrefs.recordHit("trip_computer.sample");
        } else if (impliedSpeed > MAX_PLAUSIBLE_SPEED_MS) {
            consecutiveGlitchRejects++;
            if (consecutiveGlitchRejects >= REANCHOR_REJECT_STREAK) {
                // Recover from a stale initial cell-tower anchor without crediting bogus jump distance.
                prevLat = lat;
                prevLng = lng;
                prevElapsedMs = elapsedMs;
                consecutiveGlitchRejects = 0;
            }
        }
    }

    public static double haversineMeters(double lat1, double lng1, double lat2, double lng2) {
        if (!MapsParkingSpot.isValidLatLng(lat1, lng1) || !MapsParkingSpot.isValidLatLng(lat2, lng2)) return 0.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2.0) * Math.sin(dLng / 2.0);
        double c = 2.0 * Math.atan2(Math.sqrt(Math.max(0.0, a)), Math.sqrt(Math.max(0.0, 1.0 - a)));
        return EARTH_RADIUS_M * c;
    }

    public static double estimateEnergyUnits(double distanceKm, int consumptionX10) {
        if (!Double.isFinite(distanceKm) || distanceKm <= 0.0) return 0.0;
        return distanceKm * (clampConsumptionX10(consumptionX10) / 1000.0);
    }

    public static double estimateCost(double distanceKm, int consumptionX10, int unitPrice) {
        return estimateEnergyUnits(distanceKm, consumptionX10) * clampUnitPrice(unitPrice);
    }

    public static synchronized double distanceKm() {
        return totalMeters / 1000.0;
    }

    public static synchronized long movingTimeMs() {
        return movingMs;
    }

    public static synchronized float maxSpeedKmh() {
        return maxSpeedMs * 3.6f;
    }

    public static synchronized float avgSpeedKmh() {
        if (movingMs < 1000L || totalMeters <= 0.0) return 0f;
        double kmh = (totalMeters / (movingMs / 1000.0)) * 3.6;
        double maxKmh = MAX_PLAUSIBLE_SPEED_MS * 3.6;
        if (!Double.isFinite(kmh) || kmh <= 0.0) return 0f;
        return (float) Math.min(kmh, maxKmh);
    }

    public static String formatCost(double cost, String currency) {
        double safe = (Double.isFinite(cost) && cost >= 0.0) ? cost : 0.0;
        String cur = normalizeCurrency(currency);
        if ("VND".equals(cur)) {
            if (safe >= 1000.0) {
                return String.format(Locale.US, "%.1fk\u20AB", safe / 1000.0);
            }
            return Math.round(safe) + "\u20AB";
        }
        String sym = "EUR".equals(cur) ? "\u20AC" : "$";
        return String.format(Locale.US, "%s%.2f", sym, safe);
    }

    /** Compact segment for Live GPS HUD pill (empty when inactive and zero distance). */
    public static String hudSegment(boolean imperial) {
        if (!ZaxorMapsPrefs.tripComputerPatched() || ZaxorMapsPrefs.isMasterPaused()) return "";
        double km;
        boolean running;
        synchronized (MapsTripComputer.class) {
            km = totalMeters / 1000.0;
            running = active;
        }
        if (!running && km < 0.01) return "";
        double cost = estimateCost(km, ZaxorMapsPrefs.TRIP_CONSUMPTION_X10, ZaxorMapsPrefs.TRIP_UNIT_PRICE);
        String distText = imperial
                ? String.format(Locale.US, "%.1fmi", km * 0.621371)
                : String.format(Locale.US, "%.1fkm", km);
        String costText = ZaxorMapsPrefs.TRIP_UNIT_PRICE > 0
                ? (" " + formatCost(cost, ZaxorMapsPrefs.TRIP_CURRENCY))
                : "";
        return (running ? "TRIP " : "LAST ") + distText + costText;
    }

    public static synchronized String summaryLine(Context ctx, boolean imperial) {
        double km = totalMeters / 1000.0;
        float avgKmh = avgSpeedKmh();
        boolean running = isActive();
        double units = estimateEnergyUnits(km, ZaxorMapsPrefs.TRIP_CONSUMPTION_X10);
        double cost = estimateCost(km, ZaxorMapsPrefs.TRIP_CONSUMPTION_X10, ZaxorMapsPrefs.TRIP_UNIT_PRICE);
        String dist = imperial
                ? String.format(Locale.US, "%.2f mi", km * 0.621371)
                : String.format(Locale.US, "%.2f km", km);
        String unitName = ZaxorMapsPrefs.TRIP_EV_MODE ? "kWh" : "L";
        String avg = imperial
                ? String.format(Locale.US, "%.0f mph", avgKmh * 0.621371f)
                : String.format(Locale.US, "%.0f km/h", avgKmh);
        String state = running ? MapsI18n.t(ctx, "Đang đo", "Running") : MapsI18n.t(ctx, "Tạm dừng", "Paused");
        return String.format(Locale.US, "%s \u00B7 %s \u00B7 %.2f %s (%s) \u00B7 avg %s",
                state, dist, units, unitName, formatCost(cost, ZaxorMapsPrefs.TRIP_CURRENCY), avg);
    }
}
