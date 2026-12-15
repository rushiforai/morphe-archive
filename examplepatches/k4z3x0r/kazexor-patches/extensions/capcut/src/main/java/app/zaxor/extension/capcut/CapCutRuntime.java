/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutRuntime.java
// Java / Android API 26+ / Lifecycle runtime, 9:16 Safe-Zone Grid, OLED/120Hz/KeepAwake & Exclusive Settings Entry

package app.zaxor.extension.capcut;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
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

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.Collections;

import app.zaxor.aurora.AuroraExclusiveSettingsEntry;

public final class CapCutRuntime {

    private static final String SETTINGS_URI = "zaxor-capcut://settings";
    private static final String SHORTCUT_ID = "zaxor_capcut_settings";
    private static final String TAG_PILL = "zaxor_cc_floating_pill";
    private static final String TAG_DIMMER = "zaxor_cc_night_dimmer";
    private static final String TAG_SAFE_ZONE = "zaxor_cc_safe_zone_grid";
    private static final String TAG_PANIC = "zaxor_cc_panic_curtain";

    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile long sessionStartMs = 0L;
    private static volatile long lastFocusToastMs = 0L;
    private static volatile long lastBackPressMs = 0L;
    private static volatile SensorEventListener flipListener;
    private static volatile long faceDownSinceMs = 0L;

