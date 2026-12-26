// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.os.Bundle;
import android.view.Display;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;

/** Window settings applied to every screen as it comes to the front. */
public final class MessengerWindow {
    static final String STATUS_BAR = "statusbar";
    static final String REFRESH_RATE = "refreshrate";

    private MessengerWindow() {}

    public static void hideStatusBar(Application app) {
        onResume(app, activity -> {
            if (!MessengerSettings.on(STATUS_BAR)) return;
            Window window = activity.getWindow();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (window.getInsetsController() != null) window.getInsetsController().hide(WindowInsets.Type.statusBars());
            } else {
                window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            }
        });
    }

    public static void fastestRefreshRate(Application app) {
        onResume(app, activity -> {
            if (!MessengerSettings.on(REFRESH_RATE)) return;
            Display display = activity.getWindowManager().getDefaultDisplay();
            Display.Mode current = display.getMode();
            Display.Mode[] modes = display.getSupportedModes();
            float[][] sizes = new float[modes.length][];
            for (int i = 0; i < modes.length; i++) {
                sizes[i] = new float[] {modes[i].getPhysicalWidth(), modes[i].getPhysicalHeight(), modes[i].getRefreshRate()};
            }
            int best = fastest(sizes, current.getPhysicalWidth(), current.getPhysicalHeight());
            if (best < 0) return;
            WindowManager.LayoutParams params = activity.getWindow().getAttributes();
            params.preferredDisplayModeId = modes[best].getModeId();
            activity.getWindow().setAttributes(params);
        });
    }

    /** Index of the fastest {width, height, rate} mode at the given size, so the resolution never changes. */
    static int fastest(float[][] modes, int width, int height) {
        int best = -1;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i][0] == width && modes[i][1] == height && (best < 0 || modes[i][2] > modes[best][2])) best = i;
        }
        return best;
    }

    private interface Action {
        void run(Activity activity);
    }

    private static void onResume(Application app, Action action) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity activity) { action.run(activity); }
            @Override public void onActivityCreated(Activity activity, Bundle state) {}
            @Override public void onActivityStarted(Activity activity) {}
            @Override public void onActivityPaused(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }
}
