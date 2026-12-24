package fr.josselinonduty.snapchat;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import fr.josselinonduty.snapchat.ui.FeatureRegistry;

/** SharedPreferences-backed settings for the SnapTweaks runtime. */
public final class Prefs {
    private static final String FILE = "fr.josselinonduty.snapchat";

    public static final String DISABLE_ADS = "disable_ads";
    public static final String BLOCK_ANALYTICS = "block_analytics";
    public static final String HIDE_UPSELLS = "hide_upsells";
    public static final String HIDE_AI = "hide_ai";
    public static final String HIDE_MY_AI = "hide_my_ai";
    public static final String HIDE_TEAM_SNAPCHAT = "hide_team_snapchat";
    public static final String HIDE_STORIES_TAB = "hide_stories_tab";
    public static final String HIDE_SPOTLIGHT_TAB = "hide_spotlight_tab";
    public static final String HIDE_MAP_TAB = "hide_map_tab";

    public static final String HIDE_READS = "hide_reads";
    public static final String HIDE_SAVE_EVENTS = "hide_save_events";
    public static final String HIDE_TYPING = "hide_typing";
    public static final String HIDE_PRESENCE = "hide_presence";
    public static final String AUTO_CLEAN_LINKS = "auto_clean_links";

    public static final String AUTO_SAVE_MEDIA = "auto_save_media";
    public static final String KEEP_SCREEN_ON = "keep_screen_on";
    public static final String SECURE_WINDOW = "secure_window";
    public static final String KEEP_DELETED_MSGS = "keep_deleted_msgs";
    public static final String RESTORE_DELETED_MSGS = "restore_deleted_msgs";
    public static final String MSG_DELETED_PREFIX = "msg_deleted_prefix";
    public static final String PREVENT_FORCED_LOGOUT = "prevent_forced_logout";
    public static final String BYPASS_MSG_ACTIONS = "bypass_msg_actions";
    public static final String UNSAVEABLE_MESSAGES = "unsaveable_messages";
    public static final String HIDE_STREAK_RESTORE = "hide_streak_restore";
    public static final String DISABLE_SNAP_MODE_RESTRICTIONS = "disable_snap_mode_restrictions";
    public static final String REMOVE_GROUPS_LOCKED = "remove_groups_locked";
    public static final String UNLIMITED_SNAP_VIEW = "unlimited_snap_view";

    public static final String VAULT_SAVE_IMAGES = "vault_save_images";
    public static final String VAULT_SAVE_VIDEOS = "vault_save_videos";
    public static final String VAULT_SAVE_AUDIO = "vault_save_audio";

    public static final String BLUR_ENABLED = "blur_enabled";
    public static final String TRAVEL_BOOT_RESUME = "travel_boot_resume";
    public static final String AUTO_REPEAT_COUNT = "auto_repeat_count";
    public static final String AUTO_REPEAT_DELAY_SEC = "auto_repeat_delay_sec";

    // Chat-list filter bar / banner hiders (real text-matched view filters in UpsellHider).
    public static final String HIDE_CHIP_NEW_REACTIONS = "hide_chip_new_reactions";
    public static final String HIDE_CHIP_NEAR_ME = "hide_chip_near_me";
    public static final String HIDE_CHIP_UNREPLIED = "hide_chip_unreplied";
    public static final String HIDE_CHIP_CALLS = "hide_chip_calls";
    public static final String HIDE_CHIP_BEST_FRIENDS = "hide_chip_best_friends";
    public static final String HIDE_CHIP_STREAKS = "hide_chip_streaks";
    public static final String HIDE_CHIP_NEW = "hide_chip_new";
    public static final String HIDE_CHIP_GAMES = "hide_chip_games";
    public static final String HIDE_CHIP_GROUPS = "hide_chip_groups";
    public static final String HIDE_CHIP_MY_AI = "hide_chip_my_ai";

    public static final String SPOOFER_ENABLED = "spoofer_enabled";
    public static final String SPOOF_LAT = "spoof_lat";
    public static final String SPOOF_LON = "spoof_lon";
    public static final String SPOOF_SPEED_KMH = "spoof_speed_kmh";
    public static final String SPOOF_MODE = "spoof_mode";
    public static final String TRAVEL_ACCURACY = "travel_accuracy";
    public static final String TRAVEL_FAVORITES = "travel_favorites";
    public static final String TRAVEL_SCHEDULES = "travel_schedules";

    public static final String THEME_MODE = "theme_mode"; // 0 light, 1 dark, 2 amoled
    public static final String ACCENT = "accent";
    public static final String MATERIAL_YOU = "material_you";
    public static final String TRANSPARENCY = "transparency"; // 0..100 (0 = opaque)
    public static final String BLUR = "blur_dp";
    public static final String CORNER = "corner_dp";

    public static final String RECOVERY_USERNAME = "recovery_username";
    public static final String RECOVERY_EMAIL = "recovery_email";
    public static final String RECOVERY_MOBILE = "recovery_mobile";
    public static final String RECOVERY_DEVICE = "recovery_device";
    public static final String RECOVERY_FRIEND = "recovery_friend";
    public static final String AUTO_SNAP_SHORTCUT = "auto_snap_shortcut";
    public static final String AUTO_MODE = "auto_mode"; // "photo" (native camera Snap) or "message"
    public static final String AUTO_SNAP_LENS_ID = "auto_snap_lens_id"; // STREAK lens 63399101121
    public static final String AUTO_PHOTO_ENGINE = "auto_photo_engine"; // "ui", "virtual", "headless"
    public static final String AUTO_RECIPIENTS = "auto_recipients";
    public static final String AUTO_MESSAGE = "auto_message";
    public static final String AUTO_SCHEDULE_ENABLED = "auto_schedule_enabled";
    public static final String AUTO_SCHEDULE_MINUTES = "auto_schedule_minutes"; // minutes after midnight
    public static final String AUTO_SCHEDULE_MODE = "auto_schedule_mode"; // "interval" or "daily"
    public static final String AUTO_INTERVAL_HOURS = "auto_interval_hours"; // 6, 12 or 24
    public static final String AUTO_NEXT_TRIGGER = "auto_next_trigger"; // epoch millis
    public static final String AUTO_NATIVE_FIRST = "auto_native_first"; // try in-process native send first
    public static final String AUTO_SCORE_COUNT = "auto_score_count";
    public static final String AUTO_SCORE_DELAY_SEC = "auto_score_delay_sec";
    public static final String AUTO_LAST_RUN_DAY = "auto_last_run_day";
    public static final String AUTO_PENDING_UI_RUN = "auto_pending_ui_run";
    public static final String AUTO_PENDING_UI_TIME = "auto_pending_ui_time";
    public static final String AUTO_COLD_RETRIES = "auto_cold_retries";
    public static final String AUTO_DEFERRED_PENDING = "auto_deferred_pending";
    public static final String AUTO_DEFERRED_RUN = "auto_deferred_run";
    public static final String AUTO_TEST_PENDING = "auto_test_pending";
    public static final String AUTO_LAST_TIME = "auto_last_time";
    public static final String AUTO_LAST_STATUS = "auto_last_status";

