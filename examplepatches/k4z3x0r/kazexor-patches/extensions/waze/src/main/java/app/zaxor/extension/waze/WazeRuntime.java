/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/waze/src/main/java/app/zaxor/extension/waze/WazeRuntime.java

package app.zaxor.extension.waze;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraBackExitGuard;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;

public final class WazeRuntime {

    private static final String SETTINGS_URI = "zaxor-waze://settings";
    private static final String SHORTCUT_ID = "zaxor_waze_settings";
    private static final String TAG_PILL = "zaxor_wz_floating_pill";
    private static final String TAG_DIMMER = "zaxor_wz_bedtime_dimmer";
    private static final String TAG_PANIC = "zaxor_wz_panic_veil";

    private static final List<String> DECLUTTER_MARKERS = Arrays.asList(
            "sponsored", "promoted pin", "advertisement", "special offer");

    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile long lastBackPressMs = 0L;
    private static volatile SensorEventListener flipListener;
    private static volatile long faceDownSinceMs = 0L;

    private static final class Api30Display {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    private WazeRuntime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        WazeSettings.init(app);
        installShortcut(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                WazeAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
                WazeAppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                String cls = activity.getClass().getName();
                if (cls.contains("Settings") && !cls.contains("WazeSettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
                }
                if (!(activity instanceof WazeSettingsActivity)) {
                    AuroraBackExitGuard.sync(activity, WazeHooks::shouldInterceptBackPress, "Waze");
                    WazeWindshieldHudOverlay.evaluateDashboardThermalGuard(activity);
                }
                if (cls.contains("MainActivity")) {
                    syncFloatingPill(activity);
                    scheduleDeclutter(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                unregisterFlipGuard(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                WazeAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !WazeSettings.isActive(WazePatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 2000L) return false;
        lastBackPressMs = now;
        Toast.makeText(activity,
                WazeSettings.isVietnamese() ? "Bấm Quay lại lần nữa để thoát Waze" : "Press Back again to exit Waze",
                Toast.LENGTH_SHORT).show();
        return true;
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof WazeSettingsActivity) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            app.zaxor.aurora.AuroraWindowPrivacy.privacy(window, WazeSettings.isActive(WazePatchFeature.RECENTS_PRIVACY_VEIL));
            app.zaxor.aurora.AuroraWindowPrivacy.lock(window, WazeAppLock.isLocked());
            if (WazeSettings.isActive(WazePatchFeature.KEEP_SCREEN_AWAKE)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            boolean isDark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            boolean lowBattSaver = WazeSettings.isActive(WazePatchFeature.LOW_BATTERY_OLED_SAVER)
                    && isLowBatteryLevel(activity);
            if ((WazeSettings.isActive(WazePatchFeature.OLED_BLACK)
                    || WazeSettings.isActive(WazePatchFeature.HUD_NIGHT_BRIGHTNESS)
                    || lowBattSaver) && isDark) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
            }
            if (WazeSettings.isActive(WazePatchFeature.REFRESH_120HZ)
                    || WazeSettings.isActive(WazePatchFeature.SMOOTH_120HZ_MAP_PANNING)) {
                requestHighestRefreshRate(activity, window);
            }
            AuroraBackExitGuard.sync(activity, WazeHooks::shouldInterceptBackPress, "Waze");
            WazeWindshieldHudOverlay.evaluateDashboardThermalGuard(activity);
            syncBedtimeDimmer(activity);
            syncFloatingPill(activity);
        } catch (Throwable ignored) {}
    }

    private static boolean isLowBatteryLevel(Activity activity) {
        int pct = WazeWindshieldHudOverlay.readBatteryPercent(activity);
        return pct >= 0 && pct < 20;
    }

    @SuppressWarnings("deprecation")
    private static void requestHighestRefreshRate(Activity activity, Window window) {
        try {
            Display display = Build.VERSION.SDK_INT >= 30
                    ? Api30Display.getDisplay(activity)
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode best = null;
            for (Display.Mode m : display.getSupportedModes()) {
                if (best == null || m.getRefreshRate() > best.getRefreshRate()) best = m;
            }
            if (best != null) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.preferredDisplayModeId = best.getModeId();
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    private static void syncBedtimeDimmer(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DIMMER);
        if (!WazeSettings.isActive(WazePatchFeature.BEDTIME_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (WazeSettings.getDimmerAlpha() * 255) / 100;
        int tint = Color.argb(alpha, 255, 145, 55);
        if (existing == null) {
            View overlay = new View(activity);
            overlay.setTag(TAG_DIMMER);
            overlay.setClickable(false);
            overlay.setFocusable(false);
            overlay.setBackgroundColor(tint);
            root.addView(overlay, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            existing.setBackgroundColor(tint);
        }
    }

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_PILL);
        if (!WazeSettings.isFloatingPillEnabled() || !WazeSettings.isApplied(WazePatchFeature.SETTINGS_HUB)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) {
            WazeWindshieldHudOverlay.applyBurnInProtectionToView(existing, activity);
            return;
        }
        TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        int padH = Math.round(10 * activity.getResources().getDisplayMetrics().density);
        int padV = Math.round(5 * activity.getResources().getDisplayMetrics().density);
        pill.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF33CCFF);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> WazeSettingsDialog.show(activity));
        pill.setOnLongClickListener(v -> {
            WazeWindshieldHudOverlay.showHudProjector(activity);
            return true;
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(88 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
        WazeWindshieldHudOverlay.applyBurnInProtectionToView(pill, activity);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!WazeSettings.isApplied(WazePatchFeature.SETTINGS_HUB)) return;
        try {
            boolean vi = WazeSettings.isVietnamese();
            int active = 0;
            for (WazePatchFeature f : WazePatchFeature.values()) {
                if (WazeSettings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "Waze X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, WazeSettings.isSafeMode()),
                            "X0R",
                            0xFF33CCFF,
                            0xFF0099FF,
                            WazeSettings.isSafeMode(),
                            () -> WazeSettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static void scheduleDeclutter(final Activity activity) {
        boolean declutterEnabled = WazeSettings.isActive(WazePatchFeature.STOP_AD_PIN_HIDER)
                || WazeSettings.isActive(WazePatchFeature.HIDE_PARTNER_PROMO_POPUPS)
                || WazeSettings.isActive(WazePatchFeature.DRIVING_RATING_SILENCER)
                || WazeSettings.isActive(WazePatchFeature.HIDE_CALENDAR_PLAN_NAGS);
        if (!declutterEnabled || activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> scanAndHideCards(decor), 900L);
    }

    private static void scanAndHideCards(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null && shouldFilterText(cs.toString())) {
                View target = v.getParent() instanceof View ? (View) v.getParent() : v;
                target.setVisibility(View.GONE);
                return;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) scanAndHideCards(vg.getChildAt(i));
        }
    }

    public static boolean shouldFilterText(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.toLowerCase(Locale.ROOT);
        for (String m : DECLUTTER_MARKERS) {
            if (lower.equals(m) || lower.contains(m)) return true;
        }
        return false;
    }

    private static void registerFlipGuard(final Activity activity) {
        if (!WazeSettings.isActive(WazePatchFeature.FLIP_TO_HIDE_PANIC)) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            unregisterFlipGuard(activity);
            flipListener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    float z = event.values[2];
                    long now = SystemClock.elapsedRealtime();
                    if (z <= -7.5f) {
                        if (faceDownSinceMs == 0L) faceDownSinceMs = now;
                        if (now - faceDownSinceMs >= 250L) showPanicVeil(activity);
                    } else {
                        faceDownSinceMs = 0L;
                    }
                }
                @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            };
            sm.registerListener(flipListener, accel, SensorManager.SENSOR_DELAY_UI);
        } catch (Throwable ignored) {}
    }

    private static void unregisterFlipGuard(Activity activity) {
        if (flipListener == null || activity == null) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm != null) sm.unregisterListener(flipListener);
        } catch (Throwable ignored) {}
        flipListener = null;
        faceDownSinceMs = 0L;
    }

    private static void showPanicVeil(final Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        if (root.findViewWithTag(TAG_PANIC) != null) return;
        View veil = new View(activity);
        veil.setTag(TAG_PANIC);
        veil.setBackgroundColor(Color.BLACK);
        veil.setClickable(true);
        veil.setOnClickListener(v -> root.removeView(v));
        root.addView(veil, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static void installShortcut(Context ctx) {
        if (Build.VERSION.SDK_INT < 25) return;
        try {
            ShortcutManager sm = ctx.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(SETTINGS_URI));
            i.setPackage(ctx.getPackageName());
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ShortcutInfo info = new ShortcutInfo.Builder(ctx, SHORTCUT_ID)
                    .setShortLabel("Waze X0R")
                    .setLongLabel(WazeSettings.isVietnamese() ? "Cài đặt Waze X0R" : "Waze X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(i)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }
}
