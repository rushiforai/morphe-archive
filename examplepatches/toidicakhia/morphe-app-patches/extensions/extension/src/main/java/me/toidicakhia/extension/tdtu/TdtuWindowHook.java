package me.toidicakhia.extension.tdtu;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;

import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;

/**
 * Activity lifecycle hook for M3E system bar styling, Classic UI light-bar reset, and keep-screen-on.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class TdtuWindowHook {

    private static final int LIGHT_SURFACE_COLOR = 0xFFFFFFFF;
    private static final int DARK_FALLBACK_NAV_COLOR = 0xFF000000;

    private static volatile boolean appliedM3eBars = false;

    private TdtuWindowHook() {
    }

    public static void markM3eBarsApplied() {
        appliedM3eBars = true;
    }

    static boolean isM3eBarsAppliedForTest() {
        return appliedM3eBars;
    }

    static void resetForTest() {
        appliedM3eBars = false;
    }

    public static void onCreateStart(Activity activity) {
        if (activity == null) {
            return;
        }
        TdtuRuntimeConfig.lastSystemNight = TdtuRuntimeConfig.isSystemNight(activity);
        if (TdtuRuntimeConfig.settingsMenuEnabled || TdtuRuntimeConfig.m3eUiEnabled) {
            try {
                TdtuPreferences.init(activity);
            } catch (Throwable ignored) {
            }
        }
    }

    public static void applyOnCreate(Activity activity) {
        applyWindowPreferences(activity);
    }

    public static void applyOnResume(Activity activity) {
        applyWindowPreferences(activity);
    }

    public static void applyWindowPreferences(Activity activity) {
        if (activity == null) {
            return;
        }
        TdtuRuntimeConfig.lastSystemNight = TdtuRuntimeConfig.isSystemNight(activity);

        Window window;
        try {
            window = activity.getWindow();
        } catch (Throwable ignored) {
            return;
        }
        if (window == null) {
            return;
        }

        View decor = null;
        try {
            decor = window.getDecorView();
        } catch (Throwable ignored) {
        }

        if (TdtuRuntimeConfig.m3eUiEnabled && tryApplyM3eSystemBars(activity)) {
            appliedM3eBars = true;
            applyKeepScreenOnFlag(window);
            return;
        }

        if (appliedM3eBars) {
            int navColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? LIGHT_SURFACE_COLOR
                    : DARK_FALLBACK_NAV_COLOR;
            applySurfaceColors(window, decor, LIGHT_SURFACE_COLOR, navColor);
            setSystemBarLightAppearance(window, decor, true);
            appliedM3eBars = false;
        }

        applyKeepScreenOnFlag(window);
    }

    private static void applyKeepScreenOnFlag(Window window) {
        try {
            if (TdtuRuntimeConfig.keepScreenOn) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean tryApplyM3eSystemBars(Activity activity) {
        try {
            return TdtuM3eHost.applySystemBarsIfActive(activity);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean tryApplyM3eSystemBars(Window window) {
        try {
            return TdtuM3eHost.applySystemBarsIfActive(window);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void onSystemUiOverlayStyleApplied(Window window) {
        if (window == null) {
            return;
        }
        Context context = null;
        try {
            context = window.getContext();
        } catch (Throwable ignored) {
        }
        boolean systemNight = context != null
                ? TdtuRuntimeConfig.isSystemNight(context)
                : TdtuRuntimeConfig.lastSystemNight;
        TdtuRuntimeConfig.lastSystemNight = systemNight;

        if (TdtuRuntimeConfig.m3eUiEnabled) {
            tryApplyM3eSystemBars(window);
        }
    }

    private static void applySurfaceColors(Window window, View decor, int surfaceColor, int navBarColor) {
        try {
            window.setBackgroundDrawable(new ColorDrawable(surfaceColor));
        } catch (Throwable ignored) {
        }
        try {
            window.setStatusBarColor(surfaceColor);
        } catch (Throwable ignored) {
        }
        try {
            window.setNavigationBarColor(navBarColor);
        } catch (Throwable ignored) {
        }
        if (decor != null) {
            try {
                decor.setBackgroundColor(surfaceColor);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void setSystemBarLightAppearance(Window window, View decor, boolean light) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Api30Helper.setLightSystemBars(window, light);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && decor != null) {
                int mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    mask |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                int flags = decor.getSystemUiVisibility();
                decor.setSystemUiVisibility(light ? (flags | mask) : (flags & ~mask));
            }
        } catch (Throwable ignored) {
        }
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30Helper {
        static void setLightSystemBars(Window window, boolean light) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(light ? mask : 0, mask);
            }
        }
    }
}
