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
import android.content.pm.ActivityInfo;
import android.os.Build;
import android.view.View;
import android.view.Window;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime controller for Screen Orientation Lock and Immersive Fullscreen Mode on MapsActivity.
 * 100% Non-Root, API 26 compatible (uses reflection for API 30+ WindowInsetsController).
 */
public final class MapsDisplayControl {
    public static final int ORIENT_AUTO = 0;
    public static final int ORIENT_PORTRAIT = 1;
    public static final int ORIENT_LANDSCAPE = 2;
    public static final int ORIENT_REVERSE_LANDSCAPE = 3;
    public static final int ORIENT_FULL_SENSOR = 4;
    public static final int ORIENT_SENSOR_LANDSCAPE = 5;

    private static final int IMMERSIVE_LEGACY_FLAGS =
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;

    private static final Map<Activity, Boolean> ORIENTATION_OWNED =
            Collections.synchronizedMap(new WeakHashMap<Activity, Boolean>());
    private static final Map<Window, Boolean> IMMERSIVE_OWNED =
            Collections.synchronizedMap(new WeakHashMap<Window, Boolean>());

    private MapsDisplayControl() {}

    public static int clampOrientationMode(int mode) {
        if (mode < ORIENT_AUTO || mode > ORIENT_SENSOR_LANDSCAPE) return ORIENT_AUTO;
        return mode;
    }

    public static int toActivityInfoOrientation(int mode) {
        switch (clampOrientationMode(mode)) {
            case ORIENT_PORTRAIT:
                return ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
            case ORIENT_LANDSCAPE:
                return ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
            case ORIENT_REVERSE_LANDSCAPE:
                return ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
            case ORIENT_FULL_SENSOR:
                return ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR;
            case ORIENT_SENSOR_LANDSCAPE:
                return ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
            default:
                return ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        }
    }

    public static void onResume(Activity activity) {
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            if (!ZaxorMapsPrefs.displayControlPatched()) return;
            applyOrientation(activity);
            applyImmersive(activity);
        } catch (Throwable ignored) {}
    }

    public static void onWindowFocusChanged(Activity activity, boolean hasFocus) {
        if (!hasFocus || !MapsWindowSecurity.isMainMapsActivity(activity)) return;
        try {
            if (!ZaxorMapsPrefs.displayControlPatched()) return;
            applyImmersive(activity);
        } catch (Throwable ignored) {}
    }

    private static void applyOrientation(Activity activity) {
        int mode = (!ZaxorMapsPrefs.isMasterPaused()) ? clampOrientationMode(ZaxorMapsPrefs.ORIENTATION_MODE) : ORIENT_AUTO;
        if (mode != ORIENT_AUTO) {
            int target = toActivityInfoOrientation(mode);
            if (activity.getRequestedOrientation() != target) {
                try {
                    activity.setRequestedOrientation(target);
                } catch (IllegalStateException ignored) {
                    return;
                }
            }
            ORIENTATION_OWNED.put(activity, Boolean.TRUE);
            ZaxorMapsPrefs.recordHit("display.orientation");
        } else if (Boolean.TRUE.equals(ORIENTATION_OWNED.get(activity))) {
            try {
                activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
                ORIENTATION_OWNED.remove(activity);
            } catch (IllegalStateException ignored) {}
        }
    }

    @SuppressWarnings("deprecation")
    private static void applyImmersive(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) return;
        boolean wantImmersive = !ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.IMMERSIVE_MODE;
        if (wantImmersive) {
            if (Build.VERSION.SDK_INT >= 30 && applyImmersiveApi30(window, true)) {
                IMMERSIVE_OWNED.put(window, Boolean.TRUE);
                ZaxorMapsPrefs.recordHit("display.immersive");
                return;
            }
            View decor = window.getDecorView();
            if (decor != null) {
                decor.setSystemUiVisibility(decor.getSystemUiVisibility() | IMMERSIVE_LEGACY_FLAGS);
                IMMERSIVE_OWNED.put(window, Boolean.TRUE);
                ZaxorMapsPrefs.recordHit("display.immersive");
            }
        } else if (Boolean.TRUE.equals(IMMERSIVE_OWNED.remove(window))) {
            if (Build.VERSION.SDK_INT >= 30) {
                applyImmersiveApi30(window, false);
            }
            // Always clear legacy flags too in case an earlier API 30 fallback set them.
            View decor = window.getDecorView();
            if (decor != null) {
                decor.setSystemUiVisibility(decor.getSystemUiVisibility() & ~IMMERSIVE_LEGACY_FLAGS);
            }
        }
    }

    private static boolean applyImmersiveApi30(Window window, boolean hide) {
        try {
            Object ctrl = app.zaxor.aurora.AuroraReflectCache.invoke(window, "getInsetsController");
            if (ctrl == null) return false;
            Class<?> ctrlIface = app.zaxor.aurora.AuroraReflectCache.findClass("android.view.WindowInsetsController");
            Class<?> typeCls = app.zaxor.aurora.AuroraReflectCache.findClass("android.view.WindowInsets$Type");
            if (ctrlIface == null || typeCls == null) return false;
            Object barsObj = app.zaxor.aurora.AuroraReflectCache.invokeStatic(typeCls, "systemBars", new Class<?>[0], new Object[0]);
            if (!(barsObj instanceof Integer)) return false;
            int systemBars = (Integer) barsObj;
            if (hide) {
                // BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE = 2
                Method setBeh = app.zaxor.aurora.AuroraReflectCache.findPublicMethod(ctrlIface, "setSystemBarsBehavior", int.class);
                if (setBeh != null) setBeh.invoke(ctrl, 2);
                Method hideM = app.zaxor.aurora.AuroraReflectCache.findPublicMethod(ctrlIface, "hide", int.class);
                if (hideM != null) hideM.invoke(ctrl, systemBars);
            } else {
                Method showM = app.zaxor.aurora.AuroraReflectCache.findPublicMethod(ctrlIface, "show", int.class);
                if (showM != null) showM.invoke(ctrl, systemBars);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
