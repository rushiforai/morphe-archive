package app.aqua.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;

/** Shared-preference file, keys and defaults backing every Aqua option. */
public final class AquaPrefs {
    private AquaPrefs() { }

    private static final String NAME = "aqua_settings";

    public static final String REACTION = "unlock_icon_react";
    public static final String HIDE_READ_RECEIPTS = "hide_read_receipts";
    public static final String SHOW_MARK_AS_READ_BUTTON = "show_mark_as_read_button";
    public static final String BYPASS_CONVERSATION_PROTECTION = "bypass_conversation_protection";
    public static final String HIDE_MESSAGE_ADS = "hide_message_ads";
    public static final String HIDE_FEED_ADS = "hide_feed_ads";
    public static final String HIDE_ZALO_VIDEO_ADS = "hide_zalo_video_ads";
    public static final String KEEP_RECALLED_MESSAGES = "keep_recalled_messages";
    public static final String HIDE_ONLINE_STATUS = "hide_online_status";
    public static final String LIQUID_GLASS_NAV_BAR = "liquid_glass_nav_bar";
    public static final String LIQUID_GLASS_STYLE = "liquid_glass_style";
    public static final String LIQUID_GLASS_TRANSPARENCY = "liquid_glass_transparency";

    public static final int GLASS_STYLE_CLASSIC = 0;
    public static final int GLASS_STYLE_LIQUID = 1;
    public static final String UNLOCK_ORIGINAL_PHOTOS = "unlock_original_photos";
    public static final String HIDE_TYPING_INDICATOR = "hide_typing_indicator";
    public static final String CONFIRM_BEFORE_CALLING = "confirm_before_calling";
    public static final String PREVIEW_CHAT_ON_LONG_PRESS = "preview_chat_on_long_press";
    public static final String HIDE_DISCOVERY_TAB = "hide_discovery_tab";
    public static final String HIDE_VIDEO_TAB = "hide_video_tab";
    public static final String HIDE_TIMELINE_TAB = "hide_timeline_tab";
    public static final String DISABLE_UPDATE_POPUPS = "disable_update_popups";
    public static final String CHECK_PATCH_UPDATES = "check_patch_updates";
    public static final String LAST_UPDATE_CHECK_TS = "last_update_check_ts";
    public static final String IGNORED_UPDATE_VERSION = "ignored_update_version";
    public static final String UNLOCK_ZCLOUD = "unlock_zcloud";
    public static final String UNLOCK_ZSTYLE = "unlock_zstyle";
    public static final String FOLDABLE_TWO_COLUMN = "foldable_two_column";
    public static final String FOLDABLE_TWO_COLUMN_LANDSCAPE = "foldable_two_column_landscape";
    public static final String FOLDABLE_SPLIT_RATIO = "foldable_split_ratio";
    public static final String ZALO_APP_ICON = "zalo_app_icon";
    public static final String ZALO_APP_ICON_SYNC_NOTIF = "zalo_app_icon_sync_notif";
    public static final String CALL_RECORDING_ENABLED = "call_recording_enabled";
    public static final String CALL_RECORDING_AUTO = "call_recording_auto";
    public static final String CALL_RECORDING_FORMAT = "call_recording_format";
    public static final String CALL_RECORDING_BITRATE = "call_recording_bitrate";
    static final String SAVED_ONLINE_SHARING = "saved_online_sharing";

    public static final int CALL_FORMAT_AAC = 0;
    public static final int CALL_FORMAT_OPUS = 1;

    public static final boolean DEFAULT_REACTION = true;
    public static final boolean DEFAULT_HIDE_READ_RECEIPTS = true;
    public static final boolean DEFAULT_SHOW_MARK_AS_READ_BUTTON = true;
    public static final boolean DEFAULT_BYPASS_CONVERSATION_PROTECTION = true;
    public static final boolean DEFAULT_KEEP_RECALLED_MESSAGES = true;
    public static final boolean DEFAULT_HIDE_FEED_ADS = true;
    public static final boolean DEFAULT_HIDE_MESSAGE_ADS = true;
    public static final boolean DEFAULT_HIDE_ZALO_VIDEO_ADS = true;
    // Online status toggle syncs server-side sharing preference when turned on in Aqua Settings.
    public static final boolean DEFAULT_HIDE_ONLINE_STATUS = false;
    public static final boolean DEFAULT_LIQUID_GLASS_NAV_BAR = true;
    public static final int DEFAULT_LIQUID_GLASS_STYLE = GLASS_STYLE_LIQUID;
    public static final int DEFAULT_LIQUID_GLASS_TRANSPARENCY = 85;
    public static final boolean DEFAULT_UNLOCK_ORIGINAL_PHOTOS = true;
    public static final boolean DEFAULT_HIDE_TYPING_INDICATOR = true;
    public static final boolean DEFAULT_CONFIRM_BEFORE_CALLING = true;
    public static final boolean DEFAULT_PREVIEW_CHAT_ON_LONG_PRESS = true;
    public static final boolean DEFAULT_HIDE_DISCOVERY_TAB = true;
    public static final boolean DEFAULT_HIDE_VIDEO_TAB = true;
    public static final boolean DEFAULT_HIDE_TIMELINE_TAB = false;
    public static final boolean DEFAULT_DISABLE_UPDATE_POPUPS = true;
    public static final boolean DEFAULT_CHECK_PATCH_UPDATES = true;
    public static final boolean DEFAULT_UNLOCK_ZCLOUD = false;
    public static final boolean DEFAULT_UNLOCK_ZSTYLE = true;
    public static final boolean DEFAULT_FOLDABLE_TWO_COLUMN = true;
    public static final boolean DEFAULT_FOLDABLE_TWO_COLUMN_LANDSCAPE = false;
    public static final int DEFAULT_FOLDABLE_SPLIT_RATIO = 38;
    public static final String DEFAULT_ZALO_APP_ICON = "default";
    public static final boolean DEFAULT_ZALO_APP_ICON_SYNC_NOTIF = true;
    public static final boolean DEFAULT_CALL_RECORDING_ENABLED = true;
    public static final boolean DEFAULT_CALL_RECORDING_AUTO = false;
    public static final int DEFAULT_CALL_RECORDING_FORMAT = CALL_FORMAT_AAC;
    public static final int DEFAULT_CALL_RECORDING_BITRATE = 128;

    public static SharedPreferences of(Context context) {
        return context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    /** Reads a boolean option; a missing context means the option is treated as off. */
    public static boolean bool(Context context, String key, boolean fallback) {
        return context != null && of(context).getBoolean(key, fallback);
    }

    public static int getInt(Context context, String key, int fallback) {
        return context == null ? fallback : of(context).getInt(key, fallback);
    }
}
