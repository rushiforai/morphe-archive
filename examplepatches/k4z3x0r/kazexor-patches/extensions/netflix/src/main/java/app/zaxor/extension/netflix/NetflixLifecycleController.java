/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixLifecycleController.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

/**
 * Unified {@link Application.ActivityLifecycleCallbacks} driving version-independent Wave 5 features:
 * - {@code APP_REFRESH_RATE}: Auto / Smart Cinema (120Hz Browse + 60Hz Player) / 120Hz / 90Hz / 60Hz
 * - {@code PLAYER_ORIENTATION}: Custom player screen orientation lock
 * - {@code CINEMA_NIGHT_FILTER} & {@code PLAYER_AB_LOOP}: Night tint, OLED Blackout & Quick Toolbox pill
 */
@SuppressWarnings("unused")
public final class NetflixLifecycleController implements Application.ActivityLifecycleCallbacks {

    public static final String HZ_AUTO = "auto";
    public static final String HZ_SMART = "smart";
    public static final String HZ_120 = "120";
    public static final String HZ_90 = "90";
    public static final String HZ_60 = "60";

    private static volatile boolean registered;
    private static volatile String lastRefreshLog = "";
    private static final java.util.Map<Activity, Object> BACK_CALLBACKS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<Activity, Object>());

    private NetflixLifecycleController() {
    }

    public static void register(Context context) {
        if (registered || context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        if (app instanceof Application) {
            registered = true;
            ((Application) app).registerActivityLifecycleCallbacks(new NetflixLifecycleController());
        }
    }

    public static boolean isPlayerActivity(Activity activity) {
        if (activity == null) {
            return false;
        }
        String name = activity.getClass().getName();
        return name.endsWith(".PlayerActivity") || name.contains("PlayerActivity");
    }

    public static void applyRefreshRate(Activity activity) {
        if (activity == null) {
            return;
        }
        String mode = NetflixSettings.isActive(NetflixPatchFeature.APP_REFRESH_RATE)
                ? NetflixSettings.getRefreshRateMode()
                : HZ_AUTO;
        boolean isPlayer = isPlayerActivity(activity);
        if (NetflixWaveVController.shouldCapRefreshTo60Hz(isPlayer, NetflixWaveVController.readThermalStatus(activity))) {
            mode = HZ_60;
        }
        if (HZ_AUTO.equals(mode)) {
            try {
                Window w = activity.getWindow();
                if (w != null) {
                    WindowManager.LayoutParams lp = w.getAttributes();
                    if (lp != null && (lp.preferredDisplayModeId != 0 || lp.preferredRefreshRate != 0f)) {
                        lp.preferredDisplayModeId = 0;
                        lp.preferredRefreshRate = 0f;
                        w.setAttributes(lp);
                    }
                }
            } catch (Throwable ignored) {
            }
            return;
        }
        float targetHz;
        if (HZ_SMART.equals(mode)) {
            targetHz = isPlayer ? 60f : 120f;
        } else if (HZ_120.equals(mode)) {
            targetHz = 120f;
        } else if (HZ_90.equals(mode)) {
            targetHz = 90f;
        } else if (HZ_60.equals(mode)) {
            targetHz = 60f;
        } else {
            return;
        }

        try {
            Window w = activity.getWindow();
            if (w == null) {
                return;
            }
            Display display = getDisplayCompat(activity);
            if (display == null) {
                return;
            }
            Display.Mode current = display.getMode();
            Display.Mode[] modes = display.getSupportedModes();
            if (current == null || modes == null || modes.length == 0) {
                return;
            }
            Display.Mode best = null;
            float bestDiff = Float.MAX_VALUE;
            for (Display.Mode m : modes) {
                if (m.getPhysicalWidth() != current.getPhysicalWidth()
                        || m.getPhysicalHeight() != current.getPhysicalHeight()) {
                    continue;
                }
                float hz = m.getRefreshRate();
                if (HZ_120.equals(mode) || (HZ_SMART.equals(mode) && !isPlayer)) {
                    // Pick highest supported refresh rate <= targetHz (or overall highest if 144Hz etc.)
                    float diff = Math.abs(hz - targetHz);
                    if (best == null || (hz >= best.getRefreshRate() && hz <= targetHz + 2f) || diff < bestDiff) {
                        if (hz <= targetHz + 2f || best == null) {
                            best = m;
                            bestDiff = diff;
                        }
                    }
                } else {
                    float diff = Math.abs(hz - targetHz);
                    if (diff < bestDiff) {
                        best = m;
                        bestDiff = diff;
                    }
                }
            }
            if (best != null) {
                WindowManager.LayoutParams lp = w.getAttributes();
                if (lp != null && (lp.preferredDisplayModeId != best.getModeId()
                        || Math.abs(lp.preferredRefreshRate - best.getRefreshRate()) > 0.5f)) {
                    lp.preferredDisplayModeId = best.getModeId();
                    lp.preferredRefreshRate = best.getRefreshRate();
                    w.setAttributes(lp);
                    String sig = mode + ":" + Math.round(best.getRefreshRate()) + "Hz:" + isPlayer;
                    if (!sig.equals(lastRefreshLog)) {
                        lastRefreshLog = sig;
                        NetflixLogger.info("Applied refresh rate: " + Math.round(best.getRefreshRate())
                                + " Hz (mode=" + mode + ", player=" + isPlayer + ")");
                    }
                }
            }
        } catch (Throwable t) {
            NetflixLogger.warn("applyRefreshRate skipped: " + t.getMessage());
        }
    }

    private static final class Api30 {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    @SuppressWarnings("deprecation")
    private static Display getDisplayCompat(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Display d = Api30.getDisplay(activity);
            if (d != null) {
                return d;
            }
        }
        WindowManager wm = activity.getWindowManager();
        return wm != null ? wm.getDefaultDisplay() : null;
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        if (isPlayerActivity(activity)) {
            NetflixRotationLock.applyPreferredOrientationIfNeeded(activity);
        }
    }

    @Override
    public void onActivityStarted(Activity activity) {
        NetflixAppLock.onActivityStarted(activity);
    }

    @Override
    public void onActivityResumed(Activity activity) {
        NetflixAppLock.onActivityResumed(activity);
        applyRefreshRate(activity);
        NetflixWaveRStudio.applyBrowseWindowTweaks(activity);
        NetflixSpoilerGuard.onActivityResumed(activity);
        syncPredictiveDoubleBack(activity);
        if (isPlayerActivity(activity)) {
            NetflixNoisyGuard.setPlayerForeground(!NetflixAppLock.isLocked());
            if (!NetflixAppLock.isLocked()) {
                NetflixRuntime.onPlayerResume(activity);
                NetflixRotationLock.applyPreferredOrientationIfNeeded(activity);
                NetflixPlayerToolbox.onPlayerResumed(activity);
                NetflixWaveVController.onPlayerResumed(activity);
                NetflixExternalSubtitles.onPlayerResumed(activity);
                NetflixCinemaHud.onPlayerResumed(activity);
                NetflixCinemaClock.onPlayerResumed(activity);
                NetflixScreenOffGuard.onPlayerResumed(activity);
            }
        }
    }

    @Override
    public void onActivityPaused(Activity activity) {
        NetflixAppLock.onActivityPaused(activity);
        if (isPlayerActivity(activity)) {
            NetflixNoisyGuard.setPlayerForeground(false);
            NetflixVolumeKeySeek.cancelPending();
            NetflixPlayerToolbox.onPlayerPaused(activity);
            NetflixWaveVController.onPlayerPaused();
        }
    }

    @Override
    public void onActivityStopped(Activity activity) {
        NetflixAppLock.onActivityStopped(activity);
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        unregisterPredictiveDoubleBack(activity);
        NetflixAppLock.onActivityDestroyed(activity);
        NetflixSpoilerGuard.onActivityDestroyed(activity);
        if (isPlayerActivity(activity)) {
            NetflixNoisyGuard.setPlayerForeground(false);
            NetflixVolumeKeySeek.cancelPending();
            NetflixRuntime.onPlayerDestroy(activity);
            NetflixPlayerToolbox.onPlayerDestroyed(activity);
            NetflixWaveVController.onPlayerDestroyed();
            NetflixExternalSubtitles.onPlayerDestroyed(activity);
            NetflixCinemaHud.onPlayerDestroyed(activity);
            NetflixCinemaClock.onPlayerDestroyed(activity);
            NetflixScreenOffGuard.onPlayerDestroyed();
        }
    }

    private static boolean isHomeBrowseActivity(Activity activity) {
        return NetflixRuntime.isBrowseExitCandidate(activity);
    }

    public static void syncPredictiveDoubleBack(final Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || !isHomeBrowseActivity(activity)) return;
        boolean want = NetflixSettings.isActive(NetflixPatchFeature.DOUBLE_BACK_EXIT);
        synchronized (BACK_CALLBACKS) {
            Object existing = BACK_CALLBACKS.get(activity);
            if (want && existing == null) {
                try {
                    final java.lang.ref.WeakReference<Activity> actRef = new java.lang.ref.WeakReference<>(activity);
                    android.window.OnBackInvokedCallback cb = new android.window.OnBackInvokedCallback() {
                        @Override
                        public void onBackInvoked() {
                            Activity act = actRef.get();
                            if (act == null || act.isFinishing() || act.isDestroyed()) return;
                            if (NetflixAppLock.isLocked()) {
                                try { act.moveTaskToBack(true); } catch (Throwable ignored) {}
                                return;
                            }
                            if (NetflixRuntime.hasActiveNavigationHandler(act)) {
                                unregisterPredictiveDoubleBack(act);
                                try {
                                    act.onBackPressed();
                                } catch (Throwable ignored) {
                                } finally {
                                    if (!act.isFinishing() && !act.isDestroyed()) {
                                        syncPredictiveDoubleBack(act);
                                    }
                                }
                                return;
                            }
                            if (!NetflixRuntime.shouldConsumeBackExit(act)) {
                                unregisterPredictiveDoubleBack(act);
                                try { act.finish(); } catch (Throwable ignored) {}
                            }
                        }
                    };
                    activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                            android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
                    BACK_CALLBACKS.put(activity, cb);
                } catch (Throwable ignored) {
                }
            } else if (!want && existing instanceof android.window.OnBackInvokedCallback) {
                BACK_CALLBACKS.remove(activity);
                try {
                    activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                            (android.window.OnBackInvokedCallback) existing);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void unregisterPredictiveDoubleBack(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        Object cb;
        synchronized (BACK_CALLBACKS) {
            cb = BACK_CALLBACKS.remove(activity);
        }
        if (cb instanceof android.window.OnBackInvokedCallback) {
            try {
                activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                        (android.window.OnBackInvokedCallback) cb);
            } catch (Throwable ignored) {
            }
        }
    }
}
