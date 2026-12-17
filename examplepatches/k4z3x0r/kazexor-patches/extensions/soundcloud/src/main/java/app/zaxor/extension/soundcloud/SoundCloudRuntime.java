/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudRuntime.java
// Java / Android API 26+ / Lifecycle runtime, Clipboard Sanitizer, Headphone Guard, AuroraBackExitGuard & Settings Entry

package app.zaxor.extension.soundcloud;

import android.app.Activity;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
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

import app.zaxor.aurora.AuroraBackExitGuard;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;

public final class SoundCloudRuntime {

    private static final String SETTINGS_URI = "zaxor-soundcloud://settings";
    private static final String SHORTCUT_ID = "zaxor_soundcloud_settings";
    private static final String TAG_PILL = "zaxor_sc_floating_pill";
    private static final String TAG_DIMMER = "zaxor_sc_bedtime_dimmer";
    private static final String TAG_PANIC = "zaxor_sc_panic_veil";

    private static final List<String> DECLUTTER_MARKERS = Arrays.asList(
            "go+", "upgrade", "sponsored", "advertisement", "try soundcloud"
    );

    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile long lastBackPressMs = 0L;
    private static volatile SensorEventListener flipListener;
    private static volatile long faceDownSinceMs = 0L;
    private static volatile String lastCleanedClipboard = "";
    private static volatile boolean clipboardListenerInstalled = false;
    private static volatile boolean noisyReceiverInstalled = false;

    private SoundCloudRuntime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        SoundCloudSettings.init(app);
        installShortcut(app);
        installClipboardSanitizerListener(app);
        installHeadphoneDisconnectReceiver(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                SoundCloudAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
                SoundCloudAppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                sanitizePrimaryClipboardNow(activity);
                String cls = activity.getClass().getName();
                if (cls.contains("Settings") && !cls.contains("SoundCloudSettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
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
                SoundCloudAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !SoundCloudSettings.isActive(SoundCloudPatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 2000L) return false;
        lastBackPressMs = now;
        Toast.makeText(activity,
                SoundCloudSettings.isVietnamese() ? "Bấm Quay lại lần nữa để thoát SoundCloud" : "Press Back again to exit SoundCloud",
                Toast.LENGTH_SHORT).show();
        return true;
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof SoundCloudSettingsActivity) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            AuroraBackExitGuard.sync(activity, SoundCloudHooks::shouldInterceptBackPress, "SoundCloud");

            app.zaxor.aurora.AuroraWindowPrivacy.privacy(window, SoundCloudSettings.isActive(SoundCloudPatchFeature.RECENTS_PRIVACY_VEIL));
            app.zaxor.aurora.AuroraWindowPrivacy.lock(window, SoundCloudAppLock.isLocked());
            if (SoundCloudSettings.isActive(SoundCloudPatchFeature.KEEP_SCREEN_AWAKE)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            boolean isDark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            if ((SoundCloudSettings.isActive(SoundCloudPatchFeature.OLED_BLACK)
                    || SoundCloudSettings.isActive(SoundCloudPatchFeature.COMPACT_OLED_MINIPLAYER)
                    || SoundCloudSettings.isActive(SoundCloudPatchFeature.LOW_BRIGHTNESS_OLED_PLAYER)) && isDark) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
            }
            if (SoundCloudSettings.isActive(SoundCloudPatchFeature.REFRESH_120HZ)) {
                requestHighestRefreshRate(activity, window);
            }
            if (SoundCloudSettings.isActive(SoundCloudPatchFeature.AUDIO_VOLUME_CEILING)
                    || SoundCloudSettings.isActive(SoundCloudPatchFeature.BLUETOOTH_CAR_VOLUME_GUARD)) {
                enforceAudioVolumeCeiling(activity);
            }
            SoundCloudAudioStudio.syncPlaybackSpeedAndPitch();
            SoundCloudAudioStudio.syncAudioEffects();
            syncBedtimeDimmer(activity);
            syncFloatingPill(activity);
            SoundCloudVisualStudio.syncOverlays(activity);
        } catch (Throwable ignored) {}
    }

    private static void installClipboardSanitizerListener(final Context appCtx) {
        if (clipboardListenerInstalled || appCtx == null) return;
        try {
            final ClipboardManager cm = (ClipboardManager) appCtx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            clipboardListenerInstalled = true;
            cm.addPrimaryClipChangedListener(() -> sanitizePrimaryClipboardNow(appCtx));
        } catch (Throwable ignored) {}
    }

