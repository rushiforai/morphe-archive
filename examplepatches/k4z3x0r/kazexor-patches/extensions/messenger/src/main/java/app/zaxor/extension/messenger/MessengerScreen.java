// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.view.SurfaceView;
import android.view.Window;
import android.view.WindowManager;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Stand-ins for the framework calls that lock a window or watch for captures. The app's calls are redirected here. */
public final class MessengerScreen {
    static final String SCREENSHOTS = "screenshots";
    static final String DETECTION = "capturedetect";

    private MessengerScreen() {}

    static int allowed(int flags) {
        return MessengerSettings.on(SCREENSHOTS) ? flags & ~WindowManager.LayoutParams.FLAG_SECURE : flags;
    }

    public static void addFlags(Window window, int flags) {
        window.addFlags(allowed(flags));
    }

    public static void setFlags(Window window, int flags, int mask) {
        window.setFlags(allowed(flags), mask);
    }

    public static void setAttributes(Window window, WindowManager.LayoutParams params) {
        if (params != null) params.flags = allowed(params.flags);
        window.setAttributes(params);
    }

    public static void setSecure(SurfaceView view, boolean secure) {
        view.setSecure(secure && !MessengerSettings.on(SCREENSHOTS));
    }

    public static boolean blockDetection() {
        return MessengerSettings.on(DETECTION);
    }

    public static void registerScreenCaptureCallback(Activity activity, Executor executor, Activity.ScreenCaptureCallback callback) {
        if (!blockDetection()) activity.registerScreenCaptureCallback(executor, callback);
    }

    public static void unregisterScreenCaptureCallback(Activity activity, Activity.ScreenCaptureCallback callback) {
        try {
            activity.unregisterScreenCaptureCallback(callback);
        } catch (RuntimeException notRegistered) {
            // Registration was skipped above.
        }
    }

    public static int addScreenRecordingCallback(WindowManager manager, Executor executor, Consumer<Integer> callback) {
        return blockDetection() ? WindowManager.SCREEN_RECORDING_STATE_NOT_VISIBLE
                : manager.addScreenRecordingCallback(executor, callback);
    }

    public static void removeScreenRecordingCallback(WindowManager manager, Consumer<Integer> callback) {
        try {
            manager.removeScreenRecordingCallback(callback);
        } catch (RuntimeException notRegistered) {
            // Registration was skipped above.
        }
    }
}
