/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;

/** Shared-preference file and keys backing every Zaxor option. */
public final class ZaxorPrefs {
    private ZaxorPrefs() { }

    private static final String NAME = "zaxor_settings";
    public static final String INSTALL_APK_FROM_CHAT = "install_apk_from_chat";
    public static final String OPEN_DOCUMENTS_IN_APP = "open_documents_in_app";
    public static final String SEND_LONG_TEXT_AS_FILE = "send_long_text_as_file";
    public static final String LONG_TEXT_THRESHOLD = "long_text_threshold";
    public static final String DEFAULT_REACTION_EMOJI = "default_reaction_emoji";
    public static final String DOUBLE_TAP_TO_REACT = "double_tap_to_react";
    public static final String CHAT_HIGHLIGHT_ENABLED = "chat_highlight_enabled";
    public static final String CHAT_HIGHLIGHT_IDS = "chat_highlight_ids";
    public static final String FAKE_GROUP_ROLE_MODE = "fake_group_role_mode";
    public static final String HIDE_TYPING = "hide_text_typing";
    /** Hide outgoing voice recording ("Recording voice...") indicator; default off. */
    public static final String HIDE_VOICE_RECORDING = "hide_voice_recording";
    public static final String HIDE_READ_RECEIPTS = "hide_read_receipts";
    /** Child of {@link #HIDE_READ_RECEIPTS}: whether the chat toolbar shows the Mark as read button. */
    public static final String SHOW_MARK_AS_READ_BUTTON = "show_mark_as_read_button";
    /** Opt-in 1-tap Hide Seen stealth eye button in chat header toolbar; default off. */
    public static final String SHOW_QUICK_SEEN_TOGGLE = "show_quick_seen_toggle";
    public static final String HIDE_DELIVERY_RECEIPTS = "hide_delivery_receipts";
    public static final String RICH_TEXT = "rich_text_toolbar";
    /** Whether the formatting toolbar above the composer is open; global, remembered across chats. */
    public static final String RICH_TEXT_TOOLBAR_OPEN = "rich_text_toolbar_open";
    /** Message input lines before scrolling: 1-25 (clamped), 0 = up to the header; default 4 (Zalo's own). */
    public static final String MESSAGE_INPUT_LINES = "message_input_lines";
    public static final String HIDE_MEDIA_BOX = "hide_media_box";
    public static final String PIN_STRANGER_BOX = "pin_stranger_box";
    public static final String HIDE_BUSINESS_BOX = "hide_business_box";
    public static final String HIDE_OA_MESSAGES = "hide_oa_messages";
    public static final String MUTE_OA_MESSAGES = "mute_oa_messages";
    public static final String OA_MUTED_UIDS = "oa_muted_uids:";
    public static final String OA_KNOWN_UIDS = "oa_known_uids:";
    /** Per-OA allowlist mode (keep selected/VN Bank/EVN OAs visible even when Hide OAs is on); default off. */
    public static final String OA_ALLOWLIST_MODE = "oa_allowlist_mode";
    /** Auto-allow essential VN Bank / EVN / VNeID / Water / Telco OAs in allowlist mode; default on. */
    public static final String OA_ALLOWLIST_VN_BANKS = "oa_allowlist_vn_banks";
    /** Comma-separated custom OA allowlist keywords; portable string pref. */
    public static final String OA_ALLOWLIST_KEYWORDS = "oa_allowlist_keywords";
    /** Per-account explicitly allowlisted OA UIDs (device-local). */
    public static final String OA_ALLOWLIST_UIDS = "oa_allowlist_uids:";
    /** Per-account explicitly blocked OA UIDs (device-local). */
    public static final String OA_BLOCKED_UIDS = "oa_blocked_uids:";
    /** Global "Block @All in muted chats"; per-group overrides under {@link #MUTE_ALL_GROUP_OVERRIDE} win over it. */
    public static final String MUTE_ALL_IN_MUTED_GROUPS = "mute_mention_all_muted_groups";
    /** Block @All notifications during active Quiet Hours / weekends. */
    public static final String MUTE_ALL_IN_QUIET_HOURS = "mute_mention_all_quiet_hours";
    /** Prefix of a per-group override, followed by "account:group_id"; value "block" or "allow". Local only. */
    public static final String MUTE_ALL_GROUP_OVERRIDE = "mute_all_override:";
    public static final String HIDE_MESSAGE_ADS = "hide_message_ads";
    public static final String HIDE_FEED_ADS = "hide_feed_ads";
    /** Hide Zalo Video ads; default on. */
    public static final String HIDE_ZALO_VIDEO_ADS = "hide_zalo_video_ads";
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
    public static final String LIQUID_GLASS_HIDE_TAB_LABELS = "liquid_glass_hide_tab_labels";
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
    /** Popup with the processing progress of a finished call recording; default on. Off = silent unless {@link #CALL_RECORDING_POST_TOAST} is enabled. */
    public static final String CALL_RECORDING_PROGRESS = "call_recording_progress";
    /** Show small post-recording / status Android toasts when {@link #CALL_RECORDING_PROGRESS} is off; default off (fully silent). */
    public static final String CALL_RECORDING_POST_TOAST = "call_recording_post_toast";
    /** SAF tree URI of the chosen recordings folder; absent or empty means Music/ZaloRecordings. */
    public static final String CALL_RECORDING_FOLDER = "call_recording_folder";
    /** Cache of the selected launcher icon key (original, nature, glitch, pixel, custom); the enabled alias is the source of truth. */
    public static final String APP_ICON = "app_icon";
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
    /** "Detailed logging": info and warning lines go to the bug-log file too. Keeps the key of the old on/off toggle. */
    public static final String BUG_LOG_DETAILED = "bug_log_enabled";
    /** "Turn off bug log completely": not even errors and crashes are recorded. */
    public static final String BUG_LOG_OFF = "bug_log_off";
    public static final String BUG_LOG_EXIT_SEEN = "bug_log_exit_seen";
    /** Anti-spam local cooldown & anonymous device salt for 1-tap feedback reporting. */
    public static final String FEEDBACK_LAST_SENT = "feedback_last_sent";
    public static final String FEEDBACK_DAILY_DAY = "feedback_daily_day";
    public static final String FEEDBACK_DAILY_COUNT = "feedback_daily_count";
    public static final String FEEDBACK_ANON_ID = "feedback_anon_id";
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
    /** Hide outgoing story view reports; default on. */
    public static final String HIDE_STORY_VIEWS = "hide_story_views";
    /** Force 1080p / 8 Mbps / 60 fps video compression config; default on. */
    public static final String FORCE_HIGH_VIDEO_QUALITY = "force_high_video_quality";
    /** Suppress the "other party ended the call" toast popup; default on. */
    public static final String HIDE_CALL_ENDED_TOAST = "hide_call_ended_toast";
    /** Filter Timeline, Stories, and Zalo Video promo notifications; default on. */
    public static final String FILTER_PROMO_NOTIFICATIONS = "filter_promo_notifications";
    /** Allow out-of-app notifications for Stranger Box messages; default off (opt-in). */
    public static final String STRANGER_NOTIFICATIONS = "stranger_notifications";
    /** Hide zStyle conversation & zBusiness/zStyle promotions in Personal tab; default on. */
    public static final String HIDE_ZSTYLE_BUSINESS = "hide_zstyle_business";
    /** Automatic Drive backup interval override in hours: 0 = Zalo default (24h), else 1/3/6/12. */
    public static final String BACKUP_INTERVAL_HOURS = "backup_interval_hours";
    /** Animated comet border around chat & message-list avatars; default on. */
    public static final String AVATAR_COMET_ENABLED = "avatar_comet_enabled";
    public static final String AVATAR_COMET_CHAT = "avatar_comet_chat";
    public static final String AVATAR_COMET_LIST = "avatar_comet_list";
    public static final String AVATAR_COMET_COLOR = "avatar_comet_color";
    /** Show up to 10 recent searched contacts in a 5x2 grid in Global Search V3; default on. */
    public static final String SEARCH_RECENT_CONTACTS_GRID = "search_recent_contacts_grid";
    /** Allow locking individual conversations into read-only mode via long-press; default on. */
    public static final String READ_ONLY_CHATS = "read_only_chats";
    /** Per-account prefix storing locked conversation ids for {@link #READ_ONLY_CHATS}. */
    public static final String READ_ONLY_CHAT_IDS = "read_only_chat_ids:";
    /** Custom name of the Zaxor Settings entry and page title; absent means the default. See {@link SettingsLabel}. */
    public static final String SETTINGS_LABEL = "settings_label";
    /** Show horizontal filter chips bar at top of Messages tab; default on. */
    public static final String INBOX_FILTER_CHIPS = "inbox_filter_chips";
    /** Show live unread counters on Inbox filter chips & custom tag tabs; default on. */
    public static final String INBOX_FILTER_SHOW_COUNTS = "inbox_filter_show_counts";
    /** Apply Liquid Glass lens/blur styling to the Inbox filter bar when Liquid Glass is active; default on. */
    public static final String INBOX_FILTER_GLASS = "inbox_filter_glass";
    /** Swipe left/right on the Messages conversation list to switch inbox filter tabs instead of bottom dock tabs; default on. */
    public static final String INBOX_FILTER_SWIPE_TABS = "inbox_filter_swipe_tabs";
    /** Comma-separated visible built-in Inbox filter modes (or "NONE"); default "PRIORITY,OTHER". */
    public static final String INBOX_FILTER_VISIBLE_MODES = "inbox_filter_visible_modes";
    /** Hide Zalo's native "Ưu tiên | Khác" ZdsTabBar row when the glass filter bar is active; default off. */
    public static final String HIDE_NATIVE_INBOX_TABS = "hide_native_inbox_tabs";
    /** Enable local custom Chat Tags ("Tem chat") in filter tabs, long-press menu, and chat list; default on. */
    public static final String CHAT_TAGS_ENABLED = "chat_tags_enabled";
    /** Show colored Tem chat pill badges directly on conversation rows in Messages list; default on. */
    public static final String CHAT_TAGS_SHOW_ROW_BADGE = "chat_tags_show_row_badge";
    /** Portable JSON array of user-defined custom chat tags (id, name, color). */
    public static final String CHAT_TAGS_DEFINITIONS_JSON = "chat_tags_definitions_json";
    /** Per-account prefix storing conversation -> tag-id list mappings (device-local, excluded from backup). */
    public static final String CHAT_TAGS_ASSIGNMENTS_PREFIX = "chat_tags_assign:";
    /** Hide QR Wallet row in Personal tab (TabMeView); default off. */
    public static final String HIDE_ME_QR_WALLET = "hide_me_qr_wallet";
    /** Hide zCloud row in Personal tab (TabMeView); default off. */
    public static final String HIDE_ME_ZCLOUD = "hide_me_zcloud";
    /** Hide Business Tools / zBusiness IAP rows in Personal tab (TabMeView); default off. */
    public static final String HIDE_ME_BUSINESS_TOOLS = "hide_me_business_tools";
    /** Suppress Zalo's native in-app update reminders and red warning dots; default on. */
    public static final String HIDE_ZALO_UPDATE_PROMPTS = "hide_zalo_update_prompts";
    /** Show native confirmation dialog before placing outgoing voice/video/group calls; default on. */
    public static final String CONFIRM_BEFORE_CALL = "confirm_before_call";
    /** Strip tracking parameters (utm_*, fbclid, gclid, zarsrc...) from opened links; default on. */
    public static final String CLEAN_TRACKING_URLS = "clean_tracking_urls";
    /** Preferred start tab enum name on launch; absent/empty follows the first visible tab. */
    public static final String NAV_START_TAB = "nav_start_tab";
    /** Record incoming Zalo notifications locally on-device (opt-in); default off. */
    public static final String NOTIFICATION_HISTORY = "notification_history";
    /** Anti-snooping privacy blur shield for Inbox & Chat screens (opt-in); default off. */
    public static final String MESSAGE_SHIELD = "message_shield";
    /** Child of {@link #MESSAGE_SHIELD}: blur Messages inbox list; default on when shield is enabled. */
    public static final String MESSAGE_SHIELD_INBOX = "message_shield_inbox";
    /** Child of {@link #MESSAGE_SHIELD}: blur active chat message list; default on when shield is enabled. */
    public static final String MESSAGE_SHIELD_CHAT = "message_shield_chat";
    /** Child of {@link #MESSAGE_SHIELD}: show 1-tap floating shield toggle button; default on when shield is enabled. */
    public static final String MESSAGE_SHIELD_FAB = "message_shield_fab";
    /** Child of {@link #MESSAGE_SHIELD}: place 1-tap privacy blur eye toggle in the chat title bar (Issue #110); default on. */
    public static final String MESSAGE_SHIELD_CHAT_HEADER = "message_shield_chat_header";
    /** Show exact seconds (HH:mm:ss) on chat message timestamps (opt-in); default off. */
    public static final String EXACT_TIMESTAMPS = "exact_timestamps";
    /** Keep the screen awake while viewing a chat conversation (opt-in); default off. */
    public static final String KEEP_SCREEN_ON_IN_CHAT = "keep_screen_on_in_chat";
    /** Require double-tap within 2.5s before sending a sticker (opt-in); default off. */
    public static final String CONFIRM_STICKER_SEND = "confirm_sticker_send";
    /** Hide "People you may know" friend suggestion cards in Messages tab (opt-in); default off. */
    public static final String HIDE_FRIEND_SUGGESTIONS = "hide_friend_suggestions";
    /** Hide floating sticker auto-suggestions while typing in chats and feed (opt-in); default off. */
    public static final String HIDE_STICKER_SUGGESTIONS = "hide_sticker_suggestions";
    /** Hide Zalo Video / video cards section in Timeline feed (opt-in); default off. */
    public static final String HIDE_FEED_VIDEO_SECTION = "hide_feed_video_section";
    /** Unlock and select native original photo quality by default; default on. */
    public static final String SEND_ORIGINAL_PHOTOS = "send_original_photos";
    /** Silence repeated notification alerts per conversation within N seconds (0=off, 5/15/30/60); default 0. */
    public static final String NOTIFICATION_COOLDOWN_SEC = "notif_cooldown_sec";
    /** Auto-hide the soft keyboard when scrolling the chat message list (opt-in); default off. */
    public static final String AUTO_HIDE_KEYBOARD = "auto_hide_keyboard";
    /** Hide Zalo preview in Android Recents switcher while keeping in-app screenshots (opt-in); default off. */
    public static final String HIDE_IN_RECENTS = "hide_in_recents";
    /** Open a selectable text copy dialog when tapping Copy on a text message (opt-in); default off. */
    public static final String PARTIAL_TEXT_COPY = "partial_text_copy";
    /** Force Timeline video autoplay setting to Never (0) (opt-in); default off. */
    public static final String DISABLE_VIDEO_AUTOPLAY = "disable_video_autoplay";
    /** Disable animated sticker autoplay & sticker popups (opt-in); default off. */
    public static final String DISABLE_AUTOPLAY_STICKERS = "disable_autoplay_stickers";
    /** Hide Stories bar and story rings across Zalo (opt-in); default off. */
    public static final String HIDE_STORIES = "hide_stories";
    /** Hide Birthday Hub, red dots, and daily birthday reminder notifications (opt-in); default off. */
    public static final String HIDE_BIRTHDAY_HUB = "hide_birthday_hub";
    /** Hide chat promo tooltips, HD photo nags, remove-friend prompts, and missed-call popups (opt-in); default off. */
    public static final String HIDE_CHAT_TOOLTIPS = "hide_chat_tooltips";
    /** Block post-call quality rating screens and Google Play in-app review popups (opt-in); default off. */
    public static final String BLOCK_RATING_PROMPTS = "block_rating_prompts";
    /** Clean OA ads, trending autocomplete, Game Center & Zalo Video quick access from Global Search (opt-in); default off. */
    public static final String CLEAN_GLOBAL_SEARCH = "clean_global_search";
    /** Hide zCloud upgrade/migration reminder sheets and Personal-tab red dots (opt-in); default off. */
    public static final String HIDE_ZCLOUD_PROMPTS = "hide_zcloud_prompts";
    /** Disable full-screen chat keyword effects and GIF panel auto-play (opt-in); default off. */
    public static final String DISABLE_CHAT_EFFECTS = "disable_chat_effects";
    /** Hide the Zalo Video sub-tab and badge inside Timeline (opt-in); default off. */
    public static final String HIDE_TIMELINE_ZVIDEO_TAB = "hide_timeline_zvideo_tab";
    /** Hide the quick call-back button on missed-call rows in Messages list (opt-in); default off. */
    public static final String HIDE_CHAT_LIST_CALL_BUTTON = "hide_chat_list_call_button";
    /** Expand client-side multi-select message limit (200) and chat photo send batch limit (100) (opt-in); default off. */
    public static final String EXPAND_MULTI_SELECT_LIMIT = "expand_multi_select_limit";
    /** Unlock Zalo's native in-call volume boost toggle in VoIP calls (opt-in); default off. */
    public static final String BOOST_CALL_VOLUME = "boost_call_volume";
    /** Enable live custom text colors for chat message bubbles & links (opt-in); default off. */
    public static final String CHAT_TEXT_COLOR_ENABLED = "chat_text_color_enabled";
    /** Custom outgoing message bubble text color (opaque ARGB, 0 = Zalo default). */
    public static final String CHAT_TEXT_COLOR_OUT = "chat_text_color_out";
    /** Custom incoming message bubble text color (opaque ARGB, 0 = Zalo default). */
    public static final String CHAT_TEXT_COLOR_IN = "chat_text_color_in";
    /** Custom link text color inside chat bubbles (opaque ARGB, 0 = Zalo default). */
    public static final String CHAT_TEXT_COLOR_LINK = "chat_text_color_link";
    /** Custom outgoing message bubble background color (opaque ARGB, 0 = Zalo default). */
    public static final String CHAT_BUBBLE_COLOR_OUT = "chat_bubble_color_out";
    /** Custom incoming message bubble background color (opaque ARGB, 0 = Zalo default). */
    public static final String CHAT_BUBBLE_COLOR_IN = "chat_bubble_color_in";
    /** Zero preserves the host measurement for each text row. */
    public static final String TEXT_BUBBLE_WIDTH = "text_bubble_width_pct";
    public static final String TEXT_BUBBLE_SPACING = "text_bubble_spacing_pct";
    /** Record AAC voice messages at 44.1 kHz / 128 kbps instead of 16 kHz / 64 kbps (opt-in); default off. */
    public static final String HIGH_QUALITY_VOICE = "high_quality_voice";
    /** Skip Zalo's built-in DoH URL setup so system/AdGuard/NextDNS DNS applies (opt-in); default off. */
    public static final String DISABLE_BUILT_IN_DOH = "disable_built_in_doh";
    /** Unlock Comm4Work conversation labels & tag manager in Messages (opt-in); default off. */
    public static final String UNLOCK_CHAT_LABELS = "unlock_chat_labels";
    /** Unlock setting & displaying custom member nicknames inside group chats (opt-in); default off. */
    public static final String ENABLE_GROUP_NICKNAMES = "enable_group_nicknames";
    /** Restore MP3 profile background music flags instead of forcing zStyle RBT (opt-in); default off. */
    public static final String RESTORE_PROFILE_MUSIC = "restore_profile_music";
    /** Custom app-wide font scale percentage: 0 = Zalo default, or 89/100/110/121/133/146/160. */
    public static final String APP_FONT_SCALE_PERCENT = "app_font_scale_percent";
    /** Block passive startup/gallery GPS location, CPU/RAM trackers, and social data sharing (opt-in); default off. */
    public static final String BLOCK_BACKGROUND_TRACKERS = "block_background_trackers";
    /** Report device as non-rooted to suppress root prompt and ROOTED/jailbroken telemetry flags. */
    public static final String DISABLE_ROOT_DETECTION = "disable_root_detection";
    /** Uncheck auto-sharing avatar, cover, and bio updates to Timeline feed by default (opt-in); default off. */
    public static final String DISABLE_AUTO_SHARE_PROFILE = "disable_auto_share_profile";
    /** Disable Timeline background video precaching and stop Timeline auto-reloading to top (opt-in); default off. */
    public static final String DISABLE_TIMELINE_PRECACHE_RELOAD = "disable_timeline_precache_reload";
    /** Unlock video call rotation & beauty filter and suppress post-call RBT upsell banner (opt-in); default off. */
    public static final String ENHANCE_VIDEO_CALLS = "enhance_video_calls";
    /** Unlock hiding My Cloud chat behind PIN and extra OA/stranger pinning gates (opt-in); default off. */
    public static final String UNLOCK_MY_CLOUD_PINNING = "unlock_my_cloud_pinning";
    /** Unlock End-to-End Encryption entry points for groups and stranger conversations (opt-in); default off. */
    public static final String ENABLE_E2EE_EVERYWHERE = "enable_e2ee_everywhere";
    /** Allow sharing hidden/event sticker packs by bypassing the is_hidden share gate (opt-in); default off. */
    public static final String SHARE_HIDDEN_STICKER_PACKS = "share_hidden_sticker_packs";
    /** Master 1-tap stealth toggle bundling all 6 privacy flags (opt-in); default off. */
    public static final String GHOST_MODE_ACTIVE = "ghost_mode_active";
    /** Device-local snapshot of prior stealth flags saved when Ghost Mode turns on (excluded from backup). */
    public static final String GHOST_MODE_SNAPSHOT = "ghost_mode_prev_snapshot";
    /** Preferred display refresh rate mode: 0 = system default, 1 = max (120-144Hz), 90 = 90Hz, 60 = 60Hz. */
    public static final String HIGH_REFRESH_RATE_MODE = "high_refresh_rate_mode";
    /** Notification privacy shield: 0 = off, 1 = hide on lock screen, 2 = stealth everywhere. */
    public static final String NOTIFICATION_PRIVACY_MODE = "notification_privacy_mode";
    /** Custom chat background mode: 0 = default, 1 = solid color, 2 = doodle pattern, 3 = custom gallery photo. */
    public static final String CHAT_WALLPAPER_MODE = "chat_wallpaper_mode";
    /** Custom chat background solid/doodle base color (opaque ARGB int, 0 = theme default). */
    public static final String CHAT_WALLPAPER_COLOR = "chat_wallpaper_color";
    /** Custom chat background dim scrim percentage: 0, 25, 45, or 65. */
    public static final String CHAT_WALLPAPER_DIM = "chat_wallpaper_dim";
    /** Block Zalo QoS, ad-platform, tracking log upload, and CCT transport telemetry endpoints (opt-in); default off. */
    public static final String BLOCK_ZALO_TRACKING_ENDPOINTS = "block_zalo_tracking_endpoints";
    /** Stop Stories from auto-advancing to the next item when the timer completes (opt-in); default off. */
    public static final String HOLD_STORIES_AT_END = "hold_stories_at_end";
    /** Reveal Zalo's hidden Dev Tools menu section inside Settings > About Zalo (opt-in); default off. */
    public static final String RESTORE_DEV_TOOLS_MENU = "restore_dev_tools_menu";
    /** Hide red notification dots and "N" badges on Discovery / bottom navigation tabs (opt-in); default off. */
    public static final String HIDE_DISCOVERY_RED_DOTS = "hide_discovery_red_dots";
    /** Long-press a 1:1 chat header title to rename a contact locally via Zalo's native nickname callback (opt-in); default off. */
    public static final String QUICK_RENAME_IN_CHAT_HEADER = "quick_rename_in_chat_header";
    /** Hide the QR scanner button on the main top bar (opt-in); default off. */
    public static final String HIDE_TOP_BAR_QR = "hide_top_bar_qr";
    /** Hide the "+" (add friend / new chat / new post) button on the main top bar (opt-in); default off. */
    public static final String HIDE_TOP_BAR_PLUS = "hide_top_bar_plus";
    /** Always show Android's "Open with" app chooser when opening external links (opt-in); default off. */
    public static final String ASK_LINK_HANDLER = "ask_link_handler";
    /** Default inbox filter chip applied on cold start (ALL/UNREAD/DIRECT/GROUPS/STRANGERS/OA); default ALL. */
    public static final String DEFAULT_INBOX_FILTER = "default_inbox_filter";
    /** Restore Zalo's dedicated Groups bottom navigation tab; opt-in default off. */
    public static final String RESTORE_GROUP_TAB = "restore_group_tab";
    /** Auto-delete call recordings older than N days (0=off, 30/60/90); default 0. */
    public static final String CALL_RECORDING_RETENTION_DAYS = "call_recording_retention_days";
    /** Last wall-clock millis when call recording retention sweep ran (device-local). */
    public static final String CALL_RECORDING_RETENTION_LAST_SWEEP = "call_recording_retention_last_sweep";
    /** Biometric app & per-chat lock master enable (security-sensitive, excluded from backup); default off. */
    public static final String BIOMETRIC_LOCK_ENABLED = "biometric_lock_enabled";
    /** Biometric lock scope: "app", "chat", or "both"; default "both". */
    public static final String BIOMETRIC_LOCK_SCOPE = "biometric_lock_scope";
    /** Biometric re-lock grace timeout in seconds (0/30/60/300/900); default 60. */
    public static final String BIOMETRIC_LOCK_TIMEOUT_SEC = "biometric_lock_timeout_sec";
    /** Per-account prefix storing biometrically locked conversation ids (excluded from backup). */
    public static final String BIOMETRIC_LOCK_CHAT_IDS = "biometric_lock_chat_ids:";
    /** Custom notification keyword/sender rules enabled; opt-in default off. */
    public static final String NOTIFICATION_RULES_ENABLED = "notification_rules_enabled";
    /** JSON serialized custom notification rules (block/allow keywords & senders). */
    public static final String NOTIFICATION_RULES_JSON = "notification_rules_json";
    /** Clean chat list: hide message timestamps globally in Messages tab; opt-in default off. */
    public static final String CLEAN_CHAT_HIDE_TIME = "clean_chat_hide_time";
    /** Clean chat list: hide "Draft"/"Bản nháp" label in Messages tab; opt-in default off. */
    public static final String CLEAN_CHAT_HIDE_DRAFT = "clean_chat_hide_draft";
    /** Clean chat list: strip emojis from chat list message previews; opt-in default off. */
    public static final String CLEAN_CHAT_STRIP_EMOJIS = "clean_chat_strip_emojis";
    /** Clean chat list: auto-suppress unread highlight & badge on Read-only chats; opt-in default off. */
    public static final String CLEAN_CHAT_READONLY_NO_UNREAD = "clean_chat_readonly_no_unread";
    /** Clean chat list: per-account local highlight / flag conversation IDs (device-local). */
    public static final String CLEAN_CHAT_HIGHLIGHTED_IDS = "clean_chat_highlighted_ids:";
    /** Per-account prefixes for per-chat clean chat list overrides (excluded from backup). */
    public static final String CLEAN_CHAT_HIDDEN_PREVIEW_IDS = "clean_chat_hidden_preview:";
    public static final String CLEAN_CHAT_HIDDEN_AVATAR_IDS = "clean_chat_hidden_avatar:";
    public static final String CLEAN_CHAT_NO_UNREAD_IDS = "clean_chat_no_unread:";
    public static final String CLEAN_CHAT_CUSTOM_NAMES_PREFIX = "clean_chat_custom_names:";
    /** Instant delete-for-me: skip delete confirmation dialog and undo snackbar; opt-in default off. */
    public static final String INSTANT_DELETE_FOR_ME = "instant_delete_for_me";
    /** Play Thanos dust particle disintegration effect when deleting chat messages; opt-in default off. */
    public static final String THANOS_DELETE_EFFECT = "thanos_delete_effect";
    /** Apply Liquid Glass lens to Chat header/composer & Global Search screens; default on when Liquid Glass is enabled. */
    public static final String CHAT_SCREEN_GLASS = "chat_screen_glass";
    /** Elastic touch-stretch capsule on the Liquid Glass navigation dock (icons stay sharp); default on. */
    public static final String LIQUID_GLASS_DOCK_STRETCH = "liquid_glass_dock_stretch";
    /** Translucent frosted-glass message bubbles; default on when the chat glass patch is applied. */
    public static final String CHAT_BUBBLE_GLASS = "chat_bubble_glass";
    /** Transparent edge-to-edge status bar synced to Light/Dark icons when Liquid Glass is active; default on. */
    public static final String LIQUID_GLASS_STATUS_BAR = "liquid_glass_status_bar";
    /** Offline Vietnamese Lunar Calendar display & modal toggle; default on in Vietnamese locale. */
    public static final String VIETNAMESE_LUNAR_CALENDAR = "vietnamese_lunar_calendar";
    /** Soft blur preset ("Blur nhẹ") for Liquid Glass bars; opt-in default off. */
    public static final String LIQUID_GLASS_SOFT_BLUR = "liquid_glass_soft_blur";
    /** Pulsing radial glow halo behind unread tab badges in Liquid Glass dock; default on. */
    public static final String LIQUID_GLASS_UNREAD_GLOW = "liquid_glass_unread_glow";
    /** Completely hide the chat reaction bar & suppress accidental heart long-press; opt-in default off. */
    public static final String HIDE_REACTION_BAR = "hide_reaction_bar";
    /** Add custom arbitrary Unicode emoji reaction picker button on reaction bar; opt-in default off. */
    public static final String CUSTOM_EMOJI_REACTION = "custom_emoji_reaction";
    /** Recent custom reaction emojis (comma-separated, device-local). */
    public static final String CUSTOM_EMOJI_RECENTS = "custom_emoji_recents";
    /** Unhide Zalo's hidden/maintenance-only Google Drive backup UI sections; opt-in default off. */
    public static final String RESTORE_GOOGLE_DRIVE_BACKUP = "restore_google_drive_backup";
    /** Custom disappearing message outgoing timer in seconds (0 = Zalo default); default 0. */
    public static final String CUSTOM_TTL_SECONDS = "custom_ttl_seconds";
    /** Fast notifications master toggle (FCM short WakeLock + 15s reconnect cap + priority boost); default off. */
    public static final String FAST_NOTIFICATIONS_ENABLED = "fast_notifications_enabled";
    /** Opt-in silent Keep-Alive foreground service (specialUse) under Fast notifications; default off. */
    public static final String FAST_NOTIFICATIONS_KEEP_ALIVE = "fast_notifications_keep_alive";
    /** Preferred outgoing photo quality mode ("original", "hd", "default"); absent falls back to SEND_ORIGINAL_PHOTOS. */
    public static final String DEFAULT_PHOTO_QUALITY = "default_photo_quality";
    /** Strip sensitive GPS & camera EXIF metadata from outgoing photos; default on. */
    public static final String EXIF_KEEP_CAPTURE_TIME = "exif_keep_capture_time";
    public static final String STRIP_PHOTO_EXIF = "strip_photo_exif";
    /** Enable Inline Message Translator in message long-press menu; default on. */
    public static final String INLINE_TRANSLATOR = "inline_translator";
    /** Preferred target language code for Inline Message Translator (vi, en, zh-CN, ja, ko, fr, de, th). */
    public static final String INLINE_TRANSLATOR_LANG = "inline_translator_lang";
    public static final String HIDE_ONLINE_DOTS = "hide_online_dots";
    public static final String COLLAPSE_CHAT_HEADER = "collapse_chat_header";
    public static final String COLLAPSE_CHAT_HEADER_SECONDS = "collapse_chat_header_seconds";
    public static final String OSM_LOCATION_PICKER = "osm_location_picker";
    /** Notify when a friend leaves the local friend list. */
    public static final String UNFRIEND_ALERT = "unfriend_alert";
    public static final String FRIEND_REQUEST_ALERT = "friend_request_alert";
    /** Chat voice note playback speed in percent (100, 125, 150, 200); default 100. */
    public static final String VOICE_PLAYBACK_SPEED_PCT = "voice_playback_speed_pct";
    /** Enable Local Message Bookmarks in message menu & Chat Info; default on. */
    public static final String MESSAGE_BOOKMARKS = "message_bookmarks";
    /** Enable Per-Contact Private Notes in Chat Info & conversation menu; default on. */
    public static final String CONTACT_NOTES = "contact_notes";
    /** Enable Save Sticker / GIF action in message menu; default on. */
    public static final String SAVE_STICKER_GIF = "save_sticker_gif";
    /** Opt-in Away / Driving smart auto-reply master toggle; default off. */
    public static final String AUTO_REPLY_ENABLED = "auto_reply_enabled";
    /** Allow Smart Auto-Reply in group chats (child of AUTO_REPLY_ENABLED); default off. */
    public static final String AUTO_REPLY_GROUPS = "auto_reply_groups";
    /** Per-conversation Smart Auto-Reply cooldown in minutes (1..180); default 30. */
    public static final String AUTO_REPLY_COOLDOWN_MIN = "auto_reply_cooldown_min";
    /** Customizable Smart Auto-Reply away message template. */
    public static final String AUTO_REPLY_MESSAGE = "auto_reply_message";
    /** Context-aware Auto-Reply profile id (0=Custom, 1=Driving, 2=After Work, 3=Meeting, 4=Weekend). */
    public static final String AUTO_REPLY_PROFILE = "zaxor_auto_reply_profile";
    /** Link Smart Auto-Reply with Work Quiet Schedule &amp; skip VIP contacts automatically. */
    public static final String AUTO_REPLY_LINK_QUIET = "zaxor_auto_reply_link_quiet";
    /** Enable Offline Chat History Exporter in Chat Info & conversation menu; default on. */
    public static final String OFFLINE_CHAT_EXPORTER = "offline_chat_exporter";
    /** Per-account prefix storing conversation IDs guarded by Confirm Send Guard. */
    public static final String SEND_GUARD_CHAT_IDS = "send_guard_chat_ids:";
    /** Prefix storing custom audio filename per conversation ID (device-local). */
    public static final String PER_CONTACT_SOUND_PREFIX = "per_contact_sound:";
    /** Prefix storing contact display label per custom sound entry (device-local). */
    public static final String PER_CONTACT_SOUND_LABEL_PREFIX = "per_contact_sound_label:";
    /** Privacy blur shield radius in dp (8 = light, 14 = medium, 22 = strong); default 14. */
    public static final String MESSAGE_SHIELD_BLUR_DP = "message_shield_blur_dp";
    /** Automatically re-engage Message Shield blur whenever returning to Zalo from background; default off. */
    public static final String MESSAGE_SHIELD_AUTO_RESUME = "message_shield_auto_resume";
    /** Confirm Send Guard child: also prompt before sending photos, videos, files, and voice notes; default on. */
    public static final String SEND_GUARD_MEDIA_VOICE = "send_guard_media_voice";
    /** Enable local per-account scheduled message reminders with composer auto-prefill; default on. */
    public static final String LOCAL_MESSAGE_REMINDERS = "local_message_reminders";
    /** Enable Media Size & Resolution Info in message menu & viewer; default on. */
    public static final String MEDIA_INFO_ENABLED = "media_info_enabled";
    /** Child of {@link #MEDIA_INFO_ENABLED}: show live resolution/size badge in full-screen media viewer; default on. */
    public static final String MEDIA_INFO_VIEWER_BADGE = "media_info_viewer_badge";
    /** Opt-in floating Focus Reader & Quick-Jump pill inside ChatView; default off. */
    public static final String CHAT_FOCUS_READER = "chat_focus_reader";
    /** Child of {@link #CHAT_FOCUS_READER}: also hide top chat header while Focus Reader is active; default off. */
    public static final String CHAT_FOCUS_HIDE_HEADER = "chat_focus_hide_header";
    /** Child of {@link #CHAT_FOCUS_READER}: show quick jump up/down buttons alongside Focus Reader; default on. */
    public static final String CHAT_QUICK_JUMP = "chat_quick_jump";
    /** Persisted vertical drag offset (dp) of the floating Focus Reader capsule from its default resting position. */
    public static final String CHAT_FOCUS_OFFSET_Y_DP = "chat_focus_offset_y_dp";
    /** Show Google Photos / system photo picker button next to gallery in Wall/Timeline comments; default on. */
    public static final String WALL_COMMENT_GOOGLE_PHOTOS = "wall_comment_google_photos";
    /** Wave V: Require confirmation before unfriend, leave group, or chat wipe; opt-in. */
    public static final String WAVE_V_CONFIRM_UNFRIEND_LEAVE = "wave_v_confirm_unfriend_leave";
    /** Wave V: Remember last non-default voice message playback speed across notes; default on. */
    public static final String WAVE_V_VOICE_SPEED_MEMORY = "wave_v_voice_speed_memory";
    /** Wave V: Automatically save unsent composer drafts locally per conversation; default on. */
    public static final String WAVE_V_AUTO_SAVE_DRAFTS = "wave_v_auto_save_drafts";
    /** Wave V: Strip zero-width tracking chars and redundant blank lines on copy; default on. */
    public static final String WAVE_V_CLEAN_TEXT_COPY = "wave_v_clean_text_copy";
    /** Wave V: Enhance pinned message banner for faster pinned-thread jumps; default on. */
    public static final String WAVE_V_QUICK_JUMP_PINNED = "wave_v_quick_jump_pinned";
    /** Wave V: Cap oversized sticker suggestion tray height to save chat reading space; default off. */
    public static final String WAVE_V_COMPACT_STICKER_BAR = "wave_v_compact_sticker_bar";
    /** Wave V: Compact non-root network transport & bandwidth quality pill on call screens; default off. */
    public static final String WAVE_V_CALL_NETWORK_HUD = "wave_v_call_network_hud";
    /** Wave V: Categorized app-private chat media cache breakdown inside Zaxor Settings; default on. */
    public static final String WAVE_V_CACHE_BREAKDOWN = "wave_v_cache_breakdown";
    /** Wave V: Boost low-contrast chat timestamps & date dividers to WCAG AA contrast; default off. */
    public static final String WAVE_V_HIGH_CONTRAST_TIMESTAMPS = "wave_v_high_contrast_timestamps";
    /** Wave V: Clamp floating Mini Chat coordinates inside display bounds after rotation; default on. */
    public static final String WAVE_V_MINICHAT_BOUNDS_GUARD = "wave_v_minichat_bounds_guard";
    /** Restore Zalo's legacy floating Mini Chat heads instead of native Android 11+ Bubbles; default on (restart to switch). */
    public static final String USE_LEGACY_MINI_CHAT = "use_legacy_mini_chat";
    /** Automatically expand incoming message notifications into Android Chat Bubbles (API 30+, opt-in); default off. */
    public static final String AUTO_EXPAND_INCOMING_BUBBLES = "auto_expand_incoming_bubbles";
    /** Opt-in Zero-MB Google Photos Mod auto-sync exporting Zalo photos/videos to Pictures/Zalo & Movies/Zalo; default off. */
    public static final String PHOTOS_ZERO_MB_AUTO_SYNC = "photos_zero_mb_auto_sync";
    /** Include MP4 videos in Zero-MB Google Photos Mod media sync; default on. */
    public static final String PHOTOS_ZERO_MB_INCLUDE_VIDEOS = "photos_zero_mb_include_videos";
    /** Phishing & Punycode link guard master toggle; default on. */
    public static final String PHISHING_LINK_GUARD = "phishing_link_guard";
    /** Child of {@link #PHISHING_LINK_GUARD}: resolve shortened URLs via SSRF-hardened HEAD-only check; default on. */
    public static final String PHISHING_UNSHORTEN_PREVIEW = "phishing_unshorten_preview";
    /** Offline chat entity extractor (Bank STK, Phone, Links, Tracking) in Chat Info & Conversation menu; default on. */
    public static final String CHAT_ENTITY_EXTRACTOR = "chat_entity_extractor";
    /** On-device Image OCR & VietQR decoder in message menu & full-screen viewer; default on. */
    public static final String IMAGE_OCR_ENABLED = "image_ocr_enabled";
    /** Child of {@link #IMAGE_OCR_ENABLED}: show quick OCR pill inside full-screen image viewer; default on. */
    public static final String IMAGE_OCR_VIEWER_BUTTON = "image_ocr_viewer_button";
    /** Per-app OLED night dimmer & warm amber blue-light filter (opt-in); default off. */
    public static final String LIVE_BLACK = "oled_live_black";
    public static final String OLED_DIMMER_ENABLED = "oled_dimmer_enabled";
    /** OLED dimmer black-veil opacity percentage (0-75); default 35. */
    public static final String OLED_DIMMER_INTENSITY = "oled_dimmer_intensity";
    /** OLED dimmer warm amber blue-light filter percentage (0-60); default 20. */
    public static final String OLED_DIMMER_WARMTH = "oled_dimmer_warmth";
    /** Optional auto-night schedule (22:00-06:00) for OLED night dimmer; default off. */
    public static final String OLED_DIMMER_AUTO_NIGHT = "oled_dimmer_auto_night";
    /** Owner-authorized live-toggleable local recalled-message keeper & vault master toggle; default on. */
    public static final String RECALLED_MESSAGE_VAULT = "recalled_message_vault";
    /** Child of {@link #RECALLED_MESSAGE_VAULT}: show highlighted 'Đã thu hồi' capsule badge in chat bubbles; default on. */
    public static final String RECALLED_MESSAGE_BADGE = "recalled_message_badge";
    /** Child of {@link #RECALLED_MESSAGE_VAULT}: save recalled message snapshots to local searchable vault; default on. */
    public static final String RECALLED_MESSAGE_VAULT_LOG = "recalled_message_vault_log";
    /** Inline Vietnamese money & math calculator pill inside chat input bar (=150k*3+30k); default on. */
    public static final String INLINE_CHAT_CALC = "inline_chat_calc";
    /** Device-local default VietQR bank label & account number (strictly excluded from SettingsBackup). */
    public static final String VIETQR_DEFAULT_BANK = "zaxor_vietqr_default_bank";
    public static final String VIETQR_DEFAULT_ACCOUNT = "zaxor_vietqr_default_account";
    /** Work-Hours Quiet Schedule & VIP Bypass JSON configuration; default off. */
    public static final String WORK_QUIET_SCHEDULE_JSON = "zaxor_work_quiet_schedule_json";
    /** Local offline AES-256-GCM (.kxv) Vault PBKDF2 salt & PIN verifier hashes (zero plaintext PIN stored). */
    public static final String LOCAL_KXV_PIN_SALT = "zaxor_kxv_pin_salt";
    public static final String LOCAL_KXV_PIN_HASH = "zaxor_kxv_pin_hash";
    public static final String LOCAL_KXV_DECOY_HASH = "zaxor_kxv_decoy_hash";
    /** Full-Bleed Floating Liquid Glass mode (content scrolls behind top, filter, and bottom glass bars); default on with the glass dock. */
    public static final String LIQUID_GLASS_FULL_BLEED = "liquid_glass_full_bleed";
    /** Route Zalo Location Google Maps via MicroG Dynamite with 16KB ELF preflight safety; default on. */
    public static final String GOOGLE_MAPS_VIA_MICROG = "google_maps_via_microg";
    /** Auto-enable GPU Bilateral Studio Beauty filter on all video calls (opt-in); default off. */
    public static final String VIDEO_BEAUTY_ENABLED = "video_beauty_enabled";
    /** Upgrade Zalo's native in-call beauty filter shader with KazeXor's clean bilateral GPU shader; default on. */
    public static final String VIDEO_BEAUTY_UPGRADE_NATIVE = "video_beauty_upgrade_native";
    /** Active Studio Beauty preset index (-1 = custom, 0..5 = built-in presets). */
    public static final String VIDEO_BEAUTY_PRESET = "video_beauty_preset";
    /** Studio Beauty bilateral skin smoothing intensity (0..100). */
    public static final String VIDEO_BEAUTY_SMOOTH = "video_beauty_smooth";
    /** Studio Beauty adaptive portrait radiance lift (0..100). */
    public static final String VIDEO_BEAUTY_BRIGHT = "video_beauty_bright";
    /** Studio Beauty natural rosé cheek undertone (0..100). */
    public static final String VIDEO_BEAUTY_ROSY = "video_beauty_rosy";
    /** Studio Beauty color temperature (0 = cool, 50 = neutral, 100 = warm golden). */
    public static final String VIDEO_BEAUTY_WARMTH = "video_beauty_warmth";
    /** Studio Beauty selective eye & detail clarity sharpening (0..100). */
    public static final String VIDEO_BEAUTY_CLARITY = "video_beauty_clarity";
    /** Horizontally mirror outgoing video call camera frames to match local selfie preview; default off. */
    public static final String VIDEO_BEAUTY_MIRROR_OUTGOING = "video_beauty_mirror_outgoing";
    /** 20-feature wave preferences: */
    /** Long-press Peek & Pop read-only chat preview (zero read receipts); default on. */
    public static final String CHAT_PEEK_PREVIEW = "chat_peek_preview";
    /** Opt-in protected chat screenshot, copy & forward freedom (preserves passcode/payment); default off. */
    public static final String PROTECTED_CHAT_FREEDOM = "protected_chat_freedom";
    /** Opt-in self-recall retention: also keep messages recalled by yourself; default off. */
    public static final String RECALLED_KEEP_OWN = "recalled_keep_own";
    /** Pin favorite chats (and optional My Cloud) at top of Zalo's Share & Forward sheet; default on. */
    public static final String SHARE_SHEET_PINNED_ENABLED = "share_sheet_pinned_enabled";
    /** Auto-pin My Cloud at top of Share & Forward sheet; default on. */
    public static final String SHARE_SHEET_PIN_MY_CLOUD = "share_sheet_pin_my_cloud";
    /** Per-account ordered CSV of Share & Forward sheet pinned UIDs (device-local). */
    public static final String SHARE_SHEET_PINNED_UIDS = "share_sheet_pinned_uids:";
    /** On-device Voice-to-Text transcript action in voice message menu; default on. */
    public static final String VOICE_TRANSCRIPT_ENABLED = "voice_transcript_enabled";
    /** Unlock Zalo's native expanded reaction bottom-sheet '+' gate; default on. */
    public static final String UNLOCK_NATIVE_EXPAND_REACTION = "unlock_native_expand_reaction";
    /** Portable JSON array of custom scheduled reminder quick templates. */
    public static final String REMINDER_CUSTOM_TEMPLATES_JSON = "reminder_custom_templates_json";
    /** Opt-in circular self-avatar / monogram badge inside the floating Liquid Glass search pill; default off. */
    public static final String LIQUID_GLASS_HEADER_AVATAR = "liquid_glass_header_avatar";
    /** Opt-in circular PrismGlass X0R quick-hub jump pill beside the floating bottom dock; default off. */
    public static final String DOCK_X0R_SHORTCUT = "dock_x0r_shortcut";
    /** Opt-in adaptive Dual-Pane split Messages layout on foldables & tablets (>=640dp); default off. */
    public static final String DUAL_PANE_FOLDABLE = "dual_pane_foldable";
    /** Opt-in compact inbox row spacing layout for denser chat lists; default off. */
    public static final String COMPACT_INBOX_LAYOUT = "compact_inbox_layout";
    /** Opt-in hide floating quick-forward/share & quick-heart icons next to chat media bubbles; default off. */
    public static final String HIDE_QUICK_MEDIA_BUTTONS = "hide_quick_media_buttons";
    /** Guard Android 8+ NotificationChannel tones against Zalo resetting custom sounds; default on. */
    public static final String GUARD_NOTIF_SOUND_RESET = "guard_notif_sound_reset";
    /** Opt-in remote-only video call recording (omits self PiP overlay); default off. */
    public static final String CALL_RECORDING_REMOTE_ONLY = "call_recording_remote_only";
    /** Optional limits for outgoing native transcodes. Zero leaves the manual limit unset. */
    public static final String VIDEO_LIMIT_MBPS = "video_limit_mbps";
    public static final String VIDEO_LIMIT_METERED = "video_limit_metered";
    public static final String VIDEO_LIMIT_HOT = "video_limit_hot";
    /** Opt-in skip video re-encode / 25 Mbps ultrafast 500 MB pass-through ceiling; default off. */
    public static final String VIDEO_SKIP_REENCODE = "video_skip_reencode";
    /** Automated media cache janitor retention days (0=off, 30, 60, 90); default 0. */
    public static final String AUTO_CACHE_JANITOR_DAYS = "auto_cache_janitor_days";
    /** Device-local timestamp of last automatic media cache janitor sweep. */
    public static final String AUTO_CACHE_JANITOR_LAST_SWEEP = "auto_cache_janitor_last_sweep";
    /** Call recording library audio playback speed in percent (100, 125, 150, 200); default 100. */
    public static final String CALL_RECORDING_PLAYBACK_SPEED_PCT = "call_recording_playback_speed_pct";
    /** Archive local images/voice notes/files before incoming recall deletes Zalo's temp cache; default on. */
    public static final String RECALLED_MEDIA_ARCHIVE = "recalled_media_archive";
    /** Opt-in Smart Stranger & Quiet-Hours Call Shield master toggle; default off. */
    public static final String CALL_SHIELD_ENABLED = "call_shield_enabled";
    /** Announce incoming caller name via Android TextToSpeech. */
    public static final String CALL_ANNOUNCE_CALLER = "call_announce_caller";
    /** Sync blocked contacts across NotificationRules and SmartCallShield. */
    public static final String SYNC_BLOCKED_CONTACTS = "sync_blocked_contacts";
    /** Call Shield action mode: 0 = Silence ringer safely (default), 1 = Auto-decline incoming call. */
    public static final String CALL_SHIELD_MODE = "call_shield_mode";
    /** Call Shield caller scope: 0 = Strangers / non-friends only, 1 = All non-VIP calls. */
    public static final String CALL_SHIELD_SCOPE = "call_shield_scope";
    /** Call Shield schedule gate: true = active only during quiet hours (default), false = always active 24/7. */
    public static final String CALL_SHIELD_QUIET_ONLY = "call_shield_quiet_only";
    /** Call Shield quiet window start hour (0..23); default 22. */
    public static final String CALL_SHIELD_START_HOUR = "call_shield_start_hour";
    /** Call Shield quiet window end hour (0..23); default 7. */
    public static final String CALL_SHIELD_END_HOUR = "call_shield_end_hour";
    /** Also treat Work Quiet Schedule VIP contacts as Call Shield VIPs; default on. */
    public static final String CALL_SHIELD_SHARE_QUIET_VIPS = "call_shield_share_quiet_vips";
    /** Custom map & coordinate location picker inside Zalo's chat location sheet; default on. */
    public static final String CUSTOM_LOCATION_PICKER = "custom_location_picker";
    /** Custom system message pill styling, templates, and batching in group chats; default off. */
    public static final String CUSTOM_SYSTEM_MESSAGE_PILL = "custom_system_message_pill";
    /** Separate Zalo message notifications into per-conversation groups; default on. */
    public static final String GROUP_NOTIFS_BY_CONVERSATION = "group_notifs_by_conversation";
    /** Show live typing status in Zalo's inbox list rows; default on. */
    public static final String INBOX_TYPING_INDICATOR = "inbox_typing_indicator";
    /** Keep speakerphone / chosen audio route when Bluetooth smartwatch reconnects; default on. */
    public static final String CALL_AUDIO_ROUTE_GUARD = "call_audio_route_guard";
    /** Enhance incoming call notifications for smartwatches; default on. */
    public static final String SMARTWATCH_CALL_NOTICE = "smartwatch_call_notice";
    /** Composer button names (CSV): detected, saved order, hidden. Empty leaves the stock row. */
    public static final String COMPOSER_ICONS_SEEN = "composer_icons_seen";
    public static final String COMPOSER_ICONS_ORDER = "composer_icons_order";
    public static final String COMPOSER_ICONS_HIDDEN = "composer_icons_hidden";
    /** Hidden Zalo Client Features Lab (opt-in toggles, all default off): */
    public static final String HIDDEN_VOICE_FIRST = "hidden_zalo_voice_first";
    public static final String HIDDEN_SHORTCUTS = "hidden_zalo_shortcuts";
    /** Dedicated toggle for Zalo's @GIF search button in chat panel; default on. */
    public static final String SEARCH_GIF_IN_PANEL = "search_gif_in_panel";
    public static final String HIDDEN_VOICE_MEDIA = "hidden_zalo_voice_media";
    public static final String HIDDEN_PROFILE_TOOLS = "hidden_zalo_profile_tools";
    public static final String HIDDEN_BUILD_INFO = "hidden_zalo_build_info";
    public static final String HIDDEN_CHAT_UX = "hidden_zalo_chat_ux";
    /** In-Chat Audio Player, MiniApp PDF Preview, Native View Origin, EXIF Clear & Auto-Download HD. */
    public static final String HIDDEN_MEDIA_READER = "hidden_zalo_media_reader";
    /** HTTP/3 (QUIC) Network, Modern CameraX Engine, Hardware ESC Back & Sync OS Font Size (restart). */
    public static final String HIDDEN_NETWORK_CAMERA = "hidden_zalo_network_camera";
    /** MediaPipe Face FX, Story Beauty, Multi-Photo Feed Collage, Emoji Status, Reactions v3 & Unified Browser. */
    public static final String HIDDEN_SOCIAL_BEAUTY = "hidden_zalo_social_beauty";
    /** Friend Relation Cleanup, E2EE Incognito, Clone Group, Account Data Export & PC-to-Mobile Backup. */
    public static final String HIDDEN_TOOLS_CLEANUP = "hidden_zalo_tools_cleanup";
    /** Native TTS/STT (incl. E2EE), AI Vision Quick OCR, Auto/Chat/Feed Translate & Android 12+ CallStyle. */
    public static final String HIDDEN_SPEECH_TRANSLATE_CALL = "hidden_zalo_speech_translate_call";
    /** Next-Gen JPEG XL (JXL) Photo Upload & HEIC Format Support (restart). */
    public static final String HIDDEN_NEXTGEN_CODECS = "hidden_zalo_nextgen_codecs";
    /** Quick Reply Slash Snippets (/stk, /dc, /baogia + dynamic variables {ngay}, {gio}, {thu}); default on. */
    public static final String SLASH_SNIPPETS_ENABLED = "slash_snippets_enabled";
    /** Serialized JSON array of user Quick Reply Slash Snippets. */
    public static final String SLASH_SNIPPETS_JSON = "slash_snippets_json";
    /** Elite Wave: Wrong-Group & Cross-Chat Paste-Mismatch Guard; opt-in default off. */
    public static final String WRONG_GROUP_GUARD_ENABLED = "wrong_group_guard_enabled";
    /** Elite Wave: VN Financial & Deepfake Scam Shield; opt-in default off. */
    public static final String VN_SCAM_SHIELD_ENABLED = "vn_scam_shield_enabled";
    /** Elite Wave: Anti-Edit Message History Diff capture; opt-in default off. */
    public static final String ANTI_EDIT_HISTORY_ENABLED = "anti_edit_history_enabled";
    /** Device-local JSON ring-buffer of observed message edits (excluded from backup). */
    public static final String ANTI_EDIT_HISTORY_JSON = "anti_edit_history_json";
    /** Device-local JSON queue of scheduled local messages. */
    public static final String SCHEDULED_MESSAGES_JSON = "scheduled_messages_json";
    /** Wave 65: Scheduled message queue master toggle; opt-in default off. */
    public static final String SCHEDULED_MESSAGES_ENABLED = "scheduled_messages_enabled";
    /** Wave 65: Per-contact call automation master toggle; opt-in default off. */
    public static final String CALL_AUTOMATION_ENABLED = "call_automation_enabled";
    /** Wave 65: Auto-record only whitelisted contact UIDs. */
    public static final String CALL_AUTO_RECORD_WHITELIST_ONLY = "call_auto_record_whitelist_only";
    /** Wave 65: Comma-separated contact UIDs for call auto-record whitelist. */
    public static final String CALL_AUTO_RECORD_WHITELIST_CSV = "call_auto_record_whitelist_csv";
    /** Wave 65: Voice note mic gain & noise gate DSP toggle; opt-in default off. */
    public static final String VOICE_DSP_ENABLED = "voice_dsp_enabled";
    /** Wave 65: Voice note mic gain percentage (100-300). */
    public static final String VOICE_DSP_GAIN_PCT = "voice_dsp_gain_pct";
    /** Wave 65: Voice note noise gate threshold in dBFS (-60 to -20). */
    public static final String VOICE_DSP_GATE_DBFS = "voice_dsp_gate_dbfs";
    /** Wave 65: Smart media & cache auto-purge toggle; opt-in default off. */
    public static final String MEDIA_AUTO_PURGE_ENABLED = "media_auto_purge_enabled";
    /** Wave 65: Smart media & cache auto-purge retention days. */
    public static final String MEDIA_AUTO_PURGE_DAYS = "media_auto_purge_days";
    /** Wave 65: Stealth hidden chat search & biometric shield toggle; opt-in default off. */
    public static final String HIDDEN_CHAT_SHIELD_ENABLED = "hidden_chat_shield_enabled";
    /** Wave 65: Comma-separated stealth-hidden conversation UIDs. */
    public static final String HIDDEN_CHAT_SHIELD_UIDS_CSV = "hidden_chat_shield_uids_csv";
    /** Elite Wave: Off-Duty Work Stealth mode hiding/muting work groups; opt-in default off. */
    public static final String OFF_DUTY_WORK_STEALTH = "off_duty_work_stealth";
    /** Portable CSV of folded keywords identifying work groups for Off-Duty Work Stealth. */
    public static final String OFF_DUTY_WORK_KEYWORDS = "off_duty_work_keywords";
    /** Elite Wave: Voice Note Skip-Silence trimmer; opt-in default off. */
    public static final String VOICE_SKIP_SILENCE_ENABLED = "voice_skip_silence_enabled";
    /** Portable CSV of whitelisted folders excluded from Per-Chat Storage Radar purge. */
    public static final String STORAGE_RADAR_WHITELIST_CSV = "storage_radar_whitelist_csv";
    /** Elite Wave: Auto-Keep VIP Media Sentinel mirroring VIP files before server expiry; opt-in default off. */
    public static final String AUTO_KEEP_VIP_MEDIA_ENABLED = "auto_keep_vip_media_enabled";
    /** Portable CSV of VIP chat names for Auto-Keep Media Sentinel. */
    public static final String AUTO_KEEP_VIP_CHATS_CSV = "auto_keep_vip_chats_csv";
    /** Elite Wave: Manual Streamer / Screen-Record Redact Mode; opt-in default off. */
    public static final String STREAMER_REDACT_MODE = "streamer_redact_mode";
    /** Elite Wave: Automatically redact when a virtual/presentation display is active; opt-in default off. */
    public static final String STREAMER_AUTO_ON_RECORD = "streamer_auto_on_record";
    /** Elite Wave: Accelerometer Flip-to-Lock Panic; opt-in default off (pause-immune). */
    public static final String FLIP_TO_LOCK_PANIC = "flip_to_lock_panic";
    /** Device-local salted SHA-256 secret search dial-code (excluded from backup). */
    public static final String SECRET_DIAL_CODE_SALT = "secret_dial_code_salt";
    public static final String SECRET_DIAL_CODE_HASH = "secret_dial_code_hash";
    /** Elite Wave: Periodic call duration haptic pacer interval in minutes (0/5/10/15); default 0. */
    public static final String CALL_HAPTIC_PACER_MIN = "call_haptic_pacer_min";
    /** Elite Wave: Call sleep auto-hangup timer in minutes (0/30/60/120); default 0. */
    public static final String CALL_SLEEP_AUTO_HANGUP_MIN = "call_sleep_auto_hangup_min";
    /** Elite Wave: 1-Tap Senior / Parent Safe-Mode Super-Preset active flag; opt-in default off. */
    public static final String SENIOR_SAFE_MODE_ACTIVE = "senior_safe_mode_active";
    /** Device-local pre-Senior-Mode preference snapshot for 1-tap revert (excluded from backup). */
    public static final String SENIOR_SAFE_MODE_SNAPSHOT = "senior_safe_mode_snapshot";
    /** Global Master Pause: temporarily pauses non-security Zalo X0R tweaks (Biometric Lock stays immune). */
    public static final String MASTER_PAUSE = "zaxor_master_pause";
    /** In-app UI language override for Zalo X0R: "" (Auto), "vi" (Tiếng Việt), "tr" (Türkçe), or "en" (English). */
    public static final String LANGUAGE_OVERRIDE = "zaxor_language_override";
    /** Pro in-app camera capture quality mode: 0 = Zalo default, 1 = High (95%), 2 = Pro Lossless (100%). */
    public static final String CAMERA_CAPTURE_QUALITY_MODE = "camera_capture_quality_mode";
    /** Anti-expiry Chat File Keeper master toggle (auto-archives downloaded chat files locally); opt-in default off. */
    public static final String CHAT_FILE_KEEPER_ENABLED = "chat_file_keeper_enabled";
    /** Chat File Keeper filter: true = documents/archives/audio only (default), false = all downloaded files. */
    public static final String CHAT_FILE_KEEPER_DOCS_ONLY = "chat_file_keeper_docs_only";
    /** Chat File Keeper max single-file size in MB (0 = unlimited, 25/50/100/250); default 50. */
    public static final String CHAT_FILE_KEEPER_MAX_MB = "chat_file_keeper_max_mb";
    /** Enable 1-tap Delete All Chat Media in conversation long-press menu & Chat Info; opt-in default off. */
    public static final String DELETE_ALL_CHAT_MEDIA = "delete_all_chat_media";
    /** Per-account prefix storing per-chat stealth override (0=default, 1=always stealth, 2=always visible). */
    public static final String PER_CHAT_STEALTH_PREFIX = "per_chat_stealth:";
    /** Global UI design language: 0 = iOS 27.3 RC Liquid Glass (default), 1 = Android 18 Material 3 Expressive. */
    public static final String UI_DESIGN_STYLE = "ui_design_style";
    /** 20 Power Features (distributed cleanly across the 50 Zalo Flagship Suites; all opt-in default false). */
    public static final String HIDE_LAST_MSG_PREVIEW = "hide_last_msg_preview";
    public static final String SHAKE_TO_BLUR_PANIC = "shake_to_blur_panic";
    public static final String PER_CHAT_BIOMETRIC_LOCK = "per_chat_biometric_lock";
    public static final String ANTI_SCAM_APK_GUARD = "anti_scam_apk_guard";
    public static final String SENIOR_SAFE_MODE = "senior_safe_mode_v2";
    public static final String SCHEDULED_SEND_QUEUE = "scheduled_send_queue";
    public static final String SMART_TEMPLATE_VARS = "smart_template_vars";
    public static final String SMART_OCR_ENTITIES = "smart_ocr_entities";
    public static final String CONTACT_MILESTONES = "contact_milestones";
    public static final String WATERMARK_PRESETS = "watermark_presets";
    public static final String DOC_BW_SCAN_FILTER = "doc_bw_scan_filter";
    public static final String AUTO_EARPIECE_VOICE = "auto_earpiece_voice";
    public static final String VOICE_TO_TRANSLATE = "voice_to_translate";
    public static final String CHAT_MEDIA_ZIP_ARCHIVE = "chat_media_zip_archive";
    public static final String SMART_GROUP_DIGEST = "smart_group_digest";
    public static final String CELLULAR_ULTRA_SAVER = "cellular_ultra_saver";
    public static final String IN_CALL_QUICK_MEMO = "in_call_quick_memo";
    public static final String READING_POSITION_PIN = "reading_position_pin";
    public static final String AUTO_HIDE_STALE_OTP_OA = "auto_hide_stale_otp_oa";
    public static final String SAVED_ONLINE_SHARING = "saved_online_sharing";

