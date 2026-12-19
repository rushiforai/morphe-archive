/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketRuntime.java
// Java / Android API 26+ / Independent Native 2.6.0 lifecycle runtime, Exclusive Settings Entry & opt-in Floating Pill

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.io.File;
import java.util.WeakHashMap;

import app.zaxor.aurora.AuroraExclusiveSettingsEntry;

public final class LocketRuntime {

    private static final String TAG_PILL = "kazexor_locket_x0r_pill";
    private static final int LOCKET_GOLD = 0xFFFFB800;
    private static final int LOCKET_AMBER = 0xFFFF7A00;

    private static volatile boolean installed;
    private static volatile int resumedActivities = 0;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener> SETTINGS_WATCHERS = new WeakHashMap<>();

    private LocketRuntime() {}

    public static void install(Context ctx) {
        if (installed || ctx == null) return;
        Context appCtx = ctx.getApplicationContext();
        if (!(appCtx instanceof Application)) return;
        installed = true;

        ((Application) appCtx).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                applyWindowPreferences(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {}

            @Override
            public void onActivityResumed(Activity activity) {
                if (activity == null) return;
                resumedActivities++;
                if (!(activity instanceof LocketSettingsActivity)) {
                    LocketAppLock.onActivityResumed(activity);
                    applyWindowPreferences(activity);
                    applyFontScaleIfEnabled(activity);
                    LocketViewfinderOverlay.syncForActivity(activity);
                    syncFloatingPill(activity);
                    syncExclusiveSettingsEntry(activity);
                    AuroraExclusiveSettingsEntry.ensureLauncherShortcut(
                            activity,
                            "kazexor_locket_settings",
                            "Locket X0R",
                            "Locket Aurora Control Hub",
                            "zaxor-locket://settings"
                    );
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                resumedActivities = Math.max(0, resumedActivities - 1);
                if (resumedActivities == 0) {
                    LocketAppLock.onBackground();
                }
            }

            @Override
            public void onActivityStopped(Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {
                synchronized (SETTINGS_WATCHERS) {
                    SETTINGS_WATCHERS.remove(activity);
                }
            }
        });
    }

    public static void applyWindowPreferences(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;

        if (LocketSettings.isActive(LocketPatchFeature.RECENTS_PUSH)
                && !LocketSettings.isActive(LocketPatchFeature.SCREENSHOT_PII)) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else if (LocketSettings.isActive(LocketPatchFeature.SCREENSHOT_PII)) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }

        if (LocketSettings.isActive(LocketPatchFeature.REFRESH_AWAKE)) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            applyPreferredRefreshRate(activity, window, LocketSettings.getPreferredRefreshHz());
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

        if (LocketSettings.isActive(LocketPatchFeature.AMOLED_THEME)) {
            try {
                window.setNavigationBarColor(Color.BLACK);
                window.setStatusBarColor(Color.BLACK);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void applyPreferredRefreshRate(Activity activity, Window window, int targetHz) {
        try {
            Display display = activity.getWindowManager() != null
                    ? activity.getWindowManager().getDefaultDisplay()
                    : null;
            if (display == null) return;
            Display.Mode[] modes = display.getSupportedModes();
            if (modes == null || modes.length == 0) return;
            Display.Mode best = null;
            float bestDiff = Float.MAX_VALUE;
            for (Display.Mode m : modes) {
                float diff = Math.abs(m.getRefreshRate() - targetHz);
                if (diff < bestDiff) {
                    bestDiff = diff;
                    best = m;
                }
            }
            if (best != null) {
                WindowManager.LayoutParams lp = window.getAttributes();
                if (lp.preferredDisplayModeId != best.getModeId()) {
                    lp.preferredDisplayModeId = best.getModeId();
                    window.setAttributes(lp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyFontScaleIfEnabled(Activity activity) {
        if (!LocketSettings.isActive(LocketPatchFeature.CUSTOM_FONT)) return;
        try {
            float scale = LocketSettings.getFontScalePct() / 100f;
            Configuration cfg = activity.getResources().getConfiguration();
            if (Math.abs(cfg.fontScale - scale) > 0.01f) {
                cfg.fontScale = scale;
                activity.getResources().updateConfiguration(cfg, activity.getResources().getDisplayMetrics());
            }
        } catch (Throwable ignored) {
        }
    }

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        View decor = window.getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        FrameLayout root = (FrameLayout) decor;
        View existing = root.findViewWithTag(TAG_PILL);
        boolean shouldShow = LocketSettings.isApplied(LocketPatchFeature.AURORA_HUB)
                && LocketSettings.isFloatingPillEnabled();
        if (!shouldShow) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;

        float d = activity.getResources().getDisplayMetrics().density;
        TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(Color.BLACK);
        pill.setTextSize(11f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding((int) (10 * d), (int) (5 * d), (int) (10 * d), (int) (5 * d));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{LOCKET_GOLD, LOCKET_AMBER}
        );
        bg.setCornerRadius(18 * d);
        pill.setBackground(bg);
        pill.setElevation(8 * d);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.END | Gravity.CENTER_VERTICAL
        );
        lp.rightMargin = (int) (8 * d);
        final float[] drag = new float[4];
        pill.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    drag[0] = v.getX() - event.getRawX();
                    drag[1] = v.getY() - event.getRawY();
                    drag[2] = event.getRawX();
                    drag[3] = event.getRawY();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    v.setX(event.getRawX() + drag[0]);
                    v.setY(event.getRawY() + drag[1]);
                    return true;
                case MotionEvent.ACTION_UP:
                    float dx = Math.abs(event.getRawX() - drag[2]);
                    float dy = Math.abs(event.getRawY() - drag[3]);
                    if (dx < 10 * d && dy < 10 * d) {
                        LocketSettingsDialog.show(activity, null);
                    }
                    return true;
                default:
                    return false;
            }
        });
        root.addView(pill, lp);
    }

    private static void syncExclusiveSettingsEntry(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!LocketSettings.isApplied(LocketPatchFeature.AURORA_HUB)) {
            AuroraExclusiveSettingsEntry.detachFromActivity(activity);
            return;
        }
        evaluateExclusiveSettingsEntry(activity);
        installSettingsWatcher(activity);
    }

    private static void evaluateExclusiveSettingsEntry(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean onSettings = AuroraExclusiveSettingsEntry.isLikelySettingsScreen(
                activity, "settings", "account", "preferences");
        if (!onSettings) {
            AuroraExclusiveSettingsEntry.detachFromActivity(activity);
            return;
        }
        boolean vi = LocketSettings.isVietnamese();
        int active = LocketSettings.activeCount();
        int applied = LocketSettings.appliedCount();
        String sub = vi
                ? (active + "/" + applied + " tính năng đang bật • Aurora v6.0")
                : (active + "/" + applied + " features active • Aurora v6.0");
        AuroraExclusiveSettingsEntry.EntrySpec spec = new AuroraExclusiveSettingsEntry.EntrySpec(
                "Locket X0R",
                sub,
                "X0R",
                LOCKET_GOLD,
                LOCKET_AMBER,
                LocketSettings.isMasterPaused(),
                () -> LocketSettingsDialog.show(activity, null)
        );
        AuroraExclusiveSettingsEntry.attachToSettingsActivity(activity, spec);
    }

    private static void installSettingsWatcher(final Activity activity) {
        Window w = activity.getWindow();
        final View decor = w != null ? w.getDecorView() : null;
        if (decor == null) return;
        synchronized (SETTINGS_WATCHERS) {
            if (SETTINGS_WATCHERS.containsKey(activity)) return;
            final long[] lastCheckMs = new long[]{0L};
            ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
                long now = System.currentTimeMillis();
                if (now - lastCheckMs[0] < 350L) return;
                lastCheckMs[0] = now;
                MAIN.post(() -> evaluateExclusiveSettingsEntry(activity));
            };
            decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
            SETTINGS_WATCHERS.put(activity, listener);
        }
    }

    public static long cleanCacheNow(Context ctx) {
        if (ctx == null) return 0L;
        long freed = 0L;
        try {
            File cacheDir = ctx.getCacheDir();
            if (cacheDir != null && cacheDir.isDirectory()) {
                freed += deleteDirContents(cacheDir);
            }
        } catch (Throwable ignored) {
        }
        return freed;
    }

    private static long deleteDirContents(File dir) {
        long bytes = 0L;
        File[] children = dir.listFiles();
        if (children == null) return 0L;
        for (File f : children) {
            if (f.isDirectory()) {
                bytes += deleteDirContents(f);
            } else {
                long len = f.length();
                if (f.delete()) bytes += len;
            }
        }
        return bytes;
    }
}
