package com.caltcoder.snapchat;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

/**
 * Runtime feature switches for Morphe Snapchat patches.
 * Preference values are stored in SharedPreferences and configurable
 * via the in-app SettingsActivity.
 */
public final class Features {
    private Features() {}

    public static final String PREFS = "com.caltcoder.snapchat";

    public static final String ADS = "ads";
    public static final String GAMES_TAB = "games_tab";
    public static final String MAP_TAB = "map_tab";
    public static final String STORIES_TAB = "stories_tab";
    public static final String SPOTLIGHT_TAB = "spotlight_tab";
    public static final String MY_AI = "my_ai";
    public static final String TEAM_SNAPCHAT = "team_snapchat";
    public static final String LOCATION = "location";
    public static final String AMOLED = "amoled";

    // New features requested by Morphe community
    public static final String MEDIA_DOWNLOAD = "media_download";
    public static final String HIDE_UPSELLS = "hide_upsells";
    public static final String CLEAN_LINKS = "clean_links";
    public static final String STEALTH_MODE = "stealth_mode";

    private static volatile Application app;
    private static volatile String cameraLabel = "";

    public static void attach(Application application) {
        app = application;
    }

    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean defaultOn(String key) {
        switch (key) {
            case GAMES_TAB:
            case MAP_TAB:
            case STORIES_TAB:
            case SPOTLIGHT_TAB:
            case LOCATION:
                return false;
            case ADS:
            case MY_AI:
            case TEAM_SNAPCHAT:
            case AMOLED:
            case MEDIA_DOWNLOAD:
            case HIDE_UPSELLS:
            case CLEAN_LINKS:
            case STEALTH_MODE:
            default:
                return true;
        }
    }

    public static boolean isOn(String key) {
        try {
            return app == null ? defaultOn(key) : prefs(app).getBoolean(key, defaultOn(key));
        } catch (RuntimeException error) {
            return defaultOn(key);
        }
    }

    // Bytecode Hook endpoints

    public static boolean blockAds() {
        return isOn(ADS);
    }

    public static boolean blockLocation() {
        return isOn(LOCATION);
    }

    public static boolean isMediaDownloadEnabled() {
        return isOn(MEDIA_DOWNLOAD);
    }

    public static boolean isHideUpsellsEnabled() {
        return isOn(HIDE_UPSELLS);
    }

    public static boolean isCleanLinksEnabled() {
        return isOn(CLEAN_LINKS);
    }

    public static boolean isStealthModeEnabled() {
        return isOn(STEALTH_MODE);
    }

    public static Object gamesPlugin(Object plugin) {
        return isOn(GAMES_TAB) ? null : plugin;
    }

    public static void setCameraLabel(String label) {
        cameraLabel = label != null ? label : "";
    }

    public static String gamesFallbackLabel() {
        return isOn(GAMES_TAB) ? cameraLabel : "";
    }

    public static boolean keepGamesButton(boolean present) {
        return present && !isOn(GAMES_TAB);
    }
}
