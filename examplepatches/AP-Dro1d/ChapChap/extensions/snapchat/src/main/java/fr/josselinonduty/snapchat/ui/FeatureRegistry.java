package fr.josselinonduty.snapchat.ui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import fr.josselinonduty.snapchat.FeatureFlags;
import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.filter.HiderRules;

/** Single source of truth for the feature hub: categories + real, wired features. */
public final class FeatureRegistry {
    public static final int KIND_TOGGLE = 0;
    public static final int KIND_STEALTH = 1;
    public static final int KIND_CHOICE = 2;

    public static final class Feature {
        public final String id;
        public final String category;
        public final String icon;
        public final String title;
        public final String desc;
        public final String tag;
        public final int kind;
        public final String prefKey;
        public final boolean def;
        public final String flag;
        public final String[] options; // for KIND_CHOICE: display labels
        public final int[] values;     // for KIND_CHOICE: stored ints

        Feature(String id, String category, String icon, String title, String desc, String tag, int kind,
                String prefKey, boolean def, String flag, String[] options, int[] values) {
            this.id = id;
            this.category = category;
            this.icon = icon;
            this.title = title;
            this.desc = desc;
            this.tag = tag;
            this.kind = kind;
            this.prefKey = prefKey;
            this.def = def;
            this.flag = flag;
            this.options = options;
            this.values = values;
        }
    }

    public static final class Category {
        public final String id, title, blurb, icon;

        Category(String id, String icon, String title, String blurb) {
            this.id = id;
            this.icon = icon;
            this.title = title;
            this.blurb = blurb;
        }
    }

    private static final List<Category> CATEGORIES = new ArrayList<>();
    private static final List<Feature> FEATURES = new ArrayList<>();
    private static final Map<String, Category> CAT_BY_ID = new LinkedHashMap<>();

    private static void cat(String id, String icon, String title, String blurb) {
        Category c = new Category(id, icon, title, blurb);
        CATEGORIES.add(c);
        CAT_BY_ID.put(id, c);
    }

    private static void tog(String id, String cat, String icon, String title, String desc, String tag, String key, boolean def, String flag) {
        FEATURES.add(new Feature(id, cat, icon, title, desc, tag, KIND_TOGGLE, key, def, flag, null, null));
    }

    private static void stealth(String cat) {
        FEATURES.add(new Feature("stealth", cat, "ghost", "Stealth mode", "Ghost reads, saves, typing and presence together", "Safe", KIND_STEALTH, null, false, "privacy", null, null));
    }

    private static void choice(String id, String cat, String icon, String title, String desc, String key, int def, String[] options, int[] values) {
        FEATURES.add(new Feature(id, cat, icon, title, desc, "Look", KIND_CHOICE, key, false, null, options, values));
        // default value is tracked through Prefs.getInt(key, def) in ModPanel (def captured below)
        DEFAULT_INTS.put(id, def);
    }

    private static final Map<String, Integer> DEFAULT_INTS = new LinkedHashMap<>();

