/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosWindowController.java
// Java / Android API 26+ / Lean AMOLED, Cached 120Hz Thermal Guard, Viewer Brightness, Keep Screen On, OLED Dimmer, Double-Back, Floating X0R Pill & Symlink-Safe Cache Cleaner

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Display;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Calendar;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.aurora.AuroraBackGuard;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraReflectCache;

@SuppressWarnings("unused")
public final class PhotosWindowController {

    private static final String DIMMER_TAG = "zaxor_photos_night_dimmer";
    private static final String PILL_TAG = "zaxor_photos_floating_pill";
    private static final String HOME_CLOUD_BADGE_TAG = "zaxor_photos_home_cloud_badge";
    private static final int TAG_CAST_CONFIRM_GUARD = 0x58305201;
    private static final int TAG_SAFE_DELETE_GUARD = 0x58305202;
    private static final long DOUBLE_BACK_WINDOW_MS = 2_000L;
    private static final long CAST_CONFIRM_WINDOW_MS = 3_000L;
    private static final long DELETE_CONFIRM_WINDOW_MS = 4_000L;
    private static final long THERMAL_CACHE_TTL_MS = 30_000L;

    private static final Set<Window> OWNED_KEEP_SCREEN_ON = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Window> OWNED_HIGH_REFRESH_WINDOWS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Window> OWNED_AMOLED_WINDOWS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Window> OWNED_SDR_WINDOWS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final WeakHashMap<Window, Float> OWNED_BRIGHTNESS_ORIG = new WeakHashMap<>();
    private static final WeakHashMap<View, Integer> OWNED_HIDDEN_MEMORIES = new WeakHashMap<>();
    private static final WeakHashMap<View, Integer> OWNED_HIDDEN_CAST_VIEWS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Object> API33_DOUBLE_BACK = new WeakHashMap<>();
    private static final WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener> HOME_PAGER_OBSERVERS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Boolean> LAST_VIEWER_OPEN_STATE = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Integer> OWNED_VIEWER_ORIENTATION = new WeakHashMap<>();
    private static final Set<View> OWNED_GRAYSCALE_VIEWS = Collections.newSetFromMap(new WeakHashMap<>());

    private static volatile long lastBackPressMs;
    private static volatile long lastViewerBackPressMs;
    private static volatile long lastCastTapMs;
    private static volatile long lastDeleteTapMs;
    private static volatile long lastThermalCheckElapsedMs;
    private static volatile boolean cachedThermalConstrained;
    private static volatile int cachedPhotoPagerId = Integer.MIN_VALUE;
    private static volatile int cachedPhotoViewPagerId = Integer.MIN_VALUE;
    private static volatile boolean embeddedViewerOpen;

    private PhotosWindowController() {
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        PhotosSettings.init(activity);
        PhotosAppLock.applyRecentsShield(activity);

        boolean isSettings = activity instanceof PhotosSettingsActivity;
        boolean isHome = isHomeActivity(activity);
        boolean isViewer = isPhotoViewerCurrentlyOpen(activity);
        if (isHome) {
            embeddedViewerOpen = isViewer;
            attachHomePagerObserverIfNeeded(activity);
        } else {
            embeddedViewerOpen = false;
        }

        if (!isSettings) {
            applyAmoledWindow(activity);
            applyHighRefreshRate(activity);
            applyUltraHdrGuard(activity, isViewer);
            applyViewerBrightness(activity, isViewer);
            applyKeepScreenOn(activity, isViewer);
            applyFloatingPill(activity, isHome && !isViewer);
            applyMemoriesCarouselGuard(activity, isHome && !isViewer);
            applyCastButtonGuard(activity, isViewer);
            applySafeDeleteGuard(activity, isViewer || isHome);
            syncDoubleBackExit(activity, isPhotoViewerActivity(activity));
            PhotosViewerGesturesController.attachIfViewer(activity, isViewer);
            PhotosVideoPlaybackController.syncViewerMiniBar(activity, isViewer);
            PhotosVideoPlaybackController.syncBecomingNoisyReceiver(activity, isViewer);
            PhotosExifHudController.syncViewerHudChip(activity, isViewer);
            PhotosBottomNavController.applyToHomeActivity(activity, isHome && !isViewer);
            applyAuroraDockStyle(activity, isHome && !isViewer);
            applyViewerOrientationLock(activity, isViewer);
            applyGrayscaleViewingLayer(activity);
        }
        applyNightDimmer(activity, isViewer);
    }

    public static boolean isEmbeddedPhotoViewerOpen() {
        return embeddedViewerOpen;
    }

    /** Maps Viewer Orientation Lock mode (0..3) to Android ActivityInfo screen orientation. */
    public static int resolveViewerOrientationFlag(int mode) {
        switch (mode) {
            case 1:
                return ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
            case 2:
                return ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
            case 3:
                return ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
            default:
                return ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        }
    }

