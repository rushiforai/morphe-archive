package app.aqua.extension.messenger.settings;

import android.content.Context;
import android.content.SharedPreferences;

import app.aqua.extension.messenger.shared.MessengerEnv;

/** Shared-preference file, keys, and defaults backing every Aqua Messenger option. */
public final class MessengerPrefs {
    private MessengerPrefs() { }

    private static final String NAME = "aqua_messenger_settings";

    // Privacy
    public static final String HIDE_READ_RECEIPTS = "hide_read_receipts";
    public static final String HIDE_TYPING_INDICATOR = "hide_typing_indicator";
    public static final String ANONYMOUS_STORY_VIEW = "anonymous_story_view";
    public static final String DISABLE_SCREENSHOT_DETECTION = "disable_screenshot_detection";
    public static final String ALLOW_SCREENSHOTS = "allow_screenshots";
    public static final String KEEP_UNSENT = "keep_unsent";
    public static final String APPEAR_OFFLINE = "appear_offline";

    // Ad Blocker & Clean UI
    public static final String HIDE_INBOX_ADS = "hide_inbox_ads";
    public static final String HIDE_META_AI = "hide_meta_ai";
    public static final String HIDE_STORIES_TRAY = "hide_stories_tray";
    public static final String HIDE_STORIES_TAB = "hide_stories_tab";
    public static final String HIDE_CALLS_TAB = "hide_calls_tab";
    public static final String HIDE_PEOPLE_TAB = "hide_people_tab";
    public static final String HIDE_GAMES_TAB = "hide_games_tab";

    // Chat UX & Utilities
    public static final String PREVIEW_CHAT_ON_LONG_PRESS = "preview_chat_on_long_press";
    public static final String BIGGER_CHAT_PREVIEW = "bigger_chat_preview";
    public static final String CONFIRM_BEFORE_CALLING = "confirm_before_calling";
    public static final String OPEN_LINKS_EXTERNAL = "open_links_external";
    public static final String CLEAN_TRACKING_LINKS = "clean_tracking_links";
    public static final String DISABLE_UPDATE_PROMPTS = "disable_update_prompts";
    public static final String CHECK_PATCH_UPDATES = "check_patch_updates";
    public static final String HOLD_STORIES = "hold_stories";
    public static final String ORIGINAL_VIDEO = "original_video";

    // Appearance (Bottom Tab Bar)
    public static final String LIQUID_GLASS_NAV_BAR = "liquid_glass_nav_bar";
    public static final String SEE_THROUGH_TAB_BAR = "see_through_tab_bar";
    public static final String TAB_BAR_SCROLL_AWAY = "tab_bar_scroll_away";

    // Internal state
    public static final String LAST_UPDATE_CHECK_TS = "last_update_check_ts";
    public static final String IGNORED_UPDATE_VERSION = "ignored_update_version";

    // Defaults
    public static final boolean DEFAULT_HIDE_READ_RECEIPTS = true;
    public static final boolean DEFAULT_HIDE_TYPING_INDICATOR = true;
    public static final boolean DEFAULT_ANONYMOUS_STORY_VIEW = true;
    public static final boolean DEFAULT_DISABLE_SCREENSHOT_DETECTION = true;
    public static final boolean DEFAULT_ALLOW_SCREENSHOTS = true;
    public static final boolean DEFAULT_KEEP_UNSENT = false;
    public static final boolean DEFAULT_APPEAR_OFFLINE = false;
    public static final boolean DEFAULT_HOLD_STORIES = false;
    public static final boolean DEFAULT_ORIGINAL_VIDEO = true;

    public static final boolean DEFAULT_HIDE_INBOX_ADS = true;
    public static final boolean DEFAULT_HIDE_META_AI = true;
    public static final boolean DEFAULT_HIDE_STORIES_TRAY = false;
    public static final boolean DEFAULT_HIDE_STORIES_TAB = false;
    public static final boolean DEFAULT_HIDE_CALLS_TAB = false;
    public static final boolean DEFAULT_HIDE_PEOPLE_TAB = false;
    public static final boolean DEFAULT_HIDE_GAMES_TAB = true;

    public static final boolean DEFAULT_PREVIEW_CHAT_ON_LONG_PRESS = true;
    public static final boolean DEFAULT_BIGGER_CHAT_PREVIEW = true;
    public static final boolean DEFAULT_CONFIRM_BEFORE_CALLING = true;
    public static final boolean DEFAULT_OPEN_LINKS_EXTERNAL = true;
    public static final boolean DEFAULT_CLEAN_TRACKING_LINKS = true;
    public static final boolean DEFAULT_DISABLE_UPDATE_PROMPTS = true;
    public static final boolean DEFAULT_CHECK_PATCH_UPDATES = true;

    public static final boolean DEFAULT_LIQUID_GLASS_NAV_BAR = true;
    public static final boolean DEFAULT_SEE_THROUGH_TAB_BAR = true;
    public static final boolean DEFAULT_TAB_BAR_SCROLL_AWAY = true;

    public static SharedPreferences of(Context context) {
        Context ctx = context != null ? context : MessengerEnv.appContext();
        return ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    /** Reads a boolean option using the provided context or cached Application context. */
    public static boolean bool(Context context, String key, boolean fallback) {
        Context ctx = context != null ? context : MessengerEnv.appContext();
        if (ctx == null) return fallback;
        try {
            return of(ctx).getBoolean(key, fallback);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    public static boolean bool(String key, boolean fallback) {
        return bool(null, key, fallback);
    }
}
