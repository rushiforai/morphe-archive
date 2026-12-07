package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;

/**
 * Orientation Lock (Auto / Portrait / Landscape / Reverse Landscape) and Immersive Fullscreen mode.
 */
public final class DisplayControls {
    public static final String PREF_ORIENTATION = "x0r_orientation_mode";
    public static final String PREF_IMMERSIVE = "x0r_immersive_fullscreen";

    public static final int ORIENT_AUTO = 0;
    public static final int ORIENT_PORTRAIT = 1;
    public static final int ORIENT_LANDSCAPE = 2;
    public static final int ORIENT_SENSOR_LANDSCAPE = 3;

    private DisplayControls() {}

    public static boolean enabled() {
        return Features.displayControlsPatched() && Features.isEnabled(Features.DISPLAY_CONTROLS);
    }

    public static int orientationMode() {
        SharedPreferences p = Features.preferences();
        return p == null ? ORIENT_AUTO : p.getInt(PREF_ORIENTATION, ORIENT_AUTO);
    }

    public static void setOrientationMode(int mode) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(PREF_ORIENTATION, mode).apply();
        if (mode != ORIENT_AUTO) Features.setEnabled(Features.DISPLAY_CONTROLS, true);
        apply(Utils.topActivity());
    }

    public static String orientationLabel(int mode) {
        switch (mode) {
            case ORIENT_PORTRAIT: return ChessI18n.t("Khóa Dọc", "Portrait Lock");
            case ORIENT_LANDSCAPE: return ChessI18n.t("Khóa Ngang", "Landscape Lock");
            case ORIENT_SENSOR_LANDSCAPE: return ChessI18n.t("Ngang tự xoay", "Auto Landscape");
            default: return ChessI18n.t("Tự động (Mặc định)", "Auto (System)");
        }
    }

    public static boolean immersiveEnabled() {
        SharedPreferences p = Features.preferences();
        return p != null && p.getBoolean(PREF_IMMERSIVE, false);
    }

    public static void setImmersiveEnabled(boolean on) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(PREF_IMMERSIVE, on).apply();
        if (on) Features.setEnabled(Features.DISPLAY_CONTROLS, true);
        apply(Utils.topActivity());
    }

    private static final java.util.WeakHashMap<Activity, Boolean> ORIENTATION_OVERRIDDEN = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<Activity, Boolean> IMMERSIVE_OVERRIDDEN = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<Activity, Integer> SAVED_SYS_UI_FLAGS = new java.util.WeakHashMap<>();

    @SuppressWarnings("deprecation")
    public static void apply(Activity activity) {
        if (activity == null || !Features.displayControlsPatched()) return;
        String cls = activity.getClass().getName();
        if (cls.endsWith("ChessX0RSettingsActivity") || cls.endsWith("LogsActivity") || cls.endsWith("CrashActivity")) {
            return;
        }
        if (!enabled()) {
            if (Boolean.TRUE.equals(ORIENTATION_OVERRIDDEN.remove(activity))) {
                try { activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED); } catch (Throwable ignored) {}
            }
            if (Boolean.TRUE.equals(IMMERSIVE_OVERRIDDEN.remove(activity))) {
                applyImmersive(activity, false);
            }
            return;
        }
        int mode = orientationMode();
        int desired = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        if (mode == ORIENT_PORTRAIT) desired = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
        else if (mode == ORIENT_LANDSCAPE) desired = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
        else if (mode == ORIENT_SENSOR_LANDSCAPE) desired = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
        if (desired != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
            ORIENTATION_OVERRIDDEN.put(activity, Boolean.TRUE);
            if (activity.getRequestedOrientation() != desired) {
                try {
                    activity.setRequestedOrientation(desired);
                } catch (Throwable ignored) {}
            }
        } else if (Boolean.TRUE.equals(ORIENTATION_OVERRIDDEN.remove(activity))) {
            try {
                activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            } catch (Throwable ignored) {}
        }
        if (immersiveEnabled()) {
            IMMERSIVE_OVERRIDDEN.put(activity, Boolean.TRUE);
            applyImmersive(activity, true);
        } else if (Boolean.TRUE.equals(IMMERSIVE_OVERRIDDEN.remove(activity))) {
            applyImmersive(activity, false);
        }
    }

    @SuppressWarnings("deprecation")
    private static void applyImmersive(Activity activity, boolean immersive) {
        Window window = activity.getWindow();
        if (window == null) return;
        View decor = window.getDecorView();
        if (decor == null) return;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = window.getInsetsController();
            if (c != null) {
                if (immersive) {
                    c.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                    c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                } else {
                    c.show(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                }
            }
        } else {
            if (immersive) {
                if (!SAVED_SYS_UI_FLAGS.containsKey(activity)) {
                    SAVED_SYS_UI_FLAGS.put(activity, decor.getSystemUiVisibility());
                }
                decor.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                );
            } else {
                Integer saved = SAVED_SYS_UI_FLAGS.remove(activity);
                decor.setSystemUiVisibility(saved != null ? saved : View.SYSTEM_UI_FLAG_VISIBLE);
            }
        }
    }
}
