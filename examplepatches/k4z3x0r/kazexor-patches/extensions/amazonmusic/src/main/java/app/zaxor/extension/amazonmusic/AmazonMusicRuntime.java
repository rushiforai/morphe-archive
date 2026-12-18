/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/amazonmusic/src/main/java/app/zaxor/extension/amazonmusic/AmazonMusicRuntime.java

package app.zaxor.extension.amazonmusic;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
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

public final class AmazonMusicRuntime {

    public static final String SHORTCUT_ID = "kazexor_amazonmusic_settings";
    public static final String DEEP_LINK_URI = "zaxor-amazonmusic://settings";
    private static final String TAG_PILL = "kazexor_am_x0r_pill";
    private static final String TAG_DIMMER = "kazexor_am_bedtime_dimmer";
    private static final int TAG_WATCHER_KEY = 0x5A58414D;

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile String lastSanitizedClip = null;

    private AmazonMusicRuntime() {}

    public static void init(Application app) {
        if (app == null || !INSTALLED.compareAndSet(false, true)) return;
        AmazonMusicSettings.init(app);
        installClipboardSanitizer(app);
        AuroraExclusiveSettingsEntry.ensureLauncherShortcut(
                app,
                SHORTCUT_ID,
                "Amazon Music X0R",
                "Amazon Music X0R Settings Hub",
                DEEP_LINK_URI,
                AmazonMusicSettingsActivity.class.getName()
        );
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

            @Override
            public void onActivityStarted(Activity activity) {}

            @Override
            public void onActivityResumed(Activity activity) {
                if (activity == null) return;
                applyWindowTweaks(activity);
                AmazonMusicAudioStudio.enforceVolumeCeiling(activity);
                AmazonMusicAudioStudio.applyDsp(0);
                if (activity instanceof AmazonMusicSettingsActivity) return;
                AuroraExclusiveSettingsEntry.ensureLauncherShortcut(
                        activity,
                        SHORTCUT_ID,
                        "Amazon Music X0R",
                        "Amazon Music X0R Settings Hub",
                        DEEP_LINK_URI,
                        AmazonMusicSettingsActivity.class.getName()
                );
                if (AuroraExclusiveSettingsEntry.consumeOpenHubIntent(activity)) {
                    MAIN.post(() -> AmazonMusicSettingsDialog.show(activity));
                }
                syncFloatingPill(activity);
                syncExclusiveSettingsEntry(activity);
                attachBedtimeDimmer(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {}

            @Override
            public void onActivityStopped(Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {}
        });
    }

    private static void installClipboardSanitizer(final Context appCtx) {
        try {
            final ClipboardManager cm = (ClipboardManager) appCtx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            cm.addPrimaryClipChangedListener(() -> {
                if (!AmazonMusicSettings.isActive(AmazonMusicPatchFeature.LINK_SANITIZER)) return;
                try {
                    if (!cm.hasPrimaryClip()) return;
                    ClipData clip = cm.getPrimaryClip();
                    if (clip == null || clip.getItemCount() == 0) return;
                    CharSequence cs = clip.getItemAt(0).getText();
                    if (cs == null) return;
                    String raw = cs.toString();
                    if (raw.equals(lastSanitizedClip) || !raw.contains("music.amazon.")) return;
                    String cleaned = AmazonMusicLinkSanitizer.sanitizeUrl(raw);
                    if (cleaned != null && !cleaned.equals(raw)) {
                        lastSanitizedClip = cleaned;
                        cm.setPrimaryClip(ClipData.newPlainText("Amazon Music Clean Link", cleaned));
                    }
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    private static void applyWindowTweaks(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        if (AmazonMusicSettings.isActive(AmazonMusicPatchFeature.KEEP_SCREEN_AWAKE)) {
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        if (AmazonMusicSettings.isActive(AmazonMusicPatchFeature.RECENTS_PRIVACY_VEIL)) {
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
        if (AmazonMusicSettings.isActive(AmazonMusicPatchFeature.OLED_BLACK)) {
            try {
                w.getDecorView().setBackgroundColor(Color.BLACK);
                w.setStatusBarColor(Color.BLACK);
                w.setNavigationBarColor(Color.BLACK);
            } catch (Throwable ignored) {}
        }
        if (AmazonMusicSettings.isActive(AmazonMusicPatchFeature.REFRESH_120HZ)) {
            try {
                Display d = Build.VERSION.SDK_INT >= 30
                        ? activity.getDisplay()
                        : activity.getWindowManager().getDefaultDisplay();
                if (d != null) {
                    Display.Mode best = null;
                    for (Display.Mode m : d.getSupportedModes()) {
                        if (best == null || m.getRefreshRate() > best.getRefreshRate()) best = m;
                    }
                    if (best != null && best.getRefreshRate() >= 90f) {
                        WindowManager.LayoutParams lp = w.getAttributes();
                        lp.preferredDisplayModeId = best.getModeId();
                        w.setAttributes(lp);
                    }
                }
            } catch (Throwable ignored) {}
        }
    }

    private static void attachBedtimeDimmer(Activity activity) {
        Window w = activity.getWindow();
        if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        View existing = decor.findViewWithTag(TAG_DIMMER);
        boolean active = AmazonMusicSettings.isActive(AmazonMusicPatchFeature.BEDTIME_DIMMER);
        if (!active) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        int alpha = Math.round(255f * (AmazonMusicSettings.getDimmerAlpha() / 100f));
        int color = Color.argb(alpha, 14, 9, 4);
        if (existing != null) {
            existing.setBackgroundColor(color);
            return;
        }
        View veil = new View(activity);
        veil.setTag(TAG_DIMMER);
        veil.setClickable(false);
        veil.setFocusable(false);
        veil.setBackgroundColor(color);
        decor.addView(veil, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static void syncExclusiveSettingsEntry(final Activity activity) {
        if (activity == null || activity instanceof AmazonMusicSettingsActivity) return;
        if (!AmazonMusicSettings.isApplied(AmazonMusicPatchFeature.SETTINGS_HUB)) return;
        try {
            evaluateExclusiveSettingsEntry(activity);
            installSettingsWatcher(activity);
            MAIN.postDelayed(() -> evaluateExclusiveSettingsEntry(activity), 450L);
            MAIN.postDelayed(() -> evaluateExclusiveSettingsEntry(activity), 1100L);
        } catch (Throwable ignored) {}
    }

    private static void evaluateExclusiveSettingsEntry(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (AuroraExclusiveSettingsEntry.isLikelySettingsScreen(activity, "settings", "preferences")) {
            int activeCount = 0;
            for (AmazonMusicPatchFeature f : AmazonMusicPatchFeature.values()) {
                if (AmazonMusicSettings.isActive(f)) activeCount++;
            }
            String sub = AuroraExclusiveSettingsEntry.formatLiveSubtitle(
                    AmazonMusicSettings.isVietnamese(),
                    activeCount,
                    AmazonMusicSettings.isSafeMode());
            AuroraExclusiveSettingsEntry.EntrySpec spec = new AuroraExclusiveSettingsEntry.EntrySpec(
                    "Amazon Music X0R",
                    sub,
                    "STUDIO",
                    0xFF00A8E1,
                    0xFF25D1DA,
                    AmazonMusicSettings.isSafeMode(),
                    () -> AmazonMusicSettingsDialog.show(activity)
            );
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(activity, spec);
        } else {
            AuroraExclusiveSettingsEntry.detachFromActivity(activity);
        }
    }

    private static void installSettingsWatcher(final Activity activity) {
        Window w = activity.getWindow();
        final View decor = w != null ? w.getDecorView() : null;
        if (decor == null || Boolean.TRUE.equals(decor.getTag(TAG_WATCHER_KEY))) return;
        decor.setTag(TAG_WATCHER_KEY, Boolean.TRUE);
        final long[] lastMs = new long[]{0L};
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            long now = SystemClock.uptimeMillis();
            if (now - lastMs[0] < 450L) return;
            lastMs[0] = now;
            Activity act = ref.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            evaluateExclusiveSettingsEntry(act);
        });
    }

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        View existing = decor.findViewWithTag(TAG_PILL);
        boolean want = AmazonMusicSettings.isApplied(AmazonMusicPatchFeature.SETTINGS_HUB)
                && AmazonMusicSettings.isFloatingPillEnabled();
        if (!want) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) return;
        float dp = activity.getResources().getDisplayMetrics().density;
        final TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(0xFFFFFFFF);
        pill.setTextSize(11f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC00A8E1);
        bg.setCornerRadius(18f * dp);
        bg.setStroke(Math.max(1, Math.round(dp)), 0x88FFFFFF);
        pill.setBackground(bg);
        int pw = Math.round(44 * dp);
        int ph = Math.round(28 * dp);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(pw, ph);
        lp.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        lp.rightMargin = Math.round(10 * dp);
        pill.setOnClickListener(v -> AmazonMusicSettingsDialog.show(activity));
        pill.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY, startX, startY;
            boolean moved;
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = e.getRawX(); downY = e.getRawY();
                        startX = v.getX(); startY = v.getY();
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = e.getRawX() - downX;
                        float dy = e.getRawY() - downY;
                        if (Math.abs(dx) > 6 || Math.abs(dy) > 6) moved = true;
                        if (moved) {
                            v.setX(startX + dx);
                            v.setY(startY + dy);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!moved) v.performClick();
                        return true;
                }
                return false;
            }
        });
        decor.addView(pill, lp);
    }

    public static void restartApp(Activity activity) {
        if (activity == null) return;
        try {
            Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
            if (launch == null) return;
            Intent restart = launch.getComponent() != null
                    ? Intent.makeRestartActivityTask(launch.getComponent())
                    : new Intent(launch).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            restart.setPackage(activity.getPackageName());
            activity.startActivity(restart);
            activity.finishAffinity();
            AuroraMotion.killProcessCleanly();
        } catch (Throwable ignored) {}
    }
}
