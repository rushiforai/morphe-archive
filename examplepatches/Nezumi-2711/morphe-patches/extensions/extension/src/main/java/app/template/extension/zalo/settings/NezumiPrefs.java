package app.template.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;

/** Shared-preference file and keys backing every Nezumi option. */
public final class NezumiPrefs {
    private NezumiPrefs() { }

    private static final String NAME = "nezumi_settings";
    public static final String REACTION = "unlock_icon_react";
    /** Default reaction of every chat without its own: an emoji code, e.g. {@code /-strong}, or a short text; unset = Zalo's own default. */
    public static final String DEFAULT_REACTION = "default_reaction";
    /** Prefix of a chat's own default reaction, followed by "account:conversation"; value is an emoji code or a short text. */
    public static final String CHAT_DEFAULT_REACTION = "default_reaction:";
    /** Milliseconds between reactions sent several times: 100-10000, the last one used; default 500. */
    public static final String REACTION_REPEAT_DELAY_MS = "reaction_repeat_delay_ms";
    /** Whether the user confirmed once that sending a reaction several times is at their own risk. */
    public static final String REACTION_REPEAT_ACCEPTED = "reaction_repeat_accepted";
    public static final String HIDE_TYPING = "hide_text_typing";
    public static final String HIDE_READ_RECEIPTS = "hide_read_receipts";
    /** Child of {@link #HIDE_READ_RECEIPTS}: whether the chat toolbar shows the Mark as read button. */
    public static final String SHOW_MARK_AS_READ_BUTTON = "show_mark_as_read_button";
    public static final String HIDE_DELIVERY_RECEIPTS = "hide_delivery_receipts";
    public static final String BYPASS_CONVERSATION_PROTECTION = "bypass_conversation_protection";
    public static final String RICH_TEXT = "rich_text_toolbar";
    /** Whether the formatting toolbar above the composer is open; global, remembered across chats. */
    public static final String RICH_TEXT_TOOLBAR_OPEN = "rich_text_toolbar_open";
    /** Message input lines before scrolling: 1-25 (clamped), 0 = up to the header; default 4 (Zalo's own). */
    public static final String MESSAGE_INPUT_LINES = "message_input_lines";
    /** Fold the buttons right of the message field behind an arrow; default off. */
    public static final String COLLAPSE_COMPOSER_BUTTONS = "collapse_composer_buttons";
    /** Delay before the expanded composer buttons fold again, in ms; default 5000. */
    public static final String COMPOSER_AUTO_COLLAPSE_MS = "composer_auto_collapse_ms";
    /** Children of {@link #COLLAPSE_COMPOSER_BUTTONS}: which buttons fold; all default on. */
    public static final String COLLAPSE_COMPOSER_AA = "collapse_composer_aa";
    public static final String COLLAPSE_COMPOSER_MORE = "collapse_composer_more";
    public static final String COLLAPSE_COMPOSER_MIC = "collapse_composer_mic";
    public static final String COLLAPSE_COMPOSER_PHOTO = "collapse_composer_photo";
    /** Chat header "more" button: milliseconds after expanding before the buttons collapse again; 0 = never collapse them, no "more" button; default 5000. */
    public static final String CHAT_HEADER_AUTO_COLLAPSE_MS = "chat_header_auto_collapse_ms";
    /** Send a text longer than Zalo's per-message limit as a .txt file in 1-1 chats, and raise the composer cap; default on. */
    public static final String SEND_LONG_TEXT_AS_FILE = "send_long_text_as_file";
    /** Ask before a voice, video or group call is placed; default on. */
    public static final String CONFIRM_BEFORE_CALLING = "confirm_before_calling";
    /** Show calls and missed calls as Android Live Updates; default on. */
    public static final String CALL_LIVE_UPDATES = "call_live_updates";
    /** Give every chat notification its own group instead of one shared "Zalo" bundle; default on. */
    public static final String GROUP_NOTIFICATIONS_BY_CONVERSATION = "group_notifications_by_conversation";
    /** Hide Zalo's own prompts to update itself; default on. */
    public static final String HIDE_ZALO_UPDATE_PROMPTS = "hide_zalo_update_prompts";
    /** Hide the "N" of every tab and the red dot of Discovery; default off. */
    public static final String HIDE_TAB_RED_DOTS = "hide_tab_red_dots";
    /** Hide the app review popup and the call rating screen; default off. */
    public static final String HIDE_RATING_PROMPTS = "hide_rating_prompts";
    /** Hide auto-added shortcuts, Official Account ads and trends in search; default off. */
    public static final String HIDE_SEARCH_PROMOTIONS = "hide_search_promotions";
    /** Hide friend suggestions in the Messages tab list; default off. */
    public static final String HIDE_FRIEND_SUGGESTIONS = "hide_friend_suggestions";
    /** Hide promotional chat tooltips and the HD photo and unfriend suggestions; default off. */
    public static final String HIDE_CHAT_TIPS = "hide_chat_tips";
    /** Hide the keyboard when a chat is dragged towards older messages; default off. */
    public static final String HIDE_KEYBOARD_ON_SCROLL = "hide_keyboard_on_scroll";
    /** Inset, rounded frame for the overlay mini chat (chat heads) in portrait; default off. */
    public static final String COMPACT_MINI_CHAT = "compact_mini_chat";
    /** Prefix of a chat's read-only switch, followed by account and conversation; default off. */
    public static final String READ_ONLY_CHAT = "read_only_chat:";
    /** Try Zalo's server for media that Zalo hides by age; default off. */
    public static final String RETRY_EXPIRED_MEDIA = "retry_expired_media";
    /** Do not report seen Stories to Zalo; default on. */
    public static final String VIEW_STORIES_ANONYMOUSLY = "view_stories_anonymously";
    /** Record voice messages at 44.1 kHz and 128 kbps; default off. */
    public static final String HIGH_QUALITY_VOICE = "high_quality_voice";
    /** Remove location, device and time from photos before they are sent; default on. */
    public static final String REMOVE_PHOTO_METADATA = "remove_photo_metadata";
    /** Compress chat videos at up to 1080p, 8 Mbps and 60 fps; default off. */
    public static final String SEND_VIDEOS_IN_HIGH_QUALITY = "send_videos_in_high_quality";
    /** Translate messages with Google instead of Zalo; default off. */
    public static final String TRANSLATE_WITH_GOOGLE = "translate_with_google";
    /** Language to translate into, as Zalo names it; unset = the app language. A chat may have its own. */
    public static final String TRANSLATE_LANGUAGE = "translate_language";
    /** Offer scheduled sends, and send them when due; default on. */
    public static final String SCHEDULE_MESSAGES = "schedule_messages";
    /** The user was asked once to let Zalo run without battery limits. */
    public static final String SCHEDULE_ASKED = "schedule_asked";
    /** Stop Zalo's usage tracking and Crashlytics; default on, read once per process. */
    public static final String BLOCK_TELEMETRY = "block_telemetry";
    /** Block ad requests and the uploads of Zalo's tracking log and Google's logs; default off, read once per process. */
    public static final String BLOCK_AD_LOG_ENDPOINTS = "block_ad_log_endpoints";
    /** Block location, CPU, memory, phone call and backup reports made in the background; default off. */
    public static final String BLOCK_BACKGROUND_TRACKERS = "block_background_trackers";
    public static final String HIDE_MEDIA_BOX = "hide_media_box";
    public static final String HIDE_BUSINESS_BOX = "hide_business_box";
    /** Me tab: hide the zBusiness rows, Business accounts included; default on. */
    public static final String HIDE_ME_TAB_ZBUSINESS = "hide_me_tab_zbusiness";
    /** Me tab: hide the zCloud row while the account has no zCloud plan; default off. */
    public static final String HIDE_ME_TAB_ZCLOUD = "hide_me_tab_zcloud";
    /** Me tab: hide the zStyle row, and the zStyle buttons and music suggestions on the profile page; default off. */
    public static final String HIDE_ME_TAB_ZSTYLE = "hide_me_tab_zstyle";
    public static final String HIDE_OA_MESSAGES = "hide_oa_messages";
    public static final String MUTE_OA_MESSAGES = "mute_oa_messages";
    public static final String OA_MUTED_UIDS = "oa_muted_uids:";
    public static final String OA_KNOWN_UIDS = "oa_known_uids:";
    /** Global "Block @All in muted chats"; per-group overrides under {@link #MUTE_ALL_GROUP_OVERRIDE} win over it. */
    public static final String MUTE_ALL_IN_MUTED_GROUPS = "mute_mention_all_muted_groups";
    /** Prefix of a per-group override, followed by "account:group_id"; value "block" or "allow". Local only. */
    public static final String MUTE_ALL_GROUP_OVERRIDE = "mute_all_override:";
    /** Notification keyword filter master switch; default on (the patch itself is opt-in). */
    public static final String NOTIFICATION_KEYWORD_FILTER = "notification_keyword_filter";
    /** Notification keyword filter keywords, one per line (trimmed, no empty or 1-character lines). */
    public static final String NOTIFICATION_KEYWORDS = "notification_keywords";
    /** Custom auto replies: minutes before the same person is answered again. */
    public static final String AUTO_REPLY_INTERVAL_MINUTES = "auto_reply_interval_minutes";
    public static final String HIDE_MESSAGE_ADS = "hide_message_ads";
    public static final String HIDE_FEED_ADS = "hide_feed_ads";
    /** Hide the Zalo Video tray in the Newsfeed; default on. */
    public static final String HIDE_ZALO_VIDEO_IN_FEED = "hide_feed_zalo_video";
    /** Hide Zalo Video ads; default on. */
    public static final String HIDE_ZALO_VIDEO_ADS = "hide_zalo_video_ads";
    public static final String KEEP_RECALLED_MESSAGES = "keep_recalled_messages";
    public static final String HIDE_ONLINE_STATUS = "hide_online_status";
    /* Customize navigation tabs: which hideable tabs are hidden and the tab order. Applied on Settings dismiss. */
    /** Hide the Contacts (PHONEBOOK) tab; default off. */
    public static final String HIDE_CONTACTS = "hide_contacts";
    /** Hide the Discovery tab; default on (key kept from the former Hide Discovery tab patch). */
    public static final String HIDE_DISCOVERY = "hide_discovery";
    /** Hide the Timeline tab; default off. */
    public static final String HIDE_TIMELINE = "hide_timeline";
    /** Tab order: comma-separated tab enum names; unknown names are ignored, missing tabs appended. Absent means Zalo's order. */
    public static final String NAV_TAB_ORDER = "nav_tab_order";
    /** Liquid glass navigation bar; default on. Read when the main screen is created (the Activity is recreated on change). */
    public static final String LIQUID_GLASS_NAV = "liquid_glass_nav";
    /**
     * Modern UI, one app-wide switch; default on. Covers the main header, search box, flat sub-page headers
     * and the chat header, bubbles, footer and composer. Read through {@link #modernUi}.
     */
    public static final String MODERN_UI = "modern_ui";
    /** Child of {@link #MODERN_UI}: whether the chat header shows the avatar of the contact or group; default on. */
    public static final String SHOW_HEADER_AVATAR = "show_header_avatar";
    /** Child of {@link #MODERN_UI}: floating blocks and a menu instead of the flat chat header; default on. */
    public static final String FLOATING_CHAT_HEADER = "floating_chat_header";
    /** Child of {@link #MODERN_UI}: the composer as glass blocks floating over the messages; default on. */
    public static final String FLOATING_CHAT_COMPOSER = "floating_chat_composer";
    private static final String LEGACY_MODERN_UI_HEADER = "modern_ui_header";
    private static final String LEGACY_MODERN_UI_CHAT = "modern_ui_chat";
    /*
     * Liquid glass look, edited in the "Customize liquid glass" dialog and applied to live bars
     * without a recreate. Defaults and ranges live in LiquidGlassNav.GlassConfig.
     */
    /** Backdrop blur of the pill, dp (0-8). */
    public static final String LIQUID_GLASS_BLUR_DP = "liquid_glass_blur_dp";
    /** Rim refraction depth of the pill, dp (0-24). */
    public static final String LIQUID_GLASS_REFRACT_DP = "liquid_glass_refract_dp";
    /** Tint coverage in Zalo's light theme, percent (0-80). */
    public static final String LIQUID_GLASS_TINT_LIGHT = "liquid_glass_tint_light";
    /** Tint coverage in Zalo's dark theme, percent (0-80). */
    public static final String LIQUID_GLASS_TINT_DARK = "liquid_glass_tint_dark";
    /** Rainbow (chromatic) split at the rim, percent (0-100; 100 = shader dispersion 0.5). */
    public static final String LIQUID_GLASS_DISPERSION = "liquid_glass_dispersion";
    /** Glass drop under the selected tab. */
    public static final String LIQUID_GLASS_DROP = "liquid_glass_drop";
    /** Dragging the drop along the bar switches tabs. */
    public static final String LIQUID_GLASS_DRAG = "liquid_glass_drag";
    /** Lens press depth and drop lift on touch. */
    public static final String LIQUID_GLASS_PRESS = "liquid_glass_press";
    /** Conversation labels tab bar on the Messages tab; default on. Off shows Zalo's own label bar and filter. */
    public static final String CONVERSATION_LABELS_TABS = "conversation_labels_tabs";
    /** Prefix of one account's tab order and hidden tabs (LabelTabStore format), followed by the account id. */
    public static final String CONVERSATION_LABELS_LAYOUT = "conversation_labels_layout:";
    /** Prefix of one account's last selected Messages tab, followed by the account id. */
    public static final String CONVERSATION_LABELS_SELECTED = "conversation_labels_selected:";
    /**
     * Retired Conversation folders data, kept as it was written and only read (see LegacyFolders): prefix of
     * one account's custom folders (the old FolderStore format), followed by the account id.
     */
    public static final String CONVERSATION_FOLDERS_DATA = "conversation_folders_data:";
    /** Retired Conversation folders: prefix of one account's last selected tab, followed by the account id. Kept, unused. */
    public static final String CONVERSATION_FOLDERS_SELECTED = "conversation_folders_selected:";
    /** Prefix of one account's state of moving the old folders to labels ("migrated" or "declined"; unset = pending), followed by the account id. */
    public static final String LEGACY_FOLDERS_STATE = "conversation_folders_migration:";
    /** Prefix of one account's old folders already turned into labels (keys, one per line), followed by the account id. Lets a retry redo only the rest. */
    public static final String LEGACY_FOLDERS_DONE = "conversation_folders_migrated:";
    public static final String CALL_RECORDING = "call_recording_button";
    /** Start recording calls automatically once they connect (1-1 by voice/video child, group by its own child). Independent of the button toggle. */
    public static final String CALL_RECORDING_AUTO = "call_recording_auto";
    /** Auto-record applies to voice calls (child of {@link #CALL_RECORDING_AUTO}); default on. */
    public static final String CALL_RECORDING_AUTO_VOICE = "call_recording_auto_voice";
    /** Auto-record applies to video calls (child of {@link #CALL_RECORDING_AUTO}); default on. */
    public static final String CALL_RECORDING_AUTO_VIDEO = "call_recording_auto_video";
    /** Auto-record applies to group calls (child of {@link #CALL_RECORDING_AUTO}); default off. */
    public static final String CALL_RECORDING_AUTO_GROUP = "call_recording_auto_group";
    /** Record video calls as mp4 (remote video + local picture-in-picture); default on. Off = audio only. */
    public static final String CALL_RECORDING_VIDEO = "call_recording_video";
    /** Leave own camera out of video recordings (1-1 picture-in-picture, own group tile / self view); default off. */
    public static final String CALL_RECORDING_REMOTE_ONLY = "call_recording_remote_only";
    /** Video quality of {@link #CALL_RECORDING_VIDEO}: 0 low (480p 15 fps), 1 standard (720p 20 fps, default), 2 high (720p 30 fps). */
    public static final String CALL_RECORDING_VIDEO_QUALITY = "call_recording_video_quality";
    /** Video codec of {@link #CALL_RECORDING_VIDEO}: "avc" (H.264, default) or "hevc" (H.265); both in mp4. */
    public static final String CALL_RECORDING_VIDEO_CODEC = "call_recording_video_codec";
    /** Audio codec of voice-call recordings: "aac" (m4a, default) or "opus" (ogg). Video calls always use AAC. */
    public static final String CALL_RECORDING_AUDIO_CODEC = "call_recording_audio_codec";
    /** AAC bitrate in kbps (32/48/64/96/128, default 64); other values snap to the nearest. */
    public static final String CALL_RECORDING_AAC_KBPS = "call_recording_aac_kbps";
    /** Opus bitrate in kbps (12/16/24/32/48, default 16); other values snap to the nearest. */
    public static final String CALL_RECORDING_OPUS_KBPS = "call_recording_opus_kbps";
    /** Send each saved recording as a file to the 1-1 call peer; default off. */
    public static final String CALL_RECORDING_AUTO_SEND = "call_recording_auto_send";
    /** With auto-send: delete the saved recording once Zalo confirms the send; default off. */
    public static final String CALL_RECORDING_DELETE_AFTER_SEND = "call_recording_delete_after_send";
    /** Popup with the processing progress of a finished call recording; default on. Off = the old toasts. */
    public static final String CALL_RECORDING_PROGRESS = "call_recording_progress";
    /** SAF tree URI of the chosen recordings folder; absent or empty means Music/ZaloRecordings. */
    public static final String CALL_RECORDING_FOLDER = "call_recording_folder";
    /** Cache of the selected launcher icon key (original, nature, glitch, pixel, custom); the enabled alias is the source of truth. */
    public static final String APP_ICON = "app_icon";
    /** Cache of whether the launcher shows the alternate app name (a ".Alt" alias is enabled); the enabled alias is the source of truth. */
    public static final String APP_NAME_ALT = "app_name_alt";
    /** Accent color (opaque ARGB int); absent means Zalo's own blue and no accent resources at all. */
    public static final String ACCENT_COLOR = "accent_color";
    /**
     * "Custom accent color" switch. Off keeps the stored colors but shows Zalo's own. When absent it
     * defaults to whether {@link #ACCENT_COLOR} is stored, so existing users stay on.
     */
    public static final String ACCENT_ENABLED = "accent_enabled";
    /** Light header gradient end (opaque ARGB int), used while {@link #ACCENT_HEADER_END_CUSTOM} is on. */
    public static final String ACCENT_HEADER_END = "accent_header_end";
    /** Header end follows {@link #ACCENT_HEADER_END} instead of being derived from the accent ("Auto"). */
    public static final String ACCENT_HEADER_END_CUSTOM = "accent_header_end_custom";
    public static final String TRUE_BLACK_CALL_SCREEN = "true_black_call_screen";
    /** Auto skin smoothing in video calls: turn Zalo's "Mịn da" on when a video call connects; default on. */
    public static final String AUTO_SKIN_FILTER = "auto_skin_filter";
    /** Improve camera capture quality, "Full-resolution photos": take a real full-resolution photo instead of a preview snapshot; default on. */
    public static final String CAMERA_REAL_PHOTO = "camera_real_photo";
    /** Improve camera capture quality, "Maximum quality capture": CameraX captures with maximize-quality mode; default on. */
    public static final String CAMERA_MAX_QUALITY = "camera_max_quality";
    /** Auto-backup frequency in hours (1, 2, 6 or 12); 0 or absent = Zalo default (no override). Applied as min(server, choice). */
    public static final String BACKUP_FREQUENCY_HOURS = "backup_frequency_hours";
    /** Gallery app behind the chat picker's gallery button (package name); absent means the patch option, else Google Photos. */
    public static final String GALLERY_PICKER_PACKAGE = "gallery_picker_package";
    /** "Detailed logging": info and warning lines go to the bug-log file too. Keeps the key of the old on/off toggle. */
    public static final String BUG_LOG_DETAILED = "bug_log_enabled";
    /** "Turn off bug log completely": not even errors and crashes are recorded. */
    public static final String BUG_LOG_OFF = "bug_log_off";
    public static final String BUG_LOG_EXIT_SEEN = "bug_log_exit_seen";
    /** "New patch notifications": automatic update check at startup; default on. */
    public static final String UPDATE_NOTIFY = "update_notify";
    /** "Receive preview versions"; only read once {@link #UPDATE_PREVIEW_USER_SET} is set. */
    public static final String UPDATE_PREVIEW = "update_preview";
    /** Set once the user touched the preview toggle; until then preview follows the installed version. */
    public static final String UPDATE_PREVIEW_USER_SET = "update_preview_user_set";
    /** Wall-clock millis of the last successful update check. */
    public static final String UPDATE_LAST_CHECK = "update_last_check";
    /** Version the user chose to skip; the automatic check does not offer it again. */
    public static final String UPDATE_SKIPPED_VERSION = "update_skipped_version";
    /** Wall-clock millis of the first launch with the patch (set once); the star prompt is due 14 days after it. */
    public static final String STAR_FIRST_LAUNCH = "star_first_launch";
    /** Wall-clock millis after which the star prompt may show again. */
    public static final String STAR_NEXT_DUE = "star_next_due";
    /** Set once the user starred or chose "Don't ask again"; the star prompt never shows again. */
    public static final String STAR_DONE = "star_done";
    /** Wall-clock millis after which a microG dialog may show again. */
    public static final String MICROG_NEXT_DUE = "microg_next_due";
    /** Set once the user chose "Don't remind me" in the dialog that suggests installing microG. */
    public static final String MICROG_INSTALL_DECLINED = "microg_install_declined";
    /** Wall-clock millis of the last successful microG update check, and the stable version it found. */
    public static final String MICROG_LAST_CHECK = "microg_last_check";
    public static final String MICROG_LATEST = "microg_latest";
    /** microG version the user chose to skip. */
    public static final String MICROG_SKIPPED_VERSION = "microg_skipped_version";
    /** Ids (string set) of the What's new entries already shown or skipped; see {@code update.WhatsNew}. */
    public static final String WHATS_NEW_SEEN = "whats_new_seen";
    /** The patch-bundle version What's new last ran with; a different one shows its release notes. */
    public static final String WHATS_NEW_VERSION = "whats_new_version";
    /** Custom name of the Nezumi's Settings entry and page title; absent means the default. See {@link SettingsLabel}. */
    public static final String SETTINGS_LABEL = "settings_label";
    /** Share sheet pinned chats: conversation ids (string set) pinned by hand on top of Zalo's own pins. */
    public static final String SHARE_PINNED_ADDED = "share_pinned_added";
    /** Share sheet pinned chats: conversation ids (string set) hidden from the section although Zalo pins them. */
    public static final String SHARE_PINNED_REMOVED = "share_pinned_removed";
    /** Lock chats: string set of {@code <mode>:<thread id>} entries, see {@code lock.LockStore}. */
    public static final String LOCKED_CHATS = "locked_chats";
    /** Lock chats: minutes an unlocked chat stays unlocked after the app left the screen (0, 1 or 5; default 0). */
    public static final String LOCK_GRACE_MINUTES = "lock_grace_minutes";
    static final String SAVED_ONLINE_SHARING = "saved_online_sharing";

