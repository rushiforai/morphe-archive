package app.aqua.extension.messenger.privacy;

import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.view.WindowManager;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

import app.aqua.extension.messenger.settings.MessengerPrefs;

/**
 * Runtime controller for removing FLAG_SECURE on ephemeral, disappearing, View Once, Quicksnap,
 * and video-call viewers. Tracks active windows weakly so toggling the option in Settings applies
 * immediately (Live) without restarting Messenger.
 */
@SuppressWarnings("unused")
public final class MessengerScreenshots {
    private static final int FLAG_SECURE = WindowManager.LayoutParams.FLAG_SECURE;
    private static final WeakHashMap<Window, Boolean> TRACKED_WINDOWS = new WeakHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private MessengerScreenshots() { }

    public static boolean allowScreenshots() {
        return MessengerPrefs.bool(
            MessengerPrefs.ALLOW_SCREENSHOTS,
            MessengerPrefs.DEFAULT_ALLOW_SCREENSHOTS
        );
    }

    /** Called by patched Window.setFlags/addFlags sites on secure viewers. */
    public static void applySecureFlag(Window window) {
        if (window == null) return;
        synchronized (TRACKED_WINDOWS) {
            TRACKED_WINDOWS.put(window, Boolean.TRUE);
        }
        applyOnWindow(window, !allowScreenshots());
    }

    /** Tracks a window whose secure state is controlled dynamically (e.g. disappearing threads). */
    public static void trackWindow(Window window, boolean wantsSecure) {
        if (window == null) return;
        synchronized (TRACKED_WINDOWS) {
            if (wantsSecure) {
                TRACKED_WINDOWS.put(window, Boolean.TRUE);
            } else {
                TRACKED_WINDOWS.remove(window);
            }
        }
    }

    /** Overrides boolean "should block screenshot" flags for chat heads and thread windows. */
    public static boolean shouldBlockScreenshot(boolean original) {
        if (!original) return false;
        return !allowScreenshots();
    }

    /** Re-applies the current FLAG_SECURE preference to all currently alive tracked windows. */
    public static void refreshAll() {
        final boolean secure = !allowScreenshots();
        final List<Window> snapshot;
        synchronized (TRACKED_WINDOWS) {
            snapshot = new ArrayList<>(TRACKED_WINDOWS.keySet());
        }
        if (snapshot.isEmpty()) return;
        Runnable update = () -> {
            for (Window window : snapshot) {
                if (window != null) {
                    applyOnWindow(window, secure);
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            update.run();
        } else {
            MAIN.post(update);
        }
    }

    private static void applyOnWindow(Window window, boolean secure) {
        try {
            if (secure) {
                window.addFlags(FLAG_SECURE);
            } else {
                window.clearFlags(FLAG_SECURE);
            }
        } catch (Throwable ignored) {
            // Window may already be detached.
        }
    }
}
