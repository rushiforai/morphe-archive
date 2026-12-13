/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.SystemClock;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * In-App Virtual GPS & Location Privacy Mask (100% Non-Root, zero Mock Location dev setting).
 *
 * Modes:
 * - MODE_OFF (0): Pass real GPS/Network/Fused locations untouched (default).
 * - MODE_PRIVACY_JITTER (1): Offsets real coordinates by a deterministic per-session vector
 *   within the chosen radius (100m..5000m) and strips extras/altitude/bearing metadata.
 * - MODE_TELEPORT (2): Synthesizes a clean Location at the user-selected lat/lng pin (never
 *   cloning real extras/altitude/bearing, failing closed to default pin if prefs are malformed).
 */
public final class MapsVirtualLocation {
    public static final int MODE_OFF = 0;
    public static final int MODE_PRIVACY_JITTER = 1;
    public static final int MODE_TELEPORT = 2;

    public static final int MIN_JITTER_M = 100;
    public static final int MAX_JITTER_M = 5000;
    public static final String DEFAULT_COORDS = "21.028511, 105.854165";
    private static final double DEFAULT_LAT = 21.028511;
    private static final double DEFAULT_LNG = 105.854165;
    private static final double METERS_PER_DEGREE_LAT = 111_320.0;

    private static final double SESSION_ANGLE_RAD;
    private static final double SESSION_RADIUS_FRAC;
    /** Tracks already-transformed Location instances so downstream callers (e.g. MapsGpxRecorder) never double-jitter. */
    private static final Map<Location, Boolean> TRANSFORMED_FIXES =
            Collections.synchronizedMap(new WeakHashMap<Location, Boolean>());
    /** Maps original caller LocationListener -> live-transforming proxy so removeUpdates unregisters cleanly. */
    private static final Map<LocationListener, LocationListener> WRAPPED_LISTENERS =
            Collections.synchronizedMap(new WeakHashMap<LocationListener, LocationListener>());
    static {
        SecureRandom rng = new SecureRandom();
        SESSION_ANGLE_RAD = rng.nextDouble() * Math.PI * 2.0;
        SESSION_RADIUS_FRAC = 0.55 + rng.nextDouble() * 0.45;
    }

    private MapsVirtualLocation() {}

    public static int clampMode(int mode) {
        if (mode < MODE_OFF || mode > MODE_TELEPORT) return MODE_OFF;
        return mode;
    }

    public static int clampJitterMeters(int meters) {
        if (meters < MIN_JITTER_M) return MIN_JITTER_M;
        if (meters > MAX_JITTER_M) return MAX_JITTER_M;
        return meters;
    }

    public static boolean isActive() {
        return ZaxorMapsPrefs.virtualLocationPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && clampMode(ZaxorMapsPrefs.VIRTUAL_LOC_MODE) != MODE_OFF;
    }

    /** Shims LocationManager.getLastKnownLocation(String) and transforms the returned Location when active. */
    public static Location getLastKnownLocation(LocationManager lm, String provider) {
        if (isActive() && clampMode(ZaxorMapsPrefs.VIRTUAL_LOC_MODE) == MODE_TELEPORT) {
            Location synth = synthesizeTeleportLocation();
            if (synth != null) {
                TRANSFORMED_FIXES.put(synth, Boolean.TRUE);
                return synth;
            }
        }
        Location loc = null;
        if (lm != null && provider != null) {
            try {
                loc = lm.getLastKnownLocation(provider);
            } catch (Throwable ignored) {}
        }
        return transform(loc);
    }

    /** Wraps a LocationListener so live updates respect Virtual GPS / Privacy Jitter dynamically. */
    public static LocationListener wrapListener(final LocationListener delegate) {
        if (delegate == null) return null;
        synchronized (WRAPPED_LISTENERS) {
            LocationListener existing = WRAPPED_LISTENERS.get(delegate);
            if (existing != null) return existing;
            LocationListener wrapper = new LocationListener() {
                @Override
                public void onLocationChanged(Location location) {
                    delegate.onLocationChanged(transform(location));
                }

                @Override
                @SuppressWarnings("deprecation")
                public void onStatusChanged(String provider, int status, Bundle extras) {
                    delegate.onStatusChanged(provider, status, extras);
                }

                @Override
                public void onProviderEnabled(String provider) {
                    delegate.onProviderEnabled(provider);
                }

                @Override
                public void onProviderDisabled(String provider) {
                    delegate.onProviderDisabled(provider);
                }
            };
            WRAPPED_LISTENERS.put(delegate, wrapper);
            return wrapper;
        }
    }

    /** Returns the registered wrapper for a caller listener (or the listener itself if unwrapped). */
    public static LocationListener unwrapListener(LocationListener delegate) {
        if (delegate == null) return null;
        synchronized (WRAPPED_LISTENERS) {
            LocationListener wrapped = WRAPPED_LISTENERS.remove(delegate);
            return wrapped != null ? wrapped : delegate;
        }
    }

    /** Transforms a batch of Locations (API 31+ LocationListener.onLocationChanged(List) / LocationResult.getLocations()). */
    public static List<Location> transformList(List<Location> realList) {
        if (realList == null || !isActive()) return realList;
        List<Location> out = new ArrayList<>(realList.size());
        for (Location loc : realList) {
            Location t = transform(loc);
            if (t != null) out.add(t);
        }
        return out;
    }