    public static void applyViewerOrientationLock(Activity activity, boolean isViewer) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        int mode = PhotosSettings.isFeatureActive(PhotosPatchFeature.VIEWER_SWIPE_GESTURES)
                ? PhotosSettings.getViewerOrientationLockMode()
                : 0;
        if (!isViewer || mode == 0) {
            restoreViewerOrientationIfOwned(activity);
            return;
        }
        try {
            synchronized (OWNED_VIEWER_ORIENTATION) {
                if (!OWNED_VIEWER_ORIENTATION.containsKey(activity)) {
                    OWNED_VIEWER_ORIENTATION.put(activity, activity.getRequestedOrientation());
                }
            }
            int target = resolveViewerOrientationFlag(mode);
            if (activity.getRequestedOrientation() != target) {
                activity.setRequestedOrientation(target);
                PhotosHooks.recordHit("viewer_orientation_locked");
            }
        } catch (Throwable ignored) {}
    }

    private static void restoreViewerOrientationIfOwned(Activity activity) {
        if (activity == null) return;
        Integer orig;
        synchronized (OWNED_VIEWER_ORIENTATION) {
            orig = OWNED_VIEWER_ORIENTATION.remove(activity);
        }
        if (orig == null) return;
        try {
            activity.setRequestedOrientation(orig);
        } catch (Throwable ignored) {}
    }

    /** Applies or clears hardware-accelerated monochrome B&W ColorMatrix layer on DecorView. */
    public static void applyGrayscaleViewingLayer(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (decor == null) return;
        boolean wantGray = PhotosSettings.isFeatureActive(PhotosPatchFeature.VIEWER_SWIPE_GESTURES)
                && PhotosSettings.isGrayscaleViewingEnabled();
        try {
            if (wantGray) {
                ColorMatrix cm = new ColorMatrix();
                cm.setSaturation(0f);
                Paint p = new Paint();
                p.setColorFilter(new ColorMatrixColorFilter(cm));
                decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
                synchronized (OWNED_GRAYSCALE_VIEWS) {
                    OWNED_GRAYSCALE_VIEWS.add(decor);
                }
                PhotosHooks.recordHit("viewer_grayscale_applied");
            } else {
                boolean owned;
                synchronized (OWNED_GRAYSCALE_VIEWS) {
                    owned = OWNED_GRAYSCALE_VIEWS.remove(decor);
                }
                if (owned) {
                    decor.setLayerType(View.LAYER_TYPE_NONE, null);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static boolean isPhotoViewerCurrentlyOpen(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        if (isPhotoViewerActivity(activity)) return true;
        if (!isHomeActivity(activity)) return false;
        return detectEmbeddedPhotoPager(activity);
    }

    private static boolean detectEmbeddedPhotoPager(Activity activity) {
        try {
            if (cachedPhotoViewPagerId == Integer.MIN_VALUE) {
                String pkg = activity.getPackageName();
                cachedPhotoViewPagerId = activity.getResources().getIdentifier("photo_view_pager", "id", pkg);
                cachedPhotoPagerId = activity.getResources().getIdentifier("photo_pager", "id", pkg);
            }
            View v = cachedPhotoViewPagerId > 0 ? activity.findViewById(cachedPhotoViewPagerId) : null;
            if (v == null && cachedPhotoPagerId > 0) {
                v = activity.findViewById(cachedPhotoPagerId);
            }
            return v != null && v.isShown() && v.getWidth() > 0 && v.getHeight() > 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void attachHomePagerObserverIfNeeded(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (decor == null) return;
        synchronized (HOME_PAGER_OBSERVERS) {
            if (HOME_PAGER_OBSERVERS.containsKey(activity)) return;
            final java.lang.ref.WeakReference<Activity> ref = new java.lang.ref.WeakReference<>(activity);
            final long[] lastCheckMs = {0L};
            ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
                long now = SystemClock.uptimeMillis();
                if (now - lastCheckMs[0] < 160L) return;
                lastCheckMs[0] = now;
                Activity a = ref.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) return;
                boolean open = detectEmbeddedPhotoPager(a);
                applyMemoriesCarouselGuard(a, !open);
                applyCastButtonGuard(a, open);
                applySafeDeleteGuard(a, true);
                Boolean prev;
                synchronized (LAST_VIEWER_OPEN_STATE) {
                    prev = LAST_VIEWER_OPEN_STATE.get(a);
                    if (prev != null && prev == open) return;
                    LAST_VIEWER_OPEN_STATE.put(a, open);
                }
                embeddedViewerOpen = open;
                applyUltraHdrGuard(a, open);
                applyViewerBrightness(a, open);
                applyKeepScreenOn(a, open);
                applyFloatingPill(a, !open);
                PhotosViewerGesturesController.attachIfViewer(a, open);
                PhotosVideoPlaybackController.syncViewerMiniBar(a, open);
                PhotosExifHudController.syncViewerHudChip(a, open);
                applyNightDimmer(a, open);
                if (!open) {
                    PhotosVideoPlaybackController.restoreOrientationIfOwned(a);
                }
            };
            decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
            HOME_PAGER_OBSERVERS.put(activity, listener);
            synchronized (LAST_VIEWER_OPEN_STATE) {
                LAST_VIEWER_OPEN_STATE.put(activity, detectEmbeddedPhotoPager(activity));
            }
        }
    }

    public static void onActivityPaused(Activity activity) {
        if (activity == null) return;
        restoreBrightnessIfOwned(activity.getWindow());
        restoreViewerOrientationIfOwned(activity);
        PhotosVideoPlaybackController.releaseSessionResources(activity);
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        unregisterApi33DoubleBack(activity);
        ViewTreeObserver.OnGlobalLayoutListener obs;
        synchronized (HOME_PAGER_OBSERVERS) {
            obs = HOME_PAGER_OBSERVERS.remove(activity);
        }
        synchronized (LAST_VIEWER_OPEN_STATE) {
            LAST_VIEWER_OPEN_STATE.remove(activity);
        }
        if (obs != null) {
            try {
                Window wObs = activity.getWindow();
                if (wObs != null && wObs.getDecorView() != null) {
                    wObs.getDecorView().getViewTreeObserver().removeOnGlobalLayoutListener(obs);
                }
            } catch (Throwable ignored) {
            }
        }
        if (isHomeActivity(activity)) {
            embeddedViewerOpen = false;
        }
        PhotosViewerGesturesController.detach(activity);
        restoreViewerOrientationIfOwned(activity);
        PhotosVideoPlaybackController.releaseSessionResources(activity);
        PhotosBottomNavController.onActivityDestroyed(activity);
        Window w = activity.getWindow();
        if (w != null) {
            synchronized (OWNED_AMOLED_WINDOWS) {
                OWNED_AMOLED_WINDOWS.remove(w);
            }
            synchronized (OWNED_SDR_WINDOWS) {
                OWNED_SDR_WINDOWS.remove(w);
            }
            synchronized (OWNED_KEEP_SCREEN_ON) {
                OWNED_KEEP_SCREEN_ON.remove(w);
            }
            synchronized (OWNED_HIGH_REFRESH_WINDOWS) {
                OWNED_HIGH_REFRESH_WINDOWS.remove(w);
            }
            synchronized (OWNED_BRIGHTNESS_ORIG) {
                OWNED_BRIGHTNESS_ORIG.remove(w);
            }
        }
    }

    private static boolean isPhotoViewerActivity(Activity activity) {
        String name = activity.getClass().getName();
        return name.contains("PhotoPagerActivity")
                || name.contains("HostPhotoPagerActivity")
                || name.contains("VideoPlayerActivity")
                || name.contains("MoviePlayer");
    }

    private static boolean isHomeActivity(Activity activity) {
        String name = activity.getClass().getName();
        return name.endsWith(".HomeActivity") || name.endsWith("HomeActivity");
    }

    // ---- Deduplicated AMOLED Window (avoids per-resume redraw churn) ----

    private static void applyAmoledWindow(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        boolean darkMode = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        if (!darkMode || !PhotosSettings.isFeatureActive(PhotosPatchFeature.AMOLED_DARK_THEME)) {
            synchronized (OWNED_AMOLED_WINDOWS) {
                OWNED_AMOLED_WINDOWS.remove(w);
            }
            return;
        }
        synchronized (OWNED_AMOLED_WINDOWS) {
            if (!OWNED_AMOLED_WINDOWS.add(w)) {
                return;
            }
        }
        try {
            w.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            w.setStatusBarColor(Color.BLACK);
            w.setNavigationBarColor(Color.BLACK);
            PhotosHooks.recordHit("amoled_window");
        } catch (Throwable ignored) {
        }
    }

    // ---- High Refresh Rate (90/120/144Hz with 30s-cached thermal/battery safety & live OFF cleanup) ----

    private static final class Api30Display {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    @SuppressWarnings("deprecation")
    private static Display resolveDisplayCompat(Activity activity) {
        if (Build.VERSION.SDK_INT >= 30) {
            Display d = Api30Display.getDisplay(activity);
            if (d != null) return d;
        }
        WindowManager wm = activity.getWindowManager();
        return wm != null ? wm.getDefaultDisplay() : null;
    }

    static boolean needsHighRefreshApply(int currentModeId, float currentPrefHz, int targetModeId, float targetHz) {
        if (targetModeId <= 0 || targetHz <= 0f) return false;
        return currentModeId != targetModeId || Math.abs(currentPrefHz - targetHz) > 0.5f;
    }

    private static void clearHighRefreshIfOwned(Window w) {
        if (w == null) return;
        boolean owned;
        synchronized (OWNED_HIGH_REFRESH_WINDOWS) {
            owned = OWNED_HIGH_REFRESH_WINDOWS.remove(w);
        }
        if (!owned) return;
        try {
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp != null && (lp.preferredDisplayModeId != 0 || lp.preferredRefreshRate != 0f)) {
                lp.preferredDisplayModeId = 0;
                lp.preferredRefreshRate = 0f;
                w.setAttributes(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyHighRefreshRate(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.HIGH_REFRESH_RATE)) {
            clearHighRefreshIfOwned(w);
            return;
        }
        if (isThermallyOrBatteryConstrainedCached(activity)) {
            PhotosHooks.recordHit("thermal_battery_governor");
            clearHighRefreshIfOwned(w);
            return;
        }
        try {
            Display display = resolveDisplayCompat(activity);
            if (display == null) return;
            Display.Mode current = display.getMode();
            Display.Mode[] modes = display.getSupportedModes();
            if (current == null || modes == null || modes.length == 0) return;
            Display.Mode best = current;
            for (Display.Mode m : modes) {
                if (m.getPhysicalWidth() == current.getPhysicalWidth()
                        && m.getPhysicalHeight() == current.getPhysicalHeight()
                        && m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp != null) {
                if (needsHighRefreshApply(lp.preferredDisplayModeId, lp.preferredRefreshRate, best.getModeId(), best.getRefreshRate())) {
                    lp.preferredDisplayModeId = best.getModeId();
                    lp.preferredRefreshRate = best.getRefreshRate();
                    w.setAttributes(lp);
                    PhotosHooks.recordHit("high_refresh_rate");
                }
                synchronized (OWNED_HIGH_REFRESH_WINDOWS) {
                    OWNED_HIGH_REFRESH_WINDOWS.add(w);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isThermallyOrBatteryConstrainedCached(Context ctx) {
        long now = SystemClock.elapsedRealtime();
        long prev = lastThermalCheckElapsedMs;
        if (prev > 0L && (now - prev) < THERMAL_CACHE_TTL_MS) {
            return cachedThermalConstrained;
        }
        boolean constrained = isThermallyOrBatteryConstrained(ctx);
        cachedThermalConstrained = constrained;
        lastThermalCheckElapsedMs = now;
        return constrained;
    }

    public static boolean isThermallyOrBatteryConstrained(Context ctx) {
        if (ctx == null) return false;
        if (Build.VERSION.SDK_INT >= 29 && Api29Thermal.isModerateOrHigher(ctx)) {
            return true;
        }
        try {
            Intent bat = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (bat != null) {
                int level = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                int status = bat.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                        || status == BatteryManager.BATTERY_STATUS_FULL;
                if (!charging && level >= 0 && scale > 0) {
                    if (Math.round((level * 100f) / scale) <= 15) return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static final class Api29Thermal {
        static boolean isModerateOrHigher(Context ctx) {
            try {
                PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
                return pm != null && pm.getCurrentThermalStatus() >= PowerManager.THERMAL_STATUS_MODERATE;
            } catch (Throwable ignored) {
                return false;
            }
        }
    }

    // ---- Disable Ultra HDR Brightness Spike (#1) ----

    public static boolean isUltraHdrGuardActive() {
        return PhotosSettings.isFeatureActive(PhotosPatchFeature.DISABLE_ULTRA_HDR_BOOST);
    }

    private static void applyUltraHdrGuard(Activity activity, boolean isViewer) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        boolean wantSdr = isViewer && isUltraHdrGuardActive();
        try {
            if (wantSdr) {
                synchronized (OWNED_SDR_WINDOWS) {
                    OWNED_SDR_WINDOWS.add(w);
                }
                w.setColorMode(ActivityInfo.COLOR_MODE_DEFAULT);
                if (Build.VERSION.SDK_INT >= 34) {
                    WindowManager.LayoutParams lp = w.getAttributes();
                    if (lp != null) {
                        AuroraReflectCache.invoke(lp, "setDesiredHdrHeadroom", new Class<?>[]{float.class}, 1.0f);
                        w.setAttributes(lp);
                    }
                }
                PhotosHooks.recordHit("ultra_hdr_sdr_lock");
            } else {
                boolean owned;
                synchronized (OWNED_SDR_WINDOWS) {
                    owned = OWNED_SDR_WINDOWS.remove(w);
                }
                if (owned && Build.VERSION.SDK_INT >= 34) {
                    WindowManager.LayoutParams lp = w.getAttributes();
                    if (lp != null) {
                        AuroraReflectCache.invoke(lp, "setDesiredHdrHeadroom", new Class<?>[]{float.class}, 0.0f);
                        w.setAttributes(lp);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Hide Top Memories Stories Carousel (#2) & Protect Days/Weeks/Months Grid Controls (#174) ----

    /**
     * Pure deterministic guard protecting Google Photos 8.4+ `Days / Weeks / Months` grid zoom pill
     * containers (`grid_controls_floating_pill_inflated`, `zoom_fab_layout`, `gridcontrols_zoomlevel_section`)
     * from ever being hidden by Memories carousel declutter or Bottom Navigation tab customization.
     */
    public static boolean isProtectedGridZoomPillCandidate(String resEntryName, String contentDesc, String className) {
        String r = resEntryName != null ? resEntryName.toLowerCase(Locale.ROOT) : "";
        String d = contentDesc != null ? contentDesc.trim().toLowerCase(Locale.ROOT) : "";
        String c = className != null ? className.toLowerCase(Locale.ROOT) : "";
        if (r.contains("grid_controls")
                || r.contains("gridcontrols")
                || r.contains("zoom_fab")
                || r.contains("zoomlevel")
                || r.contains("floating_grid_controls")
                || r.contains("date_header_grid_controls")
                || c.contains("gridcontrols")
                || c.contains("zoomfab")) {
            return true;
        }
        return "days".equals(d)
                || "weeks".equals(d)
                || "months".equals(d)
                || "years".equals(d)
                || "ngày".equals(d)
                || "tuần".equals(d)
                || "tháng".equals(d)
                || "năm".equals(d)
                || d.contains("grid controls")
                || d.contains("zoom level");
    }

    /** Pure deterministic classifier for Google Photos top Memories/Stories carousel views. */
    public static boolean isMemoriesCarouselCandidate(String resEntryName, String contentDesc, String className) {
        if (isProtectedGridZoomPillCandidate(resEntryName, contentDesc, className)) {
            return false;
        }
        String r = resEntryName != null ? resEntryName.toLowerCase(Locale.ROOT) : "";
        String d = contentDesc != null ? contentDesc.toLowerCase(Locale.ROOT) : "";
        if (r.contains("photo_view_pager") || r.contains("bottom_nav") || r.contains("search")) {
            return false;
        }
        if (r.contains("memories_carousel")
                || r.contains("story_carousel")
                || r.contains("featured_memories")
                || r.contains("stories_carousel")
                || r.contains("memories_bar")
                || r.contains("memory_carousel")
                || r.contains("gridhighlights_carousel")) {
            return true;
        }
        return (d.contains("memories carousel")
                || d.contains("memories spotlight")
                || d.contains("featured memories")
                || d.contains("kỷ niệm nổi bật"))
                && (className == null || !className.contains("TextView"));
    }

    private static void applyMemoriesCarouselGuard(Activity activity, boolean isHomeGrid) {
        if (activity == null) return;
        boolean hide = isHomeGrid && PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_MEMORIES_CAROUSEL);
        if (!hide) {
            restoreOwnedVisibility(OWNED_HIDDEN_MEMORIES);
            return;
        }
        Window w = activity.getWindow();
        View decor = w != null ? w.getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        scanMemoriesCarousel(activity, (ViewGroup) decor, 0);
    }

    private static boolean containsProtectedGridZoomPill(Activity activity, ViewGroup group, int depth) {
        if (group == null || depth > 8) return false;
        int count = Math.min(group.getChildCount(), 36);
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null) continue;
            String resName = safeResourceEntryName(activity, child.getId());
            CharSequence cd = child.getContentDescription();
            String label = cd != null ? cd.toString()
                    : (child instanceof TextView && ((TextView) child).getText() != null
                    ? ((TextView) child).getText().toString() : null);
            if (isProtectedGridZoomPillCandidate(resName, label, child.getClass().getName())) {
                return true;
            }
            if (child instanceof ViewGroup && containsProtectedGridZoomPill(activity, (ViewGroup) child, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static void scanMemoriesCarousel(Activity activity, ViewGroup parent, int depth) {
        if (parent == null || depth > 14) return;
        int count = Math.min(parent.getChildCount(), 48);
        for (int i = 0; i < count; i++) {
            View child = parent.getChildAt(i);
            if (child == null) continue;
            String resName = safeResourceEntryName(activity, child.getId());
            CharSequence cd = child.getContentDescription();
            String cdStr = cd != null ? cd.toString() : null;
            String clsName = child.getClass().getName();
            if (isProtectedGridZoomPillCandidate(resName, cdStr, clsName)) {
                continue;
            }
            if (isMemoriesCarouselCandidate(resName, cdStr, clsName)) {
                // Issue #174 guard: never hide an ancestor ViewGroup that also hosts the Days/Weeks/Months pill bar
                if (child instanceof ViewGroup && containsProtectedGridZoomPill(activity, (ViewGroup) child, 0)) {
                    scanMemoriesCarousel(activity, (ViewGroup) child, depth + 1);
                    continue;
                }
                if (child.getVisibility() != View.GONE) {
                    synchronized (OWNED_HIDDEN_MEMORIES) {
                        if (!OWNED_HIDDEN_MEMORIES.containsKey(child)) {
                            OWNED_HIDDEN_MEMORIES.put(child, child.getVisibility());
                        }
                    }
                    child.setVisibility(View.GONE);
                    PhotosHooks.recordHit("hide_memories_carousel");
                }
                continue;
            }
            if (child instanceof ViewGroup) {
                scanMemoriesCarousel(activity, (ViewGroup) child, depth + 1);
            }
        }
    }

    // ---- Hide or 2-Tap Confirm TV Cast Button (#12) ----

    /** Pure deterministic classifier for Chromecast / MediaRoute Cast buttons. */
    public static boolean isCastButtonCandidate(String resEntryName, String contentDesc, String className) {
        String c = className != null ? className.toLowerCase(Locale.ROOT) : "";
        if (c.contains("mediaroutebutton") || c.contains("castbutton")) {
            return true;
        }
        String r = resEntryName != null ? resEntryName.toLowerCase(Locale.ROOT) : "";
        String d = contentDesc != null ? contentDesc.toLowerCase(Locale.ROOT) : "";
        if (r.contains("podcast") || r.contains("forecast") || d.contains("podcast") || d.contains("forecast")) {
            return false;
        }
        return r.contains("media_route")
                || r.contains("cast_button")
                || r.contains("action_cast")
                || r.contains("action_bar_cast")
                || r.equals("cast")
                || d.equals("cast")
                || d.contains("cast to")
                || d.contains("chromecast")
                || d.contains("truyền tới")
                || d.contains("truyền lên")
                || d.contains("truyền phát")
                || d.contains("truyền màn hình");
    }

    /** Pure two-tap confirmation decision (returns true if tap should be blocked & warned). */
    public static boolean shouldInterceptTwoTapGuard(long nowMs, long lastTapMs, long windowMs) {
        return lastTapMs <= 0L || nowMs < lastTapMs || (nowMs - lastTapMs) > windowMs;
    }

    private static void applyCastButtonGuard(Activity activity, boolean isViewer) {
        if (activity == null) return;
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_CONFIRM_CAST_BUTTON);
        int mode = PhotosSettings.getCastGuardMode();
        if (!active || mode == 0) {
            restoreOwnedVisibility(OWNED_HIDDEN_CAST_VIEWS);
        }
        if (!active) return;
        Window w = activity.getWindow();
        View decor = w != null ? w.getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        scanCastButtons(activity, (ViewGroup) decor, mode, 0);
    }

    private static void scanCastButtons(Activity activity, ViewGroup parent, int mode, int depth) {
        if (parent == null || depth > 14) return;
        int count = Math.min(parent.getChildCount(), 48);
        for (int i = 0; i < count; i++) {
            View child = parent.getChildAt(i);
            if (child == null) continue;
            String resName = safeResourceEntryName(activity, child.getId());
            CharSequence cd = child.getContentDescription();
            if (isCastButtonCandidate(resName, cd != null ? cd.toString() : null, child.getClass().getName())) {
                if (mode == 1) {
                    if (child.getVisibility() != View.GONE) {
                        synchronized (OWNED_HIDDEN_CAST_VIEWS) {
                            if (!OWNED_HIDDEN_CAST_VIEWS.containsKey(child)) {
                                OWNED_HIDDEN_CAST_VIEWS.put(child, child.getVisibility());
                            }
                        }
                        child.setVisibility(View.GONE);
                        PhotosHooks.recordHit("cast_button_hidden");
                    }
                } else if (child.getTag(TAG_CAST_CONFIRM_GUARD) == null) {
                    child.setTag(TAG_CAST_CONFIRM_GUARD, Boolean.TRUE);
                    child.setOnTouchListener((v, ev) -> {
                        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_CONFIRM_CAST_BUTTON)
                                || PhotosSettings.getCastGuardMode() != 0) {
                            return false;
                        }
                        if (ev.getActionMasked() == MotionEvent.ACTION_UP) {
                            long now = SystemClock.elapsedRealtime();
                            if (shouldInterceptTwoTapGuard(now, lastCastTapMs, CAST_CONFIRM_WINDOW_MS)) {
                                lastCastTapMs = now;
                                PhotosHooks.recordHit("cast_button_2tap_blocked");
                                Toast.makeText(activity,
                                        PhotosI18n.t("TV Cast Guard: tap Cast again within 3s to confirm",
                                                "Khiên Cast TV: bấm lại trong 3 giây để xác nhận truyền lên TV"),
                                        Toast.LENGTH_SHORT).show();
                                return true;
                            }
                            lastCastTapMs = 0L;
                        }
                        return false;
                    });
                }
                continue;
            }
            if (child instanceof ViewGroup) {
                scanCastButtons(activity, (ViewGroup) child, mode, depth + 1);
            }
        }
    }

    // ---- Safe Delete & Cloud-Sync 2-Tap Confirm Guard (#13) ----

    /** Pure deterministic classifier for Google Photos primary Delete/Trash toolbar icons. */
    public static boolean isDeleteButtonCandidate(String resEntryName, String contentDesc) {
        String r = resEntryName != null ? resEntryName.toLowerCase(Locale.ROOT) : "";
        String d = contentDesc != null ? contentDesc.toLowerCase(Locale.ROOT) : "";
        if (r.contains("delete_from_device") || d.contains("from device") || d.contains("khỏi thiết bị")) {
            return false;
        }
        return r.equals("trash")
                || r.equals("delete")
                || r.contains("action_trash")
                || r.contains("move_to_trash")
                || r.contains("photos_trash")
                || d.equals("delete")
                || d.equals("move to trash")
                || d.equals("trash")
                || d.equals("xóa")
                || d.contains("chuyển vào thùng rác");
    }

    private static void applySafeDeleteGuard(Activity activity, boolean eligible) {
        if (activity == null || !eligible) return;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.SAFE_DELETE_CLOUD_GUARD)) return;
        Window w = activity.getWindow();
        View decor = w != null ? w.getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        scanDeleteButtons(activity, (ViewGroup) decor, 0);
    }

    private static void scanDeleteButtons(Activity activity, ViewGroup parent, int depth) {
        if (parent == null || depth > 14) return;
        int count = Math.min(parent.getChildCount(), 48);
        for (int i = 0; i < count; i++) {
            View child = parent.getChildAt(i);
            if (child == null) continue;
            String resName = safeResourceEntryName(activity, child.getId());
            CharSequence cd = child.getContentDescription();
            if (child.isClickable()
                    && isDeleteButtonCandidate(resName, cd != null ? cd.toString() : null)
                    && child.getTag(TAG_SAFE_DELETE_GUARD) == null) {
                child.setTag(TAG_SAFE_DELETE_GUARD, Boolean.TRUE);
                child.setOnTouchListener((v, ev) -> {
                    if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.SAFE_DELETE_CLOUD_GUARD)) {
                        return false;
                    }
                    if (ev.getActionMasked() == MotionEvent.ACTION_UP) {
                        long now = SystemClock.elapsedRealtime();
                        if (shouldInterceptTwoTapGuard(now, lastDeleteTapMs, DELETE_CONFIRM_WINDOW_MS)) {
                            lastDeleteTapMs = now;
                            PhotosHooks.recordHit("safe_delete_cloud_warn");
                            Toast.makeText(activity,
                                    PhotosI18n.t("Cloud Sync Warning: Delete removes BOTH Cloud & Device. Tap again in 4s to confirm (or swipe up -> Delete from device).",
                                            "Cảnh báo Cloud: Nút Xóa này xóa CẢ Cloud lẫn máy! Bấm lại trong 4s để xác nhận (hoặc vuốt lên chọn 'Xóa khỏi thiết bị')."),
                                    Toast.LENGTH_LONG).show();
                            return true;
                        }
                        lastDeleteTapMs = 0L;
                    }
                    return false;
                });
                continue;
            }
            if (child instanceof ViewGroup) {
                scanDeleteButtons(activity, (ViewGroup) child, depth + 1);
            }
        }
    }

    private static void restoreOwnedVisibility(WeakHashMap<View, Integer> map) {
        synchronized (map) {
            for (java.util.Map.Entry<View, Integer> e : map.entrySet()) {
                View v = e.getKey();
                Integer prev = e.getValue();
                if (v != null && prev != null) {
                    try {
                        v.setVisibility(prev);
                    } catch (Throwable ignored) {
                    }
                }
            }
            map.clear();
        }
    }

    private static String safeResourceEntryName(Context ctx, int id) {
        if (ctx == null || id == View.NO_ID || id <= 0) return "";
        try {
            return ctx.getResources().getResourceEntryName(id);
        } catch (Throwable ignored) {
            return "";
        }
    }

    // ---- Viewer Max Brightness Boost (with exact restore) ----

    private static void applyViewerBrightness(Activity activity, boolean isViewer) {
        Window w = activity.getWindow();
        if (w == null) return;
        if (isViewer && PhotosSettings.isFeatureActive(PhotosPatchFeature.VIEWER_MAX_BRIGHTNESS)) {
            try {
                WindowManager.LayoutParams lp = w.getAttributes();
                if (lp == null) return;
                synchronized (OWNED_BRIGHTNESS_ORIG) {
                    if (!OWNED_BRIGHTNESS_ORIG.containsKey(w)) {
                        OWNED_BRIGHTNESS_ORIG.put(w, lp.screenBrightness);
                    }
                }
                float target = PhotosSettings.getViewerBrightnessPct() / 100f;
                if (Math.abs(lp.screenBrightness - target) > 0.01f) {
                    lp.screenBrightness = target;
                    w.setAttributes(lp);
                    PhotosHooks.recordHit("viewer_brightness_boost");
                }
            } catch (Throwable ignored) {
            }
        } else {
            restoreBrightnessIfOwned(w);
        }
    }

    private static void restoreBrightnessIfOwned(Window w) {
        if (w == null) return;
        Float orig;
        synchronized (OWNED_BRIGHTNESS_ORIG) {
            orig = OWNED_BRIGHTNESS_ORIG.remove(w);
        }
        if (orig == null) return;
        try {
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp != null) {
                lp.screenBrightness = orig;
                w.setAttributes(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Keep Screen On in Viewer (owned tracking) ----

    private static void applyKeepScreenOn(Activity activity, boolean isViewer) {
        Window w = activity.getWindow();
        if (w == null) return;
        boolean want = isViewer && PhotosSettings.isFeatureActive(PhotosPatchFeature.KEEP_SCREEN_ON_VIEWER);
        try {
            if (want) {
                int flags = w.getAttributes() != null ? w.getAttributes().flags : 0;
                if ((flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) == 0) {
                    synchronized (OWNED_KEEP_SCREEN_ON) {
                        OWNED_KEEP_SCREEN_ON.add(w);
                    }
                    w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    PhotosHooks.recordHit("keep_screen_on");
                }
            } else {
                boolean owned;
                synchronized (OWNED_KEEP_SCREEN_ON) {
                    owned = OWNED_KEEP_SCREEN_ON.remove(w);
                }
                if (owned) {
                    w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- OLED Night Comfort Dimmer (with Dusk-to-Dawn Schedule) ----

    private static boolean shouldApplyDimmerNow(boolean isViewer) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.OLED_NIGHT_DIMMER)) return false;
        if (PhotosSettings.isDimmerViewerOnly() && !isViewer) return false;
        if (PhotosSettings.getDimmerIntensityPct() <= 0) return false;
        if (!PhotosSettings.isDimmerAutoNight()) return true;
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return hour >= 20 || hour < 6;
    }

    private static int resolveDimmerColor() {
        int pct = PhotosSettings.getDimmerIntensityPct();
        int alpha = Math.max(0, Math.min(180, (int) Math.round(pct * 2.55)));
        return PhotosSettings.isDimmerWarm()
                ? Color.argb(alpha, 255, 138, 42)
                : Color.argb(alpha, 0, 0, 0);
    }

    public static void applyNightDimmer(Activity activity) {
        if (activity == null) return;
        applyNightDimmer(activity, isPhotoViewerActivity(activity));
    }

    private static void applyNightDimmer(Activity activity, boolean isViewer) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w != null) applyNightDimmerToDecor(activity, w.getDecorView(), isViewer);
    }

    public static void applyNightDimmerToDialog(Context ctx, Dialog dialog) {
        if (ctx == null || dialog == null) return;
        Window w = dialog.getWindow();
        if (w != null) applyNightDimmerToDecor(ctx, w.getDecorView(), false);
    }

    private static void applyNightDimmerToDecor(Context ctx, View decor, boolean isViewer) {
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(DIMMER_TAG);
        if (!shouldApplyDimmerNow(isViewer)) {
            if (existing != null) vg.removeView(existing);
            return;
        }
        if (existing == null) {
            existing = new View(ctx);
            existing.setTag(DIMMER_TAG);
            existing.setClickable(false);
            existing.setFocusable(false);
            existing.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            existing.setElevation(9500f);
            vg.addView(existing, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        existing.setBackgroundColor(resolveDimmerColor());
    }

    // ---- Double-Back Exit Guard (HomeActivity, Fragment/Dispatcher Back-Stack Safe) ----

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !isHomeActivity(activity)) return false;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.DOUBLE_BACK_EXIT)) return false;
        if (AuroraBackGuard.hasActiveBackHandlers(activity)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs <= DOUBLE_BACK_WINDOW_MS) {
            lastBackPressMs = 0L;
            return false;
        }
        lastBackPressMs = now;
        PhotosHooks.recordHit("double_back_exit");
        Toast.makeText(activity,
                PhotosI18n.t("Press Back again to exit Photos", "Nhấn Quay lại lần nữa để thoát Photos"),
                Toast.LENGTH_SHORT).show();
        return true;
    }

    private static void syncDoubleBackExit(Activity activity, boolean isViewer) {
        if (isViewer && Build.VERSION.SDK_INT >= 33
                && PhotosSettings.isFeatureActive(PhotosPatchFeature.DOUBLE_BACK_EXIT)
                && PhotosSettings.isDoubleBackViewerEnabled()) {
            registerApi33ViewerBackGuard(activity);
        } else {
            unregisterApi33DoubleBack(activity);
        }
    }

    private static void registerApi33ViewerBackGuard(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        synchronized (API33_DOUBLE_BACK) {
            if (API33_DOUBLE_BACK.containsKey(activity)) return;
        }
        Object cb = Api33ViewerBackGuard.register(activity, () -> {
            long now = SystemClock.elapsedRealtime();
            if (now - lastViewerBackPressMs <= DOUBLE_BACK_WINDOW_MS) {
                lastViewerBackPressMs = 0L;
                unregisterApi33DoubleBack(activity);
                activity.finish();
            } else {
                lastViewerBackPressMs = now;
                PhotosHooks.recordHit("viewer_double_back_guard");
                Toast.makeText(activity,
                        PhotosI18n.t("Press Back again to close viewer", "Nhấn Quay lại lần nữa để đóng trình xem"),
                        Toast.LENGTH_SHORT).show();
            }
        });
        if (cb != null) {
            synchronized (API33_DOUBLE_BACK) {
                API33_DOUBLE_BACK.put(activity, cb);
            }
        }
    }

    private static final class Api33ViewerBackGuard {
        static Object register(Activity activity, Runnable onBack) {
            try {
                android.window.OnBackInvokedCallback cb = onBack::run;
                activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                        android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
                return cb;
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    private static void unregisterApi33DoubleBack(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        Object proxy;
        synchronized (API33_DOUBLE_BACK) {
            proxy = API33_DOUBLE_BACK.remove(activity);
        }
        AuroraBackGuard.unregisterPredictiveBack(activity, proxy);
    }

    // ---- Automatic External Cache .nomedia Shield (owned by Storage & Cache Cleaner) ----

    public static void ensureNoMediaCacheShield(Context ctx) {
        if (ctx == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.CACHE_DIAGNOSTICS_CLEANER)) return;
        try {
            Path realRoot = resolveSafeRoot(ctx.getExternalCacheDir());
            if (realRoot != null) {
                Path marker = realRoot.resolve(".nomedia");
                if (!Files.exists(marker, LinkOption.NOFOLLOW_LINKS)) {
                    Files.createFile(marker);
                    PhotosHooks.recordHit("nomedia_cache_shield");
                }
            }
        } catch (Throwable ignored) {
        }
    }

    static android.graphics.Typeface resolveStoryTypeface(String mode) {
        if ("editorial_serif".equals(mode)) return android.graphics.Typeface.SERIF;
        if ("mono_tech".equals(mode)) return android.graphics.Typeface.MONOSPACE;
        if ("clean_sans".equals(mode)) return android.graphics.Typeface.SANS_SERIF;
        return android.graphics.Typeface.DEFAULT;
    }

    private static void applyAuroraDockStyle(Activity activity, boolean isHomeGrid) {
        if (!isHomeGrid) return;
        String style = PhotosSettings.getDockStyle();
        if ("stock".equals(style)) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        styleNavBarRecursive((ViewGroup) decor, style, activity.getResources().getDisplayMetrics());
    }

    private static void styleNavBarRecursive(ViewGroup group, String style, DisplayMetrics dm) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            String cls = child.getClass().getName();
            if (cls.contains("BottomNavigationView") || cls.contains("NavigationBarView")) {
                ViewGroup.LayoutParams lp = child.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                    int side = "pill".equals(style) ? Math.round(16f * dm.density) : 0;
                    int bot = "pill".equals(style) ? Math.round(10f * dm.density) : 0;
                    if (mlp.leftMargin != side || mlp.rightMargin != side || mlp.bottomMargin != bot) {
                        mlp.leftMargin = side;
                        mlp.rightMargin = side;
                        mlp.bottomMargin = bot;
                        child.setLayoutParams(mlp);
                    }
                }
                if ("pill".equals(style)) {
                    android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
                    bg.setCornerRadius(28f * dm.density);
                    bg.setColor(0xEE181A20);
                    bg.setStroke(Math.max(1, Math.round(dm.density)), 0x33FFFFFF);
                    child.setBackground(bg);
                    child.setElevation(8f * dm.density);
                } else if ("compact".equals(style)) {
                    child.setScaleY(0.88f);
                }
                if ("icon_only".equals(style) && child instanceof ViewGroup) {
                    hideNavLabelsRecursive((ViewGroup) child);
                }
                return;
            }
            if (child instanceof ViewGroup) {
                styleNavBarRecursive((ViewGroup) child, style, dm);
            }
        }
    }

    private static void hideNavLabelsRecursive(ViewGroup vg) {
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c == null) continue;
            String resName = safeResourceEntryName(c.getContext(), c.getId());
            CharSequence cd = c.getContentDescription();
            if (isProtectedGridZoomPillCandidate(resName, cd != null ? cd.toString() : null, c.getClass().getName())) {
                continue;
            }
            if (c instanceof android.widget.TextView) {
                CharSequence txt = ((android.widget.TextView) c).getText();
                if (isProtectedGridZoomPillCandidate(resName, txt != null ? txt.toString() : null, c.getClass().getName())) {
                    continue;
                }
                c.setVisibility(View.GONE);
            } else if (c instanceof ViewGroup) {
                hideNavLabelsRecursive((ViewGroup) c);
            }
        }
    }

    // ---- Draggable Floating X0R Quick-Access Pill (Zero Overlay Permission) ----

    static boolean isStockPhotosSettingsClass(String className) {
        if (className == null || className.isEmpty()) return false;
        if (className.endsWith("PhotosSettingsActivity")) return false;
        int lastDot = className.lastIndexOf('.');
        String simpleName = lastDot >= 0 ? className.substring(lastDot + 1) : className;
        return "SettingsActivity".equals(simpleName)
                || "SettingsActivityV2".equals(simpleName)
                || "PreferenceActivity".equals(simpleName);
    }

    static String buildSettingsEntrySubtitle(
            boolean vi,
            int activeCount,
            boolean paused,
            PhotosBackupHealthMonitor.CloudBackupCount cloud
    ) {
        if (!paused && cloud != null) {
            String compact = cloud.formatCompactCloudSummary(vi);
            if (!compact.isEmpty()) {
                return compact + " • " + activeCount + (vi ? " tính năng" : " active");
            }
        }
        return app.zaxor.aurora.AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, activeCount, paused);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        try {
            if (PhotosSettings.isHideInAppSettingsEntry()) {
                app.zaxor.aurora.AuroraExclusiveSettingsEntry.detachFromActivity(activity);
                return;
            }
            final boolean vi = PhotosI18n.isVietnamese();
            int activeCount = 0;
            for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
                if (PhotosSettings.isFeatureActive(f)) activeCount++;
            }
            final int active = activeCount;
            final boolean paused = PhotosSettings.isMasterPaused();
            final Runnable openHub = () -> PhotosAppLock.runWhenUnlocked(activity, () -> PhotosRuntime.openSettingsHub(activity));
            String initialSub = buildSettingsEntrySubtitle(
                    vi, active, paused, PhotosBackupHealthMonitor.getCachedCloudBackupCount());
            app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec spec =
                    new app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec(
                            "Photos X0R",
                            initialSub,
                            "STUDIO",
                            Color.parseColor("#4285F4"),
                            Color.parseColor("#34A853"),
                            paused,
                            openHub
                    );
            app.zaxor.aurora.AuroraExclusiveSettingsEntry.attachToSettingsActivity(activity, spec);
            if (!paused) {
                final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
                Thread t = new Thread(() -> {
                    try {
                        final PhotosBackupHealthMonitor.CloudBackupCount fresh =
                                PhotosBackupHealthMonitor.queryCloudBackedUpCounts(appCtx);
                        if (fresh == null || (!fresh.dbFound && fresh.totalBackedUp() == 0)) return;
                        final String updatedSub = buildSettingsEntrySubtitle(vi, active, false, fresh);
                        if (updatedSub.equals(initialSub)) return;
                        activity.runOnUiThread(() -> {
                            try {
                                if (activity.isFinishing() || activity.isDestroyed()) return;
                                if (PhotosSettings.isHideInAppSettingsEntry()) return;
                                app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec refreshed =
                                        new app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec(
                                                "Photos X0R",
                                                updatedSub,
                                                "STUDIO",
                                                Color.parseColor("#4285F4"),
                                                Color.parseColor("#34A853"),
                                                false,
                                                openHub
                                        );
                                app.zaxor.aurora.AuroraExclusiveSettingsEntry.attachToSettingsActivity(activity, refreshed);
                            } catch (Throwable ignored) {
                            }
                        });
                    } catch (Throwable ignored) {
                    }
                }, "PhotosX0R-SettingsCloudCount");
                t.setDaemon(true);
                t.start();
            }
        } catch (Throwable ignored) {
        }
    }

    private static final long HOME_CLOUD_AUTO_HIDE_MS = 4_000L;

    private static final class HomePullDownCloudCallback implements Window.Callback {
        final Window.Callback delegate;
        private final Activity activity;
        private final TextView badge;
        private final float topZonePx;
        private final float triggerDeltaPx;
        private final float slideOffsetPx;
        private final Runnable autoHideRunnable;
        private boolean tracking;
        private boolean triggeredThisGesture;
        private float startX;
        private float startY;
        private long lastTriggerMs;

        HomePullDownCloudCallback(
                Activity activity,
                TextView badge,
                Window.Callback delegate,
                float topZonePx,
                float triggerDeltaPx,
                float slideOffsetPx
        ) {
            this.activity = activity;
            this.badge = badge;
            this.delegate = delegate;
            this.topZonePx = topZonePx;
            this.triggerDeltaPx = triggerDeltaPx;
            this.slideOffsetPx = slideOffsetPx;
            this.autoHideRunnable = () -> hideBadge();
        }

        private void showAndRefresh() {
            long now = SystemClock.uptimeMillis();
            if (now - lastTriggerMs < 400L) return;
            lastTriggerMs = now;
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (PhotosSettings.isMasterPaused() || !PhotosSettings.isHomeCloudCounterEnabled()) return;

            final boolean vi = PhotosI18n.isVietnamese();
            PhotosBackupHealthMonitor.CloudBackupCount cached = PhotosBackupHealthMonitor.getCachedCloudBackupCount();
            String initial = (cached != null && (cached.dbFound || cached.totalBackedUp() > 0))
                    ? cached.formatSavedCountsOnly(vi)
                    : (vi ? "\u2601\uFE0F Đang kiểm tra ảnh & video đã lưu…" : "\u2601\uFE0F Checking saved photos & videos…");
            displayBadge(initial);

            final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
            Thread t = new Thread(() -> {
                try {
                    final PhotosBackupHealthMonitor.CloudBackupCount fresh =
                            PhotosBackupHealthMonitor.queryCloudBackedUpCounts(appCtx);
                    if (fresh == null || (!fresh.dbFound && fresh.totalBackedUp() == 0)) return;
                    final String text = fresh.formatSavedCountsOnly(vi);
                    if (text.isEmpty()) return;
                    activity.runOnUiThread(() -> {
                        try {
                            if (activity.isFinishing() || activity.isDestroyed()) return;
                            if (!PhotosSettings.isHomeCloudCounterEnabled() || PhotosSettings.isMasterPaused()) return;
                            displayBadge(text);
                        } catch (Throwable ignored) {
                        }
                    });
                } catch (Throwable ignored) {
                }
            }, "PhotosX0R-PullDownCloud");
            t.setDaemon(true);
            t.start();
        }

        private void displayBadge(String text) {
            badge.removeCallbacks(autoHideRunnable);
            badge.setText(text);
            badge.bringToFront();
            if (badge.getVisibility() != View.VISIBLE) {
                badge.setAlpha(0f);
                badge.setTranslationY(-slideOffsetPx);
                badge.setVisibility(View.VISIBLE);
            }
            badge.animate().cancel();
            badge.animate().alpha(1f).translationY(0f).setDuration(200L).start();
            badge.postDelayed(autoHideRunnable, HOME_CLOUD_AUTO_HIDE_MS);
        }

        void hideBadge() {
            badge.removeCallbacks(autoHideRunnable);
            if (badge.getVisibility() != View.VISIBLE) return;
            badge.animate().cancel();
            badge.animate()
                    .alpha(0f)
                    .translationY(-slideOffsetPx)
                    .setDuration(200L)
                    .withEndAction(() -> badge.setVisibility(View.GONE))
                    .start();
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            if (ev != null && PhotosSettings.isHomeCloudCounterEnabled() && !PhotosSettings.isMasterPaused()) {
                int action = ev.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    float y = ev.getRawY();
                    tracking = y <= topZonePx;
                    triggeredThisGesture = false;
                    startX = ev.getRawX();
                    startY = y;
                } else if (action == MotionEvent.ACTION_MOVE && tracking && !triggeredThisGesture) {
                    float dy = ev.getRawY() - startY;
                    float dx = Math.abs(ev.getRawX() - startX);
                    if (dy >= triggerDeltaPx && dy > dx * 1.15f) {
                        triggeredThisGesture = true;
                        showAndRefresh();
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    tracking = false;
                    triggeredThisGesture = false;
                }
            }
            return delegate.dispatchTouchEvent(ev);
        }

        @Override public boolean dispatchKeyEvent(KeyEvent event) { return delegate.dispatchKeyEvent(event); }
        @Override public boolean dispatchKeyShortcutEvent(KeyEvent event) { return delegate.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return delegate.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return delegate.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) { return delegate.dispatchPopulateAccessibilityEvent(event); }
        @Override public View onCreatePanelView(int featureId) { return delegate.onCreatePanelView(featureId); }
        @Override public boolean onCreatePanelMenu(int featureId, Menu menu) { return delegate.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, Menu menu) { return delegate.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, Menu menu) { return delegate.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, MenuItem item) { return delegate.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) { delegate.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { delegate.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, Menu menu) { delegate.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return delegate.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return delegate.onWindowStartingActionMode(callback); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return delegate.onWindowStartingActionMode(callback, type); }
        @Override public void onActionModeStarted(ActionMode mode) { delegate.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { delegate.onActionModeFinished(mode); }
        @Override public void onProvideKeyboardShortcuts(java.util.List<android.view.KeyboardShortcutGroup> data, Menu menu, int deviceId) {
            delegate.onProvideKeyboardShortcuts(data, menu, deviceId);
        }
        @Override public void onPointerCaptureChanged(boolean hasCapture) {
            if (Build.VERSION.SDK_INT >= 26) {
                delegate.onPointerCaptureChanged(hasCapture);
            }
        }
    }

    private static void detachHomePullDownCallback(Activity activity) {
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            Window.Callback cur = w.getCallback();
            if (cur instanceof HomePullDownCloudCallback) {
                ((HomePullDownCloudCallback) cur).hideBadge();
                w.setCallback(((HomePullDownCloudCallback) cur).delegate);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyHomeCloudCounterPill(final Activity activity, final ViewGroup vg, boolean show) {
        try {
            View existing = vg.findViewWithTag(HOME_CLOUD_BADGE_TAG);
            if (!show || PhotosSettings.isMasterPaused() || !PhotosSettings.isHomeCloudCounterEnabled()) {
                detachHomePullDownCallback(activity);
                if (existing != null) vg.removeView(existing);
                return;
            }
            final boolean vi = PhotosI18n.isVietnamese();
            final TextView badge;
            DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            int statusBarH = 0;
            int resId = activity.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) statusBarH = activity.getResources().getDimensionPixelSize(resId);

            if (existing instanceof TextView) {
                badge = (TextView) existing;
            } else {
                if (existing != null) vg.removeView(existing);
                boolean dark = (activity.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
                badge = new TextView(activity);
                badge.setTag(HOME_CLOUD_BADGE_TAG);
                badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                badge.setTypeface(Typeface.DEFAULT_BOLD);
                badge.setSingleLine(true);
                badge.setGravity(Gravity.CENTER);
                badge.setTextColor(dark ? Color.parseColor("#FFF1F5F9") : Color.parseColor("#FF0F172A"));
                int padH = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 14f, dm));
                int padV = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 6f, dm));
                badge.setPadding(padH, padV, padH, padV);

                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.RECTANGLE);
                bg.setCornerRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 999f, dm));
                bg.setColor(dark ? Color.parseColor("#E6111827") : Color.parseColor("#F0F8FAFC"));
                bg.setStroke(
                        Math.max(1, Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1f, dm))),
                        dark ? Color.parseColor("#9960A5FA") : Color.parseColor("#772563EB")
                );
                badge.setBackground(bg);
                badge.setElevation(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 6f, dm));
                badge.setVisibility(View.GONE);

                badge.setOnClickListener(v -> PhotosBackupHealthMonitor.openHealthDashboard(activity));
                badge.setOnLongClickListener(v -> {
                    PhotosSettings.setHomeCloudCounterEnabled(false);
                    detachHomePullDownCallback(activity);
                    vg.removeView(badge);
                    Toast.makeText(
                            activity,
                            vi ? "Đã tắt cử chỉ kéo xuống xem ảnh/video đã lưu"
                                    : "Disabled pull-down saved photos/videos indicator",
                            Toast.LENGTH_SHORT
                    ).show();
                    return true;
                });

                int topOffset = statusBarH + Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 54f, dm));
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.CENTER_HORIZONTAL
                );
                lp.topMargin = topOffset;
                vg.addView(badge, lp);
            }

            Window w = activity.getWindow();
            if (w != null) {
                Window.Callback cur = w.getCallback();
                if (cur != null && !(cur instanceof HomePullDownCloudCallback)) {
                    float topZonePx = dm.heightPixels * 0.65f;
                    float triggerDeltaPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 44f, dm);
                    float slideOffsetPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16f, dm);
                    w.setCallback(new HomePullDownCloudCallback(
                            activity, badge, cur, topZonePx, triggerDeltaPx, slideOffsetPx));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyFloatingPill(Activity activity, boolean isHome) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(PILL_TAG);

        String clsName = activity.getClass().getName();
        boolean isStockSettings = isStockPhotosSettingsClass(clsName);
        if (isStockSettings) {
            if (existing != null) vg.removeView(existing);
            applyHomeCloudCounterPill(activity, vg, false);
            attachExclusiveSettingsEntry(activity);
            return;
        }
        app.zaxor.aurora.AuroraExclusiveSettingsEntry.detachFromActivity(activity);
        applyHomeCloudCounterPill(activity, vg, isHome);
        boolean want = isHome && PhotosSettings.isFeatureActive(PhotosPatchFeature.FLOATING_SETTINGS_PILL);
        if (!want) {
            if (existing != null) vg.removeView(existing);
            return;
        }
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int pillW = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 52f, dm));
        int pillH = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 48f, dm));
        int margin = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12f, dm));
        int minTop = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 72f, dm));
        int bottomInset = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 120f, dm));

        if (existing != null) {
            int curW = existing.getWidth() > 0 ? existing.getWidth() : pillW;
            int curH = existing.getHeight() > 0 ? existing.getHeight() : pillH;
            int maxXExisting = Math.max(margin, dm.widthPixels - curW - margin);
            int maxYExisting = Math.max(minTop, dm.heightPixels - curH - minTop);
            existing.setX(clamp((int) existing.getX(), margin, maxXExisting));
            existing.setY(clamp((int) existing.getY(), minTop, maxYExisting));
            return;
        }

        TextView pill = new TextView(activity);
        pill.setTag(PILL_TAG);
        pill.setText("Hub");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setMinWidth(pillW);
        pill.setMinHeight(pillH);
        int hPad = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12f, dm));
        int vPad = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8f, dm));
        pill.setPadding(hPad, vPad, hPad, vPad);
        pill.setClickable(true);
        pill.setFocusable(true);
        pill.setContentDescription(PhotosI18n.t("Open Photos Aurora Settings", "Mở cài đặt Photos Aurora"));
        AuroraComponents.setButtonRole(pill);
        pill.setElevation(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 10f, dm));

        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#E61A56DB"), Color.parseColor("#E6156B38")}
        );
        bg.setCornerRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24f, dm));
        bg.setStroke(Math.max(1, Math.round(dm.density)), Color.parseColor("#99FFFFFF"));
        pill.setBackground(bg);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int maxX = Math.max(margin, dm.widthPixels - pillW - margin);
        int maxY = Math.max(minTop, dm.heightPixels - pillH - bottomInset);
        int initX = clamp(PhotosSettings.getPillX(maxX), margin, maxX);
        int initY = clamp(PhotosSettings.getPillY(maxY - Math.round(40f * dm.density)), minTop, maxY);
        pill.setX(initX);
        pill.setY(initY);

        pill.setOnClickListener(v -> {
            PhotosHooks.recordHit("floating_pill_tap");
            PhotosAppLock.runWhenUnlocked(activity, () -> PhotosRuntime.openSettingsHub(activity));
        });

        final int touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
        final float[] dragState = new float[5];
        pill.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragState[0] = ev.getRawX();
                    dragState[1] = ev.getRawY();
                    dragState[2] = v.getX();
                    dragState[3] = v.getY();
                    dragState[4] = 0f;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = ev.getRawX() - dragState[0];
                    float dy = ev.getRawY() - dragState[1];
                    if (Math.hypot(dx, dy) > touchSlop) {
                        dragState[4] = 1f;
                    }
                    int curMaxX = Math.max(margin, vg.getWidth() - v.getWidth() - margin);
                    int curMaxY = Math.max(minTop, vg.getHeight() - v.getHeight() - minTop);
                    v.setX(clamp((int) (dragState[2] + dx), margin, curMaxX));
                    v.setY(clamp((int) (dragState[3] + dy), minTop, curMaxY));
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (ev.getActionMasked() == MotionEvent.ACTION_UP && dragState[4] < 0.5f) {
                        v.performClick();
                    } else {
                        int curMaxX2 = Math.max(margin, vg.getWidth() - v.getWidth() - margin);
                        int snappedX = (v.getX() + v.getWidth() / 2f) < (vg.getWidth() / 2f) ? margin : curMaxX2;
                        v.animate().x(snappedX).setDuration(180L).start();
                        PhotosSettings.setPillPosition(snappedX, (int) v.getY());
                    }
                    return true;
                default:
                    return false;
            }
        });

        vg.addView(pill, lp);
        PhotosHooks.recordHit("floating_settings_pill");
    }

    // ---- NIO Symlink-Safe Cache Cleaner (NOFOLLOW_LINKS + Canonical Root Containment + Max Depth) ----

    private static final int MAX_CACHE_DEPTH = 16;

    public static long measureCacheBytes(Context ctx) {
        if (ctx == null) return 0L;
        long total = 0L;
        total += measureRootSafe(ctx.getCacheDir());
        total += measureRootSafe(ctx.getExternalCacheDir());
        return total;
    }

    public static long clearCacheSafe(Context ctx) {
        if (ctx == null) return 0L;
        long before = measureCacheBytes(ctx);
        clearRootSafe(ctx.getCacheDir());
        clearRootSafe(ctx.getExternalCacheDir());
        ensureNoMediaCacheShield(ctx);
        long after = measureCacheBytes(ctx);
        PhotosHooks.recordHit("cache_clean");
        return Math.max(0L, before - after);
    }

    private static Path resolveSafeRoot(File dir) {
        if (dir == null) return null;
        try {
            Path p = dir.toPath();
            BasicFileAttributes rootAttrs = Files.readAttributes(
                    p, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (rootAttrs.isSymbolicLink() || !rootAttrs.isDirectory()) return null;
            return p.toRealPath(LinkOption.NOFOLLOW_LINKS);
        } catch (Throwable failClosed) {
            return null;
        }
    }

    private static long measureRootSafe(File dir) {
        Path realRoot = resolveSafeRoot(dir);
        if (realRoot == null) return 0L;
        return dirSizeSafe(realRoot, realRoot, 0);
    }

    private static void clearRootSafe(File dir) {
        Path realRoot = resolveSafeRoot(dir);
        if (realRoot == null) return;
        deleteChildrenSafe(realRoot, realRoot, 0);
    }

    private static long dirSizeSafe(Path realRoot, Path dir, int depth) {
        if (depth > MAX_CACHE_DEPTH) return 0L;
        long sum = 0L;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path child : stream) {
                try {
                    BasicFileAttributes attrs = Files.readAttributes(
                            child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                    if (attrs.isSymbolicLink()) continue;
                    Path realChild = child.toRealPath(LinkOption.NOFOLLOW_LINKS);
                    if (!realChild.startsWith(realRoot)) continue;
                    if (attrs.isDirectory()) {
                        sum += dirSizeSafe(realRoot, realChild, depth + 1);
                    } else if (attrs.isRegularFile()) {
                        sum += attrs.size();
                    }
                } catch (Throwable failClosed) {
                }
            }
        } catch (Throwable failClosed) {
            return sum;
        }
        return sum;
    }

    private static void deleteChildrenSafe(Path realRoot, Path dir, int depth) {
        if (depth > MAX_CACHE_DEPTH) return;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path child : stream) {
                try {
                    BasicFileAttributes attrs = Files.readAttributes(
                            child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                    if (attrs.isSymbolicLink()) continue;
                    Path realChild = child.toRealPath(LinkOption.NOFOLLOW_LINKS);
                    if (!realChild.startsWith(realRoot) || realChild.equals(realRoot)) continue;
                    if (attrs.isDirectory()) {
                        deleteChildrenSafe(realRoot, realChild, depth + 1);
                    }
                    Files.deleteIfExists(realChild);
                } catch (Throwable failClosed) {
                }
            }
        } catch (Throwable failClosed) {
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
