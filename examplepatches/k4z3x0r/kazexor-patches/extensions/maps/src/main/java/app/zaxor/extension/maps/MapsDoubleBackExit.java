/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.annotation.TargetApi;
import android.app.Activity;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Prevents accidental exit from MapsActivity root screen by requiring two Back presses
 * within 2 seconds when enabled in Customization Hub.
 *
 * <p>Supports BOTH legacy {@code Activity.onBackPressed()} (Android 10–12) and Android 13–18
 * Predictive Back ({@link OnBackInvokedDispatcher}) cleanly via LIFO priority registration and
 * 2-second temporary disarm after the first root Back press.
 */
public final class MapsDoubleBackExit {
    public static final long EXIT_WINDOW_MS = 2000L;
    private static volatile long lastBackElapsedMs = 0L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Activity, Object> REGISTERED_CALLBACKS =
            Collections.synchronizedMap(new WeakHashMap<Activity, Object>());
    private static final Map<Activity, Runnable> PENDING_REARMS =
            Collections.synchronizedMap(new WeakHashMap<Activity, Runnable>());

    private MapsDoubleBackExit() {}

    /** Synchronizes Android 13–18 Predictive Back guard on MapsActivity. */
    public static void syncPredictiveBack(final Activity activity) {
        if (activity == null || !isMainMapsActivity(activity.getClass().getName())) return;
        if (Build.VERSION.SDK_INT < 33) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            boolean wantGuard = ZaxorMapsPrefs.doubleBackExitPatched()
                    && !ZaxorMapsPrefs.isMasterPaused()
                    && ZaxorMapsPrefs.DOUBLE_BACK_EXIT
                    && !activity.isFinishing()
                    && !activity.isDestroyed();
            if (!wantGuard) {
                unregisterPredictiveBack(activity);
                return;
            }
            if (REGISTERED_CALLBACKS.containsKey(activity)) return;
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            Object cb = Api33PredictiveBack.register(activity, () -> {
                Activity a = ref.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) return;
                if (!shouldBlockExit(a)) {
                    unregisterPredictiveBack(a);
                    try { a.finish(); } catch (Throwable ignored) {}
                    return;
                }
                // Temporarily disarm for EXIT_WINDOW_MS so a 2nd Back press exits cleanly via native Predictive Back.
                unregisterPredictiveBack(a);
                Runnable rearm = () -> {
                    PENDING_REARMS.remove(a);
                    if (!a.isFinishing() && !a.isDestroyed()) {
                        syncPredictiveBack(a);
                    }
                };
                cancelPendingRearm(a);
                PENDING_REARMS.put(a, rearm);
                MAIN.postDelayed(rearm, EXIT_WINDOW_MS + 60L);
            });
            if (cb != null) {
                REGISTERED_CALLBACKS.put(activity, cb);
            }
        } catch (Throwable ignored) {}
    }

    /** Cleanly unregisters any active Android 13–18 Predictive Back callback on Activity destroy/disable. */
    public static void unregisterPredictiveBack(Activity activity) {
        if (activity == null) return;
        cancelPendingRearm(activity);
        if (Build.VERSION.SDK_INT < 33) return;
        Object cb = REGISTERED_CALLBACKS.remove(activity);
        if (cb != null) {
            try {
                Api33PredictiveBack.unregister(activity, cb);
            } catch (Throwable ignored) {}
        }
    }

    private static void cancelPendingRearm(Activity activity) {
        Runnable prev = PENDING_REARMS.remove(activity);
        if (prev != null) {
            MAIN.removeCallbacks(prev);
        }
    }

    @TargetApi(33)
    private static final class Api33PredictiveBack {
        private Api33PredictiveBack() {}

        static Object register(Activity activity, final Runnable onBack) {
            OnBackInvokedDispatcher dispatcher = activity.getOnBackInvokedDispatcher();
            if (dispatcher == null) return null;
            OnBackInvokedCallback cb = onBack::run;
            dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
            return cb;
        }

        static void unregister(Activity activity, Object cbObj) {
            OnBackInvokedDispatcher dispatcher = activity.getOnBackInvokedDispatcher();
            if (dispatcher != null && cbObj instanceof OnBackInvokedCallback) {
                dispatcher.unregisterOnBackInvokedCallback((OnBackInvokedCallback) cbObj);
            }
        }
    }

    /**
     * Returns true to consume/block the first root back press (and show toast),
     * or false to allow the exit to proceed.
     */
    public static boolean shouldBlockExit(Object activityObj) {
        if (!(activityObj instanceof Activity)) return false;
        Activity activity = (Activity) activityObj;
        // Only guard MapsActivity (not secondary screens like CustomizationActivity or Settings).
        if (!isMainMapsActivity(activity.getClass().getName())) return false;
        ZaxorMapsPrefs.refresh(activity);
        if (!ZaxorMapsPrefs.doubleBackExitPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.DOUBLE_BACK_EXIT) {
            return false;
        }
        long now = SystemClock.elapsedRealtime();
        if (shouldConsumeFirstPress(lastBackElapsedMs, now, EXIT_WINDOW_MS)) {
            lastBackElapsedMs = now;
            ZaxorMapsPrefs.recordHit("double_back.blocked");
            try {
                Toast.makeText(activity,
                        MapsI18n.t(activity, "Nhấn Quay lại lần nữa để thoát Maps", "Press Back again to exit Maps"),
                        Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {}
            return true;
        }
        lastBackElapsedMs = 0L;
        return false;
    }

    static boolean isMainMapsActivity(String className) {
        return className != null && (className.endsWith(".MapsActivity") || "com.google.android.maps.MapsActivity".equals(className));
    }

    static boolean shouldConsumeFirstPress(long previousElapsedMs, long nowElapsedMs, long windowMs) {
        if (previousElapsedMs <= 0L) return true;
        long delta = nowElapsedMs - previousElapsedMs;
        return delta < 0L || delta > windowMs;
    }

    static void resetForTest() {
        lastBackElapsedMs = 0L;
    }
}
