package com.waze.gw;

import android.app.Activity;
import android.app.PictureInPictureParams;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.Rational;
import android.view.ViewGroup;
import android.widget.FrameLayout;

/** The map stays in MainActivity. Android owns the PiP window, resizing and gestures. */
final class FloatMap {
    private static final String TAG = "WazeGW-PiP";
    private static final String PREFS = "waze_hud_gw";
    private static final String RESTORE = "pip_previous_perspective";
    private static final Handler UI = new Handler(Looper.getMainLooper());
    private static Activity owner;
    private static volatile boolean showing;
    private static Presentation presentation;

    private FloatMap() { }

    static void migrate(Context c) {
        SharedPreferences p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (p.getInt("bubble_layout", 0) == 4) {
            p.edit().putBoolean("float_map", true).putInt("bubble_layout", 1).apply();
        }
    }

    static boolean active() { return showing; }

    private static boolean wanted(Activity a) {
        return a == owner && !a.isFinishing() && !a.isDestroyed()
                && Gateway.hudNavigating && Gateway.modEnabled() && Gateway.pref("float_map", false)
                && a.getPackageManager().hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE);
    }

    private static PictureInPictureParams params(boolean enter) {
        PictureInPictureParams.Builder builder = new PictureInPictureParams.Builder()
                .setAspectRatio(new Rational(3, 4));
        if (Build.VERSION.SDK_INT >= 31) builder.setAutoEnterEnabled(enter);
        return builder.build();
    }

    private static void refresh() {
        Activity a = owner;
        if (a == null || a.isDestroyed() || a.isFinishing()) return;
        boolean enter = wanted(a);
        if (Build.VERSION.SDK_INT >= 31 &&
                a.getPackageManager().hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) {
            try {
                a.setPictureInPictureParams(params(enter));
            } catch (RuntimeException e) {
                Log.w(TAG, "Cannot update PiP parameters", e);
            }
        }
        if (!enter && a.isInPictureInPictureMode()) {
            exit(a);
            a.moveTaskToBack(true);
        }
    }

    static void routeChanged() {
        if (Looper.myLooper() == Looper.getMainLooper()) refresh();
        else UI.post(FloatMap::refresh);
    }

    static void onResume(Activity a) {
        if (owner != null && owner != a) exit(owner);
        owner = a;
        migrate(a);
        if (!a.isInPictureInPictureMode()) exit(a);
        refresh();
    }

    // Android 12+ enters automatically, including when navigating Home with a gesture.
    static void onLeave(Activity a) {
        if (Build.VERSION.SDK_INT < 31 && wanted(a) && !a.isInPictureInPictureMode()) {
            a.enterPictureInPictureMode(params(true));
        }
    }

    static void modeChanged(Activity a, boolean pip) {
        if (a != owner) return;
        if (!pip) {
            exit(a);
            return;
        }
        if (!wanted(a)) {
            refresh();
            return;
        }
        if (showing) return;
        showing = true;
        Bubble.hide();
        perspective(a, true);
        presentation = new Presentation(a);
        presentation.start();
        Log.i(TAG, "PiP entered during guidance");
    }

    static void onStop(Activity a) {
        if (owner == a) exit(a);
    }

    static void onDestroy(Activity a) {
        if (owner != a) return;
        exit(a);
        owner = null;
    }

    private static void exit(Activity a) {
        showing = false;
        if (presentation != null) {
            presentation.stop();
            presentation = null;
        }
        perspective(a, false);
    }

    /** Waze 5.30 config.d.b()/d(String) are the getter/setter behind Map display.
     * Keep a recovery marker in case Android kills the process while pinned. */
    private static void perspective(Activity a, boolean pip) {
        SharedPreferences prefs = a.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String previous = prefs.getString(RESTORE, null);
        if (!pip && previous == null) return;
        try {
            Object key = Class.forName("com.waze.config.ConfigValues")
                    .getField("CONFIG_VALUE_MAP_PERSPECTIVE").get(null);
            Class<?> type = key.getClass();
            String current = (String) type.getMethod("b").invoke(key);
            if (current == null || current.isEmpty()) return;
            if (pip) {
                if ("2D".equals(current)) return;
                prefs.edit().putString(RESTORE, current).apply();
                type.getMethod("d", String.class).invoke(key, "2D");
            } else {
                // Do not undo a newer preference chosen elsewhere.
                if ("2D".equals(current)) type.getMethod("d", String.class).invoke(key, previous);
                prefs.edit().remove(RESTORE).apply();
            }
            Log.i(TAG, "Map perspective " + type.getMethod("b").invoke(key));
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(TAG, "Map perspective unavailable", e);
        }
    }

    private static final class Presentation {
        private final ViewGroup content;
        private final FloatMapOverlay overlay;

        Presentation(Activity a) {
            content = a.findViewById(android.R.id.content);
            overlay = new FloatMapOverlay(a);
        }

        void start() {
            content.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
            overlay.start();
        }

        void stop() {
            overlay.stop();
            content.removeView(overlay);
        }
    }
}