    // Auto Snap Streak: multi-select targets, streak-aware auto mode, native multi-recipient sends.
    public static final String AUTO_STREAK_ENABLED = "auto_streak_enabled";
    public static final String AUTO_STREAK_MODE = "auto_streak_mode"; // streaks / selected / both
    public static final String AUTO_STREAK_KIND = "auto_streak_kind"; // snap / chat
    public static final String AUTO_STREAK_TARGETS = "auto_streak_targets";
    public static final String AUTO_STREAK_SELECTED = "auto_streak_selected";
    public static final String AUTO_STREAK_LAST_STATUS = "auto_streak_last_status";
    public static final String AUTO_STREAK_LAST_TIME = "auto_streak_last_time";

    // Auto Spotlight: background trending download + native Spotlight upload loop every 2-3 min.
    public static final String AUTO_SPOTLIGHT_ENABLED = "auto_spotlight_enabled";
    public static final String AUTO_SPOTLIGHT_INTERVAL_MIN = "auto_spotlight_interval_min";
    public static final String AUTO_SPOTLIGHT_NEXT_TRIGGER = "auto_spotlight_next_trigger";
    public static final String AUTO_SPOTLIGHT_LAST_TIME = "auto_spotlight_last_time";
    public static final String AUTO_SPOTLIGHT_LAST_STATUS = "auto_spotlight_last_status";
    public static final String AUTO_SPOTLIGHT_SEEN = "auto_spotlight_seen";
    public static final String AUTO_SPOTLIGHT_LOG = "auto_spotlight_log";
    public static final String AUTO_SPOTLIGHT_LAST_TITLE = "auto_spotlight_last_title";
    public static final String AUTO_SPOTLIGHT_LAST_DESC = "auto_spotlight_last_desc";
    public static final String AUTO_SPOTLIGHT_LAST_ID = "auto_spotlight_last_id";
    public static final String AUTO_SPOTLIGHT_COUNT = "auto_spotlight_count";
    public static final String AUTO_SPOTLIGHT_TOPICS = "auto_spotlight_topics";
    public static final String AUTO_SPOTLIGHT_INCLUDE_KEYWORDS = "auto_spotlight_include_keywords";
    public static final String AUTO_SPOTLIGHT_EXCLUDE_KEYWORDS = "auto_spotlight_exclude_keywords";
    public static final String AUTO_SPOTLIGHT_AVOID_THIRST_TRAPS = "auto_spotlight_avoid_thirst_traps";

    public static final String FAKE_SNAP_SCORE_ON = "fake_snap_score_on";
    public static final String FAKE_SNAP_SCORE = "fake_snap_score";
    public static final String BATTERY_PROMPT_DONE = "battery_prompt_done";
    public static final String CUSTOM_THEME_ON = "custom_theme_on";
    public static final String CUSTOM_THEME_JSON = "custom_theme_json";
    public static final String FONT_CHOICE = "font_choice";
    public static final String REDUCE_MOTION = "reduce_motion";
    public static final String COMPACT_ROWS = "compact_rows";
    public static final String PANEL_DIM = "panel_dim";
    public static final String ANIM_SPEED = "anim_speed"; // 0 off, 1 smooth, 2 snappy

    // Granular ghost hooks (each works independently of the master switches).
    public static final String HIDE_TYPING_LEGACY = "hide_typing_legacy";
    public static final String HIDE_TYPING_VALDI = "hide_typing_valdi";
    public static final String HIDE_READS_CHAT = "hide_reads_chat";
    public static final String HIDE_READS_MEDIA = "hide_reads_media";
    public static final String HIDE_UPD_READ = "hide_upd_read";
    public static final String HIDE_UPD_RELEASE = "hide_upd_release";
    public static final String HIDE_UPD_SAVE = "hide_upd_save";
    public static final String HIDE_UPD_UNSAVE = "hide_upd_unsave";
    public static final String HIDE_UPD_SCREENSHOT = "hide_upd_screenshot";
    public static final String HIDE_UPD_SCREENREC = "hide_upd_scrnrec";
    public static final String HIDE_UPD_REPLAY = "hide_upd_replay";
    public static final String HIDE_CAPTURE_SCREENSHOT = "hide_capture_screenshot";
    public static final String HIDE_CAPTURE_RECORD = "hide_capture_record";
    public static final String HIDE_PRESENCE_ENTER = "hide_presence_enter";
    public static final String HIDE_PRESENCE_EXIT = "hide_presence_exit";

