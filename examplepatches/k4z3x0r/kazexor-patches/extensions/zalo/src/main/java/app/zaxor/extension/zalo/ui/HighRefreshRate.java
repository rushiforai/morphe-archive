/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.ui;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Requests a preferred high display refresh rate (Maximum 120-144Hz, 90Hz, or 60Hz) on every
 * Zalo Activity window via {@link WindowManager.LayoutParams#preferredDisplayModeId} while
 * preserving the display's native physical resolution.
 */
public final class HighRefreshRate {
    private HighRefreshRate() { }

    private static final String TAG = "HighRefreshRate";

    public static final int MODE_DEFAULT = 0;
    public static final int MODE_MAX = 1;
    public static final int MODE_90 = 90;
    public static final int MODE_60 = 60;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<Activity, RefreshOverride> ACTIVITIES = new WeakHashMap<>();
    private static volatile boolean installed;

    static final class DisplayRequest {
        final int modeId;
        final float rate;

        DisplayRequest(int modeId, float rate) {
            this.modeId = modeId;
            this.rate = rate;
        }

        boolean matches(DisplayRequest other) {
            return modeId == other.modeId && Float.compare(rate, other.rate) == 0;
        }
    }

    static final class RefreshOverride {
        final DisplayRequest original;
        final DisplayRequest applied;

        RefreshOverride(DisplayRequest original, DisplayRequest applied) {
            this.original = original;
            this.applied = applied;
        }

        DisplayRequest release(DisplayRequest current) {
            return new DisplayRequest(
                current.modeId == applied.modeId ? original.modeId : current.modeId,
                Float.compare(current.rate, applied.rate) == 0 ? original.rate : current.rate);
        }
    }

    public static int normalizeMode(int mode) {
        if (mode == MODE_MAX || mode == MODE_90 || mode == MODE_60) return mode;
        return MODE_DEFAULT;
    }

    public static int currentMode(Context context) {
        if (context == null) return MODE_DEFAULT;
        return normalizeMode(ZaxorPrefs.integer(context, ZaxorPrefs.HIGH_REFRESH_RATE_MODE, MODE_DEFAULT));
    }

    /**
     * Pure display-mode selector for unit tests and runtime use. Matches only modes with the exact
     * same physical resolution as the current display mode so resolution never changes.
     *
     * @return index into {@code refreshRates}, or {@code -1} when system default should be used.
     */
    public static int pickBestModeIndex(int[] widths, int[] heights, float[] refreshRates,
            int currentWidth, int currentHeight, int rawTargetMode) {
        int mode = normalizeMode(rawTargetMode);
        if (mode == MODE_DEFAULT || widths == null || heights == null || refreshRates == null) return -1;
        int n = Math.min(widths.length, Math.min(heights.length, refreshRates.length));
        if (n == 0) return -1;

        int bestIdx = -1;
        if (mode == MODE_MAX) {
            float bestRate = -1f;
            for (int i = 0; i < n; i++) {
                if (widths[i] != currentWidth || heights[i] != currentHeight) continue;
                float r = refreshRates[i];
                if (r > bestRate) {
                    bestRate = r;
                    bestIdx = i;
                }
            }
            return bestIdx;
        }

        float target = (float) mode;
        float bestDiff = Float.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            if (widths[i] != currentWidth || heights[i] != currentHeight) continue;
            float diff = Math.abs(refreshRates[i] - target);
            if (diff <= 3.5f && diff < bestDiff) {
                bestDiff = diff;
                bestIdx = i;
            }
        }
        return bestIdx;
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
            Hits.forceHighRefreshRate();
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                    trackAndApply(activity);
                }

                @Override
                public void onActivityStarted(Activity activity) {
                    trackAndApply(activity);
                }

                @Override
                public void onActivityResumed(Activity activity) {
                    trackAndApply(activity);
                }

                @Override public void onActivityPaused(Activity activity) { }
                @Override public void onActivityStopped(Activity activity) { }
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }

                @Override
                public void onActivityDestroyed(Activity activity) {
                    synchronized (LOCK) {
                        ACTIVITIES.remove(activity);
                    }
                }
            });
            ZaxorLog.i(Patch.FORCE_HIGH_REFRESH_RATE, TAG, "installed mode=" + currentMode(app));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.FORCE_HIGH_REFRESH_RATE, TAG, "install failed", failure);
        }
    }

    /** Re-applies the refresh rate preference immediately to all live Activities without restart. */
    public static void refreshAll() {
        List<Activity> snapshot = new ArrayList<>();
        synchronized (LOCK) {
            Iterator<Map.Entry<Activity, RefreshOverride>> it = ACTIVITIES.entrySet().iterator();
            while (it.hasNext()) {
                Activity act = it.next().getKey();
                if (act == null || act.isDestroyed()) {
                    it.remove();
                } else {
                    snapshot.add(act);
                }
            }
        }
        if (snapshot.isEmpty()) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            for (Activity act : snapshot) {
                if (!act.isDestroyed()) {
                    applyToActivity(act);
                }
            }
        });
    }

    private static void trackAndApply(Activity activity) {
        if (activity == null || activity.isDestroyed()) return;
        synchronized (LOCK) {
            if (!ACTIVITIES.containsKey(activity)) {
                ACTIVITIES.put(activity, null);
            }
        }
        applyToActivity(activity);
    }

    @SuppressWarnings("deprecation")
    private static void applyToActivity(Activity activity) {
        try {
            if (activity == null || activity.isDestroyed()) return;
            Window window = activity.getWindow();
            if (window == null) return;
            int mode = currentMode(activity);
            RefreshOverride previous;
            synchronized (LOCK) {
                previous = ACTIVITIES.get(activity);
            }
            // Never clobber Zalo's own display mode choices (e.g. camera/video screens) when OFF.
            if (mode == MODE_DEFAULT && previous == null) return;
            WindowManager.LayoutParams params = window.getAttributes();
            if (params == null) return;

            DisplayRequest currentRequest = new DisplayRequest(params.preferredDisplayModeId, params.preferredRefreshRate);
            DisplayRequest desired = null;
            if (mode != MODE_DEFAULT) {
                WindowManager wm = activity.getWindowManager();
                Display display = wm == null ? null : wm.getDefaultDisplay();
                if (display != null) {
                    Display.Mode current = display.getMode();
                    Display.Mode[] supported = display.getSupportedModes();
                    if (current != null && supported != null && supported.length > 0) {
                        int[] widths = new int[supported.length];
                        int[] heights = new int[supported.length];
                        float[] rates = new float[supported.length];
                        for (int i = 0; i < supported.length; i++) {
                            widths[i] = supported[i].getPhysicalWidth();
                            heights[i] = supported[i].getPhysicalHeight();
                            rates[i] = supported[i].getRefreshRate();
                        }
                        int bestIdx = pickBestModeIndex(
                            widths, heights, rates,
                            current.getPhysicalWidth(), current.getPhysicalHeight(), mode);
                        if (bestIdx >= 0) {
                            desired = new DisplayRequest(supported[bestIdx].getModeId(),
                                supported[bestIdx].getRefreshRate());
                        }
                    }
                }
            }

            // Unsupported requests behave like OFF; never explicitly clear a host preference.
            DisplayRequest baseline = previous == null ? currentRequest : previous.release(currentRequest);
            DisplayRequest nextRequest = desired == null ? baseline : desired;
            if (!nextRequest.matches(currentRequest)) {
                params.preferredDisplayModeId = nextRequest.modeId;
                params.preferredRefreshRate = nextRequest.rate;
                window.setAttributes(params);
            }
            synchronized (LOCK) {
                if (ACTIVITIES.containsKey(activity)) {
                    ACTIVITIES.put(activity, desired == null || baseline.matches(desired)
                        ? null : new RefreshOverride(baseline, desired));
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.FORCE_HIGH_REFRESH_RATE, TAG, "applyToActivity failed", failure);
        }
    }
}
