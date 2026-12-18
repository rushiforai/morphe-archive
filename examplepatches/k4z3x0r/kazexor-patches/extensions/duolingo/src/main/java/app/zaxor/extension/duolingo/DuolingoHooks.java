/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoHooks.java

package app.zaxor.extension.duolingo;

import android.animation.AnimatorSet;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.view.animation.LinearInterpolator;

import java.util.Locale;
import java.util.concurrent.Executor;

@SuppressWarnings("unused")
public final class DuolingoHooks {

    private DuolingoHooks() {}

    public static void onApplicationCreate(Application app) {
        DuolingoRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        DuolingoSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.TELEMETRY_SHIELD)
                || DuolingoSettings.isActive(DuolingoPatchFeature.ADJUST_TELEMETRY_BLOCKER);
    }

    public static boolean shouldSuppressUpdateWall() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.UPDATE_WALL_SILENCER);
    }

    public static boolean shouldReduceMascotAnimations() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.REDUCE_MASCOT_ANIMATIONS);
    }

    public static boolean shouldInterceptBackPress() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        return activity != null && DuolingoSettings.isActive(DuolingoPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean interceptAdActivity(Activity activity) {
        if (activity == null) return false;
        if (DuolingoSettings.isActive(DuolingoPatchFeature.SILENCE_POST_LESSON_ADS)
                || DuolingoSettings.isActive(DuolingoPatchFeature.PANGLE_AD_BLOCKER)) {
            try {
                activity.finish();
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void onAdActivityCreated(Activity activity) {
        interceptAdActivity(activity);
    }

    public static boolean interceptPromoUpsellActivity(Activity activity) {
        if (activity == null) return false;
        if (DuolingoSettings.isActive(DuolingoPatchFeature.HIDE_SUPER_MAX_PROMOS)
                || DuolingoSettings.isActive(DuolingoPatchFeature.POST_LESSON_NAG_HIDER)) {
            try {
                activity.finish();
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void onPromoUpsellActivityCreated(Activity activity) {
        interceptPromoUpsellActivity(activity);
    }

    public static boolean resolveInputModeToggle(boolean canRequireUserToType, boolean currentShowInputModeToggle) {
        if (canRequireUserToType && DuolingoSettings.isActive(DuolingoPatchFeature.AUTO_FOCUS_KEYBOARD_STUDY)) {
            return true;
        }
        return currentShowInputModeToggle;
    }

    public static void interceptMediaPlayerStart(MediaPlayer player) {
        if (player == null) return;
        try {
            DuolingoStudyStudio.prepareMediaPlayerAudio(player);
        } catch (Throwable ignored) {}
        player.start();
    }

    public static int resolveRampUpRemainingSeconds(int originalSeconds) {
        if (DuolingoSettings.isActive(DuolingoPatchFeature.UNLIMITED_RAMPUP_TIME)) {
            return Math.max(originalSeconds, 999);
        }
        return originalSeconds;
    }

    public static void interceptProgressAnimatorInterpolator(ValueAnimator animator, TimeInterpolator interpolator) {
        if (animator == null) return;
        if (DuolingoSettings.isActive(DuolingoPatchFeature.LINEAR_LESSON_PROGRESS)) {
            animator.setInterpolator(new LinearInterpolator());
        } else {
            animator.setInterpolator(interpolator);
        }
    }

    public static ValueAnimator interceptProgressAnimatorDuration(ValueAnimator animator, long durationMs) {
        if (animator == null) return null;
        if (DuolingoSettings.isActive(DuolingoPatchFeature.CONSTANT_SPEED_LESSON_PROGRESS)) {
            return animator.setDuration(220L);
        }
        return animator.setDuration(durationMs);
    }

    private static volatile boolean manualIconSwapInProgress = false;

    public static void setManualIconSwapInProgress(boolean inProgress) {
        manualIconSwapInProgress = inProgress;
    }

    public static boolean isManualIconSwapInProgress() {
        return manualIconSwapInProgress;
    }

    public static boolean shouldBlockDynamicAppIcon() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.DISABLE_DYNAMIC_APP_ICON);
    }

    public static void interceptSetComponentEnabledSetting(
            PackageManager pm, ComponentName component, int newState, int flags) {
        if (pm == null || component == null) return;
        if (shouldBlockDynamicAppIcon() && !manualIconSwapInProgress) return;
        pm.setComponentEnabledSetting(component, newState, flags);
    }

    public static boolean resolveDuoWorldShowHomeFab(boolean original) {
        if (DuolingoSettings.isActive(DuolingoPatchFeature.DUOWORLD_3D_FAB)) {
            return true;
        }
        return original;
    }

    public static boolean resolvePathShowLevelDebugNames(boolean original) {
        if (DuolingoSettings.isActive(DuolingoPatchFeature.PATH_LEVEL_DEBUG_NAMES)) {
            return true;
        }
        return original;
    }

    public static boolean resolveStoriesKeepContinueEnabled(boolean original) {
        if (DuolingoSettings.isActive(DuolingoPatchFeature.STORIES_KEEP_CONTINUE)) {
            return true;
        }
        return original;
    }

    public static boolean resolveAvatarSuitsTreatPartnerEarned(boolean original) {
        if (DuolingoSettings.isActive(DuolingoPatchFeature.SHARD_EVENTS_AVATAR_LAB)) {
            return true;
        }
        return original;
    }

    public static boolean shouldBlockScreenshotDetection() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.PREVENT_SCREENSHOT_DETECTION)
                || DuolingoSettings.isActive(DuolingoPatchFeature.RECENTS_PRIVACY_VEIL);
    }

    public static boolean shouldDisableLoginIntegrity() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.DISABLE_LOGIN_INTEGRITY);
    }

    public static boolean shouldUnlockSuperMax() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.UNLOCK_SUPER_MAX);
    }

    public static boolean resolvePowerUpUnlocked(Enum<?> powerUp) {
        if (!shouldUnlockSuperMax() || powerUp == null) return false;
        String name = powerUp.name();
        return "PLUS_SUBSCRIPTION".equals(name) || "GOLD_SUBSCRIPTION".equals(name);
    }

    public static boolean shouldDisableRiveProgressBar() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.DISABLE_RIVE_PROGRESS_BAR);
    }

    public static long resolveSessionEndDelayMs(long originalDelayMs) {
        if (DuolingoSettings.isActive(DuolingoPatchFeature.INSTANT_LESSON_END_BUTTONS)) {
            return 0L;
        }
        return originalDelayMs;
    }

    public static void interceptSessionEndAnimatorDelay(AnimatorSet set, long delayMs) {
        if (set == null) return;
        set.setStartDelay(resolveSessionEndDelayMs(delayMs));
    }

    public static void interceptDebugEntryActivity(Activity activity) {
        if (activity == null) return;
        if (!DuolingoSettings.isActive(DuolingoPatchFeature.ENABLE_DEBUG_MODE)) return;
        try {
            Intent i = new Intent();
            i.setClassName(activity.getPackageName(), DuolingoStudyStudio.ACT_DEBUG_ACTIVITY);
            activity.startActivity(i);
        } catch (Throwable ignored) {}
    }

    public static void interceptRegisterScreenCaptureCallback(
            Activity activity, Object executor, Object callback) {
        if (activity == null || executor == null || callback == null) return;
        if (shouldBlockScreenshotDetection()) return;
        if (Build.VERSION.SDK_INT >= 34 && executor instanceof Executor) {
            try {
                Api34ScreenCapture.register(activity, (Executor) executor, callback);
            } catch (Throwable ignored) {}
        }
    }

    public static boolean isLeagueNotification(Notification notification) {
        if (notification == null) return false;
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                String ch = notification.getChannelId();
                if (ch != null) {
                    String lc = ch.toLowerCase(Locale.ROOT);
                    if (lc.contains("league") || lc.contains("leaderboard") || lc.contains("tournament")) {
                        return true;
                    }
                }
            }
            Bundle extras = notification.extras;
            if (extras != null) {
                CharSequence title = extras.getCharSequence(Notification.EXTRA_TITLE);
                CharSequence text = extras.getCharSequence(Notification.EXTRA_TEXT);
                String combined = ((title != null ? title.toString() : "") + " " +
                        (text != null ? text.toString() : "")).toLowerCase(Locale.ROOT);
                if (combined.contains("league") || combined.contains("leaderboard")
                        || combined.contains("demotion") || combined.contains("promotion zone")
                        || combined.contains("bảng xếp hạng") || combined.contains("giải đấu")) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void interceptNotificationNotify(NotificationManager nm, int id, Notification notification) {
        if (nm == null || notification == null) return;
        if (DuolingoSettings.isActive(DuolingoPatchFeature.BLOCK_LEAGUES_NOTIFICATIONS)
                && isLeagueNotification(notification)) {
            return;
        }
        nm.notify(id, notification);
    }

    public static void interceptNotificationNotify(NotificationManager nm, String tag, int id, Notification notification) {
        if (nm == null || notification == null) return;
        if (DuolingoSettings.isActive(DuolingoPatchFeature.BLOCK_LEAGUES_NOTIFICATIONS)
                && isLeagueNotification(notification)) {
            return;
        }
        nm.notify(tag, id, notification);
    }

    public static boolean interceptLeagueActivity(Activity activity) {
        if (activity == null) return false;
        if (DuolingoSettings.isActive(DuolingoPatchFeature.REMOVE_LEAGUES)
                || DuolingoSettings.isActive(DuolingoPatchFeature.FOCUS_ZEN_STUDY_MODE)) {
            try {
                activity.finish();
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void onLeagueActivityCreated(Activity activity) {
        interceptLeagueActivity(activity);
    }

    public static boolean interceptVideoCallActivity(Activity activity) {
        if (activity == null) return false;
        if (DuolingoSettings.isActive(DuolingoPatchFeature.REMOVE_VIDEO_CALLS)) {
            try {
                activity.finish();
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void onVideoCallActivityCreated(Activity activity) {
        interceptVideoCallActivity(activity);
    }

    private static final class Api34ScreenCapture {
        static void register(Activity activity, Executor executor, Object callback) {
            if (callback instanceof Activity.ScreenCaptureCallback) {
                activity.registerScreenCaptureCallback(executor, (Activity.ScreenCaptureCallback) callback);
            }
        }
    }
}