    public static SharedPreferences of(Context context) {
        return context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    /** Security-boundary & diagnostic keys immune to Global Master Pause. */
    public static boolean isPauseImmuneKey(String key) {
        if (key == null) return false;
        return MASTER_PAUSE.equals(key)
            || HIDE_IN_RECENTS.equals(key)
            || FLIP_TO_LOCK_PANIC.equals(key)
            || SENIOR_SAFE_MODE_ACTIVE.equals(key)
            || BUG_LOG_DETAILED.equals(key)
            || BUG_LOG_OFF.equals(key)
            || BUG_LOG_EXIT_SEEN.equals(key)
            || key.startsWith("biometric_lock_");
    }

    public static boolean isMasterPaused(Context context) {
        if (context == null) return false;
        try {
            return of(context).getBoolean(MASTER_PAUSE, false);
        } catch (ClassCastException wrongType) {
            return false;
        }
    }

    public static void setMasterPaused(Context context, boolean paused) {
        if (context == null) return;
        of(context).edit().putBoolean(MASTER_PAUSE, paused).commit();
        try {
            app.zaxor.extension.zalo.messages.FastNotifications.onMasterPauseChanged(context, paused);
        } catch (Throwable ignored) { }
        try {
            app.zaxor.extension.zalo.messages.ZaloDynamicIsland.onMasterPauseChanged(paused);
        } catch (Throwable ignored) { }
        try {
            app.zaxor.extension.zalo.messages.CleanChatList.invalidateCache();
        } catch (Throwable ignored) { }
        try {
            app.zaxor.extension.zalo.ui.OledNightDimmer.refreshAll();
            app.zaxor.extension.zalo.ui.DualPaneFoldableLayout.refreshAll();
        } catch (Throwable ignored) { }
        try {
            app.zaxor.extension.zalo.messages.ChatTags.invalidateCache();
        } catch (Throwable ignored) { }
        try {
            app.zaxor.extension.zalo.navigation.ChatScreenGlass.refreshAll(context);
        } catch (Throwable ignored) { }
        try {
            app.zaxor.extension.zalo.messages.ZaloWorkQuietSchedule.invalidateCache();
        } catch (Throwable ignored) { }
        try {
            app.zaxor.extension.zalo.messages.InboxFilter.refreshGlassTheme(context);
        } catch (Throwable ignored) { }
        try {
            app.zaxor.extension.zalo.call.VideoCallBeautyFilter.invalidateCache();
        } catch (Throwable ignored) { }
        try {
            app.zaxor.extension.zalo.call.SmartCallShield.invalidateCache();
        } catch (Throwable ignored) { }
        try {
            app.zaxor.extension.zalo.extras.ZaloRemoteConfig.invalidateCache();
        } catch (Throwable ignored) { }
        try {
            app.zaxor.extension.zalo.chat.PerChatStealthRules.invalidateCache();
        } catch (Throwable ignored) { }
        try {
            app.zaxor.extension.zalo.media.CameraQualityEngine.invalidateCache();
        } catch (Throwable ignored) { }
    }

    public static String normalizeLanguageOverride(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || "auto".equalsIgnoreCase(trimmed)) return "";
        String canon = app.zaxor.aurora.AuroraGlobalStrings.canonicalize(trimmed);
        return canon != null ? canon : "";
    }

