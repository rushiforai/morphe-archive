/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.camera;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.lang.ref.WeakReference;
import java.util.Locale;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;

/** Live, touch-transparent GPS readout inside the clipped camera viewfinder. */
public final class LocketSpeedAltitudeOverlay {
    private static final long MAX_FIX_AGE_MS = 15_000L;
    private static final long UPDATE_INTERVAL_MS = 1_000L;
    private static final float METERS_PER_SECOND_TO_KMH = 3.6f;
    private static final int REQUEST_LOCATION_PERMISSION = 0x5A71;
    private static final class Drawing {
        static final Paint BACKGROUND = new Paint(Paint.ANTI_ALIAS_FLAG);
        static final Paint TEXT = new Paint(Paint.ANTI_ALIAS_FLAG);
        static final RectF BOUNDS = new RectF();
    }
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static LocationManager manager;
    private static boolean listening;
    private static boolean foreground;
    private static volatile Location latestLocation;
    private static Handler handler;
    private static final Runnable EXPIRE_FIX = () -> LocketComposeBridge.notifyCameraChanged();
    private static final LocationListener LISTENER = new LocationListener() {
        @Override public void onLocationChanged(Location location) {
            if (!foreground || !listening) return;
            latestLocation = location;
            LocketComposeBridge.notifyCameraChanged();
            if (handler == null) handler = new Handler(Looper.getMainLooper());
            handler.removeCallbacks(EXPIRE_FIX);
            handler.postDelayed(EXPIRE_FIX, MAX_FIX_AGE_MS + 1L);
        }
        @Override public void onStatusChanged(String provider, int status, Bundle extras) {}
        @Override public void onProviderEnabled(String provider) {}
        @Override public void onProviderDisabled(String provider) {
            latestLocation = null;
            LocketComposeBridge.notifyCameraChanged();
        }
    };

    private LocketSpeedAltitudeOverlay() {}

    public static boolean shouldShow(boolean enabled, boolean reviewOrRecording) {
        return enabled && !reviewOrRecording;
    }

    /** Called on activity start and resume. Location is sampled only with permission and opt in. */
    public static void resume(Activity activity) {
        activityRef = new WeakReference<>(activity);
        foreground = true;
        sync(activity);
    }

    /** Called when the setting changes; asks for location only when explicitly enabled. */
    public static void refresh(Activity activity, boolean requestPermission) {
        syncState(activity, requestPermission);
        LocketComposeBridge.notifyCameraChanged();
    }

    static void syncState(Activity activity, boolean requestPermission) {
        if (activity != null) activityRef = new WeakReference<>(activity);
        Activity current = activityRef.get();
        if (requestPermission && current != null && LocketSettings.SPEED_ALTITUDE_OVERLAY.isActive()
                && !hasPermission(current)) {
            current.requestPermissions(new String[] {Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, REQUEST_LOCATION_PERMISSION);
        }
        sync(current);
    }

    /** Release the GPS listener as soon as the camera activity leaves the foreground. */
    public static void pause() {
        foreground = false;
        stopListening();
    }

    private static void stopListening() {
        if (manager != null && listening) {
            try { manager.removeUpdates(LISTENER); } catch (RuntimeException ignored) {}
        }
        listening = false;
        manager = null;
        latestLocation = null;
        if (handler != null) handler.removeCallbacks(EXPIRE_FIX);
    }

    private static boolean hasPermission(Activity activity) {
        return activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private static void sync(Activity activity) {
        if (!foreground || activity == null || !LocketSettings.SPEED_ALTITUDE_OVERLAY.isActive()
                || !hasPermission(activity)) {
            stopListening();
            return;
        }
        if (listening) return;
        LocationManager service = (LocationManager) activity.getSystemService(Context.LOCATION_SERVICE);
        if (service == null) return;
        manager = service;
        try {
            if (activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED && service.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                service.requestLocationUpdates(LocationManager.GPS_PROVIDER, UPDATE_INTERVAL_MS, 0f,
                        LISTENER, Looper.getMainLooper());
                listening = true;
            }
            if (service.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                service.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, UPDATE_INTERVAL_MS, 0f,
                        LISTENER, Looper.getMainLooper());
                listening = true;
            }
        } catch (SecurityException | IllegalArgumentException ignored) {
            stopListening();
        }
    }

    static String speedText(Location location, long nowElapsedMs) {
        return formatSpeed(location == null ? Float.NaN : location.getSpeed(),
                usable(location, nowElapsedMs) && location.hasSpeed());
    }

    static String altitudeText(Location location, long nowElapsedMs) {
        return formatAltitude(location == null ? Double.NaN : location.getAltitude(),
                usable(location, nowElapsedMs) && location.hasAltitude());
    }

    static String formatSpeed(float metersPerSecond, boolean available) {
        if (!available || !Float.isFinite(metersPerSecond) || metersPerSecond < 0f) return "-- km/h";
        return String.format(Locale.getDefault(), "%.0f km/h", metersPerSecond * METERS_PER_SECOND_TO_KMH);
    }

    static String formatAltitude(double meters, boolean available) {
        if (!available || !Double.isFinite(meters)) return "-- m";
        return String.format(Locale.getDefault(), "%.0f m", meters);
    }

    private static boolean usable(Location location, long nowElapsedMs) {
        if (location == null) return false;
        return isFresh(location.getElapsedRealtimeNanos() / 1_000_000L, nowElapsedMs);
    }

    static boolean isFresh(long fixElapsedMs, long nowElapsedMs) {
        long age = nowElapsedMs - fixElapsedMs;
        return age >= 0L && age <= MAX_FIX_AGE_MS;
    }

    static void draw(Canvas canvas, float width, float height, float density) {
        if (width <= 0f || height <= 0f) return;
        float d = density > 0f ? density : 1f;
        float left = 12f * d;
        float top = 68f * d;
        float right = Math.min(width - 8f * d, left + 126f * d);
        if (right <= left || top + 49f * d > height) return;
        Paint background = Drawing.BACKGROUND;
        Paint text = Drawing.TEXT;
        background.setColor(0xB3000000);
        Drawing.BOUNDS.set(left, top, right, top + 49f * d);
        canvas.drawRoundRect(Drawing.BOUNDS, 11f * d, 11f * d, background);
        text.setColor(0xFFFFFFFF);
        text.setTextSize(14f * d);
        text.setFakeBoldText(true);
        long now = SystemClock.elapsedRealtime();
        Location location = latestLocation;
        canvas.drawText(speedText(location, now), left + 10f * d, top + 20f * d, text);
        text.setColor(0xFFFFB800);
        text.setTextSize(12f * d);
        text.setFakeBoldText(false);
        canvas.drawText(altitudeText(location, now), left + 10f * d, top + 39f * d, text);
    }
}
