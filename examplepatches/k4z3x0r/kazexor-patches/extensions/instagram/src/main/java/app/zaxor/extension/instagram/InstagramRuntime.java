/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramRuntime.java
// Java / Android API 26+ / Activity lifecycle runtime: Floating X0R Pill, OLED, 120Hz, Declutter, Veil & Double-Back

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.media.AudioManager;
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
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Locale;

public final class InstagramRuntime {

    private static final String TAG_PILL = "kazexor_ig_x0r_pill";
    private static final String TAG_VEIL = "kazexor_ig_oled_veil";
    private static final int TAG_SETTINGS_WATCHER_KEY = 0x5A584947;

    private static volatile boolean installed;
    private static volatile long lastBackPressMs = 0L;
    private static volatile int resumedActivities = 0;
    private static volatile String lastSanitizedClip = null;
    private static volatile boolean sessionMutedApplied = false;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private InstagramRuntime() {}

    public static void install(Context ctx) {
        if (installed || ctx == null) return;
        Context appCtx = ctx.getApplicationContext();
        if (!(appCtx instanceof Application)) return;
        installed = true;
        installClipboardSanitizer(appCtx);
        ((Application) appCtx).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                InstagramLiveGestureEngine.interceptInAppBrowserIfEnabled(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {}

            @Override
            public void onActivityResumed(Activity activity) {
                if (activity == null) return;
                if (InstagramLiveGestureEngine.interceptInAppBrowserIfEnabled(activity)) return;
                resumedActivities++;
                InstagramVaultAndFocus.onForeground();
                InstagramLogger.markStable(activity);
                InstagramAppLock.onActivityResumed(activity);
                InstagramAudioStudio.enforceEarHealthCeiling(activity);
                applyReelsAutoMuteIfNeeded(activity);
                applyWindowPreferences(activity);
                if (!(activity instanceof InstagramSettingsActivity)) {
                    InstagramLiveGestureEngine.installWindowTouchProxy(activity);
                    InstagramLiveGestureEngine.resumeShakeDetector(activity);
                    InstagramLiveGestureEngine.syncProMediaHud(activity);
                    InstagramSignatureExclusiveEngine.resumeFlipPanicDetector(activity);
                    InstagramSignatureExclusiveEngine.syncCreatorSafeZoneOverlay(activity);
                    InstagramSignatureExclusiveEngine.syncCircadianAndPixelShift(activity);
                    syncFloatingPill(activity);
                    syncExclusiveSettingsEntry(activity);
                    app.zaxor.aurora.AuroraExclusiveSettingsEntry.ensureLauncherShortcut(
                            activity,
                            "kazexor_instagram_settings",
                            "Instagram X0R",
                            "Instagram X0R Settings Hub",
                            "zaxor-instagram://settings",
                            InstagramSettingsActivity.class.getName()
                    );
                    if (app.zaxor.aurora.AuroraExclusiveSettingsEntry.consumeOpenHubIntent(activity)) {
                        MAIN.post(() -> InstagramSettingsDialog.show(activity));
                    }
                    attachOledVeil(activity);
                    scheduleDeclutterPass(activity);
                    InstagramLiveGestureEngine.applyResourceNameDeclutterPass(activity);
                    InstagramPowerSuite.syncInstantsActionOverlay(activity);
                    InstagramRecalledDmKeeper.decorateRecalledBubbles(activity);
                    InstagramRecalledDmKeeper.attachLiveDmWatcher(activity);
                    checkFocusReminder(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                InstagramLiveGestureEngine.pauseShakeDetector(activity);
                InstagramSignatureExclusiveEngine.pauseFlipPanicDetector(activity);
                resumedActivities = Math.max(0, resumedActivities - 1);
                if (resumedActivities == 0) {
                    InstagramVaultAndFocus.onBackground();
                }
            }

            @Override
            public void onActivityStopped(Activity activity) {
                if (resumedActivities == 0) {
                    sessionMutedApplied = false;
                    InstagramAppLock.lockSession();
                }
            }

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
                try {
                    if (!cm.hasPrimaryClip()) return;
                    ClipData clip = cm.getPrimaryClip();
                    if (clip == null || clip.getItemCount() == 0) return;
                    CharSequence cs = clip.getItemAt(0).getText();
                    if (cs == null) return;
                    String raw = cs.toString();
                    if (raw.equals(lastSanitizedClip)) return;
                    String cleaned = InstagramHooks.sanitizeClipboardText(raw);
                    if (cleaned != null && !cleaned.equals(raw)) {
                        lastSanitizedClip = cleaned;
                        cm.setPrimaryClip(ClipData.newPlainText("Instagram Clean Link", cleaned));
                    }
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void applyReelsAutoMuteIfNeeded(Activity activity) {
        if (sessionMutedApplied || activity == null) return;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.REELS_AUTO_MUTE)) return;
        sessionMutedApplied = true;
        try {
            AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyWindowPreferences(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.KEEP_SCREEN_AWAKE)) {
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.ALLOW_SCREENSHOTS_UNLOCK)) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
        InstagramMediaAndPlaybackEngine.applyWindowSdrGuard(activity);
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.TRUE_BLACK_OLED)) {
            try {
                w.getDecorView().setBackgroundColor(Color.BLACK);
                w.setStatusBarColor(Color.BLACK);
                w.setNavigationBarColor(Color.BLACK);
            } catch (Throwable ignored) {
            }
        }
        InstagramFeedAndUiApexEngine.applySurfaceTheme(activity);
        InstagramFontManager.applyToActivity(activity);
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.REFRESH_120HZ)) {
            int targetHz = InstagramFeedAndUiApexEngine.isLowBatteryEcoTriggered(activity)
                    ? 60
                    : InstagramSettings.getTargetRefreshHz();
            applyTargetRefreshRate(activity, w, targetHz);
        } else {
            resetRefreshRate(w);
        }
    }

    public static void applyRefreshRateNow(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.REFRESH_120HZ)) {
            int targetHz = InstagramFeedAndUiApexEngine.isLowBatteryEcoTriggered(activity)
                    ? 60
                    : InstagramSettings.getTargetRefreshHz();
            applyTargetRefreshRate(activity, w, targetHz);
        } else {
            resetRefreshRate(w);
        }
    }

    private static void resetRefreshRate(Window w) {
        try {
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp != null && lp.preferredDisplayModeId != 0) {
                lp.preferredDisplayModeId = 0;
                w.setAttributes(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyTargetRefreshRate(Activity activity, Window w, int targetHz) {
        try {
            Display d = Build.VERSION.SDK_INT >= 30
                    ? activity.getDisplay()
                    : activity.getWindowManager().getDefaultDisplay();
            if (d == null) return;
            Display.Mode[] modes = d.getSupportedModes();
            if (modes == null || modes.length == 0) return;
            Display.Mode chosen = null;
            if (targetHz <= 0) {
                for (Display.Mode m : modes) {
                    if (chosen == null || m.getRefreshRate() > chosen.getRefreshRate()) {
                        chosen = m;
                    }
                }
                if (chosen != null && chosen.getRefreshRate() < 90f) {
                    chosen = null;
                }
            } else {
                float bestDiff = Float.MAX_VALUE;
                for (Display.Mode m : modes) {
                    float diff = Math.abs(m.getRefreshRate() - targetHz);
                    if (diff < bestDiff) {
                        bestDiff = diff;
                        chosen = m;
                    }
                }
            }
            if (chosen != null) {
                WindowManager.LayoutParams lp = w.getAttributes();
                if (lp != null && lp.preferredDisplayModeId != chosen.getModeId()) {
                    lp.preferredDisplayModeId = chosen.getModeId();
                    w.setAttributes(lp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void attachOledVeil(Activity activity) {
        Window w = activity.getWindow();
        if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        View existing = decor.findViewWithTag(TAG_VEIL);
        boolean active = InstagramSettings.isFeatureActive(InstagramPatchFeature.OLED_BEDTIME_VEIL);
        if (!active) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        int alpha = Math.round(255f * (InstagramSettings.getVeilAlphaPercent() / 100f));
        int color = Color.argb(alpha, 12, 8, 4);
        if (existing != null) {
            existing.setBackgroundColor(color);
            return;
        }
        View veil = new View(activity);
        veil.setTag(TAG_VEIL);
        veil.setClickable(false);
        veil.setFocusable(false);
        veil.setBackgroundColor(color);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        decor.addView(veil, lp);
    }

    private static void syncExclusiveSettingsEntry(final Activity activity) {
        if (activity == null || activity instanceof InstagramSettingsActivity) return;
        if (!InstagramSettings.isApplied(InstagramPatchFeature.SETTINGS_HUB)) return;
        try {
            evaluateExclusiveSettingsEntry(activity);
            installSettingsFragmentWatcher(activity);
            // Bloks/Litho Settings screens in Instagram 458+ inflate asynchronously after resume.
            MAIN.postDelayed(() -> evaluateExclusiveSettingsEntry(activity), 450L);
            MAIN.postDelayed(() -> evaluateExclusiveSettingsEntry(activity), 1100L);
        } catch (Throwable ignored) {
        }
    }

    private static void evaluateExclusiveSettingsEntry(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean explicitSettings = app.zaxor.aurora.AuroraExclusiveSettingsEntry.isLikelySettingsScreen(
                activity, "settings", "preferences");
        if (explicitSettings || hasVisibleInstagramSettingsHeader(activity)) {
            attachInstagramExclusiveEntry(activity);
        } else {
            app.zaxor.aurora.AuroraExclusiveSettingsEntry.detachFromActivity(activity);
        }
    }

    /**
     * Instagram hosts "Settings and activity" inside a Fragment on both InstagramMainActivity and
     * ModalActivity, so fragment pushes happen after onActivityResumed. A throttled layout watcher
     * attaches the exclusive Settings row as soon as the Settings fragment becomes visible and
     * detaches it cleanly when navigating back.
     */
    private static void installSettingsFragmentWatcher(final Activity activity) {
        Window w = activity.getWindow();
        final View decor = w != null ? w.getDecorView() : null;
        if (decor == null) return;
        if (Boolean.TRUE.equals(decor.getTag(TAG_SETTINGS_WATCHER_KEY))) return;
        decor.setTag(TAG_SETTINGS_WATCHER_KEY, Boolean.TRUE);
        final long[] lastCheckMs = new long[] { 0L };
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        decor.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                long now = SystemClock.uptimeMillis();
                if (now - lastCheckMs[0] < 450L) return;
                lastCheckMs[0] = now;
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) return;
                try {
                    evaluateExclusiveSettingsEntry(act);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void attachInstagramExclusiveEntry(final Activity activity) {
        String sub = app.zaxor.aurora.AuroraExclusiveSettingsEntry.formatLiveSubtitle(
                InstagramSettings.isVietnamese(),
                InstagramSettings.activeCount(),
                InstagramSettings.isMasterPaused());
        app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec spec =
                new app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec(
                        "Instagram X0R",
                        sub,
                        "STUDIO",
                        0xFFE1306C,
                        0xFF833AB4,
                        InstagramSettings.isMasterPaused(),
                        () -> InstagramSettingsDialog.show(activity)
                );
        app.zaxor.aurora.AuroraExclusiveSettingsEntry.attachToSettingsActivity(activity, spec);
    }

    private static boolean hasVisibleInstagramSettingsHeader(Activity activity) {
        try {
            Window w = activity.getWindow();
            View decor = w != null ? w.getDecorView() : null;
            if (!(decor instanceof ViewGroup)) return false;
            boolean[] foundSettings = new boolean[] { false };
            boolean[] foundLogin = new boolean[] { false };
            scanInstagramHeaders((ViewGroup) decor, 0, foundSettings, foundLogin);
            return foundSettings[0] && !foundLogin[0];
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void scanInstagramHeaders(ViewGroup group, int depth, boolean[] foundSettings, boolean[] foundLogin) {
        if (group == null || depth > 18 || foundLogin[0]) return;
        int n = Math.min(group.getChildCount(), 40);
        for (int i = 0; i < n; i++) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            CharSequence rawLabel = (child instanceof TextView)
                    ? ((TextView) child).getText()
                    : child.getContentDescription();
            if (rawLabel != null) {
                classifyInstagramHeaderLabel(rawLabel, foundSettings, foundLogin);
                if (foundLogin[0]) return;
            }
            if (!foundSettings[0] && !(child instanceof TextView)) {
                inspectInstagramAccessibilityHeader(child, foundSettings, foundLogin);
                if (foundLogin[0]) return;
            }
            if (child instanceof ViewGroup) {
                scanInstagramHeaders((ViewGroup) child, depth + 1, foundSettings, foundLogin);
            }
        }
    }

    private static void classifyInstagramHeaderLabel(CharSequence rawLabel, boolean[] foundSettings, boolean[] foundLogin) {
        if (rawLabel == null) return;
        String t = rawLabel.toString().trim().toLowerCase(Locale.US);
        if (t.isEmpty() || t.length() > 80) return;
        if (t.equals("log in") || t.equals("đăng nhập")
                || t.equals("create new account") || t.equals("tạo tài khoản mới")) {
            foundLogin[0] = true;
            return;
        }
        if (t.equals("settings") || t.equals("settings and privacy")
                || t.equals("settings and activity")
                || t.equals("accounts center")
                || t.equals("meta account")
                || t.equals("how you use instagram")
                || t.equals("instagram for tablets")
                || t.equals("your app and media")
                || t.equals("cài đặt") || t.equals("cài đặt và quyền riêng tư")
                || t.equals("cài đặt và hoạt động")
                || t.equals("trung tâm tài khoản")
                || t.equals("tài khoản meta")
                || t.equals("cách bạn dùng instagram")
                || t.equals("ứng dụng và file phương tiện của bạn")
                || t.equals("preferences")) {
            foundSettings[0] = true;
        }
    }

    private static void inspectInstagramAccessibilityHeader(View view, boolean[] foundSettings, boolean[] foundLogin) {
        try {
            android.view.accessibility.AccessibilityNodeProvider provider = view.getAccessibilityNodeProvider();
            if (provider != null) {
                for (int id = -1; id < 40 && !foundSettings[0] && !foundLogin[0]; id++) {
                    android.view.accessibility.AccessibilityNodeInfo info = provider.createAccessibilityNodeInfo(id);
                    if (info == null) continue;
                    try {
                        classifyInstagramHeaderLabel(info.getText(), foundSettings, foundLogin);
                        if (!foundSettings[0] && !foundLogin[0]) {
                            classifyInstagramHeaderLabel(info.getContentDescription(), foundSettings, foundLogin);
                        }
                    } finally {
                        info.recycle();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        View existing = decor.findViewWithTag(TAG_PILL);
        boolean want = InstagramSettings.isApplied(InstagramPatchFeature.SETTINGS_HUB)
                && InstagramSettings.isFloatingPillEnabled();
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
        pill.setPadding((int) (10 * dp), (int) (6 * dp), (int) (10 * dp), (int) (6 * dp));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(18f * dp);
        bg.setColor(0xD8111622);
        bg.setStroke((int) Math.max(1f, dp), 0xAAE1306C);
        pill.setBackground(bg);
        pill.setElevation(8f * dp);

        final FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.END;
        lp.topMargin = (int) (92 * dp);
        lp.rightMargin = (int) (12 * dp);

        final float[] downRaw = new float[2];
        final int[] startMargin = new int[2];
        final boolean[] moved = new boolean[1];
        pill.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downRaw[0] = ev.getRawX();
                    downRaw[1] = ev.getRawY();
                    startMargin[0] = lp.rightMargin;
                    startMargin[1] = lp.topMargin;
                    moved[0] = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = downRaw[0] - ev.getRawX();
                    float dy = ev.getRawY() - downRaw[1];
                    if (Math.abs(dx) > 8 || Math.abs(dy) > 8) moved[0] = true;
                    lp.rightMargin = Math.max(0, startMargin[0] + (int) dx);
                    lp.topMargin = Math.max(40, startMargin[1] + (int) dy);
                    v.setLayoutParams(lp);
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!moved[0]) {
                        InstagramSettingsDialog.show(activity);
                    }
                    return true;
                default:
                    return false;
            }
        });
        decor.addView(pill, lp);
    }

    private static void scheduleDeclutterPass(Activity activity) {
        if (!InstagramHooks.shouldHideReelsTab()
                && !InstagramHooks.shouldHideMetaAi()
                && !InstagramHooks.shouldHideThreadsPromo()
                && !InstagramHooks.shouldHideSuggestedAndFollow()) {
            return;
        }
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        MAIN.postDelayed(() -> {
            Activity a = ref.get();
            if (a == null || a.isFinishing()) return;
            InstagramPowerSuite.syncInstantsActionOverlay(a);
            Window w = a.getWindow();
            if (w == null) return;
            walkAndDeclutter(w.getDecorView());
        }, 450L);
    }

    private static void walkAndDeclutter(View root) {
        if (root == null || TAG_PILL.equals(root.getTag()) || TAG_VEIL.equals(root.getTag())) return;
        CharSequence cd = root.getContentDescription();
        String desc = cd != null ? cd.toString().toLowerCase(Locale.ROOT) : "";
        String txt = (root instanceof TextView && ((TextView) root).getText() != null)
                ? ((TextView) root).getText().toString().toLowerCase(Locale.ROOT)
                : "";

        if (InstagramHooks.shouldHideReelsTab() && ("reels".equals(desc) || "clips".equals(desc))) {
            root.setVisibility(View.GONE);
            return;
        }
        if (InstagramHooks.shouldHideMetaAi() && (desc.contains("meta ai") || txt.contains("ask meta ai"))) {
            root.setVisibility(View.GONE);
            return;
        }
        if (InstagramHooks.shouldHideThreadsPromo() && (desc.contains("threads") || txt.contains("open threads"))) {
            root.setVisibility(View.GONE);
            return;
        }
        if (InstagramHooks.shouldHideSuggestedAndFollow()
                && (txt.equals("follow") || txt.equals("theo dõi") || txt.equals("suggested for you") || txt.equals("gợi ý cho bạn"))) {
            root.setVisibility(View.GONE);
            return;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                walkAndDeclutter(vg.getChildAt(i));
            }
        }
    }

    private static void checkFocusReminder(Activity activity) {
        if (!InstagramVaultAndFocus.shouldShowFocusReminder()) return;
        String msg = InstagramSettings.isVietnamese()
                ? "Instagram X0R: Đã tới giờ nghỉ mắt / giới nghiêm ban đêm!"
                : "Instagram X0R: Focus break / bedtime curfew reached!";
        Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
    }

    public static boolean handleBackPressGuard(Activity activity) {
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.DOUBLE_BACK_EXIT)) {
            return false;
        }
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 1800L) {
            lastBackPressMs = 0L;
            return false;
        }
        lastBackPressMs = now;
        Toast.makeText(
                activity,
                InstagramSettings.isVietnamese() ? "Nhấn Back lần nữa để thoát Instagram" : "Press Back again to exit Instagram",
                Toast.LENGTH_SHORT
        ).show();
        return true;
    }

    public static boolean handleVolumeKey(KeyEvent event) {
        return event != null && InstagramSettings.isFeatureActive(InstagramPatchFeature.REELS_TOUCH_LOCK_VOL);
    }
}
