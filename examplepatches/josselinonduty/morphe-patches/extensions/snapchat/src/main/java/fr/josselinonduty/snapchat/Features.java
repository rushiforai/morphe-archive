package fr.josselinonduty.snapchat;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

/**
 * Runtime switches for the applied patches, changed in the patch settings screen. A switch
 * defaults to on unless {@link #defaultOn} says otherwise.
 */
public final class Features {
    private Features() {}

    static final String PREFS = "fr.josselinonduty.snapchat";

    static final String ADS = "ads";
    static final String GAMES_TAB = "games_tab";
    static final String MAP_TAB = "map_tab";
    static final String STORIES_TAB = "stories_tab";
    static final String SPOTLIGHT_TAB = "spotlight_tab";
    static final String MY_AI = "my_ai";
    static final String HIDE_GAMES = "hide_games";
    static final String TEAM_SNAPCHAT = "team_snapchat";
    static final String LOCATION = "location";
    static final String AMOLED = "amoled";
    static final String PLUS = "snapchat_plus";
    static final String DEVELOPER = "developer_mode";

    private static volatile Application app;
    private static volatile String cameraLabel = "";

    static void attach(Application application) {
        app = application;
    }

    /** Null until the Application is created. */
    static Application app() {
        return app;
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** The tab removals and the location block wait for the user to turn them on. */
    static boolean defaultOn(String key) {
        switch (key) {
            case GAMES_TAB:
            case MAP_TAB:
            case STORIES_TAB:
            case SPOTLIGHT_TAB:
            case LOCATION:
            case PLUS:
            case DEVELOPER:
                return false;
            default:
                return true;
        }
    }

    static boolean isOn(String key) {
        try {
            return app == null ? defaultOn(key) : prefs(app).getBoolean(key, defaultOn(key));
        } catch (RuntimeException error) {
            return defaultOn(key); // Called before the Application has a base context.
        }
    }

    // Hooks called from patched bytecode.

    public static boolean blockAds() {
        return isOn(ADS);
    }

    /** Snapchat+ state comes from the server's config; while faked it is the local default. */
    public static boolean plusState() {
        return isOn(PLUS);
    }

    /** Analytics carry the subscription tier, so they stay off while Snapchat+ is faked. */
    public static boolean blockAnalytics() {
        return isOn(PLUS);
    }

    public static boolean blockLocation() {
        return isOn(LOCATION);
    }

    public static Object gamesPlugin(Object plugin) {
        return isOn(GAMES_TAB) ? null : plugin;
    }

    public static void setCameraLabel(String label) {
        cameraLabel = label;
    }

    /** The Camera tab's label when it has no Games plugin. */
    public static String gamesFallbackLabel() {
        return isOn(GAMES_TAB) ? cameraLabel : "";
    }

    public static boolean keepGamesButton(boolean present) {
        return present && !isOn(GAMES_TAB);
    }
}
