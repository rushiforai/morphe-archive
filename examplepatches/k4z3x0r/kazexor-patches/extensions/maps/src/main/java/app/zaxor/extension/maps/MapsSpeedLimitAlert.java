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
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.lang.ref.WeakReference;

/**
 * 100% offline personal max-speed alert (30–160 km/h ceiling) with hysteresis, audible cooldown,
 * GPS glitch rejection, and Live HUD red flash indicator. Works with Live GPS HUD or standalone
 * via its own lightweight LocationListener on MapsActivity. Zero extra permissions, zero network calls.
 */
public final class MapsSpeedLimitAlert {
    public static final int MIN_LIMIT_KMH = 30;
    public static final int MAX_LIMIT_KMH = 160;
    private static final float MAX_PLAUSIBLE_SPEED_MS = 85.0f; // ~306 km/h GPS glitch ceiling
    private static final int HYSTERESIS_KMH = 4;
    private static final long CHIME_COOLDOWN_MS = 15_000L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Object LISTENER_LOCK = new Object();
    private static LocationManager standaloneLm;
    private static LocationListener standaloneListener;
    private static WeakReference<Activity> listenerHost = new WeakReference<>(null);

    private static volatile boolean currentlyOverspeed = false;
    private static volatile long lastChimeElapsedMs = 0L;

    private MapsSpeedLimitAlert() {}

    /** Clamps speed ceiling: 0 = Off, otherwise 30..160 km/h. */
    public static int clampLimitKmh(int raw) {
        if (raw <= 0) return 0;
        if (raw < MIN_LIMIT_KMH) return MIN_LIMIT_KMH;
        if (raw > MAX_LIMIT_KMH) return MAX_LIMIT_KMH;
        return raw;
    }

    public static boolean isEnabled() {
        return ZaxorMapsPrefs.speedLimitAlertPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && clampLimitKmh(ZaxorMapsPrefs.SPEED_ALERT_KMH) > 0;
    }

    public static boolean isOverspeedActive() {
        return isEnabled() && currentlyOverspeed;
    }

    public static String hudBadge() {
        if (!isEnabled() || !currentlyOverspeed) return "";
        int limit = clampLimitKmh(ZaxorMapsPrefs.SPEED_ALERT_KMH);
        if (ZaxorMapsPrefs.HUD_IMPERIAL) {
            return "!>" + Math.round(limit * 0.621371f) + "mph";
        }
        return "!>" + limit;
    }

    public static synchronized void resetState() {
        currentlyOverspeed = false;
        lastChimeElapsedMs = 0L;
    }

    /**
     * Pure deterministic evaluator for unit tests and live GPS fixes.
     * Returns true iff an audible overspeed alert chime should fire on this sample.
     */
    public static synchronized boolean evaluateSample(float speedMs, int limitKmh, long nowElapsedMs) {
        int clampedLimit = clampLimitKmh(limitKmh);
        if (clampedLimit <= 0 || !Float.isFinite(speedMs) || speedMs < 0f) {
            currentlyOverspeed = false;
            return false;
        }
        // Ignore implausible single-sample GPS speed spikes (> 306 km/h) without firing false chimes.
        if (speedMs > MAX_PLAUSIBLE_SPEED_MS) {
            return false;
        }
        if (nowElapsedMs < lastChimeElapsedMs) {
            lastChimeElapsedMs = 0L;
        }
        float kmh = speedMs * 3.6f;
        if (kmh >= clampedLimit) {
            currentlyOverspeed = true;
            if (lastChimeElapsedMs == 0L || (nowElapsedMs - lastChimeElapsedMs) >= CHIME_COOLDOWN_MS) {
                lastChimeElapsedMs = nowElapsedMs;
                return true;
            }
            return false;
        }
        if (currentlyOverspeed && kmh <= (clampedLimit - HYSTERESIS_KMH)) {
            currentlyOverspeed = false;
        }
        return false;
    }

    public static void onLocationFix(Location loc) {
        Activity host;
        synchronized (LISTENER_LOCK) {
            host = listenerHost.get();
        }
        if (loc == null || !isEnabled() || MapsAppLock.isLockedOrUnauthenticated(host)) {
            currentlyOverspeed = false;
            return;
        }
        float speedMs = loc.hasSpeed() ? loc.getSpeed() : 0f;
        boolean shouldChime = evaluateSample(speedMs, ZaxorMapsPrefs.SPEED_ALERT_KMH, SystemClock.elapsedRealtime());
        if (currentlyOverspeed) {
            ZaxorMapsPrefs.recordHit("speed_alert.overspeed");
        }
        if (shouldChime && ZaxorMapsPrefs.SPEED_ALERT_SOUND) {
            playAlertTone();
        }
    }

    private static void playAlertTone() {
        ToneGenerator tg = null;
        boolean scheduledRelease = false;
        try {
            tg = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75);
            if (tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 220)) {
                ZaxorMapsPrefs.recordHit("speed_alert.chime");
                final ToneGenerator toRelease = tg;
                scheduledRelease = MAIN.postDelayed(() -> {
                    try { toRelease.release(); } catch (Throwable ignored) {}
                }, 320L);
            }
        } catch (Throwable ignored) {
        } finally {
            if (tg != null && !scheduledRelease) {
                try { tg.release(); } catch (Throwable ignored) {}
            }
        }
    }

    public static void onActivityResume(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            boolean hudFeedsUs = ZaxorMapsPrefs.liveHudPatched() && ZaxorMapsPrefs.LIVE_HUD;
            if (!isEnabled() || hudFeedsUs || MapsAppLock.isLockedOrUnauthenticated(activity)) {
                stopStandaloneListener();
                if (!isEnabled() || MapsAppLock.isLockedOrUnauthenticated(activity)) {
                    currentlyOverspeed = false;
                }
                return;
            }
            if (activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
            stopStandaloneListener();
            Context appCtx = activity.getApplicationContext();
            LocationManager lm = (LocationManager) (appCtx != null ? appCtx : activity).getSystemService(Context.LOCATION_SERVICE);
            if (lm == null || !lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) return;
            LocationListener l = new LocationListener() {
                @Override public void onLocationChanged(Location loc) {
                    if (loc == null) return;
                    Location effective = MapsVirtualLocation.isActive() ? MapsVirtualLocation.transform(loc) : loc;
                    onLocationFix(effective != null ? effective : loc);
                }
                @Override public void onStatusChanged(String p, int s, Bundle e) {}
                @Override public void onProviderEnabled(String p) {}
                @Override public void onProviderDisabled(String p) {}
            };
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1500L, 0f, l, Looper.getMainLooper());
            synchronized (LISTENER_LOCK) {
                standaloneLm = lm;
                standaloneListener = l;
                listenerHost = new WeakReference<>(activity);
            }
        } catch (Throwable ignored) {}
    }

    public static void onActivityPause(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        currentlyOverspeed = false;
        synchronized (LISTENER_LOCK) {
            Activity host = listenerHost.get();
            if (host != null && host != activity) return;
        }
        stopStandaloneListener();
    }

    public static void hideWhileLocked(Activity activity) {
        currentlyOverspeed = false;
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
            if (lm != null && l != null) lm.removeUpdates(l);
        } catch (Throwable ignored) {}
    }
}
