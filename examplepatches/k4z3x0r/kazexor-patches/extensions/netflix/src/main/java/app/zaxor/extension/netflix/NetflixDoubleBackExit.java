/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixDoubleBackExit.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.os.SystemClock;
import android.widget.Toast;

import java.lang.reflect.Method;

/**
 * 100% Non-Root Double-Back to Exit guard for Netflix root activities.
 * Never registers an unconditional OnBackInvokedCallback so nested fragment & search Back always work normally.
 * Fails closed to {@link Activity#moveTaskToBack(boolean)} whenever {@link NetflixAppLock#isLocked()} is true.
 */
@SuppressWarnings("unused")
public final class NetflixDoubleBackExit {

    static final long DEFAULT_WINDOW_MS = 2_000L;
    private static volatile long lastBackPressMs;

    private NetflixDoubleBackExit() {
    }

    /**
     * Evaluates whether a Back press at the root Activity exit boundary should be intercepted.
     *
     * @return {@code true} if the first Back press was absorbed (or fail-closed backgrounded while locked);
     *         {@code false} to allow normal Back/exit execution.
     */
    public static boolean shouldBlockBackExit(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            lastBackPressMs = 0L;
            return false;
        }
        // Fail closed while App Lock is active — clear timer so pre-lock presses cannot exit post-unlock.
        if (NetflixAppLock.isLocked()) {
            lastBackPressMs = 0L;
            try {
                activity.moveTaskToBack(true);
            } catch (Throwable ignored) {
            }
            return true;
        }
        if (!NetflixSettings.isActive(NetflixPatchFeature.DOUBLE_BACK_EXIT)) {
            lastBackPressMs = 0L;
            return false;
        }
        // Never trap Back inside PlayerActivity, SettingsActivity, or any non-root Activity.
        if (NetflixLifecycleController.isPlayerActivity(activity) || !activity.isTaskRoot()) {
            lastBackPressMs = 0L;
            return false;
        }
        String clsName = activity.getClass().getName();
        if (clsName.startsWith("app.zaxor.extension.netflix.")) {
            lastBackPressMs = 0L;
            return false;
        }
        if (hasActiveBackStackOrCallback(activity)) {
            lastBackPressMs = 0L;
            return false;
        }

        long now = SystemClock.elapsedRealtime();
        if (shouldAbsorbAt(now)) {
            try {
                Toast.makeText(
                        activity,
                        NetflixI18n.t("Nhấn Back lần nữa để thoát Netflix", "Press Back again to exit Netflix"),
                        Toast.LENGTH_SHORT
                ).show();
            } catch (Throwable ignored) {
            }
            return true;
        }
        return false;
    }

    /**
     * Checks both platform FragmentManager and (reflectively, for non-obfuscated or Strategy B paths)
     * AndroidX SupportFragmentManager / OnBackPressedDispatcher.
     */
    @SuppressWarnings("deprecation")
    private static boolean hasActiveBackStackOrCallback(Activity activity) {
        try {
            if (activity.getFragmentManager() != null
                    && activity.getFragmentManager().getBackStackEntryCount() > 0) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            Method getSfm = activity.getClass().getMethod("getSupportFragmentManager");
            Object sfm = getSfm.invoke(activity);
            if (sfm != null) {
                Method getCount = sfm.getClass().getMethod("getBackStackEntryCount");
                Object count = getCount.invoke(sfm);
                if (count instanceof Integer && ((Integer) count) > 0) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Method getDisp = activity.getClass().getMethod("getOnBackPressedDispatcher");
            Object disp = getDisp.invoke(activity);
            if (disp != null) {
                Method hasCb = disp.getClass().getMethod("hasEnabledCallbacks");
                Object res = hasCb.invoke(disp);
                if (Boolean.TRUE.equals(res)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /** Pure time-window state machine (testable on pure JVM). */
    static synchronized boolean shouldAbsorbAt(long nowMs) {
        long prev = lastBackPressMs;
        if (prev > 0L && nowMs >= prev && (nowMs - prev) <= DEFAULT_WINDOW_MS) {
            lastBackPressMs = 0L;
            return false;
        }
        lastBackPressMs = nowMs;
        return true;
    }

    static synchronized void resetForTest() {
        lastBackPressMs = 0L;
    }
}