    static {
        cat("messages", "messages", "Messages", "Deleted keeper, restrictions, locks");
        cat("privacy", "privacy", "Privacy & Ghost", "Receipts, capture shield, analytics");
        cat("feed", "feed", "Feed & UI", "Ads, upsells, tabs, filter chips");
        cat("media", "media", "Media & Vault", "SnapVault auto-save and filters");
        cat("look", "look", "Themes & Look", "Theme, accent, blur");
        cat("auto", "auto", "Auto & Score", "Native sender, schedule, fake score");
        cat("travel", "travel", "Fake Traveler", "Mock GPS and auto-resume");
        cat("developer", "wrench", "Developer", "Dev mode, config JSON, diagnostics");

        String M = "messages";
        tog("keep_deleted", M, "trash", "Keep deleted messages", "Log messages Snapchat marks deleted", "Safe", Prefs.KEEP_DELETED_MSGS, true, "messages");
        tog("restore_deleted", M, "restore", "Restore deleted in chat", "Put originals back on deleted bubbles", "Safe", Prefs.RESTORE_DELETED_MSGS, true, "messages");
        tog("deleted_marker", M, "pencil", "Deleted marker", "Prefix restored chat text with [deleted]", "Safe", Prefs.MSG_DELETED_PREFIX, true, "messages");
        tog("bypass_actions", M, "check-check", "Bypass action restrictions", "Keep save + react on restricted messages", "Safe", Prefs.BYPASS_MSG_ACTIONS, true, "messages");
        tog("unsaveable", M, "ban", "Unsaveable outgoing", "Outgoing messages use SavePolicy PROHIBITED", "Safe", Prefs.UNSAVEABLE_MESSAGES, false, "messages");
        tog("snap_mode", M, "timer", "Free snap timer", "Lift custom snap-mode duration limits", "Safe", Prefs.DISABLE_SNAP_MODE_RESTRICTIONS, false, "messages");
        tog("unlimited_view", M, "play", "Unlimited snap view", "Remove built SNAP view timer", "Experimental", Prefs.UNLIMITED_SNAP_VIEW, false, "messages");
        tog("streak_alert", M, "clock", "Streak expiry alert", "Notify with exact hours left when a streak expires within 24 h", "Local", Prefs.STREAK_ALERT, false, null);
        tog("send_override", M, "send", "Send override", "Apply emoji/text transforms to Snapchat's own outgoing chats", "Safe", Prefs.SEND_OVERRIDE, false, null);
        tog("prevent_scroll", M, "layout-list", "Hold chat scroll position", "Stop the message list forcing auto-scroll to newest", "Safe", Prefs.PREVENT_SCROLL, false, null);
        tog("auto_read", M, "eye-off", "Auto mark as read", "Mark incoming chats/snaps read natively (off with ghost reads)", "Experimental", Prefs.AUTO_READ, false, null);
        tog("auto_open_snaps", M, "eye-off", "Auto open snaps", "Send native READ update for incoming snaps", "Experimental", Prefs.AUTO_OPEN_SNAPS, false, null);
        tog("auto_reply", M, "reply", "Auto reply", "Reply to incoming chats with a configured text + cooldown", "Experimental", Prefs.AUTO_REPLY, false, null);
        tog("auto_delete_sent", M, "trash", "Auto delete sent messages", "Erase outgoing messages natively after a short delay", "Experimental", Prefs.AUTO_DELETE_SENT, false, null);
        tog("double_tap_chat_action", M, "clipboard-check", "Double tap chat action", "Double-tap a chat item to copy its text and mark it read (suppresses reply camera)", "Experimental", Prefs.DOUBLE_TAP_ACTION, false, null);
        tog("convert_message_edit", M, "pencil", "Convert message edit (local)", "Locally convert recent SNAP messages to external media in chat and restore the original bytes", "Experimental", Prefs.CONVERT_MESSAGE_EDIT, false, null);
        tog("better_transcript", M, "pencil", "Better transcript", "Override ASR language model/UI language for voice note transcripts", "Experimental", Prefs.BETTER_TRANSCRIPT, false, null);
        tog("pin_conversations", M, "bookmark", "Pin conversations", "Force pinned feeds and remember pin status for selected chats", "Experimental", Prefs.PIN_CONVERSATIONS, false, null);
        tog("friend_feed_preview", M, "messages", "Chat row message preview", "Show the latest kept message under each chat row", "Local", Prefs.FRIEND_FEED_PREVIEW, false, null);
        tog("conversation_toolbox", M, "message-circle", "Conversation toolbox", "Native per-chat dialog: clear history, message vault and chat id lookup", "Local", Prefs.CONVERSATION_TOOLBOX, false, null);
        tog("instant_translation", M, "refresh-cw", "Instant translation", "Translate kept CHAT text on the fly via translate.googleapis.com before the bubble renders", "Experimental", Prefs.INSTANT_TRANSLATION, false, null);
        tog("friend_notes", M, "pencil", "Friend notes", "Local per-friend notes shown as a pill on chat rows (no server sync)", "Local", Prefs.FRIEND_NOTES, false, null);
        tog("message_indicators", M, "info", "Message indicators", "Badge latest message flags (snap, quoted, bundle, poll, audio, note…) on chat rows", "Local", Prefs.MESSAGE_INDICATORS, false, null);
        tog("groups_unlocked", M, "lock-open", "Unlock group chats", "Ignore locked state on groups", "Safe", Prefs.REMOVE_GROUPS_LOCKED, true, "messages");
        tog("streak_restore", M, "flame", "Hide streak restore", "Hide expired streak restore prompts", "Safe", Prefs.HIDE_STREAK_RESTORE, true, "messages");
        tog("forced_logout", M, "log-out", "Prevent forced logout", "Ignore server forced-logout broadcasts", "Safe", Prefs.PREVENT_FORCED_LOGOUT, true, "messages");
        tog("restore_db", M, "restore", "Restore deleted from log", "Rebuild deleted chat text from the local DB", "Safe", Prefs.RESTORE_FROM_DB, true, "messages");
        tog("force_saveable", M, "lock-open", "Force messages saveable", "Saveable action only (master off)", "Safe", Prefs.FORCE_MSG_SAVEABLE, false, "messages");
        tog("force_reactable", M, "heart", "Force messages reactable", "Reactable action only (master off)", "Safe", Prefs.FORCE_MSG_REACTABLE, false, "messages");
        tog("log_only_text", M, "pencil", "Log text messages only", "Message vault ignores snaps and media", "Safe", Prefs.LOG_ONLY_TEXT, false, "messages");
        tog("log_skip_status", M, "ban", "Skip STATUS in log", "Don't log STATUS system entries", "Safe", Prefs.LOG_SKIP_STATUS, false, "messages");
        tog("prevent_send", M, "ban", "Prevent message sending", "Block outgoing messages from being sent", "Safe", Prefs.PREVENT_SEND, false, null);
        tog("meo_bypass", M, "lock-open", "Meo passcode bypass", "Accept any passcode in Meo chats", "Experimental", Prefs.MEO_BYPASS, false, null);
        tog("bypass_video_length", M, "timer", "Bypass video length restriction", "Lift memories picker clip and snap duration caps", "Safe", Prefs.BYPASS_VIDEO_LENGTH, false, null);
        tog("disable_replay", M, "play", "Disable replay in friend feed", "Replace replay requests with the action menu", "Safe", Prefs.DISABLE_REPLAY_FF, false, null);
        tog("streak_format", M, "flame", "Custom streak expiration", "Show streak time left as 5🔥 2h 15m instead of hourglass emoji", "Local", Prefs.STREAK_FORMAT, false, null);
        tog("emoji_strip_send", M, "circle-slash", "Strip emojis on send", "Remove emojis from native sent messages", "Safe", Prefs.EMOJI_STRIP_SEND, false, null);
        tog("emoji_shortcodes_send", M, "pencil", "Shortcode emojis on send", "Replace common emojis with :codes: on send", "Safe", Prefs.EMOJI_SHORTCODES_SEND, false, null);
        tog("emoji_clean_invisible", M, "eraser", "Clean invisible chars on send", "Strip zero-width and bidi control characters", "Safe", Prefs.EMOJI_CLEAN_INVISIBLE, false, null);
        tog("text_nfkc", M, "pencil", "Normalize fancy text on send", "NFKC-normalize fullwidth and ligature text", "Safe", Prefs.TEXT_NORMALIZE_NFKC, false, null);
        tog("emoji_expand_send", M, "sparkles", "Expand :shortcodes: on send", "Turn :fire: :heart: codes into emoji on send", "Safe", Prefs.EMOJI_EXPAND_SHORTCODES_SEND, false, null);
        tog("emoji_custom", M, "sparkles", "Custom emoji map on send", "Replace emojis using your JSON map on send", "Safe", Prefs.CUSTOM_EMOJI_ON, false, null);
        tog("emoji_neutral_tone", M, "droplet", "Neutralize emoji skin tones", "Strip Fitzpatrick skin tone modifiers on send", "Safe", Prefs.EMOJI_NEUTRAL_TONE, false, null);
        tog("ui_emoji_map", M, "sparkles", "Custom emoji map in app text", "Apply your emoji JSON map to displayed Snapchat text", "Local", Prefs.SNAP_UI_EMOJI_ON, false, null);
        tog("ui_emoji_strip", M, "circle-slash", "Strip emojis from app text", "Hide emoji characters in displayed Snapchat text", "Local", Prefs.SNAP_UI_EMOJI_STRIP, false, null);
        tog("emoji_images", M, "sparkles", "Emoji image rendering", "Draw built-in/external PNG emoji as images in app text", "Local", Prefs.CUSTOM_EMOJI_IMAGES_ON, false, null);

        String P = "privacy";
        tog("ghost_reads", P, "eye-off", "Ghost read receipts", "Don't send opened or read receipts", "Safe", Prefs.HIDE_READS, false, "privacy");
        tog("ghost_saves", P, "image-off", "Ghost save alerts", "No save, screenshot or replay alerts", "Safe", Prefs.HIDE_SAVE_EVENTS, false, "privacy");
        tog("ghost_typing", P, "pen-off", "Ghost typing", "Don't send typing indicators", "Safe", Prefs.HIDE_TYPING, false, "privacy");
        tog("ghost_presence", P, "user-x", "Hide active presence", "Hide enter / exit chat presence", "Safe", Prefs.HIDE_PRESENCE, false, "privacy");
        stealth(P);
        tog("ghost_typing_legacy", P, "pen-off", "Ghost legacy typing", "Hide legacy typing notifications only", "Safe", Prefs.HIDE_TYPING_LEGACY, false, "privacy");
        tog("ghost_typing_valdi", P, "pen-off", "Ghost presence typing", "Hide Valdi typing events only", "Safe", Prefs.HIDE_TYPING_VALDI, false, "privacy");
        tog("ghost_reads_chat", P, "eye-off", "Ghost chat reads only", "Hide displayedMessages receipts only", "Safe", Prefs.HIDE_READS_CHAT, false, "privacy");
        tog("ghost_reads_media", P, "eye-off", "Ghost media views only", "Hide mediaMessagesDisplayed receipts only", "Safe", Prefs.HIDE_READS_MEDIA, false, "privacy");
        tog("ghost_upd_read", P, "eye-off", "Drop READ updates", "Drop READ message updates only", "Safe", Prefs.HIDE_UPD_READ, false, "privacy");
        tog("ghost_upd_release", P, "eye-off", "Drop RELEASE updates", "Drop RELEASE message updates only", "Safe", Prefs.HIDE_UPD_RELEASE, false, "privacy");
        tog("ghost_upd_save", P, "image-off", "Drop SAVE updates", "Drop SAVE message updates only", "Safe", Prefs.HIDE_UPD_SAVE, false, "privacy");
        tog("ghost_upd_unsave", P, "image-off", "Drop UNSAVE updates", "Drop UNSAVE message updates only", "Safe", Prefs.HIDE_UPD_UNSAVE, false, "privacy");
        tog("ghost_upd_screenshot", P, "image-off", "Drop SCREENSHOT updates", "Drop SCREENSHOT updates only", "Safe", Prefs.HIDE_UPD_SCREENSHOT, false, "privacy");
        tog("ghost_upd_screenrec", P, "image-off", "Drop SCREEN_RECORD updates", "Drop SCREEN_RECORD updates only", "Safe", Prefs.HIDE_UPD_SCREENREC, false, "privacy");
        tog("ghost_upd_replay", P, "play", "Drop REPLAY updates", "Drop REPLAY message updates only", "Safe", Prefs.HIDE_UPD_REPLAY, false, "privacy");
        tog("ghost_capture_ss", P, "shield", "Block screenshot callback", "Neutralise Android screenshot callback only", "Safe", Prefs.HIDE_CAPTURE_SCREENSHOT, false, "privacy");
        tog("ghost_capture_rec", P, "shield", "Block recording callback", "Neutralise screen-recording callback only", "Safe", Prefs.HIDE_CAPTURE_RECORD, false, "privacy");
        tog("ghost_presence_enter", P, "user-x", "Ghost enter-chat presence", "Drop enterConversation presence only", "Safe", Prefs.HIDE_PRESENCE_ENTER, false, "privacy");
        tog("ghost_presence_exit", P, "user-x", "Ghost exit-chat presence", "Drop exitConversation presence only", "Safe", Prefs.HIDE_PRESENCE_EXIT, false, "privacy");
        tog("screen_shield", P, "shield", "Screen Shield", "FLAG_SECURE blocks capture and recents", "Safe", Prefs.SECURE_WINDOW, false, null);
        tog("block_analytics", P, "activity", "Block analytics uploads", "Stop Blizzard analytics windows", "Safe", Prefs.BLOCK_ANALYTICS, true, null);
        tog("keep_awake", P, "sun", "Keep screen awake", "Keep display on while viewing snaps", "Safe", Prefs.KEEP_SCREEN_ON, false, null);
        tog("disable_custom_tabs", P, "circle-slash", "Disable Custom Tabs", "Open links without binding Chrome Custom Tabs", "Safe", Prefs.DISABLE_CUSTOM_TABS, false, null);
        tog("disable_gms_dialogs", P, "ban", "Disable GMS dialogs", "Suppress Google Play Services error dialogs", "Safe", Prefs.DISABLE_GMS_DIALOGS, false, null);
        tog("disable_telecom", P, "phone", "Disable telecom framework", "Skip Jetpack Telecom registration", "Safe", Prefs.DISABLE_TELECOM, false, null);
        tog("hide_active_music", P, "bell-off", "Hide active music", "Report no music playing to presence widgets", "Safe", Prefs.HIDE_ACTIVE_MUSIC, false, null);
        tog("prevent_forced_keyboard", P, "pen-off", "Prevent forced keyboard", "Block chat:showKeyboard auto-open requests", "Safe", Prefs.PREVENT_FORCED_KEYBOARD, false, null);
        tog("edit_text_override", P, "pencil", "Edit text override", "Remove input length caps and allow multiline", "Safe", Prefs.EDIT_TEXT_OVERRIDE, false, null);
        tog("app_lock", P, "shield", "AppLock", "Require a PIN before Snapchat opens", "Safe", Prefs.APP_LOCK, false, null);
        tog("device_spoofer", P, "phone", "Device Spoofer (Build fields)", "Rewrite android.os.Build model/manufacturer/brand/device/product/fingerprint fields + app-side Android ID and installer package reads in-process", "Experimental", Prefs.DEVICE_SPOOFER, false, null);
        tog("disable_permission_requests", P, "shield", "Disable permission requests", "Auto-answer Snapchat runtime permission requests as granted without system dialogs and short-circuit app permission checks (s4h/a, xla1/b; system checks still apply)", "Experimental", Prefs.AUTO_GRANT_PERMISSIONS, false, null);
        tog("stealth_indicator", P, "ghost", "Stealth mode indicator", "Show a ghost badge on chats while stealth is on", "Local", Prefs.STEALTH_INDICATOR, false, null);
        tog("crash_safe_mode", P, "shield", "Crash-loop safe mode", "Pause optional effects automatically after three Snapchat starts within 45 seconds", "Safe", Prefs.CRASH_SAFE_MODE, true, null);

        String F = "feed";
        tog("remove_ads", F, "circle-slash", "Remove ads", "Block Stories, Spotlight and chat ads", "Safe", Prefs.DISABLE_ADS, true, "ads");
        tog("hide_upsells", F, "sparkles", "Hide premium upsells", "Hide Snapchat+ banners and sponsored labels", "Safe", Prefs.HIDE_UPSELLS, true, null);
        tog("hide_ai", F, "bot", "Hide AI features", "Hide AI rows, chips and AI upsells", "Safe", Prefs.HIDE_AI, true, null);
        tog("hide_my_ai_row", F, "bot", "Hide My AI row", "Remove My AI from the chat list", "Safe", Prefs.HIDE_MY_AI, true, null);
        tog("hide_team_row", F, "ghost", "Hide Team Snapchat row", "Remove Team Snapchat from the chat list", "Safe", Prefs.HIDE_TEAM_SNAPCHAT, false, null);
        tog("hide_stories_tab", F, "layout-list", "Hide Stories tab", "Remove Stories from the bottom bar", "Safe", Prefs.HIDE_STORIES_TAB, false, null);
        tog("hide_spotlight_tab", F, "play", "Hide Spotlight tab", "Remove Spotlight from the bottom bar", "Safe", Prefs.HIDE_SPOTLIGHT_TAB, false, null);
        tog("hide_map_tab", F, "map-pin", "Hide Map tab", "Remove Map from the bottom bar", "Safe", Prefs.HIDE_MAP_TAB, false, null);
        tog("clean_links", F, "link", "Clean clipboard links", "Strip tracking params from copied links", "Safe", Prefs.AUTO_CLEAN_LINKS, true, null);
        tog("link_shortener", F, "link", "Link shortener", "Shorten an HTTP(S) link with is.gd or TinyURL after an explicit confirmation prompt", "Experimental", Prefs.BC_LINK_SHORTENER, false, null);
        tog("hide_ai_rows", F, "bot", "Hide AI chat rows only", "AI_ROW pattern without the master switch", "Safe", Prefs.HIDE_AI_ROWS, false, null);
        tog("hide_sponsored_rows", F, "circle-slash", "Hide sponsored rows only", "Sponsored chat rows without the master", "Safe", Prefs.HIDE_SPONSORED_ROWS, false, null);
        tog("hide_upsell_rows", F, "sparkles", "Hide upsell rows only", "Upsell chat rows without the master", "Safe", Prefs.HIDE_UPSELL_ROWS, false, null);
        tog("block_chat_ad_request", F, "ban", "Block chat ad request only", "Chat ad delegate NOTFOUND without Remove ads", "Safe", Prefs.CHAT_AD_REQUEST_BLOCK, false, "ads");
        tog("chip_new_reactions", F, "bell-off", "Hide New Reactions", "Hide the New Reactions banner", "Safe", Prefs.HIDE_CHIP_NEW_REACTIONS, false, null);
        tog("chip_near_me", F, "map-pin", "Hide Near me chip", "Hide the Near me filter chip", "Safe", Prefs.HIDE_CHIP_NEAR_ME, false, null);
        tog("chip_unreplied", F, "reply", "Hide Unreplied chip", "Hide the Unreplied filter chip", "Safe", Prefs.HIDE_CHIP_UNREPLIED, false, null);
        tog("chip_calls", F, "phone", "Hide Calls chip", "Hide the Calls filter chip", "Safe", Prefs.HIDE_CHIP_CALLS, false, null);
        tog("chip_best_friends", F, "heart", "Hide Best Friends chip", "Hide the Best Friends filter chip", "Safe", Prefs.HIDE_CHIP_BEST_FRIENDS, false, null);
        tog("chip_streaks", F, "flame", "Hide Streaks chip", "Hide the Streaks filter chip", "Safe", Prefs.HIDE_CHIP_STREAKS, false, null);
        tog("chip_new", F, "sparkle", "Hide New chip", "Hide the New filter chip", "Safe", Prefs.HIDE_CHIP_NEW, false, null);
        tog("chip_games", F, "gamepad-2", "Hide Games chip", "Hide the Games filter chip", "Safe", Prefs.HIDE_CHIP_GAMES, false, null);
        tog("chip_groups", F, "users", "Hide Groups chip", "Hide the Groups filter chip", "Safe", Prefs.HIDE_CHIP_GROUPS, false, null);
        tog("chip_my_ai", F, "bot", "Hide My AI chip", "Hide the My AI filter chip", "Safe", Prefs.HIDE_CHIP_MY_AI, false, null);
        tog("disable_memories_feed", F, "image-off", "Disable Memories Snap feed", "Block the Camera Memories feed entry", "Safe", Prefs.DISABLE_MEMORIES_FEED, false, null);
        tog("default_volume_controls", F, "layers", "Default volume controls", "Let volume keys control system volume", "Safe", Prefs.DEFAULT_VOLUME_CONTROLS, false, null);
        tog("infinite_story_boost", F, "sparkles", "Infinite story boost", "Expire boost banners older than 24 hours", "Safe", Prefs.INFINITE_STORY_BOOST, false, null);
        tog("no_friend_score_delay", F, "timer", "No friend score delay", "Drop the friend score refresh throttle", "Safe", Prefs.NO_FRIEND_SCORE_DELAY, false, null);
        tog("disable_confirmation_dialogs", F, "check-check", "Disable confirmation dialogs", "Auto-confirm Snapchat erase/remove/block/clear dialogs", "Safe", Prefs.DISABLE_CONFIRM_DIALOGS, false, null);
        tog("refresh_suggestions", F, "refresh-cw", "Refresh friend suggestions", "Add cache-buster + larger limit to suggestion requests", "Experimental", Prefs.SUGGESTIONS_REFRESH, false, null);
        tog("hide_friend_feed", F, "users", "Hide friends from chat feed", "Hide chat rows matching your hidden-name list", "Safe", Prefs.HIDE_FRIEND_FEED, false, null);
        tog("hide_structural_ui", F, "layout-list", "Hide extra Snapchat UI buttons", "Hide live-location, voice-record, sticker and story action buttons", "Safe", Prefs.HIDE_STRUCTURAL_UI, false, null);
        tog("hide_call_buttons", F, "phone", "Hide call buttons", "Hide CallButtonsView and FriendActionButton action controls", "Safe", Prefs.HIDE_CALL_BUTTONS, false, null);
        choice("old_bitmoji_selfie", F, "image", "Old Bitmoji selfie", "Rewrite 3D Bitmoji render URLs to old 3D/2D selfie URLs", Prefs.OLD_BITMOJI_SELFIE, 0,
                new String[]{"Off", "Old 3D (strip ua=1)", "Old 2D (sdk.bitmoji.com panel)"}, new int[]{0, 1, 2});
        tog("spotlight_comments_username", F, "message-circle", "Spotlight comment usernames", "Prepend commenter usernames on Spotlight comment rows via IdentityDelegate lookup", "Experimental", Prefs.SPOTLIGHT_COMMENT_USERNAME, false, null);
        tog("cof_override", F, "sliders-horizontal", "COF Override (config booleans)", "Force listed Snapchat config IDs true (or !ID false) on config providers fqh.A/a and hxf.A/a", "Experimental", Prefs.COF_OVERRIDE, false, null);

        String V = "media";
        tog("autosave", V, "download", "SnapVault auto-save", "Copy new cached media to SnapVault", "Safe", Prefs.AUTO_SAVE_MEDIA, false, "vault");
        tog("save_photos", V, "image", "Save photos", "Auto-save photos", "Safe", Prefs.VAULT_SAVE_IMAGES, true, "vault");
        tog("save_videos", V, "film", "Save videos", "Auto-save videos", "Safe", Prefs.VAULT_SAVE_VIDEOS, true, "vault");
        tog("save_audio", V, "music", "Save audio", "Auto-save audio", "Safe", Prefs.VAULT_SAVE_AUDIO, true, "vault");
        tog("snap_preview", V, "image", "Chat row snap preview", "Show the latest SnapVault-saved snap image as a thumbnail on chat rows whose newest message is a Snap", "Local", Prefs.SNAP_PREVIEW, false, null);
        tog("call_recorder", V, "music", "Call recorder (mic/speaker)", "Record call audio from VOICE_CALL -> VOICE_COMMUNICATION -> MIC while a call is off-hook; 5 s self-test; saves WAV to Music/SnapTweaks/CallRecordings (remote party depends on routing)", "Experimental", Prefs.CALL_RECORDER, false, null);
        tog("chat_wallpaper_download", V, "image", "Chat wallpaper downloader", "Decrypt conversation chat wallpapers (AES-256-CBC) and save to Pictures/SnapTweaks/ChatWallpapers", "Local", Prefs.CHAT_WALLPAPER_DOWNLOAD, false, null);
        tog("profile_picture_download", V, "download", "Profile picture downloader", "Capture profile header with PixelCopy and save the top-left avatar to Pictures/SnapTweaks/ProfilePictures", "Local", Prefs.PROFILE_PICTURE_DOWNLOAD, false, null);
        tog("config_override", V, "sliders-horizontal", "Camera & config optimization", "Override Snapchat config: JPEG quality 100, camera session/HD-mode/continuity flags, bypass ad gate, highest FPS, early camera start", "Experimental", Prefs.CONFIG_OVERRIDE, false, null);
        tog("vault_toasts", V, "bell-off", "SnapVault toasts", "Show saved-item toast notifications", "Safe", Prefs.VAULT_TOASTS, true, "vault");
        tog("html_transcript_export", V, "download", "HTML transcript export", "Export saved MessageVault rows as an offline readable HTML transcript", "Local", Prefs.BC_HTML_EXPORT, true, null);
        tog("reverse_image_search", V, "search", "Reverse image search", "Open an image URL in Google Lens, TinEye, SauceNAO or Yandex from Tools", "Local", Prefs.BC_REVERSE_IMAGE_SEARCH, false, null);

        String L = "look";
        choice("theme_mode", L, "contrast", "Theme", "Light, dark or AMOLED black", Prefs.THEME_MODE, 0,
                new String[]{"Light", "Dark", "AMOLED"}, new int[]{0, 1, 2});
        choice("panel_language", L, "sliders-horizontal", "App language (English / Türkçe)", "Patch option English / Türkçe: translates Snapchat's entire native UI and ChapChap menus, feature titles, dialogs, rules and injected rows (saved in-app choice overrides it)", Prefs.APP_LANGUAGE, 0,
                new String[]{"English", "Türkçe"}, new int[]{0, 1});
        choice("accent", L, "droplet", "Accent color", "Accent for switches, chips and highlights", Prefs.ACCENT, 0xFFFFFC00,
                new String[]{"Snapchat yellow", "Blue", "Mint", "Pink", "Amber", "Violet", "Cyan", "Red"},
                new int[]{0xFFFFFC00, 0xFF3B82F6, 0xFF34C759, 0xFFFF5FA2, 0xFFFFB020, 0xFF9B6CFF, 0xFF35D0E0, 0xFFFF453A});
        tog("material_you", L, "paintbrush", "Material You 3", "Dynamic M3 palette from Android wallpaper colors", "Safe", Prefs.MATERIAL_YOU, false, null);
        tog("blur", L, "layers", "Panel blur", "Blur behind the SnapTweaks panel", "Safe", Prefs.BLUR_ENABLED, true, null);
        tog("custom_theme", L, "paintbrush", "Custom JSON theme", "Use colors from your JSON theme", "Local", Prefs.CUSTOM_THEME_ON, false, null);
        choice("bootstrap_appearance", L, "sun", "Appearance bootstrap override", "Client bootstrap theme applied on next launch", Prefs.BOOTSTRAP_APPEARANCE, 0, new String[]{"Off", "Always light", "Always dark"}, new int[]{0, 1, 2});
        choice("font_choice", L, "pencil", "UI font", "Font family for the SnapTweaks menu", Prefs.FONT_CHOICE, 0,
                new String[]{"Sans", "Serif", "Monospace", "Condensed", "Cursive"}, new int[]{0, 1, 2, 3, 4});
        tog("reduce_motion", L, "layers", "Reduce motion", "Skip panel slide and fade animations", "Safe", Prefs.REDUCE_MOTION, false, null);
        tog("compact_rows", L, "layout-list", "Compact rows", "Tighter feature rows, more per screen", "Safe", Prefs.COMPACT_ROWS, false, null);
        tog("panel_dim", L, "contrast", "Dim behind panel", "Darken Snapchat behind the panel", "Safe", Prefs.PANEL_DIM, true, null);
        tog("show_progress", L, "activity", "Hub progress bar", "Show active-count progress bar on hub", "Safe", Prefs.SHOW_PROGRESS, true, null);
        tog("show_cat_blurb", L, "layout-list", "Category blurbs", "Show blurbs on hub category cards", "Safe", Prefs.SHOW_CAT_BLURB, true, null);
        tog("show_tool_desc", L, "info", "Tool descriptions", "Show one-line descriptions in Tools", "Safe", Prefs.SHOW_TOOL_DESC, true, null);
        tog("show_version_badge", L, "badge-check", "Detail version badge", "Show vX.Y.Z pill on detail screens", "Safe", Prefs.SHOW_VERSION_BADGE, true, null);
        tog("anim_toggle_bounce", L, "sparkle", "Toggle bounce", "Scale bounce when flipping a switch", "Safe", Prefs.ANIM_TOGGLE_BOUNCE, true, null);
        tog("reopen_last_screen", L, "restore", "Reopen last screen", "Panel reopens where you left it", "Safe", Prefs.REOPEN_LAST_SCREEN, false, null);
        tog("performance_mode", L, "zap", "Performance mode", "Skip panel blur, slide animations and wallpaper; keep cards solid for maximum speed", "Safe", Prefs.PERFORMANCE_MODE, false, null);
        tog("in_app_branding", L, "pencil", "Custom in-app branding", "Use your own hub title and subtitle; edit the strings in Extensions & Styling", "Local", Prefs.BC_INAPP_BRANDING, false, null);
        choice("panel_wallpaper", L, "image", "Panel wallpaper", "Gradient backdrop behind the ChapChap panel; cards become slightly translucent", Prefs.BC_WALLPAPER, 0,
                new String[]{"Off", "Aurora", "Midnight", "Ember", "Ocean", "Sunset"}, new int[]{0, 1, 2, 3, 4, 5});
        choice("anim_speed", L, "play", "Panel animation", "Transition speed for the menu", Prefs.ANIM_SPEED, 1,
                new String[]{"Off", "Smooth", "Snappy"}, new int[]{0, 1, 2});
        choice("app_night_mode", L, "sun", "Snapchat app theme (internal)", "Writes Snapchat's own Appearance store; restart Snapchat to apply", Prefs.APP_NIGHT_MODE, 0,
                new String[]{"Off (Snapchat setting)", "Light", "Dark", "Match system", "Dark Blue", "Dark Mint", "Dark Pink", "Dark Purple",
                        "Light Blue", "Light Mint", "Light Pink", "Light Purple", "Light Yellow"},
                new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12});
        choice("app_theme", L, "layers", "Global app theme preset", "One-tap palette for all of Snapchat: tint, filter, window and bars", Prefs.APP_THEME, 0,
                new String[]{"Off", "AMOLED Noir", "Warm Sepia", "Midnight Blue", "Emerald", "Rose Quartz", "Cyberpunk", "Mono Ink"},
                new int[]{0, 1, 2, 3, 4, 5, 6, 7});
        choice("global_tint", L, "droplet", "Global Snapchat tint", "Client-side color filter over all of Snapchat", Prefs.GLOBAL_TINT, 0,
                new String[]{"Off", "Warm", "Cool", "Night dim", "Green"}, new int[]{0, 1, 2, 3, 4});
        choice("global_filter", L, "contrast", "Global render filter", "Full-window render filter: grayscale, sepia, invert", Prefs.GLOBAL_FILTER, 0,
                new String[]{"Off", "Grayscale", "Sepia", "Invert", "Night blue"}, new int[]{0, 1, 2, 3, 4});
        choice("window_bg", L, "look", "Snapchat window background", "Theme color for Snapchat activity window surfaces", Prefs.WINDOW_BG, 0,
                new String[]{"Off", "Black", "Navy", "Charcoal", "Accent"}, new int[]{0, 1, 2, 3, 4});
        choice("window_chrome", L, "contrast", "Snapchat system bars", "Theme status and navigation bar colors", Prefs.WINDOW_CHROME, 0,
                new String[]{"Off", "Black", "Accent", "Dark grey"}, new int[]{0, 1, 2, 3});
        tog("glass_navbar", L, "layers", "Glass tab switcher", "Floating frosted-glass capsule behind Snapchat's bottom tab bar (experimental, toggles live)", "Experimental", Prefs.LIQUID_GLASS_NAV, true, null);

