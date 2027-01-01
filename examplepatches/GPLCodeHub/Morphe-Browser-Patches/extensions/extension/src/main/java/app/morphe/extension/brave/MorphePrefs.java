package app.morphe.extension.brave;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shared runtime preferences and installed-patch detector for Morphe Browser Patches.
 *
 * <p>Every toggle defaults to {@code true} so installed patches keep their existing behavior
 * unless the user turns them off in Brave Settings &rarr; Morphe Patches.
 */
public final class MorphePrefs {

    public static final String PREFS_NAME = "morphe_patches_prefs";
    public static final String MARKER_DIR = "morphe_patches";

    // Installed-patch marker IDs (written under assets/morphe_patches/<id> by each patch).
    public static final String PATCH_VIDEO_PLAYER = "video_player";
    public static final String PATCH_EXTENSIONS_TOOLBAR = "extensions_toolbar";
    public static final String PATCH_STARTUP_OPT = "startup_optimization";
    public static final String PATCH_AMOLED_THEME = "amoled_theme";
    public static final String PATCH_BRAVE_ORIGIN = "brave_origin";
    public static final String PATCH_NTP_FOUR_COLUMNS = "ntp_four_columns";
    public static final String PATCH_CUSTOM_NTP_WALLPAPER = "custom_ntp_wallpaper";

    // Video Player toggle keys.
    public static final String KEY_VP_ENABLED = "vp_enabled";
    public static final String KEY_VP_FLOATING_BAR = "vp_floating_bar";
    public static final String KEY_VP_GESTURES = "vp_gestures";
    public static final String KEY_VP_LONG_PRESS_SPEED = "vp_long_press_speed";
    public static final String KEY_VP_DOUBLE_TAP_SEEK = "vp_double_tap_seek";
    public static final String KEY_VP_FIT_TO_SCREEN = "vp_fit_to_screen";
    public static final String KEY_VP_HIDE_EXIT_BUBBLE = "vp_hide_exit_bubble";

    // Extensions Toolbar toggle keys.
    public static final String KEY_EXT_TOOLBAR_ENABLED = "ext_toolbar_enabled";
    public static final String KEY_EXT_AUTO_ENABLE_FLAG = "ext_auto_enable_flag";

    // Startup Optimization toggle key.
    public static final String KEY_STARTUP_OPT_ENABLED = "startup_opt_enabled";

    private static volatile Context sAppContext;
    private static final Map<String, Boolean> sMarkerCache = new ConcurrentHashMap<>();

    private MorphePrefs() {}

    public static void init(Context context) {
        if (context == null) return;
        if (sAppContext == null) {
            Context app = context.getApplicationContext();
            sAppContext = app != null ? app : context;
        }
    }

    public static Context getAppContext() {
        return sAppContext;
    }

