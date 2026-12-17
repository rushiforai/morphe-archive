/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketLifecycle.java
// Java / Android API 26+ / Shared Application.ActivityLifecycleCallbacks dispatcher for Stage 1+ subsystems

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Registers a single {@link Application.ActivityLifecycleCallbacks} observer on the host
 * {@link Application} so pause/resume/background transitions flow to {@link LocketAppLock} and
 * {@link LocketScreenFlash} without adding per-patch DEX hooks on {@code MainActivity}.
 */
public final class LocketLifecycle implements Application.ActivityLifecycleCallbacks {

    private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);
    private static volatile String hostMainActivityClassName = "com.locket.Locket.MainActivity";
    private static final long AUTO_MOMENT_SYNC_INTERVAL_MS = 120_000L;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile long lastAutoMomentSyncUptimeMs;

    private int startedCount;

    private LocketLifecycle() {
    }

    /** Records the host MainActivity class name so SDK/library activities are ignored by lifecycle hooks. */
    static void registerHostMainActivity(Activity activity) {
        if (activity != null && !(activity instanceof LocketResultActivity)) {
            hostMainActivityClassName = activity.getClass().getName();
        }
    }

    /** Returns the resolved host MainActivity class name (Native 2.2.3+ or legacy RN). */
    static String getHostMainActivityClassName() {
        String name = hostMainActivityClassName;
        return (name == null || name.isEmpty()) ? "com.locket.app.MainActivity" : name;
    }

    /** True when running inside Locket Native 2.2.3+ (com.locket.app.MainActivity / Native RC bridge). */
    static boolean isNative223Host() {
        return "com.locket.app.MainActivity".equals(hostMainActivityClassName)
                || LocketNative223ConfigBridge.hasObservedCalls();
    }

    static void setHostMainActivityClassNameForTest(String className) {
        hostMainActivityClassName = className;
    }

    /** Idempotently attaches {@link LocketLifecycle} to the host {@link Application}. */
    public static void ensureRegistered(Context context) {
        if (context == null || REGISTERED.get()) {
            return;
        }
        Context app = context.getApplicationContext();
        if (!(app instanceof Application)) {
            return;
        }
        if (REGISTERED.compareAndSet(false, true)) {
            ((Application) app).registerActivityLifecycleCallbacks(new LocketLifecycle());
            LocketPatchesLogger.debug("Lifecycle", "Registered Application.ActivityLifecycleCallbacks");
        }
    }

    private static boolean isHostMainActivity(Activity activity) {
        if (activity == null || activity instanceof LocketResultActivity) {
            return false;
        }
        String expected = hostMainActivityClassName;
        return expected == null || expected.equals(activity.getClass().getName());
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(Activity activity) {
        if (activity == null) {
            return;
        }
        boolean wasBackground = startedCount == 0;
        startedCount++;
        if (isHostMainActivity(activity)) {
            if (wasBackground) {
                LocketAppLock.onAppForegrounded(activity);
            } else {
                LocketAppLock.onActivityStarted(activity);
            }
        }
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (!isHostMainActivity(activity)) {
            return;
        }
        LocketFriendMuteStore.init(activity);
        LocketVipStore.init(activity);
        LocketLutEngine.init(activity);
        LocketDraftsManager.init(activity);
        LocketFavoritesStore.init(activity);
        LocketCustomFontManager.init(activity);
        LocketWaveVEngines.init(activity);
        LocketComposeThemeEngine.applyToActivityWindow(activity);
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_PLAYBACK_CONTROL)) {
            LocketNetworkMonitor.init(activity);
        }
        LocketAppLock.onActivityResumed(activity);
        LocketCameraGestures.onActivityResumed(activity);
        LocketPanicShield.onActivityResumed(activity);
        LocketWaveVEngines.applyHighContrastCameraHud(activity);
        LocketGridDrawable.refreshAll();
        LocketStreakGuard.checkAndNotifyIfDue(activity);
        LocketWave14ApexEngine.onHostActivityResumed(activity);
        LocketWave15NativeEngine.onHostActivityResumed(activity);
        maybeTriggerBackgroundMomentSync();
    }

    private static void maybeTriggerBackgroundMomentSync() {
        if (LocketPatchesSettings.isPaused()) {
            return;
        }
        boolean needVip = LocketPatchesSettings.isApplied(LocketPatchFeature.AUTO_SAVE_VIP_MOMENTS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.AUTO_SAVE_VIP_MOMENTS)
                && LocketVipStore.getVipCount() > 0;
        boolean needStreak = LocketPatchesSettings.isApplied(LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES)
                && LocketPatchesSettings.isActive(LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.STREAK_GUARD_ENABLED);
        if (!needVip && !needStreak) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (lastAutoMomentSyncUptimeMs > 0L && (now - lastAutoMomentSyncUptimeMs) < AUTO_MOMENT_SYNC_INTERVAL_MS) {
            return;
        }
        lastAutoMomentSyncUptimeMs = now;
        MAIN_HANDLER.postDelayed(() -> {
            if (!LocketPatchesSettings.isPaused()) {
                LocketBulkSaveManager.requestMomentIndexFromJs(null);
            }
        }, 2500L);
    }

    @Override
    public void onActivityPaused(Activity activity) {
        if (!isHostMainActivity(activity)) {
            return;
        }
        LocketCameraGestures.onActivityPaused();
        LocketPanicShield.onActivityPaused();
        LocketHorizonSensor.unregister();
        LocketScreenFlash.onActivityPaused(activity);
        LocketDisplayRefresh.onActivityPaused(activity);
        LocketAppLock.onActivityPaused(activity);
    }

    @Override
    public void onActivityStopped(Activity activity) {
        if (activity == null) {
            return;
        }
        if (startedCount > 0) {
            startedCount--;
        }
        if (startedCount == 0 && !activity.isChangingConfigurations()
                && !LocketResultActivity.isInFlightOrRecentlyCompleted()) {
            LocketAppLock.onAppBackgrounded();
        }
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (isHostMainActivity(activity)) {
            LocketScreenFlash.onActivityPaused(activity);
            LocketDisplayRefresh.onActivityDestroyed(activity);
            LocketAppLock.onActivityDestroyed(activity);
            LocketPanicShield.onActivityDestroyed(activity);
            LocketWaveVEngines.onActivityDestroyed(activity);
            LocketDualCamEngine.setArmed(false);
            LocketHalfFrameEngine.setArmed(false);
            LocketBurstPhotoboothEngine.setArmed(false);
        }
    }
}