    public static final String RESTORE_FROM_DB = "restore_from_db";
    public static final String FORCE_MSG_SAVEABLE = "force_msg_saveable";
    public static final String FORCE_MSG_REACTABLE = "force_msg_reactable";
    public static final String AUTO_JITTER = "auto_jitter";
    public static final String AUTO_RETRY = "auto_retry";
    public static final String AUTO_NUMBERING = "auto_numbering";
    public static final String AUTO_UPPERCASE = "auto_uppercase";
    public static final String HIDE_AI_ROWS = "hide_ai_rows";
    public static final String HIDE_SPONSORED_ROWS = "hide_sponsored_rows";
    public static final String HIDE_UPSELL_ROWS = "hide_upsell_rows";
    public static final String CHAT_AD_REQUEST_BLOCK = "chat_ad_request_block";
    public static final String LOG_ONLY_TEXT = "log_only_text";
    public static final String LOG_SKIP_STATUS = "log_skip_status";
    public static final String SHOW_PROGRESS = "show_progress";
    public static final String SHOW_CAT_BLURB = "show_cat_blurb";
    public static final String SHOW_TOOL_DESC = "show_tool_desc";
    public static final String SHOW_VERSION_BADGE = "show_version_badge";
    public static final String ANIM_TOGGLE_BOUNCE = "anim_toggle_bounce";
    public static final String REOPEN_LAST_SCREEN = "reopen_last_screen";
    public static final String LAST_SCREEN = "last_screen";
    public static final String LAST_CATEGORY = "last_category";
    public static final String LAST_DETAIL = "last_detail";
    public static final String FAKE_SNAPSTREAK_ON = "fake_snapstreak_on";
    public static final String FAKE_SNAPSTREAK = "fake_snapstreak";
    public static final String SHOW_BATTERY_PROMPT = "show_battery_prompt";
    public static final String VAULT_TOASTS = "vault_toasts";
    public static final String EMOJI_STRIP_SEND = "emoji_strip_send";
    public static final String EMOJI_SHORTCODES_SEND = "emoji_shortcodes_send";
    public static final String DEVELOPER_MODE = "developer_mode";
    public static final String APP_THEME = "app_theme"; // 0 off, 1 AMOLED, 2 sepia, 3 midnight, 4 emerald, 5 rose, 6 cyberpunk, 7 mono
    public static final String APP_NIGHT_MODE = "app_night_mode"; // 0 off, 1 light, 2 dark, 3 follow system
    public static final String GLOBAL_TINT = "global_tint"; // 0 off, 1 warm, 2 cool, 3 night, 4 green
    public static final String GLOBAL_FILTER = "global_filter"; // 0 off, 1 grayscale, 2 sepia, 3 invert, 4 night blue
    public static final String SNAPCHAT_PLUS_SPOOF = "snapchat_plus_spoof";
    public static final String EMOJI_CLEAN_INVISIBLE = "emoji_clean_invisible";
    public static final String TEXT_NORMALIZE_NFKC = "text_normalize_nfkc";
    public static final String EMOJI_EXPAND_SHORTCODES_SEND = "emoji_expand_shortcodes_send";
    public static final String CUSTOM_EMOJI_ON = "custom_emoji_on";
    public static final String CUSTOM_EMOJI_JSON = "custom_emoji_json";
    public static final String EMOJI_NEUTRAL_TONE = "emoji_neutral_tone";
    public static final String WINDOW_BG = "window_bg"; // 0 off, 1 black, 2 navy, 3 charcoal, 4 accent
    public static final String WINDOW_CHROME = "window_chrome"; // 0 off, 1 black, 2 accent, 3 dark grey
    public static final String LIQUID_GLASS_NAV = "liquid_glass_navbar"; // experimental glass tab switcher, default on
    public static final String SNAP_UI_EMOJI_ON = "snap_ui_emoji_on";
    public static final String SNAP_UI_EMOJI_STRIP = "snap_ui_emoji_strip";
    public static final String CUSTOM_EMOJI_IMAGES_ON = "custom_emoji_images_on";
    public static final String SNAP_PLUS_ENTITLEMENT = "snap_plus_entitlement";
    public static final String PLUS_FEATURES = "plus_features";
    public static final String STREAK_ALERT = "streak_alert";
    public static final String SEND_OVERRIDE = "send_override";
    public static final String PREVENT_SCROLL = "prevent_message_list_scroll";
    public static final String SUGGESTIONS_REFRESH = "refresh_friend_suggestions";
    public static final String DISABLE_CONFIRM_DIALOGS = "disable_confirmation_dialogs";
    public static final String HIDE_FRIEND_FEED = "hide_friend_feed";
    public static final String HIDDEN_CHAT_NAMES = "hidden_chat_names";
    public static final String HIDE_STRUCTURAL_UI = "hide_structural_ui";
    public static final String AUTO_REPLY = "auto_reply";
    public static final String AUTO_REPLY_TEXT = "auto_reply_text";
    public static final String AUTO_REPLY_COOLDOWN = "auto_reply_cooldown";
    public static final String AUTO_READ = "auto_read";
    public static final String AUTO_OPEN_SNAPS = "auto_open_snaps";
    public static final String AUTO_DELETE_SENT = "auto_delete_sent";
    public static final String AUTO_DELETE_DELAY_SEC = "auto_delete_delay_sec";
    public static final String OWN_SENDER_HEX = "own_sender_hex";
    public static final String BETTER_TRANSCRIPT = "better_transcript";
    public static final String TRANSCRIPT_LANGUAGE = "transcript_language";
    public static final String CHAT_WALLPAPER_DOWNLOAD = "chat_wallpaper_download";
    public static final String HIDE_CALL_BUTTONS = "hide_call_buttons";
    public static final String PIN_CONVERSATIONS = "pin_conversations";
    public static final String PINNED_CONVERSATIONS = "pinned_conversations";
    public static final String FRIEND_FEED_PREVIEW = "friend_feed_preview";
    public static final String CONVERSATION_TOOLBOX = "conversation_toolbox";
    public static final String INSTANT_TRANSLATION = "instant_translation";
    public static final String TRANSLATE_TARGET = "translate_target";
    public static final String FRIEND_NOTES = "friend_notes";
    public static final String FRIEND_NOTES_JSON = "friend_notes_json";

