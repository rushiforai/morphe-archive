/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookRuntime.java
// Java / Android API 26+ / Lifecycle runtime, feed declutter, OLED/dimmer/120Hz & exclusive settings entry

package app.zaxor.extension.facebook;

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

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraExclusiveSettingsEntry;

public final class FacebookRuntime {

    private static final String SETTINGS_URI = "zaxor-facebook://settings";
    private static final String SHORTCUT_ID = "zaxor_facebook_settings";
    private static final String TAG_PILL = "zaxor_fb_floating_pill";
    private static final String TAG_DIMMER = "zaxor_fb_bedtime_dimmer";
    private static final String TAG_PANIC = "zaxor_fb_panic_veil";

    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile long sessionStartMs = 0L;
    private static volatile long lastDoomscrollToastMs = 0L;
    private static volatile long lastBackPressMs = 0L;
    private static volatile SensorEventListener flipListener;
    private static volatile long faceDownSinceMs = 0L;

    private static final List<String> SPONSORED_MARKERS = Arrays.asList(
            "sponsored", "được tài trợ", "paid partnership", "quan hệ đối tác trả phí"
    );
    private static final List<String> META_AI_MARKERS = Arrays.asList(
            "ask meta ai", "hỏi meta ai", "meta ai"
    );
    private static final List<String> PYMK_MARKERS = Arrays.asList(
            "people you may know", "những người bạn có thể biết"
    );

