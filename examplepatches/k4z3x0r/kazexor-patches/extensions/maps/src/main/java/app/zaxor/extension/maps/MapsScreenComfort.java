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
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import java.lang.ref.WeakReference;
import java.util.Calendar;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime Screen Comfort controller on MapsActivity:
 * 1) Per-window Outdoor Brightness Boost (75% / 90% / 100%, zero WRITE_SETTINGS permission)
 * 2) Non-touchable AMOLED Night Dimmer overlay inside DecorView (20%–75%, zero SYSTEM_ALERT_WINDOW)
 *    with automatic live dusk/dawn schedule transitions while Maps stays in the foreground.
 */
public final class MapsScreenComfort {
    private static final String TAG_DIMMER = "zaxor_night_dimmer_overlay";
    public static final int TINT_BLACK = 0;
    public static final int TINT_AMBER = 1;
    public static final int TINT_COCKPIT_RED = 2;
    private static final float TUNNEL_ENTER_LUX = 15f;
    private static final float TUNNEL_EXIT_LUX = 45f;

    private static final Map<Window, Boolean> BRIGHTNESS_OWNED =
            Collections.synchronizedMap(new WeakHashMap<Window, Boolean>());
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Runnable pendingScheduleTick;
    private static WeakReference<Activity> scheduleHost = new WeakReference<>(null);
    private static SensorManager activeLightManager;
    private static SensorEventListener activeLightListener;
    private static WeakReference<Activity> activeLightHost = new WeakReference<>(null);
    private static volatile boolean tunnelDarkActive = false;

    private MapsScreenComfort() {}

    /** Clamps brightness percentage: 0 = Auto (system), or 10..100. */
    public static int clampBrightnessPct(int pct) {
        if (pct <= 0) return 0;
        if (pct < 10) return 10;
        if (pct > 100) return 100;
        return pct;
    }

    /** Clamps night dimmer opacity percentage: 0 (Off) .. 75 (max safe visibility). */
    public static int clampNightDimmerPct(int pct) {
        if (pct <= 0) return 0;
        if (pct > 75) return 75;
        return pct;
    }

    /** Clamps cockpit night-vision tint mode to [TINT_BLACK..TINT_COCKPIT_RED]. */
    public static int clampTintMode(int mode) {
        if (mode < TINT_BLACK) return TINT_BLACK;
        if (mode > TINT_COCKPIT_RED) return TINT_COCKPIT_RED;
        return mode;
    }

    /** Converts dimmer opacity percent (0..75) to ARGB black scrim color. */
    public static int dimmerColorForPct(int pct) {
        return dimmerColorForMode(pct, TINT_BLACK);
    }

    /** Converts dimmer opacity percent (0..75) + night-vision tint mode (0=Black, 1=Warm Amber, 2=Cockpit Red) to ARGB. */
    public static int dimmerColorForMode(int pct, int tintMode) {
        int clamped = clampNightDimmerPct(pct);
        if (clamped <= 0) return 0;
        int alpha = Math.round((clamped / 100f) * 255f);
        int rgb;
        if (tintMode == TINT_AMBER) rgb = 0x3A1D00;
        else if (tintMode == TINT_COCKPIT_RED) rgb = 0x3D0402;
        else rgb = 0x000000;
        return ((alpha & 0xFF) << 24) | rgb;
    }

    /** Pure-JVM tunnel light-sensor hysteresis evaluator (unit-tested). */
    public static boolean evaluateTunnelDark(float lux, boolean currentlyDark) {
        if (!Float.isFinite(lux) || lux < 0f) return currentlyDark;
        if (!currentlyDark) return lux <= TUNNEL_ENTER_LUX;
        return lux < TUNNEL_EXIT_LUX;
    }

    /** Clamps 24-hour clock hour to 0..23. */
    public static int clampHour(int hour) {
        if (hour < 0) return 0;
        if (hour > 23) return 23;
        return hour;
    }

    /** Returns true if [hour] falls inside [startHour, endHour) supporting midnight wrap-around. */
    public static boolean isInNightSchedule(int hour, int startHour, int endHour) {
        int h = clampHour(hour);
        int s = clampHour(startHour);
        int e = clampHour(endHour);
        if (s == e) return true;
        if (s < e) return h >= s && h < e;
        return h >= s || h < e;
    }

    /** Computes active night dimmer opacity considering optional scheduled Auto Night Dimmer. */
    public static int effectiveNightDimmerPct(int manualPct, boolean autoEnabled, int hour, int startHour, int endHour) {
        int clamped = clampNightDimmerPct(manualPct);
        if (!autoEnabled) return clamped;
        if (!isInNightSchedule(hour, startHour, endHour)) return 0;
        return clamped > 0 ? clamped : 35;
    }