    // ChapChap: Section 1 inline deleted Chat/Snap presentation + Section 1A Friend Notes/Hub.
    public static final String BC_DELETED_INLINE = "bc_deleted_inline";
    public static final String BC_DELETED_CHAT_VISIBLE = "bc_deleted_chat_visible";
    public static final String BC_DELETED_PHOTO_VISIBLE = "bc_deleted_photo_visible";
    public static final String BC_DELETED_VIDEO_VISIBLE = "bc_deleted_video_visible";
    public static final String BC_EDIT_HISTORY_VISIBLE = "bc_edit_history_visible";
    public static final String BC_HIGHLIGHT_COLOR = "bc_highlight_color";
    public static final String BC_HIGHLIGHT_BRIGHTNESS = "bc_highlight_brightness";
    public static final String BC_HIGHLIGHT_BAR_DP = "bc_highlight_bar_dp";
    public static final String BC_HIGHLIGHT_TINT_ONLY = "bc_highlight_tint_only";
    public static final String BC_PINNED_FEATURES = "bc_pinned_features";
    public static final String BC_PAUSED = "bc_paused";
    public static final String BC_HIDDEN_FEATURES = "bc_hidden_features";
    public static final String BC_RECENT_FEATURES = "bc_recent_features";
    public static final String BC_CUSTOM_PRESETS = "bc_custom_presets";
    public static final String BC_PRESET_UNDO = "bc_preset_undo";
    // Bettercord-inspired UI/QoL additions: performance, crash guard, branding, wallpaper and onboarding.
    public static final String PERFORMANCE_MODE = "performance_mode";
    public static final String CRASH_SAFE_MODE = "crash_safe_mode";
    public static final String BC_INAPP_BRANDING = "bc_inapp_branding";
    public static final String BC_HUB_TITLE = "bc_hub_title";
    public static final String BC_HUB_SUBTITLE = "bc_hub_subtitle";
    public static final String BC_WALLPAPER = "bc_panel_wallpaper";
    public static final String BC_HUB_WELCOME_SEEN = "bc_hub_welcome_seen";
    public static final String BC_BOOT_ATTEMPTS = "bc_boot_attempts";
    public static final String BC_BOOT_TS = "bc_boot_ts";
    public static final String BC_SAFE_MODE_AT = "bc_safe_mode_at";
    public static final String APP_LANGUAGE = "app_language"; // 0 English, 1 Turkish
    // Bettercord batch 2 tools
    public static final String BC_RAW_DATA_INSPECTOR = "bc_raw_data_inspector";
    public static final String BC_LINK_SHORTENER = "bc_link_shortener";
    public static final String BC_REVERSE_IMAGE_SEARCH = "bc_reverse_image_search";
    public static final String BC_HTML_EXPORT = "bc_html_export";
    public static final String BC_BOOKMARKS = "bc_bookmarks";
    public static final String BC_PINNED_TOOLS = "bc_pinned_tools";
    public static final String BC_KEYWORD_RULES = "bc_keyword_rules";
    public static final String BC_KEYWORD_MUTED = "bc_keyword_muted";
    public static final String BC_REMINDERS = "bc_reminders";
    public static final String BC_SPOILER_WORDS = "bc_spoiler_words";
    public static final String BC_PERSISTENT_DRAFTS = "bc_persistent_drafts";
    public static final String BC_CHAR_COUNTER = "bc_char_counter";
    public static final String BC_EXPAND_WRITER = "bc_expand_writer";
    public static final String BC_DRAFTS = "bc_drafts";
    public static final String BC_QUICK_REPLIES = "bc_quick_replies";
    public static final String BC_MACROS = "bc_macros";
    public static final String BC_LITERAL_EMOTICONS = "bc_literal_emoticons";
    public static final String BC_QUIET_ENABLED = "bc_quiet_enabled";
    public static final String BC_QUIET_START = "bc_quiet_start";
    public static final String BC_QUIET_END = "bc_quiet_end";
    public static final String BC_QUIET_IMPORTANT = "bc_quiet_important";
    public static final String BC_LINK_LABELS = "bc_link_labels";
    public static final String BC_LINK_PREVIEWS = "bc_link_previews";
    public static final String BC_PRIVATE_UPLOAD_NAME = "bc_private_upload_name";
    public static final String BC_ATTACH_COMPRESS = "bc_attach_compress";
    public static final String BC_NICKNAMES = "bc_nicknames";
    public static final String BC_FRIEND_TIMEZONES = "bc_friend_timezones";
    public static final String BC_STREAK_SNOOZED = "bc_streak_snoozed";
    public static final String BC_MEDIA_FAVOURITES = "bc_media_favourites";
    public static final String BC_FAV_CONVERSATIONS = "bc_fav_conversations";
    public static final String BC_FAV_ONLY_FEED = "bc_fav_only_feed";
    public static final String BC_CHAT_PROFILES = "bc_chat_profiles";
    public static final String BC_FULL_QUALITY = "bc_full_quality";
    public static final String BC_ICON_PACK = "bc_icon_pack";
    public static final String BC_SPOTLIGHT_AUDIENCE_CHECK = "bc_spotlight_audience_check";
    public static final String BC_QUICK_BAR = "bc_quick_bar";
    public static final String BC_QUICK_BAR_COLLAPSED = "bc_quick_bar_collapsed";
    public static final String BC_TRANSLATE_CONSENT = "bc_translate_consent";
    public static final String BC_FEED_INBOX = "bc_feed_inbox";
    public static final String BC_WIDE_CHAT = "bc_wide_chat";
    public static final String BC_SWIPE_REPLY = "bc_swipe_reply";
    public static final String BC_REACTION_CONFIRM = "bc_reaction_confirm";
    public static final String BC_REACTION_AGE_MIN = "bc_reaction_age_min";
    public static final String BC_STICKER_CONFIRM = "bc_sticker_confirm";
    public static final String BC_RECENT_CHATS = "bc_recent_chats";
    public static final String BC_CONFIRM_CALL = "bc_confirm_call";
    public static final String BC_CALL_TIMER = "bc_call_timer";
    public static final String BC_CALL_HAPTICS = "bc_call_haptics";
    public static final String BC_CALL_KEEP_SCREEN_ON = "bc_call_keep_screen_on";
    public static final String BC_CALL_ROUTE_PICKER = "bc_call_route_picker";
    public static final String BC_CALL_COMPACT = "bc_call_compact";
    public static final String BC_CALL_JOIN_MUTED = "bc_call_join_muted";
    public static final String BC_CALL_SLEEP_MINUTES = "bc_call_sleep_minutes";
    public static final String BC_FRIEND_NOTES_ACCOUNT_SCOPED = "friend_notes_json";
    public static final String PROFILE_PICTURE_DOWNLOAD = "profile_picture_download";
    public static final String MESSAGE_INDICATORS = "message_indicators";
    public static final String CONFIG_OVERRIDE = "config_override";
    public static final String DOUBLE_TAP_ACTION = "double_tap_chat_action";
    public static final String AUTO_GRANT_PERMISSIONS = "auto_grant_permissions";
    public static final String SNAP_PREVIEW = "snap_preview";
    public static final String CALL_RECORDER = "call_recorder";
    public static final String ACCOUNT_SWITCHER = "account_switcher";
    public static final String OLD_BITMOJI_SELFIE = "old_bitmoji_selfie";
    public static final String SPOTLIGHT_COMMENT_USERNAME = "spotlight_comments_username";
    public static final String CONVERT_MESSAGE_EDIT = "convert_message_edit";
    public static final String COF_OVERRIDE = "cof_override";
    public static final String COF_EXPERIMENTS = "cof_experiments";
    public static final String DEVICE_SPOOFER = "device_spoofer";
    public static final String DEVICE_SPOOF_CONFIG = "device_spoof_config";
    // Extra features (hollowify/PurrfectSnap port batch)
    public static final String DISABLE_CUSTOM_TABS = "disable_custom_tabs";
    public static final String DISABLE_GMS_DIALOGS = "disable_gms_dialogs";
    public static final String DISABLE_MEMORIES_FEED = "disable_memories_feed";
    public static final String DEFAULT_VOLUME_CONTROLS = "default_volume_controls";
    public static final String HIDE_ACTIVE_MUSIC = "hide_active_music";
    public static final String MEO_BYPASS = "meo_passcode_bypass";
    public static final String DISABLE_REPLAY_FF = "disable_replay_in_ff";
    public static final String INFINITE_STORY_BOOST = "infinite_story_boost";
    public static final String BYPASS_VIDEO_LENGTH = "bypass_video_length";
    public static final String PREVENT_FORCED_KEYBOARD = "prevent_forced_keyboard";
    public static final String DISABLE_TELECOM = "disable_telecom_framework";
    public static final String PREVENT_SEND = "prevent_message_sending";
    public static final String NO_FRIEND_SCORE_DELAY = "no_friend_score_delay";
    public static final String EDIT_TEXT_OVERRIDE = "edit_text_override";
    public static final String APP_LOCK = "app_lock";
    public static final String APP_LOCK_PIN = "app_lock_pin";
    public static final String STEALTH_INDICATOR = "stealth_indicator";
    public static final String DEBUG_INSPECTOR = "debug_view_inspector";
    public static final String STREAK_FORMAT = "custom_streak_format";
    public static final String BOOTSTRAP_APPEARANCE = "bootstrap_appearance"; // 0 off, 1 always light, 2 always dark
    public static final String BOOTSTRAP_WRITTEN = "bootstrap_appearance_written";

