/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosWindowController.java
// Java / Android API 26+ / AMOLED, Viewer Max Brightness, Keep Screen On, 120Hz, OLED Dimmer, Double-Back Exit, Floating X0R Pill & Cache Cleaner

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.audiofx.LoudnessEnhancer;
import android.net.ConnectivityManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Calendar;
import java.util.Collections;

import app.zaxor.aurora.AuroraComponents;
import java.util.Set;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class PhotosWindowController {

    private static final String DIMMER_TAG = "zaxor_photos_night_dimmer";
    private static final String PILL_TAG = "zaxor_photos_floating_pill";
    private static final String EXIF_HUD_TAG = "zaxor_photos_exif_hud";
    private static final long DOUBLE_BACK_WINDOW_MS = 2_000L;

    private static final Set<Window> OWNED_KEEP_SCREEN_ON = Collections.newSetFromMap(new WeakHashMap<>());
    private static final WeakHashMap<Window, Float> OWNED_BRIGHTNESS_ORIG = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Integer> OWNED_ORIENTATION_ORIG = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Float> OWNED_FONT_SCALE_ORIG = new WeakHashMap<>();
    private static final Set<View> OWNED_MONOCHROME_VIEWS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final WeakHashMap<Activity, Object> API33_DOUBLE_BACK = new WeakHashMap<>();
    private static volatile long lastBackPressMs;
    private static volatile long lastViewerBackPressMs;
    private static volatile long gallerySessionStartMs;
    private static volatile boolean sessionTimerNotified;
    private static volatile boolean meteredReminderShown;
    private static volatile LoudnessEnhancer activeLoudnessEnhancer;
    private static volatile Paint monochromePaint;

    private PhotosWindowController() {
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        PhotosSettings.init(activity);
        PhotosAppLock.applyRecentsShield(activity);

        boolean isSettings = activity instanceof PhotosSettingsActivity;
        boolean isViewer = isPhotoViewerActivity(activity);
        boolean isHome = isHomeActivity(activity);

        if (!isSettings) {
            applyAmoledWindow(activity);
            applyHighRefreshRate(activity);
            applyViewerBrightness(activity, isViewer);
            applyKeepScreenOn(activity, isViewer);
            applyMonochromeViewing(activity);
            applyViewerOrientationLock(activity, isViewer);
            applyCustomFontScale(activity);
            applyExifHudBadge(activity, isViewer);
            syncVideoLoudnessNormalizer(isViewer);
            applyFloatingPill(activity, isHome);
            applyFloatingTabBarStyle(activity, isHome);
            syncDoubleBackExit(activity, isHome, isViewer);
            checkViewingSessionTimer(activity);
            PhotosSessionGuard.checkEyeRestReminder(activity);
            if (isHome) {
                checkMeteredNetworkReminder(activity);
            }
            PhotosWaveVController.applyToActivity(activity, isHome, isViewer);
        }
        applyNightDimmer(activity);
    }

    public static void onActivityPaused(Activity activity) {
        if (activity == null) return;
        restoreBrightnessIfOwned(activity.getWindow());
        if (isPhotoViewerActivity(activity)) {
            releaseVideoLoudnessNormalizer();
        }
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        PhotosWaveVController.onActivityDestroyed(activity);
        unregisterApi33DoubleBack(activity);
        synchronized (OWNED_ORIENTATION_ORIG) {
            OWNED_ORIENTATION_ORIG.remove(activity);
        }
        synchronized (OWNED_FONT_SCALE_ORIG) {
            OWNED_FONT_SCALE_ORIG.remove(activity);
        }
        Window w = activity.getWindow();
        if (w != null) {
            View decor = w.getDecorView();
            if (decor != null) {
                synchronized (OWNED_MONOCHROME_VIEWS) {
                    OWNED_MONOCHROME_VIEWS.remove(decor);
                }
            }
            synchronized (OWNED_KEEP_SCREEN_ON) {
                OWNED_KEEP_SCREEN_ON.remove(w);
            }
            synchronized (OWNED_BRIGHTNESS_ORIG) {
                OWNED_BRIGHTNESS_ORIG.remove(w);
            }
        }
    }

    // ---- Wave R: Grayscale Monochrome Viewing Mode (GPU ColorMatrixColorFilter) ----

    private static void applyMonochromeViewing(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (decor == null) return;
        boolean want = PhotosSettings.isFeatureActive(PhotosPatchFeature.MONOCHROME_VIEWING_MODE);
        try {
            if (want) {
                Paint p = monochromePaint;
                if (p == null) {
                    p = new Paint();
                    ColorMatrix cm = new ColorMatrix();
                    cm.setSaturation(0f);
                    p.setColorFilter(new ColorMatrixColorFilter(cm));
                    monochromePaint = p;
                }
                decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
                synchronized (OWNED_MONOCHROME_VIEWS) {
                    OWNED_MONOCHROME_VIEWS.add(decor);
                }
                PhotosHooks.recordHit("monochrome_viewing_mode");
            } else {
                boolean owned;
                synchronized (OWNED_MONOCHROME_VIEWS) {
                    owned = OWNED_MONOCHROME_VIEWS.remove(decor);
                }
                if (owned) {
                    decor.setLayerType(View.LAYER_TYPE_NONE, null);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Wave R: Viewer Orientation Lock ----

    private static void applyViewerOrientationLock(Activity activity, boolean isViewer) {
        boolean active = isViewer && PhotosSettings.isFeatureActive(PhotosPatchFeature.VIEWER_ORIENTATION_LOCK);
        String mode = active ? PhotosSettings.getOrientationMode() : "auto";
        int target = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        if ("portrait".equals(mode)) target = ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT;
        else if ("landscape".equals(mode)) target = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
        else if ("sensor_landscape".equals(mode)) target = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
        else if (active) {
            int intMode = PhotosSettings.getViewerOrientationMode();
            if (intMode == 1) target = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
            else if (intMode == 2) target = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
            else if (intMode == 3) target = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
        }

        try {
            if (target != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
                synchronized (OWNED_ORIENTATION_ORIG) {
                    if (!OWNED_ORIENTATION_ORIG.containsKey(activity)) {
                        OWNED_ORIENTATION_ORIG.put(activity, activity.getRequestedOrientation());
                    }
                }
                if (activity.getRequestedOrientation() != target) {
                    activity.setRequestedOrientation(target);
                    PhotosHooks.recordHit("viewer_orientation_lock");
                }
            } else {
                Integer orig;
                synchronized (OWNED_ORIENTATION_ORIG) {
                    orig = OWNED_ORIENTATION_ORIG.remove(activity);
                }
                if (orig != null && activity.getRequestedOrientation() != orig) {
                    activity.setRequestedOrientation(orig);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Wave R: Custom UI Font Scale ----

    private static void applyCustomFontScale(Activity activity) {
        try {
            Resources res = activity.getResources();
            if (res == null) return;
            Configuration cfg = res.getConfiguration();
            DisplayMetrics dm = res.getDisplayMetrics();
            if (cfg == null || dm == null) return;
            boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.CUSTOM_UI_FONT_SCALE);
            int pct = PhotosSettings.getFontScalePct();
            if (active && pct != 100) {
                float target = pct / 100f;
                synchronized (OWNED_FONT_SCALE_ORIG) {
                    if (!OWNED_FONT_SCALE_ORIG.containsKey(activity)) {
                        OWNED_FONT_SCALE_ORIG.put(activity, cfg.fontScale);
                    }
                }
                if (Math.abs(cfg.fontScale - target) > 0.01f) {
                    cfg.fontScale = target;
                    dm.scaledDensity = dm.density * target;
                    res.updateConfiguration(cfg, dm);
                    PhotosHooks.recordHit("custom_ui_font_scale");
                }
            } else {
                Float orig;
                synchronized (OWNED_FONT_SCALE_ORIG) {
                    orig = OWNED_FONT_SCALE_ORIG.remove(activity);
                }
                if (orig != null && Math.abs(cfg.fontScale - orig) > 0.01f) {
                    cfg.fontScale = orig;
                    dm.scaledDensity = dm.density * orig;
                    res.updateConfiguration(cfg, dm);
                }
            }
        } catch (Throwable ignored) {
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

    // ---- AMOLED Window ----

    private static void applyAmoledWindow(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        boolean darkMode = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        if (!darkMode) return;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.AMOLED_DARK_THEME)) return;
        try {
            w.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            w.setStatusBarColor(Color.BLACK);
            w.setNavigationBarColor(Color.BLACK);
            PhotosHooks.recordHit("amoled_window");
        } catch (Throwable ignored) {
        }
    }

    // ---- High Refresh Rate (60/90/120/144Hz highest supported mode) ----

    private static void applyHighRefreshRate(Activity activity) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.HIGH_REFRESH_RATE)) return;
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.THERMAL_BATTERY_GOVERNOR)
                && isThermallyOrBatteryConstrained(activity)) {
            PhotosHooks.recordHit("thermal_battery_governor");
            Window gw = activity.getWindow();
            if (gw != null) {
                try {
                    WindowManager.LayoutParams glp = gw.getAttributes();
                    if (glp != null && (glp.preferredDisplayModeId != 0 || glp.preferredRefreshRate != 0f)) {
                        glp.preferredDisplayModeId = 0;
                        glp.preferredRefreshRate = 0f;
                        gw.setAttributes(glp);
                    }
                } catch (Throwable ignored) {
                }
            }
            return;
        }
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            Display display = Build.VERSION.SDK_INT >= 30 ? activity.getDisplay() : activity.getWindowManager().getDefaultDisplay();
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
            if (lp != null && lp.preferredDisplayModeId != best.getModeId()) {
                lp.preferredDisplayModeId = best.getModeId();
                lp.preferredRefreshRate = best.getRefreshRate();
                w.setAttributes(lp);
                PhotosHooks.recordHit("high_refresh_rate");
            }
        } catch (Throwable ignored) {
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

    private static boolean shouldApplyDimmerNow() {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.OLED_NIGHT_DIMMER)) return false;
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
        Window w = activity.getWindow();
        if (w != null) applyNightDimmerToDecor(activity, w.getDecorView());
    }

    public static void applyNightDimmerToDialog(Context ctx, Dialog dialog) {
        if (ctx == null || dialog == null) return;
        Window w = dialog.getWindow();
        if (w != null) applyNightDimmerToDecor(ctx, w.getDecorView());
    }

    private static void applyNightDimmerToDecor(Context ctx, View decor) {
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(DIMMER_TAG);
        if (!shouldApplyDimmerNow()) {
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

    private static boolean hasInAppBackHandlers(Activity activity) {
        if (activity == null) return false;
        try {
            Method getFm = activity.getClass().getMethod("getSupportFragmentManager");
            Object fm = getFm.invoke(activity);
            if (fm != null) {
                Object cnt = fm.getClass().getMethod("getBackStackEntryCount").invoke(fm);
                if (cnt instanceof Integer && (Integer) cnt > 0) return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            Method getDisp = activity.getClass().getMethod("getOnBackPressedDispatcher");
            Object disp = getDisp.invoke(activity);
            if (disp != null) {
                Object has = disp.getClass().getMethod("hasEnabledCallbacks").invoke(disp);
                if (Boolean.TRUE.equals(has)) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !isHomeActivity(activity)) return false;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.DOUBLE_BACK_EXIT)) return false;
        if (hasInAppBackHandlers(activity)) return false;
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

    private static void syncDoubleBackExit(Activity activity, boolean isHome, boolean isViewer) {
        // Never register a blanket API 33+ PRIORITY_DEFAULT OnBackInvokedCallback on HomeActivity,
        // as it would shadow HomeActivity's Fragment/OnBackPressedDispatcher in-app navigation.
        if (isViewer && Build.VERSION.SDK_INT >= 33
                && PhotosSettings.isFeatureActive(PhotosPatchFeature.VIEWER_DOUBLE_BACK_GUARD)) {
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

    // ---- Wave P: Viewer Orientation Lock, EXIF HUD, Video Loudness, Session Timer, .nomedia & Thermal Governor ----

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

    private static void applyExifHudBadge(Activity activity, boolean isViewer) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(EXIF_HUD_TAG);
        boolean want = isViewer && PhotosSettings.isFeatureActive(PhotosPatchFeature.EXIF_HUD_INSPECTOR);
        if (!want) {
            if (existing != null) vg.removeView(existing);
            return;
        }
        int hz = 60;
        try {
            Display d = Build.VERSION.SDK_INT >= 30 ? activity.getDisplay() : activity.getWindowManager().getDefaultDisplay();
            if (d != null) hz = Math.round(d.getRefreshRate());
        } catch (Throwable ignored) {
        }
        String label = hz + "Hz · EXIF";
        if (existing instanceof TextView) {
            ((TextView) existing).setText(label);
            return;
        }
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        TextView hud = new TextView(activity);
        hud.setTag(EXIF_HUD_TAG);
        hud.setText(label);
        hud.setTextColor(0xFFFFFFFF);
        hud.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        hud.setTypeface(Typeface.DEFAULT_BOLD);
        hud.setGravity(Gravity.CENTER);
        hud.setMinHeight(Math.round(48f * dm.density));
        hud.setClickable(true);
        hud.setFocusable(true);
        hud.setContentDescription(label + " — " + PhotosI18n.t("Open Photos X0R Settings", "Mở cài đặt Photos X0R"));
        AuroraComponents.setButtonRole(hud);
        int hp = Math.round(12f * dm.density);
        int vp = Math.round(8f * dm.density);
        hud.setPadding(hp, vp, hp, vp);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC0D1117);
        bg.setCornerRadius(16f * dm.density);
        bg.setStroke(Math.max(1, Math.round(dm.density)), 0xB360A5FA);
        hud.setBackground(bg);
        hud.setElevation(8f * dm.density);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        lp.setMarginStart(Math.round(12f * dm.density));
        lp.topMargin = Math.round(44f * dm.density);
        hud.setOnClickListener(v -> PhotosRuntime.openSettingsHub(activity));
        vg.addView(hud, lp);
        PhotosHooks.recordHit("exif_hud_inspector");
    }

    private static void syncVideoLoudnessNormalizer(boolean isViewer) {
        if (!isViewer || !PhotosSettings.isFeatureActive(PhotosPatchFeature.VIDEO_LOUDNESS_NORMALIZER)) {
            releaseVideoLoudnessNormalizer();
            return;
        }
        int gainMb = PhotosSettings.getVideoLoudnessMb();
        if (gainMb <= 0) {
            releaseVideoLoudnessNormalizer();
            return;
        }
        try {
            if (activeLoudnessEnhancer == null) {
                activeLoudnessEnhancer = new LoudnessEnhancer(0);
            }
            activeLoudnessEnhancer.setTargetGain(gainMb);
            activeLoudnessEnhancer.setEnabled(true);
            PhotosHooks.recordHit("video_loudness_normalizer");
        } catch (Throwable ignored) {
            releaseVideoLoudnessNormalizer();
        }
    }

    private static void releaseVideoLoudnessNormalizer() {
        LoudnessEnhancer le = activeLoudnessEnhancer;
        activeLoudnessEnhancer = null;
        if (le != null) {
            try {
                le.setEnabled(false);
                le.release();
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean shouldTriggerViewingSessionBreak(long elapsedMs, int thresholdMinutes) {
        int clamped = Math.max(15, Math.min(180, thresholdMinutes));
        return elapsedMs >= clamped * 60_000L;
    }

    private static void checkViewingSessionTimer(Activity activity) {
        long now = SystemClock.elapsedRealtime();
        if (gallerySessionStartMs == 0L) {
            gallerySessionStartMs = now;
            sessionTimerNotified = false;
            return;
        }
        if (!sessionTimerNotified && PhotosSettings.isFeatureActive(PhotosPatchFeature.VIEWING_SESSION_TIMER)) {
            int mins = PhotosSettings.getSessionReminderMinutes();
            if (shouldTriggerViewingSessionBreak(now - gallerySessionStartMs, mins)) {
                sessionTimerNotified = true;
                PhotosHooks.recordHit("viewing_session_timer");
                Toast.makeText(activity,
                        PhotosI18n.t(
                                "You have been browsing Photos for " + mins + " min — take an eye break!",
                                "Bạn đã xem thư viện ảnh " + mins + " phút — nghỉ mắt một chút nhé!"),
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private static void checkMeteredNetworkReminder(Activity activity) {
        if (meteredReminderShown || !PhotosSettings.isFeatureActive(PhotosPatchFeature.METERED_BACKUP_REMINDER)) {
            return;
        }
        try {
            ConnectivityManager cm = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null && cm.isActiveNetworkMetered()) {
                meteredReminderShown = true;
                PhotosHooks.recordHit("metered_backup_reminder");
                Toast.makeText(activity,
                        PhotosI18n.t(
                                "Metered cellular network active — check backup settings to save mobile data.",
                                "Đang dùng mạng di động giới hạn dung lượng — kiểm tra cài đặt sao lưu để tiết kiệm data."),
                        Toast.LENGTH_LONG).show();
            }
        } catch (Throwable ignored) {
        }
    }

    public static void ensureNoMediaCacheShield(Context ctx) {
        if (ctx == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.NOMEDIA_FOLDER_SHIELD)) return;
        try {
            Path realRoot = resolveSafeRoot(ctx.getExternalCacheDir());
            if (realRoot != null) {
                Path marker = realRoot.resolve(".nomedia");
                if (!Files.exists(marker, LinkOption.NOFOLLOW_LINKS)) {
                    Files.createFile(marker);
                    PhotosHooks.recordHit("nomedia_folder_shield");
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void unregisterApi33DoubleBack(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        Object proxy;
        synchronized (API33_DOUBLE_BACK) {
            proxy = API33_DOUBLE_BACK.remove(activity);
        }
        if (proxy == null) return;
        try {
            Class<?> cbClass = Class.forName("android.window.OnBackInvokedCallback");
            Method getDispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher");
            Object dispatcher = getDispatcher.invoke(activity);
            if (dispatcher != null) {
                Method unreg = dispatcher.getClass().getMethod("unregisterOnBackInvokedCallback", cbClass);
                unreg.invoke(dispatcher, proxy);
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Draggable Floating X0R Quick-Access Pill (Zero Overlay Permission) ----

    private static void applyFloatingPill(Activity activity, boolean isHome) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(PILL_TAG);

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
        pill.setText("X0R");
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
        pill.setContentDescription(PhotosI18n.t("Open Photos X0R Settings", "Mở cài đặt Photos X0R"));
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
        final float[] dragState = new float[5]; // downX, downY, origX, origY, movedFlag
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
        long after = measureCacheBytes(ctx);
        PhotosHooks.recordHit("cache_clean");
        return Math.max(0L, before - after);
    }

    private static Path resolveSafeRoot(File dir) {
        if (dir == null) return null;
        try {
            Path p = dir.toPath();
            java.nio.file.attribute.BasicFileAttributes rootAttrs = Files.readAttributes(
                    p, java.nio.file.attribute.BasicFileAttributes.class, java.nio.file.LinkOption.NOFOLLOW_LINKS);
            if (rootAttrs.isSymbolicLink() || !rootAttrs.isDirectory()) return null;
            return p.toRealPath(java.nio.file.LinkOption.NOFOLLOW_LINKS);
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
        try (java.nio.file.DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path child : stream) {
                try {
                    java.nio.file.attribute.BasicFileAttributes attrs = Files.readAttributes(
                            child, java.nio.file.attribute.BasicFileAttributes.class, java.nio.file.LinkOption.NOFOLLOW_LINKS);
                    if (attrs.isSymbolicLink()) continue;
                    Path realChild = child.toRealPath(java.nio.file.LinkOption.NOFOLLOW_LINKS);
                    if (!realChild.startsWith(realRoot)) continue;
                    if (attrs.isDirectory()) {
                        sum += dirSizeSafe(realRoot, realChild, depth + 1);
                    } else if (attrs.isRegularFile()) {
                        sum += attrs.size();
                    }
                } catch (Throwable failClosed) {
                    // Fail closed on any unreadable or symlinked child.
                }
            }
        } catch (Throwable failClosed) {
            return sum;
        }
        return sum;
    }

    private static void deleteChildrenSafe(Path realRoot, Path dir, int depth) {
        if (depth > MAX_CACHE_DEPTH) return;
        try (java.nio.file.DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path child : stream) {
                try {
                    java.nio.file.attribute.BasicFileAttributes attrs = Files.readAttributes(
                            child, java.nio.file.attribute.BasicFileAttributes.class, java.nio.file.LinkOption.NOFOLLOW_LINKS);
                    if (attrs.isSymbolicLink()) continue;
                    Path realChild = child.toRealPath(java.nio.file.LinkOption.NOFOLLOW_LINKS);
                    if (!realChild.startsWith(realRoot) || realChild.equals(realRoot)) continue;
                    if (attrs.isDirectory()) {
                        deleteChildrenSafe(realRoot, realChild, depth + 1);
                    }
                    Files.deleteIfExists(realChild);
                } catch (Throwable failClosed) {
                    // Fail closed: skip any entry failing containment or NOFOLLOW verification.
                }
            }
        } catch (Throwable failClosed) {
            // Fail closed
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    // ---- Floating Tab Bar Style (Stock / Compact / Minimal) ----

    private static void applyFloatingTabBarStyle(Activity activity, boolean isHome) {
        if (!isHome) return;
        int styleCode = PhotosHooks.getFloatingTabBarStyleCode();
        if (styleCode <= 0) return;
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            View decor = w.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            decor.post(() -> styleBottomBarRecursive((ViewGroup) decor, styleCode, activity));
        } catch (Throwable ignored) {
        }
    }

    private static void styleBottomBarRecursive(ViewGroup root, int styleCode, Context ctx) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            String cls = child.getClass().getName();
            if (cls.contains("BottomNavigationView") || cls.contains("NavigationBarView")
                    || cls.contains("FloatingTabBar") || cls.contains("TabBar")) {
                float density = ctx.getResources().getDisplayMetrics().density;
                int targetPadV = styleCode == 2 ? (int) (2 * density) : (int) (6 * density);
                child.setPadding(child.getPaddingLeft(), targetPadV, child.getPaddingRight(), targetPadV);
                if (styleCode == 2) {
                    try {
                        Method setLabelVis = child.getClass().getMethod("setLabelVisibilityMode", int.class);
                        setLabelVis.invoke(child, 2); // LABEL_VISIBILITY_UNLABELED
                    } catch (Throwable ignored) {
                    }
                }
                return;
            }
            if (child instanceof ViewGroup) {
                styleBottomBarRecursive((ViewGroup) child, styleCode, ctx);
            }
        }
    }
}