    private FacebookRuntime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        FacebookSettings.init(app);
        sessionStartMs = SystemClock.elapsedRealtime();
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
                FacebookAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
                FacebookAppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                checkDoomscrollReminder(activity);
                String cls = activity.getClass().getName();
                if (cls.contains("SettingsActivity") && !cls.contains("FacebookSettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
                }
                if (cls.contains("FbMainTabActivity")) {
                    syncFloatingPill(activity);
                    scheduleFeedDeclutter(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                unregisterFlipGuard(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                FacebookAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static Activity getCurrentActivity() {
        return currentActivity.get();
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !FacebookSettings.isActive(FacebookPatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 2000L) return false;
        lastBackPressMs = now;
        boolean vi = FacebookSettings.isVietnamese();
        Toast.makeText(activity,
                vi ? "Bấm Quay lại lần nữa để thoát Facebook" : "Press Back again to exit Facebook",
                Toast.LENGTH_SHORT).show();
        return true;
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof FacebookSettingsActivity) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            if (FacebookSettings.isActive(FacebookPatchFeature.RECENTS_PRIVACY_VEIL) || FacebookAppLock.isLocked()) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }

            if (FacebookSettings.isActive(FacebookPatchFeature.KEEP_SCREEN_AWAKE)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }

            boolean isDark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            if (FacebookSettings.isActive(FacebookPatchFeature.OLED_BLACK) && isDark) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
            }

            if (FacebookSettings.isActive(FacebookPatchFeature.REFRESH_120HZ)) {
                requestHighestRefreshRate(activity, window);
            }

            if (FacebookSettings.isActive(FacebookPatchFeature.VIDEO_AUDIO_GUARD)) {
                enforceVolumeCeiling(activity);
            }

            syncBedtimeDimmer(activity);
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
            int cap = Math.max(1, (max * FacebookSettings.getVolumeCeilingPercent()) / 100);
            if (am.getStreamVolume(AudioManager.STREAM_MUSIC) > cap) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, cap, 0);
            }
        } catch (Throwable ignored) {}
    }

    private static void syncBedtimeDimmer(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DIMMER);
        if (!FacebookSettings.isActive(FacebookPatchFeature.BEDTIME_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (FacebookSettings.getDimmerAlpha() * 255) / 100;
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
        if (!FacebookSettings.isFloatingPillEnabled() || !FacebookSettings.isApplied(FacebookPatchFeature.SETTINGS_HUB)) {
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
        bg.setColor(0xCC1877F2);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> FacebookSettingsDialog.show(activity));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(88 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!FacebookSettings.isApplied(FacebookPatchFeature.SETTINGS_HUB)) return;
        try {
            boolean vi = FacebookSettings.isVietnamese();
            int active = 0;
            for (FacebookPatchFeature f : FacebookPatchFeature.values()) {
                if (FacebookSettings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "Facebook X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, FacebookSettings.isSafeMode()),
                            "X0R",
                            0xFF1877F2,
                            0xFF06B6D4,
                            FacebookSettings.isSafeMode(),
                            () -> FacebookSettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static void scheduleFeedDeclutter(final Activity activity) {
        boolean anyFeedFilter = FacebookSettings.isActive(FacebookPatchFeature.SPONSORED_FILTER)
                || FacebookSettings.isActive(FacebookPatchFeature.META_AI_PURGE)
                || FacebookSettings.isActive(FacebookPatchFeature.PYMK_HIDER)
                || FacebookSettings.isActive(FacebookPatchFeature.REELS_STORIES_HIDER)
                || FacebookSettings.isActive(FacebookPatchFeature.KEYWORD_FILTER);
        if (!anyFeedFilter || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> scanAndHideFeedCards(decor), 900L);
    }

    private static void scanAndHideFeedCards(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null && shouldFilterFeedText(cs.toString())) {
                View target = v.getParent() instanceof View ? (View) v.getParent() : v;
                target.setVisibility(View.GONE);
                return;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                scanAndHideFeedCards(vg.getChildAt(i));
            }
        }
    }

    public static boolean shouldFilterFeedText(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.toLowerCase(Locale.ROOT);
        if (FacebookSettings.isActive(FacebookPatchFeature.SPONSORED_FILTER)) {
            for (String m : SPONSORED_MARKERS) {
                if (lower.equals(m) || lower.contains(m)) return true;
            }
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.META_AI_PURGE)) {
            for (String m : META_AI_MARKERS) {
                if (lower.contains(m)) return true;
            }
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.PYMK_HIDER)) {
            for (String m : PYMK_MARKERS) {
                if (lower.contains(m)) return true;
            }
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.KEYWORD_FILTER)) {
            String csv = FacebookSettings.getMutedKeywords();
            if (!csv.isEmpty()) {
                for (String token : csv.split(",")) {
                    String kw = token.trim().toLowerCase(Locale.ROOT);
                    if (kw.length() >= 2 && lower.contains(kw)) return true;
                }
            }
        }
        return false;
    }

    private static void checkDoomscrollReminder(Activity activity) {
        if (!FacebookSettings.isActive(FacebookPatchFeature.DOOMSCROLL_GUARD)) return;
        long now = SystemClock.elapsedRealtime();
        long limitMs = FacebookSettings.getDoomscrollMinutes() * 60_000L;
        if ((now - sessionStartMs) >= limitMs && (now - lastDoomscrollToastMs) >= 300_000L) {
            lastDoomscrollToastMs = now;
            boolean vi = FacebookSettings.isVietnamese();
            Toast.makeText(activity,
                    vi ? "⏳ Bạn đã lướt Facebook hơn " + FacebookSettings.getDoomscrollMinutes() + " phút — nghỉ mắt chút nhé!"
                            : "⏳ You've browsed Facebook for " + FacebookSettings.getDoomscrollMinutes() + " min — time for a quick break!",
                    Toast.LENGTH_LONG).show();
        }
    }

    private static void registerFlipGuard(final Activity activity) {
        if (!FacebookSettings.isActive(FacebookPatchFeature.FLIP_TO_HIDE_PANIC)) return;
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

    private static void installShortcut(Context ctx) {
        if (Build.VERSION.SDK_INT < 25) return;
        try {
            ShortcutManager sm = ctx.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(SETTINGS_URI));
            i.setPackage(ctx.getPackageName());
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ShortcutInfo info = new ShortcutInfo.Builder(ctx, SHORTCUT_ID)
                    .setShortLabel("Facebook X0R")
                    .setLongLabel(FacebookSettings.isVietnamese() ? "Cài đặt Facebook X0R" : "Facebook X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(i)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }
}
