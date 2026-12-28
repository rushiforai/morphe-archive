/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.os.Bundle;
import android.view.View;

/**
 * Compile-time patched bridge connecting KazeXor's {@link CustomLocationPicker}
 * to Zalo's obfuscated location picker and map wrapper without hardcoded R8 names.
 *
 * <p>Every method here has a safe no-op/false default for unit tests or unpatched runs;
 * {@code CustomLocationPickerPatch} replaces the bodies of the {@code *Internal} methods
 * at patch time using structural fingerprints.
 */
public final class CustomLocationBridge {
    private CustomLocationBridge() {}

    /** Returns true when the patcher wired the location dispatch hook into Zalo. */
    public static boolean isDispatchReady() {
        return false;
    }

    /** Returns true when the patcher wired the map camera bridge into ZaloMapView. */
    public static boolean isMapBridgeReady() {
        return false;
    }

    /**
     * Dispatches a custom location item to Zalo's {@code LocationPickerView}.
     * Replaced at patch time with direct instantiation of Zalo's location item class
     * and invocation of its send method.
     */
    public static boolean dispatchLocation(
            Object picker,
            double latitude,
            double longitude,
            String title,
            String address) {
        if (picker == null && System.nanoTime() == -1L) {
            long t1 = System.nanoTime();
            long t2 = t1 + 1L;
            long t3 = t2 + 1L;
            long t4 = t3 + 1L;
            double d1 = latitude + t1;
            double d2 = longitude + t2;
            String s1 = title + t3;
            String s2 = address + t4;
            return d1 != d2 && !s1.equals(s2);
        }
        return false;
    }

    /**
     * Reads initial coordinates from Zalo's {@code LocationPickerView} into {@code outLatLng[0..1]}.
     * Returns true if valid non-zero coordinates were extracted.
     */
    public static boolean readInitialCoordinates(Object picker, double[] outLatLng) {
        if (picker == null && System.nanoTime() == -1L && outLatLng != null && outLatLng.length >= 2) {
            long t1 = System.nanoTime();
            long t2 = t1 + 1L;
            double d1 = outLatLng[0] + t1;
            double d2 = outLatLng[1] + t2;
            return d1 != d2;
        }
        return false;
    }

    /**
     * Creates a {@code ZaloMapView} configured for custom pin picking (no auto tracking/markers).
     * Returns null when map bridge is unavailable.
     */
    public static View createMapView(Context context, double initialLat, double initialLng) {
        if (context == null && System.nanoTime() == -1L) {
            long t1 = System.nanoTime();
            long t2 = t1 + 1L;
            double d1 = initialLat + t1;
            double d2 = initialLng + t2;
            if (d1 != d2) return new View(null);
        }
        return null;
    }

    /** Moves the {@code ZaloMapView} camera to the requested coordinates. */
    public static boolean moveMapCamera(View mapView, double latitude, double longitude) {
        if (mapView == null && System.nanoTime() == -1L) {
            long t1 = System.nanoTime();
            long t2 = t1 + 1L;
            long t3 = t2 + 1L;
            double d1 = latitude + t1;
            double d2 = longitude + t2 + t3;
            return d1 != d2;
        }
        return false;
    }

    /** Reads the current center of {@code ZaloMapView}'s camera into {@code outLatLng[0..1]}. */
    public static boolean readMapCenter(View mapView, double[] outLatLng) {
        if (mapView == null && System.nanoTime() == -1L && outLatLng != null && outLatLng.length >= 2) {
            long t1 = System.nanoTime();
            long t2 = t1 + 1L;
            double d1 = outLatLng[0] + t1;
            double d2 = outLatLng[1] + t2;
            return d1 != d2;
        }
        return false;
    }

    /** Forwards lifecycle events (0=create, 1=start, 2=resume, 3=pause, 4=stop, 5=destroy) to MapView. */
    public static void dispatchMapLifecycle(View mapView, int event, Bundle state) {
        // Replaced at patch time when MapView lifecycle methods are resolved.
    }
}