    /**
     * Pure deterministic brightness reconciler combining Outdoor Brightness Boost and
     * Thermal Overheat Cap (65%). Returns -1f when neither requests a window override.
     */
    public static float computeEffectiveBrightness(int boostPct, boolean thermalCapActive) {
        int clampedBoost = clampBrightnessPct(boostPct);
        if (clampedBoost > 0 && thermalCapActive) {
            return Math.min(clampedBoost / 100f, MapsThermalShield.THERMAL_CAP_BRIGHTNESS);
        }
        if (thermalCapActive) {
            return MapsThermalShield.THERMAL_CAP_BRIGHTNESS;
        }
        if (clampedBoost > 0) {
            return clampedBoost / 100f;
        }
        return -1f;
    }

    /**
     * Single-source-of-truth per-window brightness arbitrator shared by MapsScreenComfort
     * and MapsThermalShield so neither module can clobber or flicker the other.
     */
    public static void reconcileBrightness(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            WindowManager.LayoutParams lp = window.getAttributes();
            if (lp == null) return;
            boolean paused = ZaxorMapsPrefs.isMasterPaused();
            int brightPct = (!paused && ZaxorMapsPrefs.screenComfortPatched())
                    ? clampBrightnessPct(ZaxorMapsPrefs.BRIGHTNESS_BOOST_PCT)
                    : 0;
            boolean thermalCap = MapsThermalShield.isThermalBrightnessCapActive(activity);
            float target = computeEffectiveBrightness(brightPct, thermalCap);
            if (target >= 0f) {
                if (Math.abs(lp.screenBrightness - target) > 0.005f) {
                    lp.screenBrightness = target;
                    window.setAttributes(lp);
                }
                BRIGHTNESS_OWNED.put(window, Boolean.TRUE);
                if (brightPct > 0) {
                    ZaxorMapsPrefs.recordHit("comfort.brightness");
                }
            } else if (Boolean.TRUE.equals(BRIGHTNESS_OWNED.remove(window))) {
                lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    public static void apply(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            reconcileBrightness(activity);
            if (!ZaxorMapsPrefs.screenComfortPatched()) return;
            Window window = activity.getWindow();
            if (window == null) return;
            boolean paused = ZaxorMapsPrefs.isMasterPaused();

            boolean autoDim = !paused && ZaxorMapsPrefs.autoNightDimmerPatched() && ZaxorMapsPrefs.AUTO_NIGHT_DIMMER;
            boolean cockpitActive = !paused && ZaxorMapsPrefs.cockpitNightVisionPatched();
            boolean tunnelEnabled = cockpitActive && ZaxorMapsPrefs.TUNNEL_AUTO_DIM;
            int tintMode = cockpitActive ? clampTintMode(ZaxorMapsPrefs.NIGHT_TINT_MODE) : TINT_BLACK;
            updateTunnelLightSensor(activity, tunnelEnabled);

            int nowHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            int baseDimPct = paused ? 0 : effectiveNightDimmerPct(
                    ZaxorMapsPrefs.NIGHT_DIMMER_PCT, autoDim, nowHour,
                    ZaxorMapsPrefs.AUTO_NIGHT_START_HR, ZaxorMapsPrefs.AUTO_NIGHT_END_HR);
            int dimPct = resolveEffectiveCockpitDimPct(
                    baseDimPct, cockpitActive, autoDim, tunnelEnabled, tunnelDarkActive, tintMode);
            if (autoDim && dimPct > 0) {
                ZaxorMapsPrefs.recordHit("comfort.auto_night_dimmer");
            }
            View rawDecor = window.getDecorView();
            if (!(rawDecor instanceof ViewGroup)) return;
            ViewGroup decor = (ViewGroup) rawDecor;
            View existing = decor.findViewWithTag(TAG_DIMMER);
            if (dimPct > 0) {
                int color = dimmerColorForMode(dimPct, tintMode);
                if (existing == null) {
                    View overlay = new View(activity);
                    overlay.setTag(TAG_DIMMER);
                    overlay.setClickable(false);
                    overlay.setFocusable(false);
                    overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    overlay.setBackgroundColor(color);
                    // Never stack above the App Lock shield if present.
                    View lockShield = decor.findViewWithTag(MapsAppLock.TAG_SHIELD);
                    int insertIdx = lockShield != null ? decor.indexOfChild(lockShield) : -1;
                    FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT);
                    if (insertIdx >= 0) decor.addView(overlay, insertIdx, dlp);
                    else decor.addView(overlay, dlp);
                } else {
                    existing.setBackgroundColor(color);
                    if (decor.findViewWithTag(MapsAppLock.TAG_SHIELD) == null) {
                        existing.bringToFront();
                    }
                }
                ZaxorMapsPrefs.recordHit("comfort.dimmer");
            } else if (existing != null) {
                decor.removeView(existing);
            }
            scheduleNextTransition(activity, autoDim,
                    ZaxorMapsPrefs.AUTO_NIGHT_START_HR, ZaxorMapsPrefs.AUTO_NIGHT_END_HR);
        } catch (Throwable ignored) {}
    }

