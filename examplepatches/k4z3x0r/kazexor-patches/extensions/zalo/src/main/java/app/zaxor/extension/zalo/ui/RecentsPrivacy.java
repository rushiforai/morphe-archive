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
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Hides Zalo's content preview in Android's Recents / Overview switcher without blocking
 * in-app screenshots. Uses Android 13+'s {@code Activity.setRecentsScreenshotEnabled(false)}
 * (via reflection for API 26 AnimalSniffer compatibility) and a clean pause-time privacy veil
 * on Android 8–12 (API 26–32).
 */
public final class RecentsPrivacy {
    private RecentsPrivacy() { }

    private static final String TAG = "RecentsPrivacy";
    private static final String COVER_TAG = "zaxor-recents-privacy-cover";

    private static final class ActivityState {
        WeakReference<View> cover;
        boolean nativeDisabledByZaxor;
    }

    private static final Object LOCK = new Object();
    private static final WeakHashMap<Activity, ActivityState> ACTIVITIES = new WeakHashMap<>();
    private static volatile boolean installed;

    private static volatile boolean recentsApiProbed;
    private static volatile Method setRecentsScreenshotEnabledMethod;

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_IN_RECENTS, false);
    }

    /** Pure policy helper for unit tests: true when API 33+ native Recents API should be used. */
    public static boolean shouldUseNativeRecentsApi(int sdkInt) {
        return sdkInt >= 33;
    }

    /** Pure policy helper: only toggle native API when enabling, or reverting a prior Zaxor disable. */
    public static boolean shouldApplyNativeCall(boolean hideInRecents, boolean previouslyDisabledByZaxor) {
        return hideInRecents || previouslyDisabledByZaxor;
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
            Hits.hidePreviewInRecents();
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
                    removeCover(activity);
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    if (!supportsNativeRecentsApi() && isEnabled(activity)) {
                        showCover(activity);
                    }
                }

                @Override public void onActivityStopped(Activity activity) { }
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }

                @Override
                public void onActivityDestroyed(Activity activity) {
                    synchronized (LOCK) {
                        ACTIVITIES.remove(activity);
                    }
                }
            });
            ZaxorLog.i(Patch.HIDE_PREVIEW_IN_RECENTS, TAG, "installed nativeApi=" + supportsNativeRecentsApi());
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_PREVIEW_IN_RECENTS, TAG, "install failed", failure);
        }
    }

    /** Applies the current setting immediately to every live Activity without restarting Zalo. */
    public static void refreshAll() {
        List<Activity> snapshot = new ArrayList<>();
        synchronized (LOCK) {
            Iterator<Map.Entry<Activity, ActivityState>> it = ACTIVITIES.entrySet().iterator();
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
                    boolean enabled = isEnabled(act);
                    applyNativeFlag(act, enabled);
                    if (!enabled) removeCover(act);
                }
            }
        });
    }

    private static void trackAndApply(Activity activity) {
        if (activity == null || activity.isDestroyed()) return;
        synchronized (LOCK) {
            if (!ACTIVITIES.containsKey(activity)) {
                ACTIVITIES.put(activity, new ActivityState());
            }
        }
        applyNativeFlag(activity, isEnabled(activity));
    }

    private static void applyNativeFlag(Activity activity, boolean hideInRecents) {
        if (!supportsNativeRecentsApi() || activity == null || activity.isDestroyed()) return;
        boolean previouslyDisabled;
        synchronized (LOCK) {
            ActivityState state = ACTIVITIES.get(activity);
            if (state == null) {
                state = new ActivityState();
                ACTIVITIES.put(activity, state);
            }
            previouslyDisabled = state.nativeDisabledByZaxor;
        }
        // Never clobber Zalo's own setRecentsScreenshotEnabled(false) on passcode/vault Activities
        // when the opt-in Zaxor toggle is OFF.
        if (!shouldApplyNativeCall(hideInRecents, previouslyDisabled)) return;
        Method m = setRecentsScreenshotEnabledMethod;
        if (m == null) return;
        try {
            m.invoke(activity, !hideInRecents);
            synchronized (LOCK) {
                ActivityState state = ACTIVITIES.get(activity);
                if (state != null) {
                    state.nativeDisabledByZaxor = hideInRecents;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_PREVIEW_IN_RECENTS, TAG, "setRecentsScreenshotEnabled failed", failure);
        }
    }

    private static void showCover(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || activity.getWindow() == null) return;
        if (activity.isInMultiWindowMode() || activity.isInPictureInPictureMode()) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) decor;
            View existing = root.findViewWithTag(COVER_TAG);
            if (existing != null) {
                existing.setVisibility(View.VISIBLE);
                existing.bringToFront();
                return;
            }
            boolean dark = ZaloUi.isDarkMode(activity, root);
            boolean vi = ZaloEnv.isVietnamese(Patch.HIDE_PREVIEW_IN_RECENTS, activity);
            FrameLayout cover = new FrameLayout(activity);
            cover.setTag(COVER_TAG);
            cover.setClickable(true);
            cover.setFocusable(true);
            cover.setBackgroundColor(dark ? 0xFF0E1014 : 0xFFF4F6FA);
            TextView badge = ZaloUi.text(activity, vi ? "\uD83D\uDEE1 Zalo đã ẩn nội dung" : "\uD83D\uDEE1 Zalo preview hidden", dark);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setGravity(Gravity.CENTER);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            cover.addView(badge, lp);
            root.addView(cover, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            synchronized (LOCK) {
                ActivityState state = ACTIVITIES.get(activity);
                if (state == null) {
                    state = new ActivityState();
                    ACTIVITIES.put(activity, state);
                }
                state.cover = new WeakReference<>(cover);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_PREVIEW_IN_RECENTS, TAG, "showCover failed", failure);
        }
    }

    private static void removeCover(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) decor;
            View cover = root.findViewWithTag(COVER_TAG);
            if (cover != null) {
                root.removeView(cover);
            }
            synchronized (LOCK) {
                ActivityState state = ACTIVITIES.get(activity);
                if (state != null) {
                    state.cover = null;
                }
            }
        } catch (Throwable ignored) { }
    }

    private static boolean supportsNativeRecentsApi() {
        if (!shouldUseNativeRecentsApi(Build.VERSION.SDK_INT)) return false;
        if (!recentsApiProbed) {
            synchronized (LOCK) {
                if (!recentsApiProbed) {
                    Method resolved = null;
                    try {
                        resolved = Activity.class.getMethod("setRecentsScreenshotEnabled", boolean.class);
                    } catch (ReflectiveOperationException | RuntimeException failure) {
                        ZaxorLog.swallowedOnce(Patch.HIDE_PREVIEW_IN_RECENTS, TAG,
                            "setRecentsScreenshotEnabled unavailable", failure);
                    }
                    setRecentsScreenshotEnabledMethod = resolved;
                    recentsApiProbed = true;
                }
            }
        }
        return setRecentsScreenshotEnabledMethod != null;
    }
}
