// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/ui/SoundCloudDoubleBackExit.java
// Java / Android API 26+ / Double-Back Exit Confirmation on MainActivity (Fail-Closed with App Lock)

package app.zaxor.extension.soundcloud.ui;

import android.app.Activity;
import android.os.SystemClock;
import android.widget.Toast;

import java.lang.reflect.Method;

import app.zaxor.extension.soundcloud.SoundCloudAppLock;
import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

/**
 * Requires pressing Back twice within 2 seconds on SoundCloud's root MainActivity to exit,
 * while letting nested Fragment back stacks and AndroidX/Compose BackHandlers pop normally on 1 press.
 * Fails closed whenever Biometric App Lock is engaged (immediately minimizes via moveTaskToBack).
 */
@SuppressWarnings("unused")
public final class SoundCloudDoubleBackExit {

    private static final String MAIN_ACTIVITY = "com.soundcloud.android.ui.main.MainActivity";
    public static final long WINDOW_MS = 2000L;

    private static final Object LOCK = new Object();
    private static long lastPressMonoMs;
    private static boolean hasLastPress;

    private SoundCloudDoubleBackExit() {
    }

    /** Pure deterministic testable state machine: returns true when the first Back press should be consumed. */
    public static boolean shouldBlockAt(long nowMonoMs, boolean isTaskRoot, boolean hasInAppBack) {
        if (SoundCloudAppLock.isLocked()) {
            reset();
            return true;
        }
        if (!SoundCloudSettings.isActive("double_back_exit")) return false;
        if (!isTaskRoot || hasInAppBack) {
            reset();
            return false;
        }
        synchronized (LOCK) {
            if (hasLastPress) {
                long elapsed = nowMonoMs - lastPressMonoMs;
                if (elapsed >= 0L && elapsed <= WINDOW_MS) {
                    hasLastPress = false;
                    lastPressMonoMs = 0L;
                    return false;
                }
            }
            hasLastPress = true;
            lastPressMonoMs = nowMonoMs;
            return true;
        }
    }

    /** Hooked on MainActivity.onBackPressed()V. */
    public static boolean consumeBackPress(Activity activity) {
        if (activity == null) return false;
        if (!MAIN_ACTIVITY.equals(activity.getClass().getName())) return false;
        if (SoundCloudAppLock.isLocked()) {
            reset();
            try {
                activity.moveTaskToBack(true);
            } catch (Throwable ignored) {
            }
            return true;
        }
        if (!SoundCloudSettings.isActive("double_back_exit")) return false;
        boolean inAppBack = hasInAppBackNavigation(activity);
        if (shouldBlockAt(SystemClock.elapsedRealtime(), activity.isTaskRoot(), inAppBack)) {
            Toast.makeText(activity, SoundCloudI18n.t(
                    "Press Back again to exit SoundCloud",
                    "Nhấn Quay lại thêm lần nữa để thoát SoundCloud"), Toast.LENGTH_SHORT).show();
            return true;
        }
        return false;
    }

    @SuppressWarnings("deprecation")
    private static boolean hasInAppBackNavigation(Activity activity) {
        try {
            Method getDispatcher = activity.getClass().getMethod("getOnBackPressedDispatcher");
            Object dispatcher = getDispatcher.invoke(activity);
            if (dispatcher != null) {
                Method hasEnabled = dispatcher.getClass().getMethod("hasEnabledCallbacks");
                if (Boolean.TRUE.equals(hasEnabled.invoke(dispatcher))) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Method getSfm = activity.getClass().getMethod("getSupportFragmentManager");
            Object sfm = getSfm.invoke(activity);
            if (sfm != null) {
                Object cnt = sfm.getClass().getMethod("getBackStackEntryCount").invoke(sfm);
                if (cnt instanceof Integer && (Integer) cnt > 0) return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            android.app.FragmentManager fm = activity.getFragmentManager();
            if (fm != null && fm.getBackStackEntryCount() > 0) return true;
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void reset() {
        synchronized (LOCK) {
            hasLastPress = false;
            lastPressMonoMs = 0L;
        }
    }
}