        String A = "auto";
        tog("fake_score", A, "star", "Fake Snapscore", "Show a custom score on your own profile", "Local", Prefs.FAKE_SNAP_SCORE_ON, false, "fakeScore");
        tog("account_switcher", A, "archive", "Account switcher / backup", "Backup + restore Snapchat shared_prefs/databases/small files to/from app external storage (SnapTweaks settings preserved; no live login automation)", "Experimental", Prefs.ACCOUNT_SWITCHER, false, null);
        tog("schedule", A, "clock", "Scheduled native sender", "Send chat messages on a background cadence", "Safe", Prefs.AUTO_SCHEDULE_ENABLED, false, null);
        tog("auto_spotlight", A, "download", "Auto Spotlight", "Background loop every 2-3 min: download newest trending video + description, post natively to Spotlight with Share to Story off", "Experimental", Prefs.AUTO_SPOTLIGHT_ENABLED, false, null);
        tog("auto_jitter", A, "timer", "Auto-sender jitter", "Randomize delay between spam sends", "Safe", Prefs.AUTO_JITTER, false, null);
        tog("auto_retry", A, "refresh-cw", "Auto-sender retry", "Retry a failed native send once", "Safe", Prefs.AUTO_RETRY, true, null);
        tog("auto_numbering", A, "list-filter", "Auto-sender numbering", "Append #1, #2... to each spam message", "Safe", Prefs.AUTO_NUMBERING, false, null);
        tog("auto_uppercase", A, "pencil", "Auto-sender uppercase", "Send spam messages in UPPERCASE", "Safe", Prefs.AUTO_UPPERCASE, false, null);
        tog("fake_streak", A, "flame", "Fake Snapstreak", "Show a custom streak count on your profile", "Local", Prefs.FAKE_SNAPSTREAK_ON, false, null);
        tog("plus_spoof", A, "star", "Snapchat+ badge spoof", "Show a visual Snapchat+ badge on your profile", "Local", Prefs.SNAPCHAT_PLUS_SPOOF, false, null);
        tog("plus_entitlement", A, "star", "Snapchat+ state spoof (client)", "Force Valdi SubscriptionInfo isSubscribed=true and all tier flags", "Experimental", Prefs.SNAP_PLUS_ENTITLEMENT, false, null);
        tog("plus_features", A, "sparkles", "Unlock Snapchat+ features", "Force every FeatureCatalog Boolean field true (client gate)", "Experimental", Prefs.PLUS_FEATURES, false, null);
        tog("battery_prompt", A, "battery-charging", "First-run battery prompt", "Show the battery optimization prompt once", "Safe", Prefs.SHOW_BATTERY_PROMPT, true, null);