    public static final int DEFAULT_ACCENT = 0xFFFFFC00;

    /** Every ghost switch that "Stealth mode" flips at once. */
    private static final String[] STEALTH_KEYS = {
            HIDE_READS, HIDE_SAVE_EVENTS, HIDE_TYPING, HIDE_PRESENCE
    };

    public interface Listener {
        void onPrefChanged(String key);
    }

    private static final String OPTION_META_PREFIX = "fr.josselinonduty.snapchat.opt.";
    private static final Map<String, Object> PATCH_DEFAULTS = new HashMap<>();
    private static final Map<String, String> PATCH_TEXT_DEFAULTS = new HashMap<>();
    private static SharedPreferences prefs;
    private static final List<Listener> listeners = new CopyOnWriteArrayList<>();

    private Prefs() {}

    public static synchronized void init(Context context) {
        if (prefs == null) {
            Context app = context.getApplicationContext();
            prefs = app.getSharedPreferences(FILE, Context.MODE_PRIVATE);
            loadPatchDefaults(app);
        }
    }

    /** Patch-option defaults baked into AndroidManifest meta-data; explicit saved values always win. */
    private static void loadPatchDefaults(Context context) {
        try {
            ApplicationInfo info = context.getPackageManager()
                    .getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA);
            Bundle meta = info.metaData;
            if (meta == null) return;
            for (String key : meta.keySet()) {
                if (key == null || !key.startsWith(OPTION_META_PREFIX)) continue;
                Object raw = meta.get(key);
                String prefKey = key.substring(OPTION_META_PREFIX.length());
                if (raw != null) PATCH_TEXT_DEFAULTS.put(prefKey, String.valueOf(raw));
                if (raw instanceof Boolean) {
                    PATCH_DEFAULTS.put(prefKey, raw);
                } else if (raw instanceof Number) {
                    PATCH_DEFAULTS.put(prefKey, ((Number) raw).intValue());
                } else if (raw != null) {
                    String s = String.valueOf(raw).trim();
                    if ("true".equalsIgnoreCase(s) || "false".equalsIgnoreCase(s)) {
                        PATCH_DEFAULTS.put(prefKey, Boolean.parseBoolean(s));
                    } else {
                        try {
                            PATCH_DEFAULTS.put(prefKey, Integer.parseInt(s));
                        } catch (NumberFormatException ignored) {
                            try {
                                PATCH_DEFAULTS.put(prefKey, Float.parseFloat(s));
                            } catch (NumberFormatException ignoredFloat) {
                            }
                            // Choice labels can be written verbatim by some patch runners.
                            if (APP_LANGUAGE.equals(prefKey)) {
                                if ("Türkçe".equalsIgnoreCase(s) || "Turkish".equalsIgnoreCase(s) || "tr".equalsIgnoreCase(s)) {
                                    PATCH_DEFAULTS.put(prefKey, 1);
                                } else if ("English".equalsIgnoreCase(s) || "en".equalsIgnoreCase(s)) {
                                    PATCH_DEFAULTS.put(prefKey, 0);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean effectiveBool(String key, boolean def) {
        try {
            if (p().contains(key)) return p().getBoolean(key, def);
            Object patchDefault = PATCH_DEFAULTS.get(key);
            if (patchDefault instanceof Boolean) return (Boolean) patchDefault;
            // A toggle whose selectable feature patch was not included defaults to off.
            if (PatchManagedPrefs.BOOL_KEYS.contains(key)) return false;
            return def;
        } catch (Throwable t) {
            return def;
        }
    }

    private static int effectiveInt(String key, int def) {
        try {
            if (p().contains(key)) return p().getInt(key, def);
            Object patchDefault = PATCH_DEFAULTS.get(key);
            return patchDefault instanceof Number ? ((Number) patchDefault).intValue() : def;
        } catch (Throwable t) {
            return def;
        }
    }

    private static volatile Set<String> PAUSABLE_BOOL_KEYS = null;
    private static volatile Set<String> PAUSABLE_CHOICE_KEYS = null;
    private static volatile boolean buildingPausable = false;

    /** Raw pause flag without applying pause gating (safe before prefs initialisation). */
    private static boolean pausedRaw() {
        try {
            return prefs != null && prefs.getBoolean(BC_PAUSED, false);
        } catch (Throwable t) {
            return false;
        }
    }

    private static void ensurePausableKeys() {
        if (PAUSABLE_BOOL_KEYS != null && PAUSABLE_CHOICE_KEYS != null) return;
        synchronized (Prefs.class) {
            if (PAUSABLE_BOOL_KEYS != null && PAUSABLE_CHOICE_KEYS != null) return;
            if (buildingPausable) return;
            buildingPausable = true;
            Set<String> bools = new HashSet<>();
            Set<String> choices = new HashSet<>();
            try {
                for (FeatureRegistry.Feature f : FeatureRegistry.features()) {
                    if (f == null || f.prefKey == null) continue;
                    if ("app_lock".equals(f.id)) continue;
                    if (f.kind == FeatureRegistry.KIND_CHOICE) {
                        if (!(THEME_MODE.equals(f.prefKey) || ACCENT.equals(f.prefKey)
                                || FONT_CHOICE.equals(f.prefKey) || ANIM_SPEED.equals(f.prefKey)
                                || APP_LANGUAGE.equals(f.prefKey))) {
                            choices.add(f.prefKey);
                        }
                    } else if (!(SHOW_PROGRESS.equals(f.prefKey) || BLUR_ENABLED.equals(f.prefKey)
                            || REDUCE_MOTION.equals(f.prefKey) || COMPACT_ROWS.equals(f.prefKey)
                            || PANEL_DIM.equals(f.prefKey) || SHOW_CAT_BLURB.equals(f.prefKey)
                            || SHOW_TOOL_DESC.equals(f.prefKey) || SHOW_VERSION_BADGE.equals(f.prefKey)
                            || ANIM_TOGGLE_BOUNCE.equals(f.prefKey) || REOPEN_LAST_SCREEN.equals(f.prefKey)
                            || MATERIAL_YOU.equals(f.prefKey) || CUSTOM_THEME_ON.equals(f.prefKey)
                            || APP_LOCK.equals(f.prefKey))) {
                        bools.add(f.prefKey);
                    }
                }
            } catch (Throwable ignored) {
            }
            // BC-only optional effects outside the 409 registry. Safety confirmations/consent,
            // native-behaviour defaults and internal UI/state keys stay active.
            bools.addAll(Arrays.asList(
                    BC_DELETED_INLINE, BC_DELETED_CHAT_VISIBLE, BC_DELETED_PHOTO_VISIBLE,
                    BC_DELETED_VIDEO_VISIBLE, BC_EDIT_HISTORY_VISIBLE, BC_HIGHLIGHT_TINT_ONLY,
                    BC_PERSISTENT_DRAFTS, BC_CHAR_COUNTER, BC_EXPAND_WRITER, BC_LITERAL_EMOTICONS,
                    BC_QUIET_ENABLED, BC_LINK_LABELS, BC_LINK_PREVIEWS, BC_PRIVATE_UPLOAD_NAME,
                    BC_ATTACH_COMPRESS, BC_FAV_ONLY_FEED, BC_FULL_QUALITY, BC_QUICK_BAR,
                    BC_WIDE_CHAT, BC_CALL_TIMER, BC_CALL_HAPTICS, BC_CALL_KEEP_SCREEN_ON,
                    BC_CALL_ROUTE_PICKER, BC_CALL_COMPACT, BC_CALL_JOIN_MUTED));
            PAUSABLE_BOOL_KEYS = bools;
            PAUSABLE_CHOICE_KEYS = choices;
            buildingPausable = false;
        }
    }

    public static synchronized boolean isReady() {
        return prefs != null;
    }

    private static SharedPreferences p() {
        if (prefs == null) {
            throw new IllegalStateException("Prefs not initialised");
        }
        return prefs;
    }

    /** Stored value ignoring Pause all; used by UI, presets and registry display. */
    public static boolean getBoolRaw(String key, boolean def) {
        return effectiveBool(key, def);
    }

    public static boolean getBool(String key, boolean def) {
        try {
            if (pausedRaw()) {
                ensurePausableKeys();
                Set<String> keys = PAUSABLE_BOOL_KEYS;
                if (keys != null && keys.contains(key)) return false;
            }
            return effectiveBool(key, def);
        } catch (Throwable t) {
            return def;
        }
    }

    public static void setBool(String key, boolean value) {
        p().edit().putBoolean(key, value).apply();
        notifyListeners(key);
    }

    /** True when the language came from an explicit patch option or a saved in-app choice. */
    public static boolean hasLanguageChoice() {
        try {
            return p().contains(APP_LANGUAGE) || PATCH_DEFAULTS.containsKey(APP_LANGUAGE);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Stored value ignoring Pause all; used by UI, presets and registry display. */
    public static int getIntRaw(String key, int def) {
        return effectiveInt(key, def);
    }

    public static int getInt(String key, int def) {
        try {
            if (pausedRaw()) {
                ensurePausableKeys();
                Set<String> keys = PAUSABLE_CHOICE_KEYS;
                if (keys != null && keys.contains(key)) return 0;
            }
            return effectiveInt(key, def);
        } catch (Throwable t) {
            return def;
        }
    }

    public static void setInt(String key, int value) {
        p().edit().putInt(key, value).apply();
        notifyListeners(key);
    }

    public static long getLong(String key, long def) {
        try {
            return p().getLong(key, def);
        } catch (Throwable t) {
            return def;
        }
    }

    public static void setLong(String key, long value) {
        p().edit().putLong(key, value).apply();
        notifyListeners(key);
    }

    public static float getFloat(String key, float def) {
        try {
            if (p().contains(key)) return p().getFloat(key, def);
            Object patchDefault = PATCH_DEFAULTS.get(key);
            return patchDefault instanceof Number ? ((Number) patchDefault).floatValue() : def;
        } catch (Throwable t) {
            return def;
        }
    }

    public static void setFloat(String key, float value) {
        p().edit().putFloat(key, value).apply();
        notifyListeners(key);
    }

    public static String getString(String key, String def) {
        try {
            if (p().contains(key)) {
                String value = p().getString(key, def);
                return value == null ? def : value;
            }
            String patchDefault = PATCH_TEXT_DEFAULTS.get(key);
            return patchDefault != null ? patchDefault : def;
        } catch (Throwable t) {
            return def;
        }
    }

    public static void setString(String key, String value) {
        p().edit().putString(key, value).apply();
        notifyListeners(key);
    }

    public static void remove(String key) {
        p().edit().remove(key).apply();
        notifyListeners(key);
    }

    public static Set<String> getPrefsStrings(String key) {
        try {
            Set<String> value = p().getStringSet(key, null);
            return value == null ? new HashSet<>() : new HashSet<>(value);
        } catch (Throwable t) {
            return new HashSet<>();
        }
    }

    public static void setPrefsStrings(String key, Set<String> value) {
        p().edit().putStringSet(key, value == null ? Collections.emptySet() : new HashSet<>(value)).apply();
        notifyListeners(key);
    }

    /** Developer tool: serialize every stored setting as pretty JSON. */
    public static String exportJson() {
        try {
            org.json.JSONObject obj = new org.json.JSONObject();
            for (java.util.Map.Entry<String, ?> e : p().getAll().entrySet()) {
                Object v = e.getValue();
                if (v instanceof Boolean || v instanceof Integer || v instanceof Float || v instanceof Long || v instanceof String) {
                    obj.put(e.getKey(), v);
                } else if (v instanceof Set) {
                    org.json.JSONArray arr = new org.json.JSONArray();
                    for (Object o : (Set<?>) v) arr.put(String.valueOf(o));
                    obj.put(e.getKey(), arr);
                }
            }
            return obj.toString(2);
        } catch (Throwable t) {
            return "{}";
        }
    }

    /** Developer tool: import flat JSON settings (boolean/int/long/double/string keys). Returns count or -1. */
    public static int importJson(String raw) {
        try {
            org.json.JSONObject obj = new org.json.JSONObject(raw);
            SharedPreferences.Editor ed = p().edit();
            int n = 0;
            java.util.List<String> touched = new java.util.ArrayList<>();
            java.util.Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String k = it.next();
                Object v = obj.get(k);
                if (v instanceof Boolean) ed.putBoolean(k, (Boolean) v);
                else if (v instanceof Integer) ed.putInt(k, (Integer) v);
                else if (v instanceof Long) ed.putLong(k, (Long) v);
                else if (v instanceof Double) ed.putFloat(k, ((Double) v).floatValue());
                else if (v instanceof String) ed.putString(k, (String) v);
                else continue;
                touched.add(k);
                n++;
            }
            ed.apply();
            for (String k : touched) notifyListeners(k);
            return n;
        } catch (Throwable t) {
            return -1;
        }
    }

    public static void addListener(Listener listener) {
        if (listener != null && !listeners.contains(listener)) listeners.add(listener);
    }

    public static void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    private static void notifyListeners(String key) {
        for (Listener listener : listeners) {
            try {
                listener.onPrefChanged(key);
            } catch (Throwable ignored) {
            }
        }
    }

    /** True when every ghost receipt/typing/presence switch is on. */
    public static boolean isStealth() {
        for (String key : STEALTH_KEYS) {
            if (!getBoolRaw(key, false)) return false;
        }
        return true;
    }

    /** Flips read, save/screenshot, typing and presence ghosting together. */
    public static void setStealth(boolean on) {
        for (String key : STEALTH_KEYS) {
            setBool(key, on);
        }
    }

    public static void resetTweaks() {
        p().edit()
                .remove(DISABLE_ADS)
                .remove(BLOCK_ANALYTICS)
                .remove(HIDE_UPSELLS)
                .remove(HIDE_AI)
                .remove(HIDE_MY_AI)
                .remove(HIDE_TEAM_SNAPCHAT)
                .remove(HIDE_STORIES_TAB)
                .remove(HIDE_SPOTLIGHT_TAB)
                .remove(HIDE_MAP_TAB)
                .remove(HIDE_READS)
                .remove(HIDE_SAVE_EVENTS)
                .remove(HIDE_TYPING)
                .remove(HIDE_PRESENCE)
                .remove(AUTO_CLEAN_LINKS)
                .remove(AUTO_SAVE_MEDIA)
                .remove(KEEP_SCREEN_ON)
                .remove(SECURE_WINDOW)
                .remove(KEEP_DELETED_MSGS)
                .remove(RESTORE_DELETED_MSGS)
                .remove(MSG_DELETED_PREFIX)
                .remove(VAULT_SAVE_IMAGES)
                .remove(VAULT_SAVE_VIDEOS)
                .remove(VAULT_SAVE_AUDIO)
                .remove(BLUR_ENABLED)
                .remove(TRAVEL_BOOT_RESUME)
                .remove(HIDE_CHIP_NEW_REACTIONS)
                .remove(HIDE_CHIP_NEAR_ME)
                .remove(HIDE_CHIP_UNREPLIED)
                .remove(HIDE_CHIP_CALLS)
                .remove(HIDE_CHIP_BEST_FRIENDS)
                .remove(HIDE_CHIP_STREAKS)
                .remove(HIDE_CHIP_NEW)
                .remove(HIDE_CHIP_GAMES)
                .remove(HIDE_CHIP_GROUPS)
                .remove(HIDE_CHIP_MY_AI)
                .remove(CUSTOM_THEME_ON)
                .remove(CUSTOM_THEME_JSON)
                .remove(FONT_CHOICE)
                .remove(REDUCE_MOTION)
                .remove(COMPACT_ROWS)
                .remove(PREVENT_FORCED_LOGOUT)
                .remove(BYPASS_MSG_ACTIONS)
                .remove(UNSAVEABLE_MESSAGES)
                .remove(HIDE_STREAK_RESTORE)
                .remove(DISABLE_SNAP_MODE_RESTRICTIONS)
                .remove(REMOVE_GROUPS_LOCKED)
                .remove(UNLIMITED_SNAP_VIEW)
                .remove(THEME_MODE)
                .remove(ACCENT)
                .remove(MATERIAL_YOU)
                .remove(TRANSPARENCY)
                .remove(BLUR)
                .remove(CORNER)
                .remove(PERFORMANCE_MODE)
                .remove(BC_INAPP_BRANDING)
                .remove(BC_HUB_TITLE)
                .remove(BC_HUB_SUBTITLE)
                .remove(BC_WALLPAPER)
                .remove(BC_HUB_WELCOME_SEEN)
                .remove(BC_RAW_DATA_INSPECTOR)
                .remove(BC_LINK_SHORTENER)
                .remove(BC_REVERSE_IMAGE_SEARCH)
                .remove(BC_HTML_EXPORT)
                .apply();
        for (fr.josselinonduty.snapchat.filter.HiderRules.Rule rule : fr.josselinonduty.snapchat.filter.HiderRules.all()) {
            p().edit().remove(rule.key).apply();
        }
        for (String key : new String[]{
                PANEL_DIM, ANIM_SPEED, HIDE_TYPING_LEGACY, HIDE_TYPING_VALDI, HIDE_READS_CHAT, HIDE_READS_MEDIA,
                HIDE_UPD_READ, HIDE_UPD_RELEASE, HIDE_UPD_SAVE, HIDE_UPD_UNSAVE, HIDE_UPD_SCREENSHOT,
                HIDE_UPD_SCREENREC, HIDE_UPD_REPLAY, HIDE_CAPTURE_SCREENSHOT, HIDE_CAPTURE_RECORD,
                HIDE_PRESENCE_ENTER, HIDE_PRESENCE_EXIT, RESTORE_FROM_DB, FORCE_MSG_SAVEABLE,
                FORCE_MSG_REACTABLE, AUTO_JITTER, AUTO_RETRY, AUTO_NUMBERING, AUTO_UPPERCASE,
                HIDE_AI_ROWS, HIDE_SPONSORED_ROWS, HIDE_UPSELL_ROWS, CHAT_AD_REQUEST_BLOCK,
                LOG_ONLY_TEXT, LOG_SKIP_STATUS, SHOW_PROGRESS, SHOW_CAT_BLURB, SHOW_TOOL_DESC,
                SHOW_VERSION_BADGE, ANIM_TOGGLE_BOUNCE, REOPEN_LAST_SCREEN, FAKE_SNAPSTREAK_ON,
                FAKE_SNAPSTREAK, SHOW_BATTERY_PROMPT, VAULT_TOASTS, EMOJI_STRIP_SEND, EMOJI_SHORTCODES_SEND,
                DEVELOPER_MODE, APP_THEME, APP_NIGHT_MODE, GLOBAL_TINT, GLOBAL_FILTER, SNAPCHAT_PLUS_SPOOF, EMOJI_CLEAN_INVISIBLE,
                TEXT_NORMALIZE_NFKC, EMOJI_EXPAND_SHORTCODES_SEND, CUSTOM_EMOJI_ON, CUSTOM_EMOJI_JSON,
                EMOJI_NEUTRAL_TONE, WINDOW_BG, WINDOW_CHROME, LIQUID_GLASS_NAV, SNAP_UI_EMOJI_ON, SNAP_UI_EMOJI_STRIP,
                CUSTOM_EMOJI_IMAGES_ON,
                SNAP_PLUS_ENTITLEMENT,
                DISABLE_CUSTOM_TABS, DISABLE_GMS_DIALOGS, DISABLE_MEMORIES_FEED, DEFAULT_VOLUME_CONTROLS,
                HIDE_ACTIVE_MUSIC, MEO_BYPASS, DISABLE_REPLAY_FF, INFINITE_STORY_BOOST, BYPASS_VIDEO_LENGTH,
                PREVENT_FORCED_KEYBOARD, DISABLE_TELECOM, PREVENT_SEND, NO_FRIEND_SCORE_DELAY, EDIT_TEXT_OVERRIDE,
                AUTO_SPOTLIGHT_ENABLED, AUTO_SPOTLIGHT_INTERVAL_MIN, AUTO_SPOTLIGHT_NEXT_TRIGGER,
                AUTO_SPOTLIGHT_LAST_TIME, AUTO_SPOTLIGHT_LAST_STATUS, AUTO_SPOTLIGHT_SEEN, AUTO_SPOTLIGHT_LOG,
                AUTO_SPOTLIGHT_LAST_TITLE, AUTO_SPOTLIGHT_LAST_DESC, AUTO_SPOTLIGHT_LAST_ID, AUTO_SPOTLIGHT_COUNT,
                AUTO_SPOTLIGHT_TOPICS, AUTO_SPOTLIGHT_INCLUDE_KEYWORDS, AUTO_SPOTLIGHT_EXCLUDE_KEYWORDS,
                AUTO_SPOTLIGHT_AVOID_THIRST_TRAPS,
                PLUS_FEATURES, STREAK_ALERT, SEND_OVERRIDE, PREVENT_SCROLL,
                SUGGESTIONS_REFRESH, DISABLE_CONFIRM_DIALOGS, HIDE_FRIEND_FEED, HIDDEN_CHAT_NAMES,
                HIDE_STRUCTURAL_UI, AUTO_REPLY, AUTO_REPLY_TEXT, AUTO_REPLY_COOLDOWN, AUTO_READ, AUTO_OPEN_SNAPS,
                AUTO_DELETE_SENT, AUTO_DELETE_DELAY_SEC, BETTER_TRANSCRIPT, TRANSCRIPT_LANGUAGE,
                CHAT_WALLPAPER_DOWNLOAD, HIDE_CALL_BUTTONS, PIN_CONVERSATIONS, PINNED_CONVERSATIONS,
                FRIEND_FEED_PREVIEW, CONVERSATION_TOOLBOX, INSTANT_TRANSLATION, TRANSLATE_TARGET,
                FRIEND_NOTES, FRIEND_NOTES_JSON, PROFILE_PICTURE_DOWNLOAD, MESSAGE_INDICATORS, CONFIG_OVERRIDE, DOUBLE_TAP_ACTION,
                AUTO_GRANT_PERMISSIONS, SNAP_PREVIEW, CALL_RECORDER, ACCOUNT_SWITCHER,
                OLD_BITMOJI_SELFIE, SPOTLIGHT_COMMENT_USERNAME, CONVERT_MESSAGE_EDIT, COF_OVERRIDE, COF_EXPERIMENTS,
                DEVICE_SPOOFER, DEVICE_SPOOF_CONFIG,
                APP_LOCK, APP_LOCK_PIN, STEALTH_INDICATOR, DEBUG_INSPECTOR, STREAK_FORMAT, BOOTSTRAP_APPEARANCE,
                BOOTSTRAP_WRITTEN
        }) {
            p().edit().remove(key).apply();
        }
        for (String key : new String[]{
                DISABLE_ADS, BLOCK_ANALYTICS, HIDE_UPSELLS, HIDE_AI, HIDE_MY_AI, HIDE_TEAM_SNAPCHAT,
                HIDE_STORIES_TAB, HIDE_SPOTLIGHT_TAB, HIDE_MAP_TAB, HIDE_READS,
                HIDE_SAVE_EVENTS, HIDE_TYPING, HIDE_PRESENCE, AUTO_CLEAN_LINKS, AUTO_SAVE_MEDIA,
                KEEP_SCREEN_ON, SECURE_WINDOW, KEEP_DELETED_MSGS, PREVENT_FORCED_LOGOUT, BYPASS_MSG_ACTIONS,
                UNSAVEABLE_MESSAGES, HIDE_STREAK_RESTORE, DISABLE_SNAP_MODE_RESTRICTIONS, REMOVE_GROUPS_LOCKED,
                UNLIMITED_SNAP_VIEW, THEME_MODE, ACCENT, MATERIAL_YOU,
                TRANSPARENCY, BLUR, CORNER
        }) {
            notifyListeners(key);
        }
    }
}
