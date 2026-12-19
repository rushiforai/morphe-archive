/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoRuntime.java

package app.zaxor.extension.duolingo;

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

public final class DuolingoRuntime {

    private static final String SETTINGS_URI = "zaxor-duolingo://settings";
    private static final String SHORTCUT_ID = "zaxor_duolingo_settings";
    private static final String TAG_PILL = "zaxor_dl_floating_pill";
    private static final String TAG_DIMMER = "zaxor_dl_bedtime_dimmer";
    private static final String TAG_PANIC = "zaxor_dl_panic_veil";

    private static final List<String> DECLUTTER_MARKERS = Arrays.asList(
            "super duolingo", "try super", "duolingo max", "family plan", "sponsored", "advertisement");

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

    private DuolingoRuntime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        DuolingoSettings.init(app);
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
                DuolingoAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
                DuolingoAppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                String cls = activity.getClass().getName();
                if (cls.contains("Settings") && !cls.contains("DuolingoSettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
                }
                if (!(activity instanceof DuolingoSettingsActivity)) {
                    AuroraBackExitGuard.sync(activity, DuolingoHooks::shouldInterceptBackPress, "Duolingo");
                    DuolingoStudyStudio.applyScriptMagnifierToActivity(activity);
                    DuolingoStudyStudio.syncPomodoroHud(activity);
                }
                if (cls.contains("HomeActivity")) {
                    syncFloatingPill(activity);
                    scheduleDeclutter(activity);
                } else if (DuolingoStudyStudio.isStudySessionActivityClass(cls) || cls.contains("SessionEnd")) {
                    scheduleSessionErgonomics(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                unregisterFlipGuard(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                DuolingoAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !DuolingoSettings.isActive(DuolingoPatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 2000L) return false;
        lastBackPressMs = now;
        Toast.makeText(activity,
                DuolingoSettings.isVietnamese() ? "Bấm Quay lại lần nữa để thoát Duolingo" : "Press Back again to exit Duolingo",
                Toast.LENGTH_SHORT).show();
        return true;
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof DuolingoSettingsActivity) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            app.zaxor.aurora.AuroraWindowPrivacy.privacy(window, DuolingoSettings.isActive(DuolingoPatchFeature.RECENTS_PRIVACY_VEIL));
            app.zaxor.aurora.AuroraWindowPrivacy.lock(window, DuolingoAppLock.isLocked());
            if (DuolingoSettings.isActive(DuolingoPatchFeature.KEEP_SCREEN_AWAKE)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            boolean isDark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            if ((DuolingoSettings.isActive(DuolingoPatchFeature.OLED_BLACK)
                    || DuolingoSettings.isActive(DuolingoPatchFeature.NIGHT_STUDY_OLED_SYNC)) && isDark) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
                View decor = window.getDecorView();
                if (decor != null) {
                    applyAmoledDarkSurfacePass(decor);
                }
            }
            if (DuolingoSettings.isActive(DuolingoPatchFeature.REFRESH_120HZ)) {
                requestHighestRefreshRate(activity, window);
            }
            AuroraBackExitGuard.sync(activity, DuolingoHooks::shouldInterceptBackPress, "Duolingo");
            DuolingoStudyStudio.applyScriptMagnifierToActivity(activity);
            DuolingoStudyStudio.syncPomodoroHud(activity);
            syncBedtimeDimmer(activity);
            syncFloatingPill(activity);
        } catch (Throwable ignored) {}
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
        if (!DuolingoSettings.isActive(DuolingoPatchFeature.BEDTIME_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (DuolingoSettings.getDimmerAlpha() * 255) / 100;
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
        if (!DuolingoSettings.isFloatingPillEnabled() || !DuolingoSettings.isApplied(DuolingoPatchFeature.SETTINGS_HUB)) {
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
        bg.setColor(0xFF58CC02);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> DuolingoSettingsDialog.show(activity));
        pill.setOnLongClickListener(v -> {
            DuolingoStudyStudio.show(activity);
            return true;
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(88 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!DuolingoSettings.isApplied(DuolingoPatchFeature.SETTINGS_HUB)) return;
        try {
            boolean vi = DuolingoSettings.isVietnamese();
            int active = 0;
            for (DuolingoPatchFeature f : DuolingoPatchFeature.values()) {
                if (DuolingoSettings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "Duolingo X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, DuolingoSettings.isSafeMode()),
                            "X0R",
                            0xFF58CC02,
                            0xFF1CB0F6,
                            DuolingoSettings.isSafeMode(),
                            () -> DuolingoSettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static void scheduleDeclutter(final Activity activity) {
        boolean anyDeclutter = DuolingoSettings.isActive(DuolingoPatchFeature.SILENCE_POST_LESSON_ADS)
                || DuolingoSettings.isActive(DuolingoPatchFeature.HIDE_SUPER_MAX_PROMOS)
                || DuolingoSettings.isActive(DuolingoPatchFeature.PANGLE_AD_BLOCKER)
                || DuolingoSettings.isActive(DuolingoPatchFeature.POST_LESSON_NAG_HIDER)
                || DuolingoSettings.isActive(DuolingoPatchFeature.HIDE_FAMILY_PLAN_BANNERS)
                || DuolingoSettings.isActive(DuolingoPatchFeature.REMOVE_LEAGUES)
                || DuolingoSettings.isActive(DuolingoPatchFeature.FOCUS_ZEN_STUDY_MODE)
                || DuolingoSettings.isActive(DuolingoPatchFeature.HIDE_VIDEO_CALL_QUESTS)
                || DuolingoSettings.isActive(DuolingoPatchFeature.REMOVE_VIDEO_CALL_PATH_NODES);
        if (!anyDeclutter || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> scanAndHideCards(decor), 900L);
    }

    private static void scheduleSessionErgonomics(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        boolean needProgress = DuolingoSettings.isActive(DuolingoPatchFeature.DISABLE_RIVE_PROGRESS_BAR);
        boolean needInstantBtns = DuolingoSettings.isActive(DuolingoPatchFeature.INSTANT_LESSON_END_BUTTONS);
        boolean needSkipEnd = DuolingoSettings.isActive(DuolingoPatchFeature.SKIP_SESSION_END_SCREENS);
        if (!needProgress && !needInstantBtns && !needSkipEnd) return;
        View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> applySessionErgonomicsPass(decor, needProgress, needInstantBtns, needSkipEnd), 350L);
    }

    private static void applySessionErgonomicsPass(View v, boolean disableRive, boolean instantBtns, boolean skipEnd) {
        if (v == null) return;
        String clsName = v.getClass().getName();
        if (disableRive && clsName.endsWith("LessonProgressBarView") && v instanceof ViewGroup) {
            ViewGroup pb = (ViewGroup) v;
            for (int i = 0; i < pb.getChildCount(); i++) {
                View child = pb.getChildAt(i);
                String cn = child.getClass().getName();
                if (cn.contains("Rive") || cn.contains("DuoComposeView")) {
                    child.setVisibility(View.GONE);
                } else if (cn.contains("LessonProgressBarAndroidView")) {
                    child.setVisibility(View.VISIBLE);
                }
            }
        }
        if (instantBtns && v.getVisibility() == View.VISIBLE
                && (v instanceof android.widget.Button || clsName.contains("JuicyButton"))) {
            if (!v.isEnabled()) v.setEnabled(true);
            if (!v.isClickable()) v.setClickable(true);
            if (v.getAlpha() < 1.0f) v.setAlpha(1.0f);
        }
        if (skipEnd && v instanceof TextView && v.isClickable() && v.isEnabled() && v.getVisibility() == View.VISIBLE) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) {
                String txt = cs.toString().trim().toLowerCase(Locale.ROOT);
                if (txt.equals("continue") || txt.equals("tiếp tục")
                        || txt.equals("no thanks") || txt.equals("không, cảm ơn")
                        || txt.equals("skip") || txt.equals("bỏ qua")) {
                    v.performClick();
                    return;
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applySessionErgonomicsPass(vg.getChildAt(i), disableRive, instantBtns, skipEnd);
            }
        }
    }

    private static void scanAndHideCards(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null && shouldFilterText(cs.toString())) {
                View target = v;
                if (v.getParent() instanceof ViewGroup) {
                    ViewGroup parent = (ViewGroup) v.getParent();
                    // Never hide root/content/large layout containers (prevents blanking HomeActivity #296).
                    if (parent.getId() != android.R.id.content
                            && parent.getChildCount() <= 6
                            && !parent.getClass().getName().contains("DecorView")) {
                        target = parent;
                    }
                }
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
        if ((DuolingoSettings.isActive(DuolingoPatchFeature.REMOVE_LEAGUES)
                || DuolingoSettings.isActive(DuolingoPatchFeature.FOCUS_ZEN_STUDY_MODE))
                && (lower.contains("leaderboard") || lower.contains("diamond league")
                || lower.contains("demotion zone") || lower.contains("promotion zone")
                || lower.contains("bảng xếp hạng"))) {
            return true;
        }
        if ((DuolingoSettings.isActive(DuolingoPatchFeature.HIDE_VIDEO_CALL_QUESTS)
                || DuolingoSettings.isActive(DuolingoPatchFeature.REMOVE_VIDEO_CALL_PATH_NODES)
                || DuolingoSettings.isActive(DuolingoPatchFeature.REMOVE_VIDEO_CALLS))
                && (lower.contains("video call") || lower.contains("call lily") || lower.contains("gọi video"))) {
            return true;
        }
        return false;
    }

    private static void applyAmoledDarkSurfacePass(View v) {
        if (v == null) return;
        try {
            if (v.getBackground() instanceof ColorDrawable) {
                int c = ((ColorDrawable) v.getBackground()).getColor();
                // Remap Duolingo dark slate backgrounds (#131F24, #141F23, #1B2B34, #202F36) to pure AMOLED black
                if (c == 0xFF131F24 || c == 0xFF141F23 || c == 0xFF1B2B34 || c == 0xFF202F36) {
                    v.setBackgroundColor(Color.BLACK);
                }
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    applyAmoledDarkSurfacePass(vg.getChildAt(i));
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void registerFlipGuard(final Activity activity) {
        if (!DuolingoSettings.isActive(DuolingoPatchFeature.FLIP_TO_HIDE_PANIC)) return;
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
                    .setShortLabel("Duolingo X0R")
                    .setLongLabel(DuolingoSettings.isVietnamese() ? "Cài đặt Duolingo X0R" : "Duolingo X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(i)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }
}