    private CapCutRuntime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        CapCutSettings.init(app);
        sessionStartMs = SystemClock.elapsedRealtime();
        installShortcut(app);
        if (CapCutSettings.isActive(CapCutPatchFeature.STORAGE_CACHE_CLEANER)) {
            cleanTempCacheAsync(app);
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                currentActivity = new WeakReference<>(activity);
                if (CapCutHooks.shouldSkipSplashAd()
                        && activity.getClass().getName().contains("HotStartSplashAdActivity")) {
                    activity.finish();
                    return;
                }
                applyPolicies(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                CapCutAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
                CapCutAppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                checkFocusReminder(activity);
                String cls = activity.getClass().getName();
                if ((cls.contains("SettingActivity") || cls.contains("SettingsActivity"))
                        && !cls.contains("CapCutSettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
                }
                if (cls.endsWith(".MainActivity") || cls.contains("CommonEditorMainActivity")) {
                    syncFloatingPill(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                unregisterFlipGuard(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                CapCutAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static Activity getCurrentActivity() {
        return currentActivity.get();
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof CapCutSettingsActivity) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            if (CapCutSettings.isActive(CapCutPatchFeature.RECENTS_CAPTURE_SHIELD) || CapCutAppLock.isLocked()) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }

            if (CapCutSettings.isActive(CapCutPatchFeature.KEEP_AWAKE_EXPORT)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }

            if (CapCutSettings.isActive(CapCutPatchFeature.OLED_STUDIO)) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
            }

            if (CapCutSettings.isActive(CapCutPatchFeature.REFRESH_120HZ)) {
                requestHighestRefreshRate(activity, window);
            }

            if (CapCutSettings.isActive(CapCutPatchFeature.AUDIO_VOLUME_CEILING)) {
                enforceVolumeCeiling(activity);
            }

            syncNightDimmer(activity);
            syncSafeZoneOverlay(activity);
            syncFloatingPill(activity);
        } catch (Throwable ignored) {}
    }

    private static void requestHighestRefreshRate(Activity activity, Window window) {
        try {
            Display display = Build.VERSION.SDK_INT >= 30
                    ? activity.getDisplay()
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode best = null;
            for (Display.Mode m : display.getSupportedModes()) {
                if (best == null || m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            if (best != null) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.preferredDisplayModeId = best.getModeId();
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    private static void enforceVolumeCeiling(Activity activity) {
        try {
            AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int cap = Math.max(1, (max * CapCutSettings.getVolumeCeilingPercent()) / 100);
            if (am.getStreamVolume(AudioManager.STREAM_MUSIC) > cap) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, cap, 0);
            }
        } catch (Throwable ignored) {}
    }

    private static void syncNightDimmer(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DIMMER);
        if (!CapCutSettings.isActive(CapCutPatchFeature.NIGHT_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (CapCutSettings.getDimmerAlpha() * 255) / 100;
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

    private static void syncSafeZoneOverlay(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_SAFE_ZONE);
        boolean inEditor = activity.getClass().getName().contains("Editor");
        if (!inEditor || !CapCutSettings.isActive(CapCutPatchFeature.SAFE_ZONE_OVERLAY)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;
        SafeZoneGridView grid = new SafeZoneGridView(activity);
        grid.setTag(TAG_SAFE_ZONE);
        grid.setClickable(false);
        grid.setFocusable(false);
        root.addView(grid, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static final class SafeZoneGridView extends View {
        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint safePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SafeZoneGridView(Context ctx) {
            super(ctx);
            linePaint.setColor(0x55FFFFFF);
            linePaint.setStrokeWidth(1.5f);
            safePaint.setColor(0x6600E5FF);
            safePaint.setStyle(Paint.Style.STROKE);
            safePaint.setStrokeWidth(2f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;
            // Rule-of-thirds lines
            canvas.drawLine(w / 3f, 0f, w / 3f, h, linePaint);
            canvas.drawLine(2f * w / 3f, 0f, 2f * w / 3f, h, linePaint);
            canvas.drawLine(0f, h / 3f, w, h / 3f, linePaint);
            canvas.drawLine(0f, 2f * h / 3f, w, 2f * h / 3f, linePaint);
            // TikTok / Reels 9:16 safe-zone frame
            canvas.drawRect(w * 0.08f, h * 0.14f, w * 0.84f, h * 0.78f, safePaint);
        }
    }

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_PILL);
        if (!CapCutSettings.isFloatingPillEnabled() || !CapCutSettings.isApplied(CapCutPatchFeature.SETTINGS_HUB)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;
        TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        int padH = Math.round(10 * activity.getResources().getDisplayMetrics().density);
        int padV = Math.round(5 * activity.getResources().getDisplayMetrics().density);
        pill.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC00C2FF);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> CapCutSettingsDialog.show(activity));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(84 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!CapCutSettings.isApplied(CapCutPatchFeature.SETTINGS_HUB)) return;
        try {
            boolean vi = CapCutSettings.isVietnamese();
            int active = 0;
            for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
                if (CapCutSettings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "CapCut X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, CapCutSettings.isSafeMode()),
                            "X0R",
                            0xFF00C2FF,
                            0xFF7C3AED,
                            CapCutSettings.isSafeMode(),
                            () -> CapCutSettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static void checkFocusReminder(Activity activity) {
        if (!CapCutSettings.isActive(CapCutPatchFeature.FOCUS_TIMER)) return;
        long now = SystemClock.elapsedRealtime();
        long limitMs = CapCutSettings.getFocusMinutes() * 60_000L;
        if ((now - sessionStartMs) >= limitMs && (now - lastFocusToastMs) >= 300_000L) {
            lastFocusToastMs = now;
            boolean vi = CapCutSettings.isVietnamese();
            Toast.makeText(activity,
                    vi ? "🎬 Bạn đã dựng video liên tục hơn " + CapCutSettings.getFocusMinutes() + " phút — nghỉ mắt chút nhé!"
                            : "🎬 You've been editing for " + CapCutSettings.getFocusMinutes() + " min — take a short eye break!",
                    Toast.LENGTH_LONG).show();
        }
    }

    private static void registerFlipGuard(final Activity activity) {
        if (!CapCutSettings.isActive(CapCutPatchFeature.FLIP_TO_HIDE_CURTAIN)) return;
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
                        if (now - faceDownSinceMs >= 250L) {
                            showPanicVeil(activity);
                        }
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

    public static long cleanTempCache(Context ctx) {
        if (ctx == null) return 0L;
        long freed = 0L;
        File cacheDir = ctx.getCacheDir();
        if (cacheDir != null && cacheDir.isDirectory()) {
            File[] kids = cacheDir.listFiles();
            if (kids != null) {
                for (File f : kids) {
                    String name = f.getName().toLowerCase(java.util.Locale.ROOT);
                    if (name.contains("draft") || name.contains("project") || name.contains("db")) continue;
                    freed += deleteSafe(f);
                }
            }
        }
        return freed;
    }

    private static void cleanTempCacheAsync(final Context ctx) {
        new Thread(() -> cleanTempCache(ctx), "zaxor-cc-cache").start();
    }

    private static long deleteSafe(File target) {
        if (target == null || !target.exists()) return 0L;
        long bytes = 0L;
        if (target.isDirectory()) {
            File[] children = target.listFiles();
            if (children != null) {
                for (File c : children) bytes += deleteSafe(c);
            }
        } else {
            bytes = target.length();
        }
        //noinspection ResultOfMethodCallIgnored
        target.delete();
        return bytes;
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
                    .setShortLabel("CapCut X0R")
                    .setLongLabel(CapCutSettings.isVietnamese() ? "Cài đặt CapCut X0R" : "CapCut X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(i)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }
}