    /** Synthesizes a clean Teleport Pin Location (useful when MODE_TELEPORT is active without a hardware fix). */
    public static Location synthesizeTeleportLocation() {
        if (!isActive() || clampMode(ZaxorMapsPrefs.VIRTUAL_LOC_MODE) != MODE_TELEPORT) return null;
        double[] pin = parseCoordinates(ZaxorMapsPrefs.VIRTUAL_LOC_COORDS);
        double lat = pin != null ? pin[0] : DEFAULT_LAT;
        double lng = pin != null ? pin[1] : DEFAULT_LNG;
        Location out = new Location(LocationManager.GPS_PROVIDER);
        out.setLatitude(lat);
        out.setLongitude(lng);
        out.setAccuracy(8.0f);
        out.setSpeed(0f);
        out.setTime(System.currentTimeMillis());
        out.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
        return out;
    }

    /** Transforms an incoming Location fix when Virtual Location or Privacy Jitter is active (strictly idempotent). */
    public static Location transform(Location real) {
        if (!isActive()) return real;
        if (real != null && Boolean.TRUE.equals(TRANSFORMED_FIXES.get(real))) {
            return real;
        }
        int mode = clampMode(ZaxorMapsPrefs.VIRTUAL_LOC_MODE);
        if (mode == MODE_TELEPORT) {
            double[] pin = parseCoordinates(ZaxorMapsPrefs.VIRTUAL_LOC_COORDS);
            double lat = pin != null ? pin[0] : DEFAULT_LAT;
            double lng = pin != null ? pin[1] : DEFAULT_LNG;
            String provider = (real != null && real.getProvider() != null)
                    ? real.getProvider()
                    : LocationManager.GPS_PROVIDER;
            // Construct a clean Location from scratch so real extras/altitude/bearing never leak.
            Location out = new Location(provider);
            out.setLatitude(lat);
            out.setLongitude(lng);
            out.setAccuracy(8.0f);
            out.setSpeed(0f);
            out.setTime(System.currentTimeMillis());
            out.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
            TRANSFORMED_FIXES.put(out, Boolean.TRUE);
            ZaxorMapsPrefs.recordHit("virtual_loc.teleport");
            return out;
        }
        if (mode == MODE_PRIVACY_JITTER && real != null) {
            int radiusM = clampJitterMeters(ZaxorMapsPrefs.VIRTUAL_LOC_JITTER_M);
            double[] shifted = applyOffset(
                    real.getLatitude(),
                    real.getLongitude(),
                    radiusM * SESSION_RADIUS_FRAC,
                    SESSION_ANGLE_RAD);
            Location out = new Location(real);
            out.setLatitude(shifted[0]);
            out.setLongitude(shifted[1]);
            out.setAccuracy(Math.max(real.getAccuracy(), radiusM * 0.25f));
            // Strip potentially identifying extras & fine altitude/bearing metadata.
            out.setExtras(null);
            out.removeAltitude();
            out.removeBearing();
            TRANSFORMED_FIXES.put(out, Boolean.TRUE);
            ZaxorMapsPrefs.recordHit("virtual_loc.jitter");
            return out;
        }
        return real;
    }

    /** Pure-Java Earth-surface offset math (returns clamped finite [lat, lng]). */
    public static double[] applyOffset(double lat, double lng, double distanceMeters, double bearingRad) {
        if (!Double.isFinite(lat) || !Double.isFinite(lng)
                || !Double.isFinite(distanceMeters) || !Double.isFinite(bearingRad)) {
            return new double[] {DEFAULT_LAT, DEFAULT_LNG};
        }
        double safeLat = clampLat(lat);
        double safeLng = normalizeLng(lng);
        double dLat = (distanceMeters * Math.cos(bearingRad)) / METERS_PER_DEGREE_LAT;
        double cosLat = Math.max(0.05, Math.cos(Math.toRadians(safeLat)));
        double dLng = (distanceMeters * Math.sin(bearingRad)) / (METERS_PER_DEGREE_LAT * cosLat);
        return new double[] {clampLat(safeLat + dLat), normalizeLng(safeLng + dLng)};
    }

    /** Parses "lat, lng" or "lat lng" strings into validated finite [lat, lng], or null if invalid. */
    public static double[] parseCoordinates(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > 64) return null;
        String[] parts = trimmed.contains(",") ? trimmed.split(",") : trimmed.split("\\s+");
        if (parts.length != 2) return null;
        try {
            double lat = Double.parseDouble(parts[0].trim());
            double lng = Double.parseDouble(parts[1].trim());
            if (!Double.isFinite(lat) || !Double.isFinite(lng)) return null;
            if (lat < -90.0 || lat > 90.0 || lng < -180.0 || lng > 180.0) return null;
            return new double[] {lat, lng};
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    public static String formatCoords(double lat, double lng) {
        if (!Double.isFinite(lat) || !Double.isFinite(lng)) return DEFAULT_COORDS;
        return String.format(Locale.US, "%.6f, %.6f", clampLat(lat), normalizeLng(lng));
    }

    private static double clampLat(double lat) {
        if (!Double.isFinite(lat)) return 0.0;
        if (lat < -89.999) return -89.999;
        if (lat > 89.999) return 89.999;
        return lat;
    }

    /** O(1) modular longitude normalization into [-180, 180) — immune to IEEE-754 infinite loops. */
    static double normalizeLng(double lng) {
        if (!Double.isFinite(lng)) return 0.0;
        double v = ((lng + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
        return v == -0.0 ? 0.0 : v;
    }

    public static String badgeText() {
        if (!isActive()) return "";
        int mode = clampMode(ZaxorMapsPrefs.VIRTUAL_LOC_MODE);
        if (mode == MODE_TELEPORT) return "VIRTUAL";
        if (mode == MODE_PRIVACY_JITTER) return "PRIVACY";
        return "";
    }
}
