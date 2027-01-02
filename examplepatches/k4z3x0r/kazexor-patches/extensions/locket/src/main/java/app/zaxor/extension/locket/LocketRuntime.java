/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketRuntime.java
// Java / Android API 26+ / Native 2.6.0 lifecycle runtime, Exclusive Settings Entry & opt-in Floating Pill

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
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

    private static volatile java.lang.ref.WeakReference<Activity> foreground = new java.lang.ref.WeakReference<>(null);
    private static volatile boolean installed;

    static Activity foregroundActivity() { return foreground.get(); }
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
                foreground = new java.lang.ref.WeakReference<>(activity);
                if (!(activity instanceof LocketSettingsActivity)) LocketHooks.refreshTorch();
                LocketPocketShutter.syncForeground();
                if (!(activity instanceof LocketSettingsActivity)) {
                    LocketAppLock.onActivityResumed(activity);
                    applyWindowPreferences(activity);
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
                if (foreground.get() == activity) {
                    foreground.clear();
                    LocketTorch.stop();
                    LocketPocketShutter.syncForeground();
                }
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

    // Lifecycle and settings callbacks run on the main thread. Never retain a Window in its value.
    private static final WeakHashMap<Window, WindowOverrides> WINDOWS = new WeakHashMap<>();
    private static final WeakHashMap<Resources, OverrideValue<Float>> FONTS = new WeakHashMap<>();
    private static final WeakHashMap<Resources, OverrideValue<Integer>> DENSITIES = new WeakHashMap<>();

    private static final class OverrideValue<T> {
        private T original;
        private T applied;

        T update(T current, T requested) {
            // A change by the host supersedes our previous baseline.
            if (applied != null && !applied.equals(current)) {
                applied = null;
                original = null;
            }
            if (requested == null) {
                T restored = applied == null ? current : original;
                applied = null;
                original = null;
                return restored;
            }
            if (applied == null) original = current;
            applied = requested;
            return requested;
        }
    }

    private static final class WindowOverrides {
        int addedFlags;
        final OverrideValue<Integer> mode = new OverrideValue<>();
        final OverrideValue<Integer> navigation = new OverrideValue<>();
        final OverrideValue<Integer> status = new OverrideValue<>();
        final OverrideValue<Float> brightness = new OverrideValue<>();
    }

    public static void applyWindowPreferences(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        applyWindowPreferences(activity, activity.getWindow());
        syncHistorySwipeFix(activity);
    }

    private static void syncHistorySwipeFix(Activity activity) {
        if (!LocketSettings.isActive(LocketPatchFeature.HISTORY_SWIPE_FIX)) return;
        Window window = activity.getWindow();
        if (window == null) return;
        View decor = window.getDecorView();
        if (decor instanceof ViewGroup) {
            disableOverscrollRecursive((ViewGroup) decor);
            if (!Boolean.TRUE.equals(decor.getTag(0x7f0b0001))) {
                decor.setTag(0x7f0b0001, Boolean.TRUE);
                ((ViewGroup) decor).setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                    @Override public void onChildViewAdded(View parent, View child) {
                        if (child instanceof ViewGroup && LocketSettings.isActive(LocketPatchFeature.HISTORY_SWIPE_FIX)) {
                            disableOverscrollRecursive((ViewGroup) child);
                        } else if (child != null && LocketSettings.isActive(LocketPatchFeature.HISTORY_SWIPE_FIX)) {
                            child.setOverScrollMode(View.OVER_SCROLL_NEVER);
                        }
                    }
                    @Override public void onChildViewRemoved(View parent, View child) {}
                });
            }
        }
    }

    private static void disableOverscrollRecursive(ViewGroup group) {
        group.setOverScrollMode(View.OVER_SCROLL_NEVER);
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child != null) {
                child.setOverScrollMode(View.OVER_SCROLL_NEVER);
                if (child instanceof ViewGroup) {
                    disableOverscrollRecursive((ViewGroup) child);
                }
            }
        }
    }

    static void applyWindowPreferences(Activity activity, Window window) {
        if (window == null || activity.isFinishing() || activity.isDestroyed()) return;
        WindowOverrides state = WINDOWS.computeIfAbsent(window, ignored -> new WindowOverrides());
        boolean awake = LocketSettings.DisplayOption.AWAKE.active();
        int requested = awake ? WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON : 0;
        if (LocketSettings.isActive(LocketPatchFeature.RECENTS_PUSH)) {
            requested |= WindowManager.LayoutParams.FLAG_SECURE;
        }
        int added = requested & ~window.getAttributes().flags;
        int removed = state.addedFlags & ~requested;
        if (added != 0) window.addFlags(added);
        if ((added & window.getAttributes().flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0) {
            android.util.Log.d("LocketRuntime", "Window keep-awake override applied");
        }
        if (removed != 0) window.clearFlags(removed);
        state.addedFlags = (state.addedFlags & requested) | added;

        try {
            Integer target = LocketSettings.DisplayOption.RATE.active()
                    ? preferredMode(activity, LocketSettings.getPreferredRefreshHz()) : null;
            WindowManager.LayoutParams lp = window.getAttributes();
            int mode = state.mode.update(lp.preferredDisplayModeId, target);
            if (mode != lp.preferredDisplayModeId) {
                lp.preferredDisplayModeId = mode;
                window.setAttributes(lp);
            }
        } catch (RuntimeException ignored) {
            // Some displays do not expose a selectable mode.
        }

        try {
            WindowManager.LayoutParams lp = window.getAttributes();
            float level = state.brightness.update(lp.screenBrightness,
                    LocketSettings.preset(LocketSettings.UiFlag.SCREEN_BRIGHT)
                            ? WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL : null);
            if (level != lp.screenBrightness) {
                lp.screenBrightness = level;
                window.setAttributes(lp);
            }
        } catch (RuntimeException ignored) {
            // Brightness stays under system control.
        }

        try {
            Integer color = LocketSettings.isActive(LocketPatchFeature.AMOLED_THEME) ? Color.BLACK : null;
            int navigation = window.getNavigationBarColor();
            int status = window.getStatusBarColor();
            int newNavigation = state.navigation.update(navigation, color);
            int newStatus = state.status.update(status, color);
            if (navigation != newNavigation) window.setNavigationBarColor(newNavigation);
            if (status != newStatus) window.setStatusBarColor(newStatus);
            if (LocketSettings.isActive(LocketPatchFeature.AMOLED_THEME)) {
                window.getDecorView().setBackgroundColor(Color.BLACK);
            }
        } catch (RuntimeException ignored) {
            // System bar appearance can be controlled by the platform.
        }
        applyFontScale(activity.getResources());
    }

    private static Integer preferredMode(Activity activity, int targetHz) {
        Display display = activity.getWindowManager() == null
                ? null : activity.getWindowManager().getDefaultDisplay();
        if (display == null) return null;
        Display.Mode current = display.getMode();
        Display.Mode best = null;
        float bestDiff = Float.MAX_VALUE;
        for (Display.Mode mode : display.getSupportedModes()) {
            if (mode.getPhysicalWidth() != current.getPhysicalWidth()
                    || mode.getPhysicalHeight() != current.getPhysicalHeight()) continue;
            float diff = Math.abs(mode.getRefreshRate() - targetHz);
            if (diff < bestDiff) {
                bestDiff = diff;
                best = mode;
            }
        }
        return best == null ? null : best.getModeId();
    }

    private static void applyFontScale(Resources resources) {
        try {
            boolean fontActive = LocketSettings.isActive(LocketPatchFeature.CUSTOM_FONT);
            Float scale = fontActive ? LocketSettings.getFontScalePct() / 100f : null;
            int densityPct = fontActive ? LocketSettings.getCompactDensityPct() : 100;
            OverrideValue<Float> state = FONTS.computeIfAbsent(resources, ignored -> new OverrideValue<>());
            OverrideValue<Integer> densityState = DENSITIES.computeIfAbsent(resources, ignored -> new OverrideValue<>());
            Configuration cfg = new Configuration(resources.getConfiguration());
            float requested = state.update(cfg.fontScale, scale);
            Integer targetDensity = (fontActive && densityPct != 100 && cfg.densityDpi > 0)
                    ? Math.max(120, Math.round(cfg.densityDpi * (densityPct / 100f))) : null;
            int requestedDensity = densityState.update(cfg.densityDpi, targetDensity);
            if (Float.compare(cfg.fontScale, requested) != 0 || cfg.densityDpi != requestedDensity) {
                cfg.fontScale = requested;
                cfg.densityDpi = requestedDensity;
                resources.updateConfiguration(cfg, resources.getDisplayMetrics());
            }
        } catch (RuntimeException ignored) {
            // Keep the host configuration if resources cannot be updated.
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
        int applied = LocketSettings.liveControlCount();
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

    // Only orphaned LocketArchive staging files belong to this extension. Never walk host caches.
    static long cleanCacheNow(Context ctx) {
        if (ctx == null || !LocketSettings.isApplied(LocketPatchFeature.AUTOPLAY_STORAGE)) return 0L;
        if (android.os.Build.VERSION.SDK_INT < 26) return -1L;
        long freed = 0L;
        long cutoff = System.currentTimeMillis() - java.util.concurrent.TimeUnit.DAYS.toMillis(1);
        try {
            File cache = ctx.getCacheDir();
            if (cache == null || java.nio.file.Files.isSymbolicLink(cache.toPath())) return -1L;
            try (java.nio.file.DirectoryStream<java.nio.file.Path> entries =
                         java.nio.file.Files.newDirectoryStream(cache.toPath(), "lk-archive-*.tmp")) {
                for (java.nio.file.Path file : entries) {
                    if (!file.getFileName().toString().matches("lk-archive--?[0-9]+[.]tmp")) continue;
                    try {
                        java.nio.file.attribute.BasicFileAttributes attrs = java.nio.file.Files.readAttributes(
                                file, java.nio.file.attribute.BasicFileAttributes.class, java.nio.file.LinkOption.NOFOLLOW_LINKS);
                        long changed = attrs.lastModifiedTime().toMillis();
                        if (attrs.isRegularFile() && changed > 0 && changed < cutoff
                                && java.nio.file.Files.deleteIfExists(file)) freed += attrs.size();
                    } catch (java.nio.file.NoSuchFileException disappeared) {
                        // The archive job may have finished and removed its own file.
                    }
                }
            }
        } catch (java.io.IOException | RuntimeException unavailable) {
            return -1L;
        }
        if (freed > 0L) android.util.Log.d("LocketCache", "Expired archive files removed");
        return freed;
    }
}
