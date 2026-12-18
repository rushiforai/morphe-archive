/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/filemanager/src/main/java/app/zaxor/extension/filemanager/FileManagerRuntime.java

package app.zaxor.extension.filemanager;

import android.app.Activity;
import android.app.Application;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;

import app.zaxor.aurora.AuroraExclusiveSettingsEntry;
import app.zaxor.aurora.AuroraMotion;

public final class FileManagerRuntime {

    public static final String SHORTCUT_ID = "kazexor_filemanager_settings";
    public static final String DEEP_LINK_URI = "zaxor-filemanager://settings";
    private static final String TAG_PILL = "kazexor_fm_x0r_pill";
    private static final String TAG_DIMMER = "kazexor_fm_night_dimmer";
    private static final int TAG_WATCHER_KEY = 0x5A58464D;

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private FileManagerRuntime() {}

    public static void init(Application app) {
        if (app == null || !INSTALLED.compareAndSet(false, true)) return;
        FileManagerSettings.init(app);
        AuroraExclusiveSettingsEntry.ensureLauncherShortcut(
                app,
                SHORTCUT_ID,
                "File Manager X0R",
                "Organizer Mode & Aurora Hub",
                DEEP_LINK_URI,
                FileManagerSettingsActivity.class.getName()
        );
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}
            @Override public void onActivityStarted(Activity activity) {}

            @Override
            public void onActivityResumed(Activity activity) {
                if (activity == null) return;
                applyWindowTweaks(activity);
                syncFloatingPill(activity);
                installSettingsEntryWatcher(activity);
            }

            @Override public void onActivityPaused(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static void applyWindowTweaks(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (FileManagerSettings.isFeatureActive(FileManagerPatchFeature.RECENTS_PRIVACY_VEIL)) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } else {
                w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
            if (FileManagerSettings.isFeatureActive(FileManagerPatchFeature.KEEP_SCREEN_AWAKE)) {
                w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            if (Build.VERSION.SDK_INT >= 28
                    && FileManagerSettings.isFeatureActive(FileManagerPatchFeature.REFRESH_120HZ)) {
                Display d = activity.getWindowManager().getDefaultDisplay();
                if (d != null) {
                    Display.Mode best = null;
                    for (Display.Mode m : d.getSupportedModes()) {
                        if (best == null || m.getRefreshRate() > best.getRefreshRate()) best = m;
                    }
                    if (best != null) {
                        WindowManager.LayoutParams lp = w.getAttributes();
                        lp.preferredDisplayModeId = best.getModeId();
                        w.setAttributes(lp);
                    }
                }
            }
            syncNightDimmer(activity);
        } catch (Throwable ignored) {}
    }

    private static void syncNightDimmer(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DIMMER);
        boolean active = FileManagerSettings.isFeatureActive(FileManagerPatchFeature.NIGHT_DIMMER);
        if (!active) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing == null) {
            View veil = new View(activity);
            veil.setTag(TAG_DIMMER);
            veil.setBackgroundColor(0x40050814);
            veil.setClickable(false);
            veil.setFocusable(false);
            root.addView(veil, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
    }

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null || activity instanceof FileManagerSettingsActivity) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_PILL);
        if (!FileManagerSettings.isFloatingPillEnabled() || FileManagerSettings.isMasterPaused()) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;
        float dp = activity.getResources().getDisplayMetrics().density;
        TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(11.5f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setPadding(Math.round(12 * dp), Math.round(7 * dp), Math.round(12 * dp), Math.round(7 * dp));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xE66366F1);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> FileManagerSettingsDialog.show(activity));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.END | Gravity.CENTER_VERTICAL);
        lp.rightMargin = Math.round(10 * dp);
        root.addView(pill, lp);
    }

    private static void installSettingsEntryWatcher(final Activity activity) {
        if (activity == null || activity instanceof FileManagerSettingsActivity) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null || Boolean.TRUE.equals(decor.getTag(TAG_WATCHER_KEY))) return;
        decor.setTag(TAG_WATCHER_KEY, Boolean.TRUE);
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        Runnable inject = () -> {
            Activity a = ref.get();
            if (a == null || a.isFinishing() || a.isDestroyed()) return;
            if (AuroraExclusiveSettingsEntry.isLikelySettingsScreen(a, "settings", "preferences")) {
                String sub = AuroraExclusiveSettingsEntry.formatLiveSubtitle(
                        FileManagerSettings.isVietnamese(),
                        FileManagerSettings.getActiveCount(),
                        FileManagerSettings.isMasterPaused());
                AuroraExclusiveSettingsEntry.EntrySpec spec = new AuroraExclusiveSettingsEntry.EntrySpec(
                        "File Manager X0R",
                        sub,
                        "ORGANIZER",
                        0xFF6366F1,
                        0xFF10B981,
                        FileManagerSettings.isMasterPaused(),
                        () -> FileManagerSettingsDialog.show(a)
                );
                AuroraExclusiveSettingsEntry.attachToSettingsActivity(a, spec);
            } else {
                AuroraExclusiveSettingsEntry.detachFromActivity(a);
            }
        };
        MAIN.postDelayed(inject, 350L);
        MAIN.postDelayed(inject, 1100L);
    }
}