    private static void sanitizePrimaryClipboardNow(Context ctx) {
        if (ctx == null) return;
        if (!SoundCloudSettings.isActive(SoundCloudPatchFeature.LINK_SANITIZER)
                && !SoundCloudSettings.isActive(SoundCloudPatchFeature.CLEAN_TRACK_SHARE_URL)) {
            return;
        }
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return;
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return;
            CharSequence cs = clip.getItemAt(0).getText();
            if (cs == null) return;
            String raw = cs.toString();
            if (raw.isEmpty() || raw.equals(lastCleanedClipboard) || !raw.contains("soundcloud.com")) {
                return;
            }
            String clean = SoundCloudLinkSanitizer.sanitizeUrlsInText(raw);
            if (SoundCloudSettings.isIncludeTimestampOnShare() && clean.startsWith("http")) {
                long posMs = SoundCloudAudioStudio.getCurrentPositionMs();
                if (posMs >= 1000L) {
                    clean = SoundCloudLinkSanitizer.appendPlaybackTimestampFragment(clean, posMs);
                }
            }
            if (!raw.equals(clean)) {
                lastCleanedClipboard = clean;
                cm.setPrimaryClip(ClipData.newPlainText("SoundCloud Clean Link", clean));
            }
        } catch (Throwable ignored) {}
    }

    private static void installHeadphoneDisconnectReceiver(Context appCtx) {
        if (noisyReceiverInstalled || appCtx == null) return;
        try {
            noisyReceiverInstalled = true;
            BroadcastReceiver noisyReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent == null || !AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction())) {
                        return;
                    }
                    if (SoundCloudSettings.isActive(SoundCloudPatchFeature.HEADPHONE_DISCONNECT_GUARD)) {
                        SoundCloudAudioStudio.pauseActivePlayer();
                        enforceAudioVolumeCeiling(context);
                    }
                }
            };
            IntentFilter noisyFilter = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
            if (Build.VERSION.SDK_INT >= 33) {
                appCtx.registerReceiver(noisyReceiver, noisyFilter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                appCtx.registerReceiver(noisyReceiver, noisyFilter);
            }
        } catch (Throwable ignored) {}
    }

    private static void enforceAudioVolumeCeiling(Context ctx) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int cap = Math.max(1, (max * SoundCloudSettings.getVolumeCeilingPercent()) / 100);
            if (am.getStreamVolume(AudioManager.STREAM_MUSIC) > cap) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, cap, 0);
            }
        } catch (Throwable ignored) {}
    }

    private static void requestHighestRefreshRate(Activity activity, Window window) {
        try {
            Display display = Build.VERSION.SDK_INT >= 30
                    ? Api30DisplayHelper.getDisplay(activity)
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

    private static final class Api30DisplayHelper {
        private Api30DisplayHelper() {}

        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    private static void syncBedtimeDimmer(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DIMMER);
        boolean wantDimmer = SoundCloudSettings.isActive(SoundCloudPatchFeature.BEDTIME_DIMMER)
                || SoundCloudSettings.isActive(SoundCloudPatchFeature.LOW_BRIGHTNESS_OLED_PLAYER);
        if (!wantDimmer) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (SoundCloudSettings.getDimmerAlpha() * 255) / 100;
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
        if (!SoundCloudSettings.isFloatingPillEnabled() || !SoundCloudSettings.isApplied(SoundCloudPatchFeature.SETTINGS_HUB)) {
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
        bg.setColor(0xFFFF5500);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> SoundCloudSettingsDialog.show(activity));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(88 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!SoundCloudSettings.isApplied(SoundCloudPatchFeature.SETTINGS_HUB)) return;
        try {
            boolean vi = SoundCloudSettings.isVietnamese();
            int active = 0;
            for (SoundCloudPatchFeature f : SoundCloudPatchFeature.values()) {
                if (SoundCloudSettings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "SoundCloud X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, SoundCloudSettings.isSafeMode()),
                            "X0R",
                            0xFFFF5500,
                            0xFFFF8800,
                            SoundCloudSettings.isSafeMode(),
                            () -> SoundCloudSettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static void scheduleDeclutter(final Activity activity) {
        boolean anyDeclutter = SoundCloudSettings.isActive(SoundCloudPatchFeature.AD_INTERSTITIAL_BLOCKER)
                || SoundCloudSettings.isActive(SoundCloudPatchFeature.GO_UPSELL_BLOCKER)
                || SoundCloudSettings.isActive(SoundCloudPatchFeature.HIDE_FAN_SUPPORT_PROMOS)
                || SoundCloudSettings.isActive(SoundCloudPatchFeature.HIDE_MERCH_TICKET_LINKS)
                || SoundCloudSettings.isActive(SoundCloudPatchFeature.HIDE_WHO_TO_FOLLOW_HOME);
        if (!anyDeclutter || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> scanAndHideCards(decor), 900L);
    }

    private static void scanAndHideCards(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        String cls = v.getClass().getName();
        if (SoundCloudHooks.shouldHideUpsellBanner() && cls.contains("SmallUpsellBanner")) {
            v.setVisibility(View.GONE);
            return;
        }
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
        if (!SoundCloudSettings.isActive(SoundCloudPatchFeature.FLIP_TO_HIDE_PANIC)) return;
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
                    .setShortLabel("SoundCloud X0R")
                    .setLongLabel(SoundCloudSettings.isVietnamese() ? "Cài đặt SoundCloud X0R" : "SoundCloud X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(i)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }
}
