package app.template.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;

/** Shared-preference file and keys backing every Nezumi option. */
public final class NezumiPrefs {
    private NezumiPrefs() { }

    private static final String NAME = "nezumi_settings";
    public static final String REACTION = "unlock_icon_react";
    public static final String HIDE_TYPING = "hide_text_typing";
    public static final String HIDE_READ_RECEIPTS = "hide_read_receipts";
    /** Child of {@link #HIDE_READ_RECEIPTS}: whether the chat toolbar shows the Mark as read button. */
    public static final String SHOW_MARK_AS_READ_BUTTON = "show_mark_as_read_button";
    public static final String HIDE_DELIVERY_RECEIPTS = "hide_delivery_receipts";
    public static final String BYPASS_CONVERSATION_PROTECTION = "bypass_conversation_protection";
    public static final String RICH_TEXT = "rich_text_toolbar";
    /** Whether the formatting toolbar above the composer is open; global, remembered across chats. */
    public static final String RICH_TEXT_TOOLBAR_OPEN = "rich_text_toolbar_open";
    public static final String HIDE_MEDIA_BOX = "hide_media_box";
    public static final String HIDE_BUSINESS_BOX = "hide_business_box";
    public static final String HIDE_OA_MESSAGES = "hide_oa_messages";
    public static final String MUTE_OA_MESSAGES = "mute_oa_messages";
    public static final String OA_MUTED_UIDS = "oa_muted_uids:";
    public static final String OA_KNOWN_UIDS = "oa_known_uids:";
    /** Global "Block @All in muted chats"; per-group overrides under {@link #MUTE_ALL_GROUP_OVERRIDE} win over it. */
    public static final String MUTE_ALL_IN_MUTED_GROUPS = "mute_mention_all_muted_groups";
    /** Prefix of a per-group override, followed by "account:group_id"; value "block" or "allow". Local only. */
    public static final String MUTE_ALL_GROUP_OVERRIDE = "mute_all_override:";
    public static final String HIDE_MESSAGE_ADS = "hide_message_ads";
    public static final String HIDE_FEED_ADS = "hide_feed_ads";
    public static final String KEEP_RECALLED_MESSAGES = "keep_recalled_messages";
    public static final String HIDE_ONLINE_STATUS = "hide_online_status";
    public static final String HIDE_DISCOVERY = "hide_discovery";
    public static final String CALL_RECORDING = "call_recording_button";
    /** SAF tree URI of the chosen recordings folder; absent or empty means Music/ZaloRecordings. */
    public static final String CALL_RECORDING_FOLDER = "call_recording_folder";
    /** Cache of the selected launcher icon key (original, nature, glitch, pixel, custom); the enabled alias is the source of truth. */
    public static final String APP_ICON = "app_icon";
    public static final String TRUE_BLACK_CALL_SCREEN = "true_black_call_screen";
    /** "Detailed logging": info and warning lines go to the bug-log file too. Keeps the key of the old on/off toggle. */
    public static final String BUG_LOG_DETAILED = "bug_log_enabled";
    /** "Turn off bug log completely": not even errors and crashes are recorded. */
    public static final String BUG_LOG_OFF = "bug_log_off";
    public static final String BUG_LOG_EXIT_SEEN = "bug_log_exit_seen";
    static final String SAVED_ONLINE_SHARING = "saved_online_sharing";

    public static SharedPreferences of(Context context) {
        return context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    /** Reads a boolean option; a missing context means the option is treated as off. */
    public static boolean bool(Context context, String key, boolean fallback) {
        return context != null && of(context).getBoolean(key, fallback);
    }
}