    public static SharedPreferences of(Context context) {
        return context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    /** Reads a boolean option; a missing context means the option is treated as off. */
    public static boolean bool(Context context, String key, boolean fallback) {
        return context != null && of(context).getBoolean(key, fallback);
    }

    /**
     * Whether Modern UI is on. Folds the former separate header and chat options into {@link #MODERN_UI} once:
     * the merged value is on only when both were on.
     */
    public static boolean modernUi(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = of(context);
        boolean hasNew = prefs.contains(MODERN_UI);
        boolean hasHeader = prefs.contains(LEGACY_MODERN_UI_HEADER);
        boolean hasChat = prefs.contains(LEGACY_MODERN_UI_CHAT);
        if (!hasNew && (hasHeader || hasChat)) {
            boolean merged = mergeModernUi(prefs.getBoolean(LEGACY_MODERN_UI_HEADER, true),
                prefs.getBoolean(LEGACY_MODERN_UI_CHAT, true));
            prefs.edit().putBoolean(MODERN_UI, merged).remove(LEGACY_MODERN_UI_HEADER)
                .remove(LEGACY_MODERN_UI_CHAT).apply();
            return merged;
        }
        return prefs.getBoolean(MODERN_UI, true);
    }

    /** The merged Modern UI value of the two legacy options: on only when both were on. */
    static boolean mergeModernUi(boolean header, boolean chat) {
        return header && chat;
    }

    /** Reads an int option; a missing context or a value stored with another type gives {@code fallback}. */
    public static int integer(Context context, String key, int fallback) {
        if (context == null) return fallback;
        try {
            return of(context).getInt(key, fallback);
        } catch (ClassCastException wrongType) {
            return fallback;
        }
    }
}
