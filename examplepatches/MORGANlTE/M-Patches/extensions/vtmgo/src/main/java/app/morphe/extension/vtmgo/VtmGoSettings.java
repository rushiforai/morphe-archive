package app.morphe.extension.vtmgo;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Central SharedPreferences-backed configuration for M-Patches on VTM GO.
 * Initialized lazily from any Context (Application or Activity).
 */
public final class VtmGoSettings {

    public static final String REPO_URL = "https://github.com/MORGANlTE/M-Patches";
    public static final String PATCHES_VERSION = "1.2.3";
    private static final String PREFS_NAME = "morphe_vtmgo_settings";

    // Player & Playback
    public static final String KEY_BACKGROUND_PLAY = "background_play";
    public static final String KEY_PIP_ENABLED = "pip_enabled";
    public static final String KEY_PLAYBACK_SPEED = "playback_speed";
    public static final String KEY_PLAYER_OVERLAY = "player_overlay";
    public static final String KEY_SWIPE_GESTURES = "swipe_gestures";
    public static final String KEY_SEEK_INTERVAL_SEC = "seek_interval_sec";
    public static final String KEY_ASPECT_RATIO_MODE = "aspect_ratio_mode";
    public static final String KEY_VIDEO_QUALITY_MODE = "video_quality_mode";
    public static final String KEY_PERSIST_SUBTITLES = "persist_subtitles";
    public static final String KEY_SAVED_SUBTITLE_ENABLED = "saved_subtitle_enabled";
    public static final String KEY_SAVED_SUBTITLE_LANG = "saved_subtitle_lang";
    public static final String KEY_SUBTITLE_SCALE = "subtitle_scale";
    public static final String KEY_SUBTITLE_BG_OPACITY = "subtitle_bg_opacity";

    // UI & VTM GO+ Cleanup
    public static final String KEY_HIDE_UPSELL_BANNERS = "hide_upsell_banners";
    public static final String KEY_HIDE_EXCLUSIVE_PLUS_ROWS = "hide_exclusive_plus_rows";
    public static final String KEY_HIDE_PAYWALLED_ITEMS = "hide_paywalled_items";
    public static final String KEY_AMOLED_THEME = "amoled_theme";
    public static final String KEY_HIDE_TAB_KIDS = "hide_tab_kids";
    public static final String KEY_HIDE_TAB_TRENDING = "hide_tab_trending";
    public static final String KEY_HIDE_TAB_LIVE = "hide_tab_live";
    public static final String KEY_HIDE_TAB_DOWNLOADS = "hide_tab_downloads";
    public static final String KEY_STARTUP_TAB = "startup_tab";
    public static final String KEY_DISABLE_AUTOPLAY_NEXT = "disable_autoplay_next";
    public static final String KEY_DISABLE_END_RECOMMENDATIONS = "disable_end_recommendations";

    // System & QoL
    public static final String KEY_UNLOCK_ROTATION = "unlock_rotation";
    public static final String KEY_BYPASS_FORCED_UPDATE = "bypass_forced_update";

    // Aspect ratio modes
    public static final int ASPECT_FIT = 0;
    public static final int ASPECT_FILL = 1;
    public static final int ASPECT_ZOOM = 2;
    public static final int ASPECT_4_3 = 3;
    public static final int ASPECT_16_9 = 4;

    public static final String[] ASPECT_LABELS = {
            "Fit (Default)", "Fill (Stretch)", "Zoom (Crop)", "4:3", "16:9"
    };

    // Quality modes (max height in px; 0 = Auto, -1 = Force Max)
    public static final int QUALITY_AUTO = 0;
    public static final int QUALITY_FORCE_MAX = -1;
    public static final int[] QUALITY_VALUES = {
            QUALITY_AUTO, QUALITY_FORCE_MAX, 1080, 720, 480, 360
    };
    public static final String[] QUALITY_LABELS = {
            "Auto", "Force Max", "1080p", "720p", "480p", "360p"
    };

    // Playback speed presets
    public static final float[] SPEED_VALUES = {
            0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f
    };
    public static final String[] SPEED_LABELS = {
            "0.5x", "0.75x", "1.0x", "1.25x", "1.5x", "1.75x", "2.0x"
    };

    // Double-tap seek intervals (seconds)
    public static final int[] SEEK_INTERVAL_VALUES = {5, 10, 15, 20, 30};
    public static final String[] SEEK_INTERVAL_LABELS = {
            "5s", "10s (Default)", "15s", "20s", "30s"
    };

    // Startup tab values
    public static final String STARTUP_DEFAULT = "default";
    public static final String STARTUP_HOME = "home";
    public static final String STARTUP_LIVE = "live";
    public static final String STARTUP_TRENDING = "trending";
    public static final String STARTUP_MY_LIST = "my_list";
    public static final String STARTUP_PROFILE = "profile";

