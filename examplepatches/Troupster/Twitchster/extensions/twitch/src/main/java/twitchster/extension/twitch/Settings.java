package twitchster.extension.twitch;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * The switches of Twitchster's settings screen. A feature works when its patch was applied
 * (see Tweaks) and its switch is on; every switch starts on. Values are read into fields
 * once, as some are asked for on every touch or layout pass.
 */
final class Settings {
    static final String SIDE_BARS = "side_bars";
    static final String FULL_WIDTH = "full_width";
    static final String CHAT_POPUP = "chat_popup";
    static final String WARNINGS = "warnings";
    static final String TOP_SWIPE = "top_swipe";
    static final String HOME_LANDSCAPE = "home_landscape";
    static final String CLASSIC_HOME = "classic_home";
    static final String REMOVE_LIVE = "remove_live";
    static final String HIDE_SIDEBAR = "hide_sidebar";
    static final String LARGE_CARDS = "large_cards";
    static final String HIDE_HEADERS = "hide_headers";
    static final String HIDE_NAV = "hide_nav";
    static final String SORT_VIEWERS = "sort_viewers";
    static final String DECLINE_ADS = "decline_ads";
    static final String EXO_BACKEND = "exo_backend";
    static final String ANONYMOUS_STREAM = "anonymous_stream";
    static final String PLAYER_SWIPES = "player_swipes";
    static final String QUALITY_PER_NETWORK = "quality_per_network";
    static final String CHAT_ABOVE_KEYBOARD = "chat_above_keyboard";
    static final String COLUMNS = "columns";

    /** Cards across the Following tab in landscape. The list is a grid of 6 units, hence these. */
    static final int[] COLUMN_CHOICES = {1, 2, 3, 6};
    private static final int DEFAULT_COLUMNS = 6;

    private static final java.util.concurrent.ConcurrentHashMap<String, Boolean> VALUES =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile SharedPreferences preferences;
    private static volatile int columns = DEFAULT_COLUMNS;

    private Settings() {
    }

    static void load(Context context) {
        try {
            SharedPreferences loaded = context.getSharedPreferences("twitchster", Context.MODE_PRIVATE);
            for (java.util.Map.Entry<String, ?> entry : loaded.getAll().entrySet()) {
                if (entry.getValue() instanceof Boolean) VALUES.put(entry.getKey(), (Boolean) entry.getValue());
            }
            columns = loaded.getInt(COLUMNS, DEFAULT_COLUMNS);
            preferences = loaded;
        } catch (Throwable ignored) {
        }
    }

    static boolean on(String key) {
        Boolean value = VALUES.get(key);
        return value == null || value;
    }

    static void set(String key, boolean value) {
        VALUES.put(key, value);
        SharedPreferences store = preferences;
        if (store != null) store.edit().putBoolean(key, value).apply();
    }

    static SharedPreferences store() {
        return preferences;
    }

    static int columns() {
        return columns;
    }

    static void setColumns(int value) {
        columns = value;
        SharedPreferences store = preferences;
        if (store != null) store.edit().putInt(COLUMNS, value).apply();
    }
}