    public static SharedPreferences getPrefs(Context context) {
        Context ctx = context != null ? context : sAppContext;
        if (ctx == null) return null;
        init(ctx);
        Context app = sAppContext != null ? sAppContext : ctx;
        return app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean getBool(Context context, String key, boolean defaultValue) {
        try {
            SharedPreferences prefs = getPrefs(context);
            return prefs != null ? prefs.getBoolean(key, defaultValue) : defaultValue;
        } catch (Throwable ignored) {
            return defaultValue;
        }
    }

    public static boolean getBool(String key, boolean defaultValue) {
        return getBool(sAppContext, key, defaultValue);
    }

    public static void setBool(Context context, String key, boolean value) {
        try {
            SharedPreferences prefs = getPrefs(context);
            if (prefs != null) {
                prefs.edit().putBoolean(key, value).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isPatchInstalled(Context context, String patchId) {
        if (patchId == null || patchId.isEmpty()) return false;
        Boolean cached = sMarkerCache.get(patchId);
        if (cached != null) return cached;
        Context ctx = context != null ? context : sAppContext;
        if (ctx == null) return false;
        init(ctx);
        boolean found = false;
        try {
            AssetManager assets = (sAppContext != null ? sAppContext : ctx).getAssets();
            if (assets != null) {
                try (InputStream is = assets.open(MARKER_DIR + "/" + patchId)) {
                    found = is != null;
                } catch (IOException ignored) {
                    found = false;
                }
            }
        } catch (Throwable ignored) {
            found = false;
        }
        sMarkerCache.put(patchId, found);
        return found;
    }

    public static int countInstalledPatches(Context context) {
        String[] all = {
                PATCH_VIDEO_PLAYER,
                PATCH_EXTENSIONS_TOOLBAR,
                PATCH_STARTUP_OPT,
                PATCH_BRAVE_ORIGIN,
                PATCH_AMOLED_THEME,
                PATCH_NTP_FOUR_COLUMNS,
                PATCH_CUSTOM_NTP_WALLPAPER,
        };
        int count = 0;
        for (String id : all) {
            if (isPatchInstalled(context, id)) count++;
        }
        return count;
    }

    // --- Video Player helpers ---
    public static boolean isVideoPlayerEnabled() {
        return getBool(KEY_VP_ENABLED, true);
    }

    public static boolean isVideoPlayerEnabled(Context context) {
        return getBool(context, KEY_VP_ENABLED, true);
    }

    public static boolean isVideoFloatingBarEnabled(Context context) {
        return isVideoPlayerEnabled(context) && getBool(context, KEY_VP_FLOATING_BAR, true);
    }

    public static boolean isVideoGesturesEnabled() {
        return isVideoPlayerEnabled() && getBool(KEY_VP_GESTURES, true);
    }

    public static boolean isVideoGesturesEnabled(Context context) {
        return isVideoPlayerEnabled(context) && getBool(context, KEY_VP_GESTURES, true);
    }

    public static boolean isVideoLongPressSpeedEnabled(Context context) {
        return isVideoPlayerEnabled(context) && getBool(context, KEY_VP_LONG_PRESS_SPEED, true);
    }

    public static boolean isVideoDoubleTapSeekEnabled(Context context) {
        return isVideoPlayerEnabled(context) && getBool(context, KEY_VP_DOUBLE_TAP_SEEK, true);
    }

    public static boolean isVideoFitToScreenEnabled(Context context) {
        return isVideoPlayerEnabled(context) && getBool(context, KEY_VP_FIT_TO_SCREEN, true);
    }

    public static boolean isVideoExitBubbleHidden() {
        return isVideoPlayerEnabled() && getBool(KEY_VP_HIDE_EXIT_BUBBLE, true);
    }

    public static boolean isVideoExitBubbleHidden(Context context) {
        return isVideoPlayerEnabled(context) && getBool(context, KEY_VP_HIDE_EXIT_BUBBLE, true);
    }

    public static String getVideoPlayerConfigJson(Context context) {
        boolean master = isVideoPlayerEnabled(context);
        boolean bar = master && getBool(context, KEY_VP_FLOATING_BAR, true);
        boolean gestures = master && getBool(context, KEY_VP_GESTURES, true);
        boolean longPress = master && getBool(context, KEY_VP_LONG_PRESS_SPEED, true);
        boolean doubleTap = master && getBool(context, KEY_VP_DOUBLE_TAP_SEEK, true);
        boolean fit = master && getBool(context, KEY_VP_FIT_TO_SCREEN, true);
        boolean hideBubble = master && getBool(context, KEY_VP_HIDE_EXIT_BUBBLE, true);
        return "{\"enabled\":" + master
                + ",\"floatingBar\":" + bar
                + ",\"gestures\":" + gestures
                + ",\"longPressSpeed\":" + longPress
                + ",\"doubleTapSeek\":" + doubleTap
                + ",\"fitToScreen\":" + fit
                + ",\"hideExitBubble\":" + hideBubble
                + "}";
    }

    // --- Extensions Toolbar helpers ---
    public static boolean isExtensionsToolbarEnabled(Context context) {
        return getBool(context, KEY_EXT_TOOLBAR_ENABLED, true);
    }

    public static boolean isExtensionsAutoFlagEnabled() {
        return getBool(KEY_EXT_AUTO_ENABLE_FLAG, true);
    }

    public static boolean isExtensionsAutoFlagEnabled(Context context) {
        return getBool(context, KEY_EXT_AUTO_ENABLE_FLAG, true);
    }

    // --- Startup Optimization helpers ---
    public static boolean isStartupOptEnabled() {
        return getBool(KEY_STARTUP_OPT_ENABLED, true);
    }

    public static boolean isStartupOptEnabled(Context context) {
        return getBool(context, KEY_STARTUP_OPT_ENABLED, true);
    }

    public static void resetAll(Context context) {
        try {
            SharedPreferences prefs = getPrefs(context);
            if (prefs != null) {
                prefs.edit().clear().apply();
            }
        } catch (Throwable ignored) {
        }
    }
}