    public static final String[] STARTUP_VALUES = {
            STARTUP_DEFAULT, STARTUP_HOME, STARTUP_LIVE, STARTUP_TRENDING, STARTUP_MY_LIST, STARTUP_PROFILE
    };
    public static final String[] STARTUP_LABELS = {
            "App Default", "Home", "Live TV", "Trending / Shorties", "My List / Continue Watching", "Profile"
    };

    private static volatile SharedPreferences prefs;

    private VtmGoSettings() {
    }

    public static void init(Context context) {
        if (context == null) return;
        if (prefs == null) {
            synchronized (VtmGoSettings.class) {
                if (prefs == null) {
                    Context appCtx = context.getApplicationContext();
                    prefs = (appCtx != null ? appCtx : context)
                            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                }
            }
        }
    }

    private static SharedPreferences getPrefs() {
        return prefs;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        SharedPreferences p = getPrefs();
        return p != null ? p.getBoolean(key, defaultValue) : defaultValue;
    }

    public static void putBoolean(String key, boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) p.edit().putBoolean(key, value).apply();
    }

    public static int getInt(String key, int defaultValue) {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(key, defaultValue) : defaultValue;
    }

    public static void putInt(String key, int value) {
        SharedPreferences p = getPrefs();
        if (p != null) p.edit().putInt(key, value).apply();
    }

    public static float getFloat(String key, float defaultValue) {
        SharedPreferences p = getPrefs();
        return p != null ? p.getFloat(key, defaultValue) : defaultValue;
    }

    public static void putFloat(String key, float value) {
        SharedPreferences p = getPrefs();
        if (p != null) p.edit().putFloat(key, value).apply();
    }

    public static String getString(String key, String defaultValue) {
        SharedPreferences p = getPrefs();
        return p != null ? p.getString(key, defaultValue) : defaultValue;
    }

    public static void putString(String key, String value) {
        SharedPreferences p = getPrefs();
        if (p != null) p.edit().putString(key, value).apply();
    }

    // Convenience typed getters used directly from Smali hooks
    public static boolean isBackgroundPlayEnabled() {
        return getBoolean(KEY_BACKGROUND_PLAY, true);
    }

    public static boolean isPipEnabled() {
        return getBoolean(KEY_PIP_ENABLED, true);
    }

    public static float getPlaybackSpeed() {
        return getFloat(KEY_PLAYBACK_SPEED, 1.0f);
    }

    public static boolean isPlayerOverlayEnabled() {
        return getBoolean(KEY_PLAYER_OVERLAY, true);
    }

    public static boolean isSwipeGesturesEnabled() {
        return getBoolean(KEY_SWIPE_GESTURES, true);
    }

    public static double getSeekIntervalSeconds() {
        return (double) getInt(KEY_SEEK_INTERVAL_SEC, 10);
    }

    public static int getAspectRatioMode() {
        return getInt(KEY_ASPECT_RATIO_MODE, ASPECT_FIT);
    }

    public static int getVideoQualityMode() {
        return getInt(KEY_VIDEO_QUALITY_MODE, QUALITY_FORCE_MAX);
    }

    public static boolean isPersistSubtitlesEnabled() {
        return getBoolean(KEY_PERSIST_SUBTITLES, true);
    }

    public static float getSubtitleScale() {
        return getFloat(KEY_SUBTITLE_SCALE, 1.0f);
    }

    public static int getSubtitleBgOpacity() {
        return getInt(KEY_SUBTITLE_BG_OPACITY, 66);
    }

    public static boolean isHideUpsellBannersEnabled() {
        return getBoolean(KEY_HIDE_UPSELL_BANNERS, true);
    }

    public static boolean isHideExclusivePlusRowsEnabled() {
        return getBoolean(KEY_HIDE_EXCLUSIVE_PLUS_ROWS, true);
    }

    public static boolean isHidePaywalledItemsEnabled() {
        return getBoolean(KEY_HIDE_PAYWALLED_ITEMS, false);
    }

    public static boolean isAmoledThemeEnabled() {
        return getBoolean(KEY_AMOLED_THEME, false);
    }

    public static boolean isDisableAutoPlayNextEnabled() {
        return getBoolean(KEY_DISABLE_AUTOPLAY_NEXT, false);
    }

    public static boolean isDisableEndRecommendationsEnabled() {
        return getBoolean(KEY_DISABLE_END_RECOMMENDATIONS, false);
    }

    public static boolean isUnlockRotationEnabled() {
        return getBoolean(KEY_UNLOCK_ROTATION, false);
    }

    public static boolean isBypassForcedUpdateEnabled() {
        return getBoolean(KEY_BYPASS_FORCED_UPDATE, true);
    }

    public static String getStartupTab() {
        return getString(KEY_STARTUP_TAB, STARTUP_DEFAULT);
    }
}