    public static void onPause(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        unregisterLightSensor();
        Activity host = scheduleHost.get();
        if (host == null || host == activity) {
            cancelScheduleTick();
        }
    }

    /**
     * Pure-JVM cockpit dimmer resolver: respects Auto Night Dimmer daytime windows (does not force
     * 28% Amber/Red tint in bright daylight unless manual tint without Auto schedule or tunnel dark).
     */
    static int resolveEffectiveCockpitDimPct(
            int baseDimPct,
            boolean cockpitActive,
            boolean autoDim,
            boolean tunnelEnabled,
            boolean tunnelDark,
            int tintMode
    ) {
        int dimPct = clampNightDimmerPct(baseDimPct);
        if (tunnelEnabled && tunnelDark && dimPct < 38) {
            dimPct = 38;
        }
        if (cockpitActive && tintMode != TINT_BLACK && dimPct <= 0 && !autoDim) {
            dimPct = 28;
        }
        return dimPct;
    }

    private static void updateTunnelLightSensor(final Activity activity, boolean enable) {
        if (!enable) {
            unregisterLightSensor();
            tunnelDarkActive = false;
            return;
        }
        if (activeLightListener != null) {
            Activity prevHost = activeLightHost.get();
            if (prevHost == activity && prevHost != null && !prevHost.isFinishing() && !prevHost.isDestroyed()) {
                return;
            }
            unregisterLightSensor();
        }
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor light = sm.getDefaultSensor(Sensor.TYPE_LIGHT);
            if (light == null) return;
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            SensorEventListener listener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    if (event == null || event.values == null || event.values.length == 0) return;
                    boolean next = evaluateTunnelDark(event.values[0], tunnelDarkActive);
                    if (next != tunnelDarkActive) {
                        tunnelDarkActive = next;
                        Activity a = ref.get();
                        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                            MAIN.post(() -> {
                                if (activeLightListener != null && activeLightHost.get() == a) {
                                    apply(a);
                                }
                            });
                        }
                    }
                }
                @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            };
            if (sm.registerListener(listener, light, SensorManager.SENSOR_DELAY_NORMAL)) {
                activeLightManager = sm;
                activeLightListener = listener;
                activeLightHost = ref;
            }
        } catch (Throwable ignored) {}
    }

    private static void unregisterLightSensor() {
        try {
            if (activeLightManager != null && activeLightListener != null) {
                activeLightManager.unregisterListener(activeLightListener);
            }
        } catch (Throwable ignored) {}
        activeLightManager = null;
        activeLightListener = null;
        activeLightHost = new WeakReference<>(null);
    }

    private static void cancelScheduleTick() {
        if (pendingScheduleTick != null) {
            MAIN.removeCallbacks(pendingScheduleTick);
            pendingScheduleTick = null;
        }
        scheduleHost = new WeakReference<>(null);
    }

    /** Computes milliseconds until the next hour boundary matching [startHour] or [endHour]. */
    static long millisUntilNextBoundary(Calendar now, int startHour, int endHour) {
        int s = clampHour(startHour);
        int e = clampHour(endHour);
        if (s == e) return -1L;
        long nowMs = now.getTimeInMillis();
        long best = Long.MAX_VALUE;
        int[] targets = { s, e };
        for (int targetHour : targets) {
            Calendar cand = (Calendar) now.clone();
            cand.set(Calendar.HOUR_OF_DAY, targetHour);
            cand.set(Calendar.MINUTE, 0);
            cand.set(Calendar.SECOND, 2);
            cand.set(Calendar.MILLISECOND, 0);
            if (cand.getTimeInMillis() <= nowMs) {
                cand.add(Calendar.DAY_OF_YEAR, 1);
            }
            long delta = cand.getTimeInMillis() - nowMs;
            if (delta > 0L && delta < best) best = delta;
        }
        return best == Long.MAX_VALUE ? -1L : best;
    }

    private static void scheduleNextTransition(Activity activity, boolean autoDim, int startHour, int endHour) {
        cancelScheduleTick();
        if (!autoDim || activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        long delayMs = millisUntilNextBoundary(Calendar.getInstance(), startHour, endHour);
        if (delayMs <= 0L) return;
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        scheduleHost = ref;
        pendingScheduleTick = new Runnable() {
            @Override public void run() {
                Activity a = ref.get();
                if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                    apply(a);
                }
            }
        };
        MAIN.postDelayed(pendingScheduleTick, delayMs);
    }
}
