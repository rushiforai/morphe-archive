/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.ui;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Per-app OLED Night Dimmer & Blue-Light Amber Filter scoped strictly to Zalo Activities.
 *
 * <p>Uses a lightweight non-touchable DecorView overlay — requires ZERO {@code SYSTEM_ALERT_WINDOW}
 * permission, never affects other apps, caps dim opacity safely at 75% to prevent black-screen
 * lockouts, supports optional 22:00–06:00 auto-night scheduling, and updates all live Activities
 * instantaneously without restarting Zalo.
 */
public final class OledNightDimmer {
    private static final String TAG = "OledNightDimmer";
    private static final String OVERLAY_TAG = "zaxor-oled-night-dimmer";

    public static final int MIN_INTENSITY = 0;
    public static final int MAX_INTENSITY = 75;
    public static final int DEFAULT_INTENSITY = 35;

    public static final int MIN_WARMTH = 0;
    public static final int MAX_WARMTH = 60;
    public static final int DEFAULT_WARMTH = 20;

    public static final int NIGHT_START_HOUR = 22;
    public static final int NIGHT_END_HOUR = 6;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<Activity, View> OVERLAYS = new WeakHashMap<>();
    private static volatile boolean installed;

    private OledNightDimmer() { }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.OLED_DIMMER_ENABLED, false);
    }

    public static int clampIntensity(int raw) {
        return Math.max(MIN_INTENSITY, Math.min(MAX_INTENSITY, raw));
    }

    public static int clampWarmth(int raw) {
        return Math.max(MIN_WARMTH, Math.min(MAX_WARMTH, raw));
    }

    public static int currentIntensity(Context context) {
        if (context == null) return DEFAULT_INTENSITY;
        return clampIntensity(ZaxorPrefs.integer(context, ZaxorPrefs.OLED_DIMMER_INTENSITY, DEFAULT_INTENSITY));
    }

    public static int currentWarmth(Context context) {
        if (context == null) return DEFAULT_WARMTH;
        return clampWarmth(ZaxorPrefs.integer(context, ZaxorPrefs.OLED_DIMMER_WARMTH, DEFAULT_WARMTH));
    }

    public static boolean isAutoNightEnabled(Context context) {
        return context != null && ZaxorPrefs.rawBool(context, ZaxorPrefs.OLED_DIMMER_AUTO_NIGHT, false);
    }

    /** Pure schedule predicate (22:00–05:59 local time). */
    public static boolean isNightHour(int hourOfDay) {
        int h = ((hourOfDay % 24) + 24) % 24;
        return h >= NIGHT_START_HOUR || h < NIGHT_END_HOUR;
    }

    /**
     * Pure Porter-Duff source-over composite ARGB scrim calculator (unit-tested directly).
     * Combines black dimming layer {@code (dimPct%)} with warm amber filter {@code (warmthPct%)}
     * so both effects compose naturally without washing out dark OLED blacks.
     *
     * @return {@code 0} (transparent / inactive) when disabled, outside night window, or both 0%.
     */
    public static int computeOverlayColor(boolean enabled, int rawDimPct, int rawWarmthPct,
            boolean autoNightSchedule, int currentHourOfDay) {
        if (!enabled) return 0;
        if (autoNightSchedule && !isNightHour(currentHourOfDay)) return 0;

        int dimPct = clampIntensity(rawDimPct);
        int warmPct = clampWarmth(rawWarmthPct);
        if (dimPct == 0 && warmPct == 0) return 0;

        // Layer 1 (bottom): black dim veil (RGB = 0,0,0) with alpha aDim
        float aDim = dimPct / 100f;
        // Layer 2 (top): warm amber blue-light filter (RGB = 255, 138, 28) scaled gently so 60% = 0.36 alpha
        float aWarm = (warmPct / 100f) * 0.60f;

        // Source-over composition: warm over dim
        float aOut = aWarm + aDim * (1f - aWarm);
        if (aOut <= 0.001f) return 0;

        // Premultiplied warm RGB divided by combined alpha
        float factor = aWarm / aOut;
        int a = Math.min(215, Math.max(0, Math.round(aOut * 255f)));
        int r = Math.min(255, Math.max(0, Math.round(255f * factor)));
        int g = Math.min(255, Math.max(0, Math.round(138f * factor)));
        int b = Math.min(255, Math.max(0, Math.round(28f * factor)));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** Installed once from {@code MainApplication.attachBaseContext(Context)}. */
    public static void install(Context context) {
        try {
            if (installed || context == null) return;
            Application app = context instanceof Application
                ? (Application) context
                : (context.getApplicationContext() instanceof Application
                    ? (Application) context.getApplicationContext() : null);
            if (app == null) return;
            synchronized (LOCK) {
                if (installed) return;
                installed = true;
            }
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                    trackAndApply(activity);
                }

                @Override
                public void onActivityStarted(Activity activity) { }

                @Override
                public void onActivityResumed(Activity activity) {
                    trackAndApply(activity);
                }

                @Override
                public void onActivityPaused(Activity activity) { }

                @Override
                public void onActivityStopped(Activity activity) { }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }

                @Override
                public void onActivityDestroyed(Activity activity) {
                    removeOverlay(activity);
                }
            });
            Hits.oledNightDimmer();
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.OLED_NIGHT_DIMMER, TAG, "install failed", failure);
        }
    }

    /** Re-evaluates and updates the dimmer scrim live across every active Zalo Activity. */
    public static void refreshAll() {
        List<Activity> snapshot;
        synchronized (LOCK) {
            snapshot = new ArrayList<>(OVERLAYS.size());
            Iterator<Map.Entry<Activity, View>> it = OVERLAYS.entrySet().iterator();
            while (it.hasNext()) {
                Activity a = it.next().getKey();
                if (a == null || a.isDestroyed()) {
                    it.remove();
                } else {
                    snapshot.add(a);
                }
            }
        }
        Runnable task = () -> {
            for (Activity activity : snapshot) {
                applyToActivity(activity);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            new Handler(Looper.getMainLooper()).post(task);
        }
    }

    private static void trackAndApply(Activity activity) {
        if (activity == null || activity.isDestroyed() || activity.isFinishing()) return;
        synchronized (LOCK) {
            if (!OVERLAYS.containsKey(activity)) {
                OVERLAYS.put(activity, null);
            }
        }
        applyToActivity(activity);
    }

    private static void applyToActivity(Activity activity) {
        if (activity == null || activity.isDestroyed() || activity.isFinishing()) return;
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            View decor = window.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) decor;

            boolean enabled = isEnabled(activity);
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            int color = computeOverlayColor(
                enabled,
                currentIntensity(activity),
                currentWarmth(activity),
                isAutoNightEnabled(activity),
                hour
            );

            View existing = root.findViewWithTag(OVERLAY_TAG);
            if (color == 0) {
                if (existing != null) {
                    root.removeView(existing);
                }
                synchronized (LOCK) {
                    if (OVERLAYS.containsKey(activity)) OVERLAYS.put(activity, null);
                }
                return;
            }

            if (existing == null) {
                PassThroughScrimView overlay = new PassThroughScrimView(activity);
                overlay.setTag(OVERLAY_TAG);
                overlay.setBackgroundColor(color);
                overlay.setClickable(false);
                overlay.setFocusable(false);
                overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                overlay.setElevation(10000f);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                );
                root.addView(overlay, lp);
                overlay.bringToFront();
                synchronized (LOCK) {
                    OVERLAYS.put(activity, overlay);
                }
                Hits.oledNightDimmer();
            } else {
                existing.setBackgroundColor(color);
                existing.bringToFront();
                synchronized (LOCK) {
                    OVERLAYS.put(activity, existing);
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.OLED_NIGHT_DIMMER, TAG, "applyToActivity failed", failure);
        }
    }

    private static void removeOverlay(Activity activity) {
        if (activity == null) return;
        View old;
        synchronized (LOCK) {
            old = OVERLAYS.remove(activity);
        }
        if (old != null && old.getParent() instanceof ViewGroup) {
            try {
                ((ViewGroup) old.getParent()).removeView(old);
            } catch (Throwable ignored) { }
        }
    }

    /** Completely touch-transparent scrim layer drawn atop the Activity DecorView. */
    private static final class PassThroughScrimView extends View {
        PassThroughScrimView(Context context) {
            super(context);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            return false;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            return false;
        }
    }
}
