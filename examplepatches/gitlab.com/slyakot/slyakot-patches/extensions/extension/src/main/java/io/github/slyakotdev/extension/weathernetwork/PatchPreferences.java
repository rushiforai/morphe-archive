package io.github.slyakotdev.extension.weathernetwork;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

/** In-app Patch settings for The Weather Network. */
final class PatchPreferences {
    static final String WEATHER_ONLY = "weather_only";
    static final String TRUE_BLACK_OLED = "true_black_oled";
    static final String DARK_GREY_TILES = "dark_grey_tiles";
    static final String HOME_SKY = "home_sky";

    private static volatile Context appContext;

    private PatchPreferences() {
    }

    static void setContext(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
    }

    static Context context() {
        Context context = appContext;
        if (context != null) {
            return context;
        }
        try {
            context = (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        if (context == null) {
            throw new IllegalStateException("Application context is not ready");
        }
        appContext = context;
        return context;
    }

    private static SharedPreferences preferences() {
        return context().getSharedPreferences("slyakot_patch_settings", Context.MODE_PRIVATE);
    }

    static boolean isWeatherOnly() {
        return preferences().getBoolean(WEATHER_ONLY, false);
    }

    static boolean isTrueBlackOled() {
        return preferences().getBoolean(TRUE_BLACK_OLED, false);
    }

    /** Whether True black OLED keeps tiles dark grey (default) instead of pure black. */
    static boolean isDarkGreyTiles() {
        return preferences().getBoolean(DARK_GREY_TILES, true);
    }

    /** Whether True black OLED keeps the sky picture at the top of the 8.0 home page. */
    static boolean isHomeSky() {
        return preferences().getBoolean(HOME_SKY, false);
    }

    static void set(String key, boolean on) {
        preferences().edit().putBoolean(key, on).commit();
    }
}