    public static String languageOverride(Context context) {
        if (context == null) return "";
        try {
            return normalizeLanguageOverride(of(context).getString(LANGUAGE_OVERRIDE, ""));
        } catch (ClassCastException wrongType) {
            return "";
        }
    }

    /** Reads the raw persisted boolean option bypassing Master Pause (for Settings UI, snapshots, and reset). */
    public static boolean rawBool(Context context, String key, boolean fallback) {
        if (context == null) return fallback;
        try {
            return of(context).getBoolean(key, fallback);
        } catch (ClassCastException wrongType) {
            return fallback;
        }
    }

    /** Resolves the current Application context defensively via ActivityThread. */
    public static Context appContext() {
        try {
            return (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Reads a boolean option; a missing context means off, and a mismatched stored type returns {@code fallback}. */
    public static boolean bool(Context context, String key, boolean fallback) {
        if (context == null) return false;
        if (!isPauseImmuneKey(key) && isMasterPaused(context)) return false;
        try {
            return of(context).getBoolean(key, fallback);
        } catch (ClassCastException wrongType) {
            return fallback;
        }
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

    /** Reads a string option; a missing context or wrong type returns {@code fallback}. */
    public static String string(Context context, String key, String fallback) {
        if (context == null) return fallback;
        try {
            String value = of(context).getString(key, fallback);
            return value == null ? fallback : value;
        } catch (ClassCastException wrongType) {
            return fallback;
        }
    }
}
