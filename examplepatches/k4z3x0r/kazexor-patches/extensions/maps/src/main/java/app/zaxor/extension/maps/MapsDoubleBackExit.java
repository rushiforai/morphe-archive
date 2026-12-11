/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.os.SystemClock;
import android.widget.Toast;

/**
 * Prevents accidental exit from MapsActivity root screen by requiring two Back presses
 * within 2 seconds when enabled in Customization Hub.
 */
public final class MapsDoubleBackExit {
    public static final long EXIT_WINDOW_MS = 2000L;
    private static volatile long lastBackElapsedMs = 0L;

    private MapsDoubleBackExit() {}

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
