package io.github.bryceaspringfield.morphe.extension.reddit;

import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.*;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

final class StatusBar {

    private static final Set<String> VIEWERS = new HashSet<>(Arrays.asList(
            "com.reddit.frontpage.LightboxActivity",
            "com.reddit.fullbleedplayer.common.FbpActivity"));
    private static boolean started;

    private StatusBar() {
    }

    static boolean enabled() {
        return getBoolean(HIDE_STATUS_BAR_IN_MEDIA);
    }

    @SuppressLint("PrivateApi")
    static synchronized void start() {
        if (started) return;
        try {
            Application app = (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (app == null) return;
            started = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity activity) {
                    if (viewer(activity) && enabled()) hide(activity.getWindow());
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    if (viewer(activity) && enabled()) show(activity.getWindow());
                }

                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityStopped(Activity activity) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
                }

                @Override
                public void onActivityDestroyed(Activity activity) {
                }
            });
        } catch (Exception ignored) {
        }
    }

    private static boolean viewer(Activity activity) {
        return activity != null && VIEWERS.contains(activity.getClass().getName());
    }

    private static void hide(Window window) {
        if (window == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) controller.hide(WindowInsets.Type.statusBars());
                return;
            }
            View view = window.getDecorView();
            view.setSystemUiVisibility(view.getSystemUiVisibility()
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        } catch (Exception ex) {
            Log.w(TAG, "hide status bar", ex);
        }
    }

    private static void show(Window window) {
        if (window == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) controller.show(WindowInsets.Type.statusBars());
                return;
            }
            View view = window.getDecorView();
            view.setSystemUiVisibility(view.getSystemUiVisibility() & ~View.SYSTEM_UI_FLAG_FULLSCREEN);
        } catch (Exception ex) {
            Log.w(TAG, "show status bar", ex);
        }
    }
}