        String T = "travel";
        tog("travel_boot", T, "refresh-cw", "Resume fake location", "Restore mock GPS after restart or boot", "Safe", Prefs.TRAVEL_BOOT_RESUME, true, null);
        tog("travel_enable", T, "navigation", "Location spoofer", "Snap Map right rail (Valdi button): Teleport, Routes, Schedules, Instant reset", "Safe", Prefs.SPOOFER_ENABLED, false, "traveler");

        String D = "developer";
        tog("developer_mode", D, "wrench", "Developer mode", "Unlock config JSON export, import and diagnostics", "Advanced", Prefs.DEVELOPER_MODE, false, null);
        tog("debug_inspector", D, "search", "Debug view inspector", "Expose view ids and text via accessibility", "Advanced", Prefs.DEBUG_INSPECTOR, false, null);
        tog("raw_data_inspector", D, "info", "Raw data inspector", "Show redacted local state, manifest patch defaults and recent vault rows as copyable JSON", "Advanced", Prefs.BC_RAW_DATA_INSPECTOR, true, null);

        // Declarative UI-label hider rules (each one is a real toggleable UpsellHider filter).
        for (HiderRules.Rule r : HiderRules.all()) {
            FEATURES.add(new Feature(r.id, "feed", r.icon, r.title, r.desc(), "Safe", KIND_TOGGLE, r.key, false, null, null, null));
        }
    }

    private FeatureRegistry() {}

    public static List<Category> categories() {
        return CATEGORIES;
    }

    public static Category category(String id) {
        return CAT_BY_ID.get(id);
    }

    public static List<Feature> features() {
        return FEATURES;
    }

    public static List<Feature> byCategory(String id) {
        List<Feature> out = new ArrayList<>();
        for (Feature f : FEATURES) {
            if (f.category.equals(id)) out.add(f);
        }
        return out;
    }

    public static Feature byId(String id) {
        for (Feature f : FEATURES) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }

    public static boolean available(Feature f) {
        if (f == null || f.flag == null) return true;
        switch (f.flag) {
            case "menu": return FeatureFlags.menu;
            case "ads": return FeatureFlags.ads;
            case "privacy": return FeatureFlags.privacy;
            case "traveler": return FeatureFlags.traveler;
            case "vault": return FeatureFlags.vault;
            case "messages": return FeatureFlags.messages;
            case "fakeScore": return FeatureFlags.fakeScore;
            case "ssl": return FeatureFlags.ssl;
            case "gms": return FeatureFlags.gms;
            default: return true;
        }
    }

    public static boolean isOn(Feature f) {
        if (f == null) return false;
        if (f.kind == KIND_STEALTH) return Prefs.isStealth();
        if (f.kind == KIND_CHOICE) {
            int def = DEFAULT_INTS.containsKey(f.id) ? DEFAULT_INTS.get(f.id) : 0;
            return Prefs.getIntRaw(f.prefKey, def) != def;
        }
        return Prefs.getBoolRaw(f.prefKey, f.def);
    }

    /** Toggles counted in "X of Y active" (choice settings excluded). */
    public static boolean counted(Feature f) {
        return f != null && f.kind != KIND_CHOICE;
    }

    public static int[] counts() {
        int on = 0, total = 0;
        for (Feature f : FEATURES) {
            if (!counted(f) || !available(f)) continue;
            total++;
            if (isOn(f)) on++;
        }
        return new int[]{on, total};
    }

    public static int[] categoryCounts(String catId) {
        int on = 0, total = 0;
        for (Feature f : FEATURES) {
            if (!f.category.equals(catId) || !counted(f) || !available(f)) continue;
            total++;
            if (isOn(f)) on++;
        }
        return new int[]{on, total};
    }
}
