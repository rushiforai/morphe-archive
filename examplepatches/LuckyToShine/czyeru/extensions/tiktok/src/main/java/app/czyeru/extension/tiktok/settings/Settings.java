/*
 * Forked from:
 * https://github.com/ReVanced/revanced-patches/blob/377d4e15016296b45d809697f7f69bce74badd3a/extensions/tiktok/src/main/java/app/revanced/extension/tiktok/settings/Settings.java
 */

package app.czyeru.extension.tiktok.settings;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;

import app.czyeru.extension.shared.settings.BaseSettings;
import app.czyeru.extension.shared.settings.BooleanSetting;
import app.czyeru.extension.shared.settings.FloatSetting;
import app.czyeru.extension.shared.settings.IntegerSetting;
import app.czyeru.extension.shared.settings.Setting;
import app.czyeru.extension.shared.settings.StringSetting;
import app.czyeru.extension.tiktok.navigation.BottomNavigationTabOptions;
import app.czyeru.extension.tiktok.navigation.NavigationTabOptions;
import app.czyeru.extension.tiktok.sharesheet.ShareChannelOptions;
import app.czyeru.extension.tiktok.interaction.GestureActions;
import app.czyeru.extension.tiktok.sharesheet.VideoActionOptions;

public class Settings extends BaseSettings {
    public static final BooleanSetting REMOVE_ADS = new BooleanSetting("remove_ads", TRUE, true);
    public static final BooleanSetting HIDE_LIVE = new BooleanSetting("hide_live", TRUE, true);
    public static final BooleanSetting HIDE_SHOP = new BooleanSetting("hide_shop", TRUE, true);
    public static final BooleanSetting HIDE_STORY = new BooleanSetting("hide_story", FALSE, true);
    public static final BooleanSetting HIDE_IMAGE = new BooleanSetting("hide_image", FALSE, true);
    public static final BooleanSetting HIDE_AI_CONTENT = new BooleanSetting("hide_ai_content", FALSE);
    public static final BooleanSetting HIDE_ALTERNATE_FOR_YOU_BATCHES =
            new BooleanSetting("hide_alternate_for_you_batches", FALSE);
    public static final BooleanSetting HIDE_CAPTCHA_POPUPS = new BooleanSetting("hide_captcha_popups", FALSE, true);
    public static final BooleanSetting HIDE_HOMEPAGE_COIN = new BooleanSetting("hide_homepage_coin", TRUE, true);
    public static final StringSetting MIN_MAX_VIEWS = new StringSetting("min_max_views", "0-" + Long.MAX_VALUE, true);
    public static final StringSetting MIN_MAX_LIKES = new StringSetting("min_max_likes", "0-" + Long.MAX_VALUE, true);
    public static final BooleanSetting FILTER_OFFLINE_FALLBACK_VIDEOS = new BooleanSetting(
            "filter_cached_offline_videos",
            TRUE,
            true
    );
    public static final BooleanSetting FEED_NAVIGATION = new BooleanSetting("feed_navigation", FALSE, true);
    public static final StringSetting FEED_NAVIGATION_TABS = new StringSetting(
            "feed_navigation_tabs",
            NavigationTabOptions.defaultEnabledKeys(),
            true,
            Setting.parent(FEED_NAVIGATION)
    );
    public static final BooleanSetting FEED_NAVIGATION_BLOCK_NEW_TABS = new BooleanSetting(
            "feed_navigation_block_new_tabs",
            FALSE,
            true,
            Setting.parent(FEED_NAVIGATION)
    );
    public static final StringSetting FEED_NAVIGATION_OBSERVED_TABS = new StringSetting(
            "feed_navigation_observed_tabs",
            NavigationTabOptions.HOT,
            false,
            false
    );
    public static final BooleanSetting BOTTOM_NAVIGATION = new BooleanSetting("bottom_navigation", FALSE, true);
    public static final StringSetting BOTTOM_NAVIGATION_TABS = new StringSetting(
            "bottom_navigation_tabs",
            BottomNavigationTabOptions.defaultEnabledKeys(),
            true,
            Setting.parent(BOTTOM_NAVIGATION)
    );
    public static final BooleanSetting BOTTOM_NAVIGATION_BLOCK_NEW_TABS = new BooleanSetting(
            "bottom_navigation_block_new_tabs",
            FALSE,
            true,
            Setting.parent(BOTTOM_NAVIGATION)
    );
    public static final StringSetting BOTTOM_NAVIGATION_OBSERVED_TABS = new StringSetting(
            "bottom_navigation_observed_tabs",
            BottomNavigationTabOptions.HOME,
            false,
            false
    );
    public static final BooleanSetting HIDE_TAKO_AI = new BooleanSetting("hide_tako_ai", FALSE, true);
    public static final BooleanSetting COMMENT_BATCH_TRANSLATION = new BooleanSetting("comment_batch_translation", FALSE);
    public static final StringSetting COMMENT_TRANSLATION_EXCLUDED_LANGUAGES = new StringSetting("comment_translation_excluded_languages", "");
    public static final BooleanSetting HIDE_COMMENT_QUICK_REACTIONS =
            new BooleanSetting("hide_comment_quick_reactions", FALSE);
    public static final BooleanSetting HIDE_FEED_FOLLOW_BUTTON =
            new BooleanSetting("hide_feed_follow_button", FALSE, true);
    public static final BooleanSetting HIDE_FEED_SAVE_BUTTON =
            new BooleanSetting("hide_feed_save_button", FALSE, true);
    public static final BooleanSetting HIDE_FEED_LIVE_BUTTON =
            new BooleanSetting("hide_feed_live_button", FALSE, true);
    public static final BooleanSetting HIDE_FEED_SEARCH_BUTTON =
            new BooleanSetting("hide_feed_search_button", FALSE, true);
    public static final BooleanSetting HIDE_SUGGESTED_ACCOUNTS =
            new BooleanSetting("hide_suggested_accounts", TRUE, true);
    public static final StringSetting DOWNLOAD_PATH = new StringSetting("down_path", "DCIM/TikTok");
    public static final StringSetting DOWNLOAD_VIDEO_PATH = new StringSetting("download_video_path", "DCIM/TikTok");
    public static final StringSetting DOWNLOAD_PHOTO_PATH = new StringSetting("download_photo_path", "DCIM/TikTok");
    public static final StringSetting DOWNLOAD_STICKER_PATH = new StringSetting("download_sticker_path", "DCIM/TikTok");
    public static final StringSetting DOWNLOAD_VIDEO_QUALITY = new StringSetting("download_video_quality", "high");
    private static final BooleanSetting DOWNLOAD_PATHS_MIGRATED = new BooleanSetting(
            "download_paths_migrated",
            FALSE,
            false,
            false
    );
    public static final StringSetting DOWNLOAD_VIDEO_FILENAME_TEMPLATE = new StringSetting(
            "download_video_filename_template",
            "{creator}_{date}_{video_id}"
    );
    public static final StringSetting DOWNLOAD_PHOTO_FILENAME_TEMPLATE = new StringSetting(
            "download_photo_filename_template",
            "{creator}_{date}_{video_id}_{index}"
    );
    public static final StringSetting DOWNLOAD_COMMENT_MEDIA_FILENAME_TEMPLATE = new StringSetting(
            "download_comment_media_filename_template",
            "comment_{date}_{media_id}"
    );
    public static final BooleanSetting DOWNLOAD_WATERMARK = new BooleanSetting("down_watermark", TRUE);
    public static final BooleanSetting CUSTOM_OFFLINE_VIDEOS = new BooleanSetting("custom_offline_videos", FALSE, true);
    public static final IntegerSetting CUSTOM_OFFLINE_VIDEO_LIMIT = new IntegerSetting(
            "custom_offline_video_limit",
            500,
            true,
            Setting.parent(CUSTOM_OFFLINE_VIDEOS)
    );
    public static final BooleanSetting SHOW_SEEKBAR = new BooleanSetting("show_seekbar", TRUE);
    public static final BooleanSetting SHOW_SEEKBAR_THUMBNAIL = new BooleanSetting(
            "show_seekbar_thumbnail",
            TRUE
    );
    public static final BooleanSetting STOP_VIDEO_LOOPING = new BooleanSetting("stop_video_looping", FALSE, true);
    public static final BooleanSetting RESUME_VIDEO_AFTER_SCROLL = new BooleanSetting(
            "resume_video_after_scroll",
            FALSE,
            true
    );
    public static final BooleanSetting OPEN_EXTERNAL_LINKS = new BooleanSetting("open_external_links", TRUE);
    public static final BooleanSetting ALWAYS_SHOW_PUBLISH_DATE = new BooleanSetting("always_show_publish_date", TRUE, true);
    public static final BooleanSetting CLEAR_DISPLAY = new BooleanSetting("clear_display", FALSE);
    public static final BooleanSetting FOLDABLE_SPLIT_VIEW = new BooleanSetting("foldable_split_view", FALSE, true);
    public static final BooleanSetting COMMENT_SORT_FORCE_SHOW = new BooleanSetting(
            "comment_sort_force_show",
            FALSE,
            true
    );
    public static final IntegerSetting FOLDABLE_SPLIT_VIEW_MIN_WIDTH_DP = new IntegerSetting(
            "foldable_split_view_min_width_dp",
            600,
            true,
            Setting.parent(FOLDABLE_SPLIT_VIEW)
    );
    public static final BooleanSetting COPY_COMMENTS_WITHOUT_USERNAME = new BooleanSetting("copy_comments_without_username", TRUE);
    public static final FloatSetting REMEMBERED_SPEED = new FloatSetting("remembered_speed_v2", 1.0f);
    public static final BooleanSetting ENABLE_LONG_PRESS_SPEED_LOCK = new BooleanSetting("enable_long_press_speed_lock", FALSE, true);
    public static final BooleanSetting DISABLE_LONG_PRESS_QUICK_SHARE =
            new BooleanSetting("disable_long_press_quick_share", FALSE);
    public static final BooleanSetting DISABLE_LONG_PRESS_REPOST =
            new BooleanSetting("disable_long_press_repost", FALSE);
    public static final BooleanSetting ENABLE_NON_PERSONALIZED_SEARCH =
            new BooleanSetting("enable_non_personalized_search", FALSE, true);
    public static final BooleanSetting ENABLE_LIVE_SEARCH =
            new BooleanSetting("enable_live_search", FALSE, true);
    public static final BooleanSetting SIM_SPOOF = new BooleanSetting("simspoof", FALSE, true);
    public static final StringSetting SIM_SPOOF_ISO = new StringSetting("simspoof_iso", "us");
    public static final StringSetting SIMSPOOF_MCCMNC = new StringSetting("simspoof_mccmnc", "310260");
    public static final StringSetting SIMSPOOF_OP_NAME = new StringSetting("simspoof_op_name", "T-Mobile");
    public static final BooleanSetting SHARE_SHEET_SEND_TO = new BooleanSetting("share_sheet_send_to", TRUE, true);
    // Keep the original key so existing installations retain the user's choice.
    public static final BooleanSetting FORCE_SHOW_AUTO_SCROLL = new BooleanSetting(
            "share_sheet_force_auto_scroll",
            FALSE,
            true
    );
    public static final BooleanSetting SHARE_SHEET_CHANNELS = new BooleanSetting("share_sheet_channels", TRUE, true);
    public static final StringSetting SHARE_SHEET_CHANNELS_ENABLED = new StringSetting(
            "share_sheet_channels_enabled",
            ShareChannelOptions.defaultEnabledKeys(),
            true,
            Setting.parent(SHARE_SHEET_CHANNELS)
    );
    public static final StringSetting SHARE_SHEET_CHANNELS_OBSERVED = new StringSetting(
            "share_sheet_channels_observed",
            "",
            false,
            false
    );
    public static final BooleanSetting SHARE_SHEET_ACTIONS = new BooleanSetting("share_sheet_actions", TRUE, true);
    public static final StringSetting SHARE_SHEET_ACTIONS_ENABLED = new StringSetting(
            "share_sheet_actions_enabled",
            VideoActionOptions.defaultEnabledKeys(),
            true,
            Setting.parent(SHARE_SHEET_ACTIONS)
    );
    public static final StringSetting SHARE_SHEET_ACTIONS_OBSERVED = new StringSetting(
            "share_sheet_actions_observed",
            "",
            false,
            false
    );

    public static final BooleanSetting FAVORITE_PLAYLIST_GRID = new BooleanSetting("favorite_playlist_grid", FALSE, true);
    public static final BooleanSetting FAVORITE_PLAYLIST_SEARCH = new BooleanSetting("favorite_playlist_search", FALSE, true);
    public static final BooleanSetting LIKED_VIDEOS_SEARCH = new BooleanSetting("liked_videos_search", FALSE, true);
    public static final BooleanSetting LIKED_VIDEOS_SERVER_SEARCH = new BooleanSetting("liked_videos_server_search", TRUE, true);
    public static final BooleanSetting CHOOSE_COLLECTION_SEARCH = new BooleanSetting("choose_collection_search", FALSE, true);
    public static final BooleanSetting COLLECTION_CARD_COUNT = new BooleanSetting("collection_card_count", TRUE);
    public static final BooleanSetting COLLECTION_TOTALS = new BooleanSetting("collection_totals", TRUE);
    public static final BooleanSetting ALREADY_SAVED = new BooleanSetting("already_saved", TRUE);
    public static final BooleanSetting COLLECTION_COVERS = new BooleanSetting("collection_covers", TRUE);
    /** Off at first: it changes what the Favorites button saves. */
    public static final BooleanSetting DEFAULT_COLLECTION = new BooleanSetting("default_collection", FALSE);
    public static final BooleanSetting DOWNLOAD_COLLECTION = new BooleanSetting("download_collection", TRUE);
    public static final BooleanSetting FAVORITES_SEARCH = new BooleanSetting("favorites_search", TRUE, true);
    public static final StringSetting COLLECTION_VIDEO_SORT = new StringSetting("collection_video_sort", "normal");
    public static final BooleanSetting RANDOM_COLLECTION_VIDEO = new BooleanSetting("random_collection_video", TRUE);
    public static final StringSetting QUICK_SAVE_COUNT = new StringSetting("quick_save_count", "10");
    public static final BooleanSetting PIN_COLLECTIONS = new BooleanSetting("pin_collections", TRUE);
    public static final BooleanSetting QUICK_SAVE_TEN = new BooleanSetting("quick_save_ten", TRUE);
    public static final BooleanSetting KEEP_COLLECTIONS_LOADED = new BooleanSetting("keep_collections_loaded", FALSE);
    public static final StringSetting COLLECTION_SORT = new StringSetting("collection_sort", "normal");
    public static final BooleanSetting COLLECTION_VIDEOS_SEARCH = new BooleanSetting("collection_videos_search", FALSE, true);
    public static final BooleanSetting INBOX_ACTIVITY_SEARCH = new BooleanSetting("inbox_activity_search", FALSE, true);
    public static final BooleanSetting FAVORITES_RETRY = new BooleanSetting("favorites_retry", TRUE);
    // Ported from Hushfeed.
    public static final BooleanSetting KEEP_FAVORITES_TAB = new BooleanSetting("keep_favorites_tab", TRUE, true);
    /** The collections popup from holding the bookmark, dark when TikTok is. */
    public static final BooleanSetting DARK_QUICK_FAVORITES = new BooleanSetting("dark_quick_favorites", TRUE);
    public static final BooleanSetting SHOW_EXACT_COUNTS = new BooleanSetting("show_exact_counts", FALSE);
    public static final BooleanSetting EXPAND_ACTIVITY_LIST = new BooleanSetting("expand_activity_list", FALSE);
    public static final BooleanSetting COPY_IDS = new BooleanSetting("copy_ids", TRUE);
    public static final BooleanSetting BLOCK_AUTHOR_BUTTON = new BooleanSetting("block_author_button", FALSE, true);
    public static final StringSetting BLOCK_AUTHOR_BUTTON_POSITION = new StringSetting("block_author_button_position", "");
    public static final BooleanSetting NOT_INTERESTED_BUTTON = new BooleanSetting("not_interested_button", FALSE);
    public static final StringSetting NOT_INTERESTED_BUTTON_POSITION = new StringSetting("not_interested_button_position", "");
    /** Quietens the feed while a comment sheet is open. */
    public static final BooleanSetting PAUSE_ON_COMMENTS = new BooleanSetting("pause_on_comments", FALSE, true);
    /** Holds the feed on returning to the app until the reader taps. */
    public static final BooleanSetting NO_RESUME_ON_FOREGROUND = new BooleanSetting("no_resume_on_foreground", FALSE, true);
    /** Holds the first feed video of a launcher start until the reader taps. */
    public static final BooleanSetting PAUSE_FIRST_VIDEO = new BooleanSetting("pause_first_video", FALSE, true);
    /** Keeps a paused video paused. Reads the pre-pause callback, which arrived in Android 10. */
    public static final BooleanSetting DOUBLE_TAP_SPLIT_ZONES = new BooleanSetting("double_tap_split_zones", FALSE);
    public static final StringSetting DOUBLE_TAP_ACTION = new StringSetting("double_tap_action", "default",
            false, Setting.parentNot(DOUBLE_TAP_SPLIT_ZONES));
    public static final StringSetting DOUBLE_TAP_TOP_LEFT_ACTION = new StringSetting("double_tap_top_left_action",
            "default", false, Setting.parent(DOUBLE_TAP_SPLIT_ZONES));
    public static final StringSetting DOUBLE_TAP_TOP_RIGHT_ACTION = new StringSetting("double_tap_top_right_action",
            "default", false, Setting.parent(DOUBLE_TAP_SPLIT_ZONES));
    public static final StringSetting DOUBLE_TAP_BOTTOM_LEFT_ACTION = new StringSetting("double_tap_bottom_left_action",
            "default", false, Setting.parent(DOUBLE_TAP_SPLIT_ZONES));
    public static final StringSetting DOUBLE_TAP_BOTTOM_RIGHT_ACTION = new StringSetting("double_tap_bottom_right_action",
            "default", false, Setting.parent(DOUBLE_TAP_SPLIT_ZONES));
    // Comment tools.
    public static final BooleanSetting COMMENT_KEYWORD_FILTER = new BooleanSetting("comment_keyword_filter", FALSE);
    public static final StringSetting COMMENT_BLOCKED_KEYWORDS = new StringSetting("comment_blocked_keywords", "");
    public static final StringSetting COMMENT_BLOCKED_USERS = new StringSetting("comment_blocked_users", "");
    public static final BooleanSetting BLOCK_FROM_COMMENT = new BooleanSetting("block_from_comment", FALSE);
    /** Adds Block this commenter to the menu a long press on a comment opens. */
    public static final BooleanSetting BLOCK_FROM_COMMENT_MENU = new BooleanSetting("block_from_comment_menu", FALSE);
    public static final BooleanSetting HIDE_COMMENT_LIKE_COUNT = new BooleanSetting("hide_comment_like_count", FALSE, true);
    public static final BooleanSetting HIDE_COMMENT_DISLIKE = new BooleanSetting("hide_comment_dislike", FALSE, true);
    public static final BooleanSetting COMMENT_SEARCH = new BooleanSetting("comment_search", FALSE);
    public static final BooleanSetting COMMENT_SEARCH_FOLDED = new BooleanSetting("comment_search_folded", FALSE);
    public static final BooleanSetting COMMENT_LINKS = new BooleanSetting("comment_links", FALSE);
    public static final BooleanSetting HIDE_COMMENT_MEDIA = new BooleanSetting("hide_comment_media", FALSE);
    public static final BooleanSetting HIDE_SPAM_COMMENTS = new BooleanSetting("hide_spam_comments", FALSE);
    public static final BooleanSetting HIDE_COMMENT_POLLS = new BooleanSetting("hide_comment_polls", FALSE);
    public static final BooleanSetting HIDE_COMMENT_REPLY_PREVIEWS = new BooleanSetting("hide_comment_reply_previews", FALSE);
    public static final BooleanSetting HIDE_COMMENT_SURVEYS = new BooleanSetting("hide_comment_surveys", FALSE);
    public static final BooleanSetting HIDE_COMMENT_BOX_BUTTONS = new BooleanSetting("hide_comment_box_buttons", FALSE);
    public static final BooleanSetting SHOW_POLL_RESULTS = new BooleanSetting("show_poll_results", FALSE);
    public static final BooleanSetting CAPTION_OPENS_COMMENTS = new BooleanSetting("caption_opens_comments", FALSE);
    public static final BooleanSetting CAPTION_ABOVE_COMMENTS = new BooleanSetting("caption_above_comments", FALSE);
    public static final BooleanSetting HIDE_COMMENT_SEARCH_SUGGESTIONS = new BooleanSetting("hide_comment_search_suggestions", FALSE, true);
    public static final BooleanSetting COMPACT_COMMENT_HEADER = new BooleanSetting("compact_comment_header", FALSE, true);
    public static final BooleanSetting LARGER_COMMENT_LIKE_TARGET = new BooleanSetting("larger_comment_like_target", FALSE, true);
    /** Hushfeed's Hide comment eggs patch is not ported; its CommentTools hook stays unused. */
    public static final BooleanSetting HIDE_COMMENT_EGGS = new BooleanSetting("hide_comment_eggs", FALSE);
    public static final BooleanSetting KEEP_PAUSED_ON_RETURN = new BooleanSetting("keep_paused_on_return", FALSE,
            () -> android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q);
    /** Favorites waiting to be sent again. Internal state, not exported. */
    public static final StringSetting FAVORITES_RETRY_QUEUE = new StringSetting("favorites_retry_queue", "", false, false);

    static {
        if (!DOWNLOAD_PATHS_MIGRATED.get()) {
            String legacyPath = DOWNLOAD_PATH.get();
            DOWNLOAD_VIDEO_PATH.save(legacyPath);
            DOWNLOAD_PHOTO_PATH.save(legacyPath);
            DOWNLOAD_STICKER_PATH.save(legacyPath);
            DOWNLOAD_PATHS_MIGRATED.save(TRUE);
        }
    }

    // Ported from Hushfeed at b05529fe9.
    /** Hushfeed's save quality ("auto", "highest", "lowest" or a height); kept apart from czyeru's high/medium/low DOWNLOAD_VIDEO_QUALITY. */
    public static final StringSetting ADVANCED_DOWNLOAD_QUALITY = new StringSetting("advanced_download_quality", "auto");
    private static final Setting.Availability YTDLNIS_ONLY = new Setting.Availability() {
        @Override
        public boolean isAvailable() {
            return YTDLNIS_PACKAGE_NAME.equals(EXTERNAL_DOWNLOADER_PACKAGE.savedValue().trim());
        }

        @Override
        public java.util.List<Setting<?>> getParentSettings() {
            return java.util.Collections.singletonList(EXTERNAL_DOWNLOADER_PACKAGE);
        }
    };
    public static final BooleanSetting ALLOW_ADD_TO_STORY =
            new BooleanSetting("allow_add_to_story", FALSE);
    public static final BooleanSetting ALLOW_DUET_AND_STITCH =
            new BooleanSetting("allow_duet_and_stitch", FALSE);
    /**
     * Has TikTok read its own HD upload choice as on; the Always upload in HD patch. Read as each
     * post is prepared, so no restart.
     */
    public static final BooleanSetting ALWAYS_UPLOAD_HD = new BooleanSetting("always_upload_hd", FALSE);
    public static final BooleanSetting BLOCK_ADVERTISING_ID = new BooleanSetting("block_advertising_id", FALSE);
    public static final BooleanSetting BLOCK_CLIPBOARD_READS = new BooleanSetting("block_clipboard_reads", FALSE);
    public static final BooleanSetting BLOCK_CONTACT_LIST = new BooleanSetting("block_contact_list", FALSE);
    public static final BooleanSetting BLOCK_INSTALLED_APPS = new BooleanSetting("block_installed_apps", FALSE);
    public static final BooleanSetting BLOCK_LOCATION = new BooleanSetting("block_location", FALSE);
    public static final BooleanSetting BLOCK_MOTION_SENSORS = new BooleanSetting("block_motion_sensors", FALSE);
    /** TikTok's "Videos you might like" pushes. On by default: they're promotion, not people. */
    public static final BooleanSetting BLOCK_SUGGESTED_VIDEO_NOTIFICATIONS =
            new BooleanSetting("block_suggested_video_notifications", TRUE);
    public static final BooleanSetting BLOCK_WEBVIEW_JS_INTERFACES = new BooleanSetting("block_webview_js_interfaces", FALSE);
    public static final BooleanSetting CAMERA_MIC_INDICATOR = new BooleanSetting("camera_mic_indicator", FALSE);
    public static final BooleanSetting DISABLE_ANALYTICS = new BooleanSetting("disable_analytics", FALSE);
    public static final BooleanSetting FREEZE_REMOTE_CONFIG = new BooleanSetting("freeze_remote_config", FALSE);
    public static final BooleanSetting HIDE_LAUNCHER_SHORTCUTS =
            new BooleanSetting("hide_launcher_shortcuts", FALSE);
    /**
     * Stops TikTok telling people you have read their messages: the request that marks a chat as read is not
     * sent. Off by default. See HideReadReceipts.
     */
    public static final BooleanSetting HIDE_READ_RECEIPTS =
            new BooleanSetting("hide_read_receipts", FALSE);
    public static final BooleanSetting HIDE_ROOT = new BooleanSetting("hide_root", FALSE, true);
    public static final BooleanSetting HIDE_VPN = new BooleanSetting("hide_vpn", FALSE);
    public static final BooleanSetting KEEP_APP_LANGUAGE = new BooleanSetting("keep_app_language", FALSE);
    /**
     * Skips TikTok's brightness boost in the camera, editor and post screens, and the full
     * brightness the cameras' front flash and fill light store (issue #200). The patch is in the
     * default selection, so the switch starts off.
     */
    public static final BooleanSetting KEEP_CAMERA_BRIGHTNESS =
            new BooleanSetting("keep_camera_brightness", FALSE);
    /**
     * Plays the audio TikTok mutes on a post whose sound was pulled; the Keep pulled sounds
     * patch. Read as each video starts, so no restart.
     */
    public static final BooleanSetting KEEP_PULLED_SOUNDS = new BooleanSetting("keep_pulled_sounds", FALSE);
    /**
     * Whether {@link #HIDE_LAUNCHER_SHORTCUTS} has taken the launcher shortcuts away and not yet
     * put them back. No row of its own: it is how turning that switch back off knows there is
     * something to ask TikTok to rebuild, rather than asking on behalf of somebody who never
     * turned it on. Kept out of import and export for the same reason. It describes what happened
     * on one phone, and restoring it onto another would have that phone ask TikTok to rebuild
     * shortcuts nothing had removed.
     */
    public static final BooleanSetting LAUNCHER_SHORTCUTS_REMOVED =
            new BooleanSetting("launcher_shortcuts_removed", FALSE, false, false);
    public static final BooleanSetting LIFT_LENGTH_LIMITS = new BooleanSetting("lift_length_limits", FALSE);
    /**
     * Hides TikTok's AI dub tracks so videos and mini dramas play their original audio; the
     * Play original audio patch. Read as each video is prepared, so no restart.
     */
    public static final BooleanSetting ORIGINAL_AUDIO = new BooleanSetting("original_audio", FALSE);
    public static final BooleanSetting PLAY_SDR = new BooleanSetting("play_sdr", FALSE);
    public static final BooleanSetting PREFER_H264 = new BooleanSetting("prefer_h264", FALSE);
    /**
     * Which TikTok and account the last server settings store that went through came from, as
     * "version code/uid" with the uid empty when it wasn't known, or empty when TikTok hasn't
     * stored any since the patch went in. No row of its own: a freeze turned on before TikTok ever
     * stored any would leave it on nothing but its built-in defaults, and one held across a TikTok
     * update or an account switch would keep values the new build or account was never sent, so a
     * start with the freeze on lets every store through when this names another TikTok or
     * account. Kept out of import and export, since it describes this phone.
     */
    public static final StringSetting REMOTE_CONFIG_STAMP =
            new StringSetting("remote_config_stamp", "", false, false);
    public static final BooleanSetting SKIP_PASSKEY_SIGN_IN = new BooleanSetting("skip_passkey_sign_in", FALSE);
    public static final BooleanSetting SKIP_SPLASH_AD = new BooleanSetting("skip_splash_ad", FALSE, true);
    public static final BooleanSetting STOP_AI_PROFILING = new BooleanSetting("stop_ai_profiling", FALSE, true);
    public static final BooleanSetting STOP_BENCHMARK_RUNS = new BooleanSetting("stop_benchmark_runs", FALSE);
    public static final BooleanSetting STOP_SEARCH_AUTOPLAY = new BooleanSetting("stop_search_autoplay", FALSE);
    public static final BooleanSetting STOP_SEARCH_HISTORY = new BooleanSetting("stop_search_history", FALSE);
    public static final BooleanSetting STOP_WATCH_HISTORY = new BooleanSetting("stop_watch_history", FALSE);
    public static final BooleanSetting TURN_OFF_HAPTICS = new BooleanSetting("turn_off_haptics", FALSE);
    public static final BooleanSetting TURN_OFF_SCREEN_TRANSITIONS =
            new BooleanSetting("turn_off_screen_transitions", FALSE);
    public static final BooleanSetting UNCAP_REFRESH_RATE =
            new BooleanSetting("uncap_refresh_rate", FALSE);

    // Ported from Hushfeed at b05529fe9.
    /** Cover the window with half the crop of fill and half the stretch of stretch (#421). */
    public static final BooleanSetting BLEND_VIDEO_TO_SCREEN =
            new BooleanSetting("blend_video_to_screen", FALSE);
    public static final BooleanSetting CHECK_SAVED_VIDEOS = new BooleanSetting("check_saved_videos", FALSE);
    public static final BooleanSetting COMMENTS_FULL_HEIGHT = new BooleanSetting("comments_full_height", FALSE);
    public static final BooleanSetting DISCOVER_SEARCH_BAR_ONLY = new BooleanSetting("discover_search_bar_only", FALSE);
    /** TikTok's two Thoughts gates answer yes (#186). A restart, since TikTok keeps what it built. */
    public static final BooleanSetting ENABLE_THOUGHTS = new BooleanSetting("enable_thoughts", FALSE, true);
    /** The opposite: crop the video until it covers the window (issue #29). Fit wins when both are on. */
    public static final BooleanSetting FILL_VIDEO_TO_SCREEN =
            new BooleanSetting("fill_video_to_screen", FALSE);
    /** With Fill on, wide and square videos are cropped to cover the window too (#505, after #394). */
    public static final BooleanSetting FILL_WIDE_VIDEOS =
            new BooleanSetting("fill_wide_videos", FALSE, false, Setting.parent(FILL_VIDEO_TO_SCREEN));
    public static final BooleanSetting FIT_VIDEO_TO_SCREEN =
            new BooleanSetting("fit_video_to_screen", FALSE);
    /** With Fit on, a tall window like a folded phone's front screen is filled instead (#345). */
    public static final BooleanSetting FIT_FILLS_TALL_SCREEN =
            new BooleanSetting("fit_fills_tall_screen", FALSE, false, Setting.parent(FIT_VIDEO_TO_SCREEN));
    public static final StringSetting HIDDEN_PROFILE_SHORTCUTS = new StringSetting("hidden_profile_shortcuts", "");
    /**
     * The "+ Add bio" prompt on your own profile when it has no bio (#466), and the tip bubbles
     * TikTok points at things there (#546). Read whenever the header binds or a tip opens.
     */
    public static final BooleanSetting HIDE_ADD_BIO = new BooleanSetting("hide_add_bio", FALSE);
    /** The Check your sources banner across the top of a video (TikTok's Know the facts), and the prompt it raises when you share one. */
    public static final BooleanSetting HIDE_CHECK_YOUR_SOURCES = new BooleanSetting("hide_check_your_sources", FALSE);
    public static final BooleanSetting HIDE_GRID_VIEW_COUNT = new BooleanSetting("hide_grid_view_count", FALSE);
    /** The Balance cell in your profile's menu (#194). Read each time the menu is built. */
    public static final BooleanSetting HIDE_PROFILE_MENU_BALANCE = new BooleanSetting("hide_profile_menu_balance", FALSE);
    /** The row of app icons under TikTok Minis in your profile's menu (#230). Read each time the menu is built. */
    public static final BooleanSetting HIDE_PROFILE_MENU_MINIS_ICONS = new BooleanSetting("hide_profile_menu_minis_icons", FALSE);
    /** The Thoughts bubble above a profile picture (#122). Read when a profile's picture is built. */
    public static final BooleanSetting HIDE_PROFILE_THOUGHTS = new BooleanSetting("hide_profile_thoughts", FALSE, true);
    public static final BooleanSetting HIDE_SEARCH_REWARDS = new BooleanSetting("hide_search_rewards", FALSE, true);
    public static final BooleanSetting HIDE_SEARCH_SUGGESTIONS = new BooleanSetting("hide_search_suggestions", FALSE);
    public static final BooleanSetting HIDE_SENSITIVE_WARNINGS = new BooleanSetting("hide_sensitive_warnings", FALSE);
    /** Jam Sound and Use sound at the bottom of a sound's page (#535). */
    public static final BooleanSetting HIDE_SOUND_PAGE_BUTTONS =
            new BooleanSetting("hide_sound_page_buttons", FALSE);
    /** The Check sources banner on a video TikTok flags as unverified, and the share warnings that read it. */
    public static final BooleanSetting HIDE_UNVERIFIED_NOTICES = new BooleanSetting("hide_unverified_notices", FALSE);
    /**
     * Cover the window with the middle of the video kept at its own shape (#421). TikTok picks
     * the view it plays into as the player starts, so it takes a restart.
     */
    public static final BooleanSetting KEEP_MIDDLE_VIDEO_TO_SCREEN =
            new BooleanSetting("keep_middle_video_to_screen", FALSE, true);
    /** A check mark on profile grids for videos in the record the check above keeps. */
    public static final BooleanSetting MARK_SAVED_VIDEOS = new BooleanSetting(
            "mark_saved_videos", FALSE, false, Setting.parent(CHECK_SAVED_VIDEOS));
    public static final StringSetting PROFILE_SHORTCUT_PICKS = new StringSetting("profile_shortcut_picks", "");
    public static final StringSetting PROFILE_TAB_ORDER = new StringSetting("profile_tab_order", "");
    public static final StringSetting PROFILE_TAB_PICKS = new StringSetting("profile_tab_picks", "");
    public static final BooleanSetting PUBLISH_DATE_ON_GRID = new BooleanSetting("publish_date_on_grid", FALSE);
    /** Where the grid's date goes against the view count: under, beside or above (#546). */
    public static final StringSetting PUBLISH_DATE_GRID_SPOT = new StringSetting("publish_date_grid_spot", "under",
            false, Setting.parent(PUBLISH_DATE_ON_GRID));
    /** The country as its flag in place of its two letters, by the creator's name and a comment's time (#157). */
    public static final BooleanSetting REGION_AS_FLAG = new BooleanSetting("region_as_flag", FALSE);
    /** The two letters kept after the flag, so a flag nobody knows still names its country (#547). */
    public static final BooleanSetting REGION_FLAG_WITH_CODE = new BooleanSetting("region_flag_with_code", FALSE,
            false, Setting.parent(REGION_AS_FLAG));
    /**
     * Lets the video draw down behind TikTok's bottom tab bar and takes the bar's own background
     * away, so the tabs sit over the picture (#145). VideoOverlayHider collapses the spacer under
     * each video and swaps the bar's background for a clear one, and puts both back when this goes
     * off or Hushfeed is paused.
     */
    public static final BooleanSetting SEE_THROUGH_BOTTOM_BAR = new BooleanSetting("see_through_bottom_bar", FALSE);
    /**
     * With See-through bottom bar, has TikTok draw feed video into its own window instead of on a
     * layer of its own (#232), which some phones (an Honor X9c) blink when the video slides under
     * the clear bar. SeeThroughVideoLayer answers the player's view gate; TikTok reads it as the
     * player starts, so it takes a restart.
     */
    public static final BooleanSetting SEE_THROUGH_VIDEO_IN_WINDOW = new BooleanSetting(
            "see_through_video_in_window", FALSE, true, Setting.parent(SEE_THROUGH_BOTTOM_BAR));
    public static final BooleanSetting SHOW_AUTHOR_HANDLE = new BooleanSetting("show_author_handle", FALSE);
    public static final BooleanSetting SHOW_AUTHOR_REGION = new BooleanSetting("show_author_region", FALSE);
    /** The country a commenter's account is set to, after the comment's time. Read on each bind. */
    public static final BooleanSetting SHOW_COMMENTER_REGION = new BooleanSetting("show_commenter_region", FALSE);
    /** Cover the window with the whole video by stretching it instead of cropping (#406). */
    public static final BooleanSetting STRETCH_VIDEO_TO_SCREEN =
            new BooleanSetting("stretch_video_to_screen", FALSE);

    // Ported from Hushfeed at b05529fe9.
    /** Three stops below the smallest size on TikTok's own Text size slider (#476). */
    public static final BooleanSetting SMALLER_TEXT_SIZES = new BooleanSetting("smaller_text_sizes", FALSE, true);
    /**
     * Which of those stops the slider was last confirmed on: 0 for none of them, 1 to 3 from the
     * one next to TikTok's smallest down. No row: the slider writes it (SmallerTextSizes).
     */
    public static final IntegerSetting SMALLER_TEXT_SIZE_LEVEL =
            new IntegerSetting("smaller_text_size_level", 0); // shortcut: no withRange in czyeru; only the slider code writes 0 to 3

    // Ported from Hushfeed at b05529fe9.
    /** The country and the post time on a line of their own under the caption, off the creator's row (#410). */
    public static final BooleanSetting COUNTRY_DATE_UNDER_CAPTION = new BooleanSetting("country_date_under_caption", FALSE);
    /** How solid that line is drawn, as a percentage of the name's color (#500). */
    public static final IntegerSetting COUNTRY_DATE_OPACITY = new IntegerSetting("country_date_opacity", 100,
            Setting.parent(COUNTRY_DATE_UNDER_CAPTION)); // shortcut: Hushfeed clamps this to 10..100 (withRange); czyeru's IntegerSetting can't
    /** A dark shadow under that line's letters, so it reads on a bright video (#500). */
    public static final BooleanSetting COUNTRY_DATE_SHADOW = new BooleanSetting("country_date_shadow", FALSE,
            Setting.parent(COUNTRY_DATE_UNDER_CAPTION));
    /** That line's own text size in points; 0 keeps the size of the post time it carries (#500). */
    public static final IntegerSetting COUNTRY_DATE_TEXT_SIZE = new IntegerSetting("country_date_text_size", 0,
            Setting.parent(COUNTRY_DATE_UNDER_CAPTION)); // shortcut: Hushfeed clamps this to 0..48 (withRange); czyeru's IntegerSetting can't
    public static final BooleanSetting HIDE_PROFILE_ADD_FRIENDS = new BooleanSetting("hide_profile_add_friends", FALSE);
    /** The profile views button and Add friends at the top of your Profile tab (#158). Read on each layout. */
    public static final BooleanSetting HIDE_PROFILE_VIEWS_BUTTON = new BooleanSetting("hide_profile_views_button", FALSE);
    public static final StringSetting PROFILE_SHORTCUT_CATALOG = new StringSetting("profile_shortcut_catalog", "");
    public static final BooleanSetting SHOW_ENGAGEMENT_RATE = new BooleanSetting("show_engagement_rate", FALSE);

    // Ported from Hushfeed at b05529fe9.
    public static final StringSetting BLOCKED_SOUND_IDS = new StringSetting("blocked_sound_ids", "");
    public static final StringSetting BLOCKED_SOUND_NAMES = new StringSetting("blocked_sound_names", "");
    public static final StringSetting BOTTOM_TAB_NAME_FRIENDS = new StringSetting("bottom_tab_name_friends", "");
    public static final StringSetting BOTTOM_TAB_NAME_HOME = new StringSetting("bottom_tab_name_home", "");
    public static final StringSetting BOTTOM_TAB_NAME_INBOX = new StringSetting("bottom_tab_name_inbox", "");
    public static final StringSetting BOTTOM_TAB_NAME_PROFILE = new StringSetting("bottom_tab_name_profile", "");
    public static final StringSetting BOTTOM_TAB_NAME_SHOP = new StringSetting("bottom_tab_name_shop", "");
    /** Folds the Likes list's rows into one row per liked comment or video. Read per loaded page. */
    public static final BooleanSetting BUNDLE_ACTIVITY_LIKES = new BooleanSetting("bundle_activity_likes", FALSE);
    /** Each commenter's name in a color of its own, the same for that account every time. Read on each bind. */
    public static final BooleanSetting COLOR_COMMENTER_NAMES = new BooleanSetting("color_commenter_names", FALSE);
    public static final BooleanSetting CONFIRM_COMMENT_LIKE = new BooleanSetting("confirm_comment_like", FALSE);
    public static final BooleanSetting CONFIRM_FOLLOW = new BooleanSetting("confirm_follow", FALSE);
    public static final BooleanSetting CONFIRM_LIKE = new BooleanSetting("confirm_like", FALSE);
    public static final BooleanSetting CONFIRM_QUICK_REPOST = new BooleanSetting("confirm_quick_repost", FALSE);
    public static final BooleanSetting CONFIRM_STORY_LIKE = new BooleanSetting("confirm_story_like", FALSE);
    /**
     * Mute feed videos. Whether the feed is muted right now is the phone's state, like the volume,
     * so a backup doesn't carry it; paused, Hushfeed plays the feed with sound as TikTok would.
     */
    public static final BooleanSetting FEED_MUTED = new BooleanSetting("feed_muted", FALSE, false, false);
    public static final BooleanSetting FEED_MUTE_BUTTON = new BooleanSetting("feed_mute_button", FALSE);
    /** TikTok's audio focus waits for a video to play, so opening the app or a chat leaves other apps' music alone (#283). */
    public static final BooleanSetting FOCUS_WAITS_FOR_VIDEO = new BooleanSetting("focus_waits_for_video", FALSE);
    /** The names under the bottom tab icons, and a name of the user's own for each; empty keeps TikTok's. Read before each frame. */
    public static final BooleanSetting HIDE_BOTTOM_TAB_LABELS = new BooleanSetting("hide_bottom_tab_labels", FALSE);
    public static final BooleanSetting HIDE_SEEN_VIDEOS = new BooleanSetting("hide_seen_videos", FALSE, true);
    /** Holding TikTok's own save button in the right column downloads the video (#433). */
    public static final BooleanSetting HOLD_SAVE_TO_DOWNLOAD = new BooleanSetting("hold_save_to_download", FALSE);
    public static final StringSetting LONG_PRESS_ACTION = new StringSetting("long_press_action", "default");
    /** Keeps the small long-press share sheet everywhere, For You included; wins over the two full-menu switches (#334). */
    public static final BooleanSetting LONG_PRESS_COMPACT_MENU =
            new BooleanSetting("long_press_compact_menu", FALSE, new Setting.Availability() {
                @Override
                public boolean isAvailable() {
                    return !GestureActions.takesLongPress(LONG_PRESS_ACTION.savedValue());
                }
            });
    /** The same For You menu for a long press on a video opened from search results (#120). */
    public static final BooleanSetting LONG_PRESS_FULL_MENU_IN_SEARCH =
            new BooleanSetting("long_press_full_menu_in_search", FALSE, new Setting.Availability() {
                @Override
                public boolean isAvailable() {
                    return !GestureActions.takesLongPress(LONG_PRESS_ACTION.savedValue());
                }
            });
    /** A long press on a video from someone's profile opens For You's full menu (#120). */
    public static final BooleanSetting LONG_PRESS_FULL_MENU_ON_PROFILES =
            new BooleanSetting("long_press_full_menu_on_profiles", FALSE, new Setting.Availability() {
                // Only a long press left to TikTok opens its menu at all.
                @Override
                public boolean isAvailable() {
                    return !GestureActions.takesLongPress(LONG_PRESS_ACTION.savedValue());
                }
            });
    private static final Setting.Availability RAIL_HOLD_POSSIBLE = new Setting.Availability() {
        @Override
        public boolean isAvailable() {
            return !GestureActions.takesLongPress(LONG_PRESS_ACTION.savedValue())
                    && !(EDGE_SEEK.savedValue() && EDGE_SEEK_SECONDS.savedValue() > 0);
        }
    };
    /** A long press on Comment plays at the hold speed instead of opening the emoji row. */
    public static final BooleanSetting RAIL_HOLD_COMMENT =
            new BooleanSetting("rail_hold_comment", FALSE, RAIL_HOLD_POSSIBLE);
    /** A long press on Favorites plays at the hold speed instead of offering a new collection. */
    public static final BooleanSetting RAIL_HOLD_FAVORITES =
            new BooleanSetting("rail_hold_favorites", FALSE, RAIL_HOLD_POSSIBLE);
    /** A long press on Share plays at the hold speed instead of opening the quick share row. */
    public static final BooleanSetting RAIL_HOLD_SHARE =
            new BooleanSetting("rail_hold_share", FALSE, RAIL_HOLD_POSSIBLE);
    /**
     * How much of a video, in percent, has to play before it counts as seen. Zero keeps the
     * original rule (a tenth of the video, one to five seconds). 90 is the top because the
     * last progress report before a loop can land anywhere in the final second.
     */
    public static final IntegerSetting SEEN_VIDEO_MARK_PERCENT =
            new IntegerSetting("seen_video_mark_percent", 0); // shortcut: Hushfeed clamps this to 0..90 (withRange); czyeru's IntegerSetting can't
    public static final IntegerSetting SEEN_VIDEO_RETENTION_DAYS =
            new IntegerSetting("seen_video_retention_days", 30); // shortcut: Hushfeed clamps this to 0..3650 (withRange); czyeru's IntegerSetting can't
    /**
     * A commenter's @username in place of their display name, and in a reply's label once the
     * person it answers has been drawn. Read on each comment bind, so no restart.
     */
    public static final BooleanSetting SHOW_COMMENTER_HANDLE = new BooleanSetting("show_commenter_handle", FALSE);
    /** Block sound under Save on a sound's own page. On, since the patch itself is the opt-in. */
    public static final BooleanSetting SOUND_PAGE_BLOCK_BUTTON =
            new BooleanSetting("sound_page_block_button", TRUE);
    /** Whether the split page's lower list was closed with its button; kept until it's brought back. */
    public static final BooleanSetting SPLIT_ACTIVITY_BOTTOM_HIDDEN = new BooleanSetting("split_activity_bottom_hidden", FALSE);
    /** Whether the split page shows likes above comments; flipped with its swap button. */
    public static final BooleanSetting SPLIT_ACTIVITY_LIKES_FIRST = new BooleanSetting("split_activity_likes_first", FALSE);
    /** Shows the Activity page as comments on top and likes below. Read when the page opens. */
    public static final BooleanSetting SPLIT_ACTIVITY_LIST = new BooleanSetting("split_activity_list", FALSE);

    // Ported from Hushfeed at b05529fe9.
    /**
     * How far a Seek back / forward double tap jumps (#555). It means something only while a double
     * tap in use is set to it: the plain choice, or a corner's with Double tap by corner on.
     */
    public static final IntegerSetting DOUBLE_TAP_SEEK_SECONDS = new IntegerSetting("double_tap_seek_seconds", 10,
            false, new Setting.Availability() {
                @Override
                public boolean isAvailable() {
                    if (!DOUBLE_TAP_SPLIT_ZONES.savedValue()) {
                        return GestureActions.SEEK.equals(DOUBLE_TAP_ACTION.savedValue());
                    }
                    return GestureActions.SEEK.equals(DOUBLE_TAP_TOP_LEFT_ACTION.savedValue())
                            || GestureActions.SEEK.equals(DOUBLE_TAP_TOP_RIGHT_ACTION.savedValue())
                            || GestureActions.SEEK.equals(DOUBLE_TAP_BOTTOM_LEFT_ACTION.savedValue())
                            || GestureActions.SEEK.equals(DOUBLE_TAP_BOTTOM_RIGHT_ACTION.savedValue());
                }
            }); // shortcut: Hushfeed clamps this to 1..60 (withRange); czyeru's IntegerSetting can't
    public static final BooleanSetting EDGE_SEEK = new BooleanSetting("edge_seek", FALSE);
    public static final IntegerSetting EDGE_SEEK_SECONDS =
            new IntegerSetting("edge_seek_seconds", 5, false, Setting.parent(EDGE_SEEK)); // shortcut: Hushfeed clamps this to 0..60 (withRange); czyeru's IntegerSetting can't
    /** A list of the videos watched, with who posted them and their captions, on the phone (#172). */
    public static final BooleanSetting LOCAL_WATCH_HISTORY = new BooleanSetting("local_watch_history", FALSE);
    /**
     * The Long press choice runs only on the left and right thirds of the video, so a press in the
     * middle still opens TikTok's own menu (#136). It means something only while the choice is one
     * Hushfeed takes.
     */
    public static final BooleanSetting LONG_PRESS_SIDES_ONLY =
            new BooleanSetting("long_press_sides_only", FALSE, new Setting.Availability() {
                @Override
                public boolean isAvailable() {
                    return GestureActions.takesLongPress(LONG_PRESS_ACTION.savedValue());
                }
            });
    /** What a left swipe on a feed video does: TikTok's creator profile, nothing, or the comments. */
    public static final StringSetting SWIPE_LEFT_ACTION = new StringSetting("swipe_left_action", "default");

    // Ported from Hushfeed at b05529fe9.
    public static final StringSetting CAPTION_BACKGROUND = new StringSetting("caption_background", "default");
    public static final IntegerSetting CAPTION_BOTTOM_OFFSET =
            new IntegerSetting("caption_bottom_offset", 0); // shortcut: Hushfeed clamps this to 0..300 (withRange); czyeru's IntegerSetting can't
    public static final BooleanSetting KEEP_CAPTIONS_CLEAR_DISPLAY = new BooleanSetting("keep_captions_clear_display", FALSE);
    public static final IntegerSetting CAPTION_CLEAR_DISPLAY_OFFSET = new IntegerSetting(
            "caption_clear_display_offset", 0, Setting.parent(KEEP_CAPTIONS_CLEAR_DISPLAY)); // shortcut: Hushfeed clamps this to 0..300 (withRange); czyeru's IntegerSetting can't
    /** Where the kept caption sits in Clear display: "tiktok" at TikTok's own caption spot, "bottom" lower, where the description was (#428). */
    public static final StringSetting CAPTION_CLEAR_DISPLAY_SPOT = new StringSetting(
            "caption_clear_display_spot", "tiktok", false, Setting.parent(KEEP_CAPTIONS_CLEAR_DISPLAY));
    /** "default" for TikTok's own weight, or a font weight from 300 to 800. */
    public static final StringSetting CAPTION_FONT_WEIGHT = new StringSetting("caption_font_weight", "default");
    public static final IntegerSetting CAPTION_LANDSCAPE_OFFSET =
            new IntegerSetting("caption_landscape_offset", 0); // shortcut: Hushfeed clamps this to 0..300 (withRange); czyeru's IntegerSetting can't
    public static final IntegerSetting CAPTION_TEXT_SIZE =
            new IntegerSetting("caption_text_size", 0); // shortcut: Hushfeed clamps this to 0..48 (withRange); czyeru's IntegerSetting can't
    /** Adds Export CSV and Export JSON under the comment search box. */
    public static final BooleanSetting COMMENT_EXPORT = new BooleanSetting("comment_export", FALSE);
    public static final BooleanSetting COUNTRY_ON_PROFILES = new BooleanSetting("country_on_profiles", FALSE);
    /** A circle on each profile, Liked or Favorites grid cell, to pick posts and save them in one run (#27). */
    public static final BooleanSetting PICK_GRID_VIDEOS = new BooleanSetting("pick_grid_videos", FALSE);
    /** Delete on the picking bar while every picked post is your own, to delete them in one run (#487). */
    public static final BooleanSetting DELETE_PICKED_POSTS = new BooleanSetting("delete_picked_posts", FALSE, false,
            Setting.parent(PICK_GRID_VIDEOS));
    /** The video's cover, at the largest size it comes in, saved with each Download. */
    public static final BooleanSetting DOWNLOAD_COVER = new BooleanSetting("download_cover", FALSE);
    public static final BooleanSetting DOWNLOAD_DETAILS =new BooleanSetting("download_details", FALSE);
    /** The details file as JSON rather than plain text. */
    public static final BooleanSetting DOWNLOAD_DETAILS_JSON = new BooleanSetting(
            "download_details_json", FALSE, false, Setting.parent(DOWNLOAD_DETAILS));
    public static final BooleanSetting DOWNLOAD_ORIGINAL_PHOTOS = new BooleanSetting("download_original_photos", FALSE);
    /** At the same height a save takes H.264 first ("auto"), HEVC first ("hevc") or H.264 alone ("h264"). */
    public static final StringSetting DOWNLOAD_VIDEO_CODEC = new StringSetting("download_video_codec", "auto");
    /** An Export button on someone's Followers and Following lists, saving the accounts loaded (#549). */
    public static final BooleanSetting FOLLOW_LIST_EXPORT_BUTTON = new BooleanSetting("follow_list_export_button", FALSE);
    /** How many accounts a list export loads before it saves; 0 saves only the ones already loaded. */
    public static final IntegerSetting FOLLOW_LIST_EXPORT_COUNT = new IntegerSetting("follow_list_export_count", 500, false,
            Setting.parent(FOLLOW_LIST_EXPORT_BUTTON)); // shortcut: Hushfeed clamps this to 0..2000 (withRange); czyeru's IntegerSetting can't
    /** The list export's file type: "csv" or "json". */
    public static final StringSetting FOLLOW_LIST_EXPORT_FORMAT = new StringSetting("follow_list_export_format", "csv", false,
            Setting.parent(FOLLOW_LIST_EXPORT_BUTTON));
    public static final BooleanSetting HIDE_SHARE_ACTIONS = new BooleanSetting("hide_share_actions", FALSE);
    public static final BooleanSetting HIDE_SHARE_CHANNELS = new BooleanSetting("hide_share_channels", FALSE);
    public static final BooleanSetting HIDE_SHARE_CONTACTS = new BooleanSetting("hide_share_contacts", FALSE);
    /** The Accessibility page's Captions switch and the caption controls, where TikTok leaves them off (CaptionsAvailable). */
    public static final BooleanSetting KEEP_CAPTIONS_AVAILABLE = new BooleanSetting("keep_captions_available", FALSE, true);
    /** Saved photos keep TikTok's HEIF or WebP instead of becoming a JPEG (#229). Read on each save. */
    public static final BooleanSetting KEEP_PHOTOS_AS_SENT = new BooleanSetting("keep_photos_as_sent", FALSE);
    public static final BooleanSetting SAVE_PROFILE_PICTURE = new BooleanSetting("save_profile_picture", FALSE);
    /** Holding a profile picture shows it full screen with a Save button instead of saving it at once (#467). */
    public static final BooleanSetting PROFILE_PICTURE_VIEWER = new BooleanSetting("profile_picture_viewer", FALSE,
            false, Setting.parent(SAVE_PROFILE_PICTURE));
    /** A Save cover button beside Download in a video's share sheet; Download then saves only the video (#146). */
    public static final BooleanSetting SAVE_COVER_BUTTON = new BooleanSetting("save_cover_button", FALSE);
    /** A Save episodes button in a mini drama episode's share sheet, listing the drama's episodes to pick from (#444). */
    public static final BooleanSetting SAVE_EPISODES_BUTTON = new BooleanSetting("save_episodes_button", FALSE);
    public static final BooleanSetting SAVE_STORY = new BooleanSetting("save_story", FALSE);
    public static final BooleanSetting SAVE_STORY_FROM_SHARE = new BooleanSetting("save_story_from_share", FALSE);
    /** A story save asks which of the person's stories to keep, with the one on screen checked (#393). */
    public static final BooleanSetting SAVE_STORY_PICK = new BooleanSetting("save_story_pick", FALSE, false,
            Setting.parentsAny(SAVE_STORY, SAVE_STORY_FROM_SHARE));
    public static final StringSetting SHARE_ACTION_CATALOG = new StringSetting("share_action_catalog", "");
    public static final StringSetting SHARE_HIDDEN_ITEMS = new StringSetting("share_hidden_items", "");
    public static final String SHARE_HIDDEN_ITEMS_FOLLOW_VIDEO = "@video";
    public static final StringSetting SHARE_HIDDEN_ITEMS_LIVE =
            new StringSetting("share_hidden_items_live", SHARE_HIDDEN_ITEMS_FOLLOW_VIDEO);
    public static final StringSetting SHARE_HIDDEN_ITEMS_PROFILE =
            new StringSetting("share_hidden_items_profile", SHARE_HIDDEN_ITEMS_FOLLOW_VIDEO);
    /** Skip promo lines (#493): seek past caption lines holding a word from the list below. */
    public static final BooleanSetting SKIP_PROMO_LINES = new BooleanSetting("skip_promo_lines", FALSE);
    public static final StringSetting SKIP_PROMO_WORDS =
            new StringSetting("skip_promo_words", "", false); // Hushfeed: FeedRuleStringSetting

    // Ported from Hushfeed at b05529fe9.
    public static final BooleanSetting DOWNLOAD_AUDIO_TRACK = new BooleanSetting("download_audio_track", FALSE);
    /** The @username and the caption's first line drawn into the saved video's picture. */
    public static final BooleanSetting DOWNLOAD_BURN_CAPTION = new BooleanSetting("download_burn_caption", FALSE);
    public static final BooleanSetting DOWNLOAD_PHOTOS_AS_VIDEO = new BooleanSetting("download_photos_as_video", FALSE);
    public static final BooleanSetting DOWNLOAD_PROGRESS = new BooleanSetting("download_progress", false);
    /** How many of Hushfeed's saves run at once, "1" to "3"; the rest wait in line (#27). */
    public static final StringSetting DOWNLOAD_SAVES_AT_ONCE = new StringSetting("download_saves_at_once", "3");
    public static final BooleanSetting DOWNLOAD_SUBTITLES = new BooleanSetting("download_subtitles", FALSE);
    /** The caption, creator, date and link written into the saved MP4 as tags players read. */
    public static final BooleanSetting DOWNLOAD_TAGS = new BooleanSetting("download_tags", FALSE);
    /** TikTok's watermarked copy saved when the clean file can't be fetched, instead of nothing. */
    public static final BooleanSetting DOWNLOAD_WATERMARK_FALLBACK = new BooleanSetting("download_watermark_fallback", FALSE);
    public static final BooleanSetting DOWNLOAD_WITHOUT_SOUND =
            new BooleanSetting("download_without_sound", FALSE);
    public static final StringSetting EXTERNAL_DOWNLOADER_PACKAGE =
            new StringSetting("external_downloader_package", "");
    public static final IntegerSetting PHOTO_VIDEO_SECONDS = new IntegerSetting("photo_video_seconds", 3, false,
            Setting.parent(DOWNLOAD_PHOTOS_AS_VIDEO)); // shortcut: Hushfeed clamps this to 1..300 (withRange); czyeru's IntegerSetting can't
    /** Android's share sheet on the saved file once a video or story save finishes, in place of the banner (#423). */
    public static final BooleanSetting SHARE_AFTER_SAVE = new BooleanSetting("share_after_save", FALSE);
    public static final StringSetting SUBTITLE_LANGUAGE = new StringSetting(
            "subtitle_language", "original", false, Setting.parent(DOWNLOAD_SUBTITLES));
    public static final BooleanSetting YTDLNIS_BACKGROUND = new BooleanSetting(
            "ytdlnis_background", FALSE, false, YTDLNIS_ONLY);
    public static final StringSetting YTDLNIS_DOWNLOAD_TYPE = new StringSetting(
            "ytdlnis_download_type", "video", false, YTDLNIS_ONLY);
    /** The only package whose documented intent extras Hushfeed knows how to request. */
    public static final String YTDLNIS_PACKAGE_NAME = "com.deniscerri.ytdl";

    // Ported from Hushfeed at b05529fe9.
    /**
     * "original" keeps a saved sound in TikTok's own container; "opus" makes an .ogg where the
     * phone can; "mp3" makes an .mp3 on any phone. The row stays open everywhere, since MP3 is
     * always possible, and its note says when Opus isn't.
     */
    public static final StringSetting DOWNLOAD_SOUND_FORMAT = new StringSetting("download_sound_format", "original");
    /** Network saves wait for an unmetered network and stop when it turns metered; local saves still run. */
    public static final BooleanSetting DOWNLOAD_UNMETERED_ONLY = new BooleanSetting("download_unmetered_only", FALSE);

    // Ported from Hushfeed at b05529fe9.
    /** Save whole profile in a profile's share sheet: picture, cover, details and posts in one folder (#549). */
    public static final BooleanSetting SAVE_WHOLE_PROFILE = new BooleanSetting("save_whole_profile", FALSE);
    /** How many posts a whole profile save takes from the top of the grid; 0 saves the profile only. */
    public static final IntegerSetting WHOLE_PROFILE_POSTS = new IntegerSetting("whole_profile_posts", 50, false,
            Setting.parent(SAVE_WHOLE_PROFILE)); // shortcut: Hushfeed clamps this to 0..500 (withRange); czyeru's IntegerSetting can't
    /** The posts' quality in a whole profile save, or "same" for Video download quality. */
    public static final StringSetting WHOLE_PROFILE_QUALITY = new StringSetting("whole_profile_quality", "same", false,
            Setting.parent(SAVE_WHOLE_PROFILE));

    // Ported from Hushfeed at b05529fe9.
    /** The video behind Hushfeed's notices blurred into them, on Android 12 and up (#545). */
    public static final BooleanSetting NOTICE_BLUR = new BooleanSetting("notice_blur", FALSE);

    // Ported from Hushfeed at b05529fe9.
    /** Download lists the video's renditions and saves the one picked, for that save alone. */
    public static final BooleanSetting DOWNLOAD_ASK_QUALITY = new BooleanSetting("download_ask_quality", FALSE);

    // Ported from Hushfeed at b05529fe9.
    public static final BooleanSetting APP_LOCK = new BooleanSetting("app_lock", FALSE);
    public static final StringSetting APP_LOCK_TIMEOUT =
            new StringSetting("app_lock_timeout", "0", false, Setting.parent(APP_LOCK));
    public static final IntegerSetting FEED_AUTHOR_TEXT_SIZE =
            new IntegerSetting("feed_author_text_size", 0); // shortcut: Hushfeed clamps this to 0..48 (withRange); czyeru's IntegerSetting can't
    /** Native description and creator name, independently of spoken subtitles. Zero keeps TikTok's size. */
    public static final IntegerSetting FEED_DESCRIPTION_TEXT_SIZE =
            new IntegerSetting("feed_description_text_size", 0); // shortcut: Hushfeed clamps this to 0..48 (withRange); czyeru's IntegerSetting can't
    public static final BooleanSetting NETWORK_PROXY = new BooleanSetting("network_proxy", FALSE, true);
    public static final StringSetting NETWORK_PROXY_HOST = new StringSetting(
            "network_proxy_host", "", true, Setting.parent(NETWORK_PROXY));
    public static final StringSetting NETWORK_PROXY_PASSWORD = new StringSetting(
            "network_proxy_password", "", true, false, null, Setting.parent(NETWORK_PROXY));
    public static final StringSetting NETWORK_PROXY_PORT = new StringSetting(
            "network_proxy_port", "", true, Setting.parent(NETWORK_PROXY));
    public static final StringSetting NETWORK_PROXY_TYPE = new StringSetting(
            "network_proxy_type", "http", true, Setting.parent(NETWORK_PROXY));
    public static final StringSetting NETWORK_PROXY_USER = new StringSetting(
            "network_proxy_user", "", true, false, null, Setting.parent(NETWORK_PROXY));
    public static final BooleanSetting STORE_IDENTITY = new BooleanSetting("store_identity", TRUE, true);
    public static final StringSetting STORE_IDENTITY_INSTALLER =
            new StringSetting("store_identity_installer", "com.android.vending", true);
    public static final BooleanSetting TAP_TO_REMOVE = new BooleanSetting("tap_to_remove", FALSE);
    /** TikTok's whole interface in percent of its own size (#477). 100 leaves it alone. */
    public static final IntegerSetting UI_SCALE_PERCENT =
            new IntegerSetting("ui_scale_percent", 100, true); // shortcut: Hushfeed clamps this to 50..100 (withRange); czyeru's IntegerSetting can't

    // Ported from Hushfeed at b05529fe9.
    /** The band behind that same text: off, or one of the colors in FeedTextStyle. */
    public static final StringSetting FEED_TEXT_BACKDROP = new StringSetting("feed_text_backdrop", "off");
    /** The description, creator name and post date: off, or one of the colors in FeedTextStyle. */
    public static final StringSetting FEED_TEXT_COLOR = new StringSetting("feed_text_color", "off");

    // Ported from Hushfeed at b05529fe9.
    public static final BooleanSetting AUTO_ADVANCE = new BooleanSetting("auto_advance", FALSE, true);
    /**
     * Takes TikTok's own Auto scroll action out of the video panel (upstream #116). The patch
     * surfaces that action for accounts outside its rollout; a reader who only wants advance on
     * end has no use for it, and it read as a second, unexplained switch. It also takes the Auto
     * scroll switch tablets and unfolded foldables show beside the video, and it works with
     * Auto-advance off (#234).
     */
    public static final BooleanSetting AUTO_ADVANCE_HIDE_PANEL_ACTION = new BooleanSetting(
            "auto_advance_hide_panel_action", FALSE, true);
    public static final IntegerSetting AUTO_ADVANCE_LIMIT = new IntegerSetting(
            "auto_advance_limit", 0, false, Setting.parent(AUTO_ADVANCE)); // shortcut: Hushfeed clamps this to 0..1000 (withRange); czyeru's IntegerSetting can't
    /**
     * Answers yes to TikTok's search_auto_scroll flag. Search results get auto scroll from that
     * flag rather than the For You one, and their feed runs the same component Auto-advance starts.
     */
    public static final BooleanSetting AUTO_ADVANCE_SEARCH = new BooleanSetting(
            "auto_advance_search", FALSE, true, Setting.parent(AUTO_ADVANCE));
    /** Keep playing in the background (#52). TikTok reads its gate once a process, so a restart applies it. */
    public static final BooleanSetting BACKGROUND_PLAY = new BooleanSetting("background_play", FALSE, true);
    /**
     * TikTok's own long-press row for background play, which turns it on for one video (#302). It
     * sets the same gate, so a restart applies it too.
     */
    public static final BooleanSetting BACKGROUND_PLAY_MENU = new BooleanSetting(
            "background_play_menu", FALSE, true, Setting.parentNot(BACKGROUND_PLAY));
    /**
     * Replay in the background (#99): a video that ends while TikTok plays in the background
     * starts again instead of waiting on the notification's Play. Read at each end, so no restart.
     */
    public static final BooleanSetting BACKGROUND_REPLAY = new BooleanSetting(
            "background_replay", FALSE, false, Setting.parent(BACKGROUND_PLAY));
    /** Keeps the full-screen viewer on a video when it ends; the Stay on the video in full screen patch. */
    public static final BooleanSetting FULL_SCREEN_HOLD = new BooleanSetting("full_screen_hold", FALSE, true);
    /** Brings the videos after this one along into the full screen viewer. */
    public static final BooleanSetting FULL_SCREEN_NEXT_VIDEOS = new BooleanSetting("full_screen_next_videos", FALSE);
    /** The heaviest video to play, in Mb/s, or "off" (#454). */
    public static final StringSetting PLAYBACK_BITRATE_LIMIT = new StringSetting("playback_bitrate_limit", "off");
    public static final StringSetting PLAYBACK_QUALITY = new StringSetting("playback_quality", "auto");
    public static final StringSetting PLAYBACK_QUALITY_METERED = new StringSetting("playback_quality_metered", "off");
    /** Replays a story instead of moving on when it ends; the Story controls patch. */
    public static final BooleanSetting STORY_LOOP = new BooleanSetting("story_loop", FALSE, true);
    /** Keeps a photo story on screen until you tap or swipe; the Story controls patch. */
    public static final BooleanSetting STORY_PHOTO_HOLD = new BooleanSetting("story_photo_hold", FALSE, true);

    // Ported from Hushfeed at b05529fe9.
    /**
     * Puts a Record button in LIVE rooms (#37); the LIVE controls patch. A recording starts when the
     * button is tapped and ends at Stop or when the room is left. Read as a room resumes and on the
     * chip's once-a-second check, so no restart.
     */
    public static final BooleanSetting RECORD_LIVE = new BooleanSetting("record_live", FALSE);
    /**
     * Starts a stream recording once per visit to a visible LIVE room. Off by default; never
     * requests screen capture automatically. Read by the LIVE room watcher, so no restart.
     */
    public static final BooleanSetting AUTO_RECORD_LIVE = new BooleanSetting(
            "auto_record_live", FALSE, false, Setting.parent(RECORD_LIVE));
    /**
     * Opens LIVE panels in TikTok's dark LIVE theme while TikTok is in dark mode (#159); the LIVE
     * controls patch. Read as each panel opens, so the next panel follows a change. The provider
     * answer alone only turned the panels' navigation bar dark on the S25, so each themed
     * dialog and sheet page also inflates through the dark overlay with force (LivePanelTheme).
     */
    public static final BooleanSetting DARK_LIVE_PANELS = new BooleanSetting("dark_live_panels", FALSE);
    public static final BooleanSetting GHOST_MODE = new BooleanSetting("ghost_mode", FALSE);
    public static final BooleanSetting GHOST_HIDE_LIVE_VIEWS =
            new BooleanSetting("ghost_hide_live_views", FALSE, false, Setting.parent(GHOST_MODE));
    public static final BooleanSetting GHOST_HIDE_ONLINE_STATUS =
            new BooleanSetting("ghost_hide_online_status", FALSE, false, Setting.parent(GHOST_MODE));
    public static final BooleanSetting GHOST_HIDE_PROFILE_VISITS =
            new BooleanSetting("ghost_hide_profile_visits", TRUE, false, Setting.parent(GHOST_MODE));
    public static final BooleanSetting GHOST_HIDE_STORY_VIEWS =
            new BooleanSetting("ghost_hide_story_views", TRUE, false, Setting.parent(GHOST_MODE));
    public static final BooleanSetting GHOST_HIDE_TYPING =
            new BooleanSetting("ghost_hide_typing", TRUE, false, Setting.parent(GHOST_MODE));
    public static final BooleanSetting GHOST_LIVE_DOUBLE_TAP =
            new BooleanSetting("ghost_live_double_tap", FALSE, false, Setting.parent(GHOST_HIDE_LIVE_VIEWS));
    public static final BooleanSetting GHOST_LOCAL_LIKES =
            new BooleanSetting("ghost_local_likes", FALSE, false, Setting.parent(GHOST_MODE));
    /**
     * Hides the AI Summary card on a LIVE preview in the feed; the LIVE controls patch. Read each
     * time the card would show, so no restart.
     */
    public static final BooleanSetting HIDE_LIVE_AI_SUMMARY = new BooleanSetting("hide_live_ai_summary", FALSE);
    public static final BooleanSetting HIDE_LIVE_CARD_BULLETIN_BOARD = new BooleanSetting("hide_live_card_bulletin_board", FALSE);
    /** Each switch takes one module off the LIVE profile card (#487), named for TikTok's module in LiveProfileCard. */
    public static final BooleanSetting HIDE_LIVE_CARD_EVENTS = new BooleanSetting("hide_live_card_events", FALSE);
    public static final BooleanSetting HIDE_LIVE_CARD_FEST_HONORS = new BooleanSetting("hide_live_card_fest_honors", FALSE);
    public static final BooleanSetting HIDE_LIVE_CARD_GIFT_GALLERY = new BooleanSetting("hide_live_card_gift_gallery", FALSE);
    public static final BooleanSetting HIDE_LIVE_CARD_GROUP_CHAT = new BooleanSetting("hide_live_card_group_chat", FALSE);
    public static final BooleanSetting HIDE_LIVE_CARD_PRODUCTS = new BooleanSetting("hide_live_card_products", FALSE);
    public static final BooleanSetting HIDE_LIVE_CARD_SHOP = new BooleanSetting("hide_live_card_shop", FALSE);
    public static final BooleanSetting HIDE_LIVE_CARD_SHOP_RATING = new BooleanSetting("hide_live_card_shop_rating", FALSE);
    /**
     * Keeps a LIVE room's chat, the messages scrolling over the stream, out of sight (#525); the
     * LIVE controls patch. Read before each frame the chat would draw, so a change shows the next
     * time the room draws. See LiveChat.
     */
    public static final BooleanSetting HIDE_LIVE_CHAT = new BooleanSetting("hide_live_chat", FALSE);
    public static final BooleanSetting HIDE_LIVE_DOWNLOAD_SPEED = new BooleanSetting("hide_live_download_speed", FALSE);
    public static final BooleanSetting HIDE_LIVE_LATENCY = new BooleanSetting("hide_live_latency", FALSE);
    public static final BooleanSetting HIDE_LIVE_PING = new BooleanSetting("hide_live_ping", FALSE);
    /** Each switch takes one part off the room line (#534). Read every second, so no restart. */
    public static final BooleanSetting HIDE_LIVE_ROOM_ID = new BooleanSetting("hide_live_room_id", FALSE);
    /**
     * Hides the Service+ row under a LIVE preview in the feed; the LIVE controls patch. Read each
     * time the row would show, so no restart.
     */
    public static final BooleanSetting HIDE_LIVE_SERVICE_PLUS = new BooleanSetting("hide_live_service_plus", FALSE);
    /**
     * Carries clear screen from one LIVE room to the next one swiped to (#354); the LIVE controls
     * patch. TikTok keeps the state for the rest of the LIVE session only where its server turns
     * live_clear_screen_session_persistence on. Read as each room opens and as clear screen
     * changes, so the next room follows a change.
     */
    public static final BooleanSetting KEEP_LIVE_CLEAR_SCREEN = new BooleanSetting("keep_live_clear_screen", FALSE);
    /**
     * Adds Audio only to a LIVE room's Video quality list when the room's stream has its sound on
     * its own (#265); the LIVE controls patch. Read as the list opens and as the player switches,
     * so no restart. A pick lasts for that room only. See LiveAudioOnly.
     */
    public static final BooleanSetting LIVE_AUDIO_ONLY = new BooleanSetting("live_audio_only", FALSE);
    /**
     * Keeps Record and Auto tap off the video and offers them in the menu from holding the middle
     * of a LIVE (#359). Read as a room's buttons are drawn and as the menu opens, so no restart.
     */
    public static final BooleanSetting LIVE_BUTTONS_IN_MENU = new BooleanSetting("live_buttons_in_menu", FALSE);
    /** How big Hushfeed's buttons in a LIVE room are, in dp (#359). Read as a room's buttons are drawn. */
    public static final StringSetting LIVE_BUTTON_SIZE = new StringSetting("live_button_size", "48");
    /**
     * The LIVE profile card's background (#487): off, or one of the colors in LiveProfileCard; the
     * LIVE controls patch. Read as each card opens. A picked color takes the card over from Dark
     * LIVE panels.
     */
    public static final StringSetting LIVE_CARD_BACKGROUND = new StringSetting("live_card_background", "off");
    /** The text drawn on the LIVE profile card itself: off (automatic), or one of the colors in LiveProfileCard. */
    public static final StringSetting LIVE_CARD_TEXT = new StringSetting("live_card_text", "off");
    /**
     * A LIVE opened from the row at the top of Following is followed, on a swipe, by the row's
     * other LIVEs in the row's order (#511); the LIVE controls patch. Read as the room opens.
     */
    public static final BooleanSetting LIVE_FOLLOWING_ROW_ORDER = new BooleanSetting("live_following_row_order", FALSE);
    /**
     * Alerts you when your name comes up in a LIVE (#424); the LIVE controls patch. Read on each
     * message the room gets, so no restart.
     */
    public static final BooleanSetting LIVE_NAME_ALERTS = new BooleanSetting("live_name_alerts", FALSE);
    /**
     * More names for LIVE name alerts to listen for, separated by commas (#424). The handle and
     * TikTok name are always on the list. Read within seconds of a change, so no restart.
     */
    public static final StringSetting LIVE_NAME_ALERT_NAMES = new StringSetting("live_name_alert_names", "");
    /**
     * Which of a room's streams a LIVE recording takes (#203): "room" for the quality being
     * watched, "highest" or "lowest". Read as each recording starts, so no restart.
     */
    public static final StringSetting LIVE_RECORD_QUALITY = new StringSetting("live_record_quality", "room");
    /**
     * A small line in a LIVE room with the room's ID and your own connection to the stream as
     * TikTok's player measures it (#487); the LIVE controls patch. Read every second, so no restart.
     */
    public static final BooleanSetting LIVE_ROOM_INFO = new BooleanSetting("live_room_info", FALSE);
    /**
     * Whether the room line is shrunk to a dot (#534), flipped by a tap on the line or the dot and
     * kept from room to room. How one phone's screen was left, so it stays out of backups.
     */
    public static final BooleanSetting LIVE_ROOM_INFO_COLLAPSED =
            new BooleanSetting("live_room_info_collapsed", FALSE, false, false);
    /**
     * How long the LIVE has been running, on the same line (#494), counted from the room's own
     * start time; the LIVE controls patch. Read every second, so no restart.
     */
    public static final BooleanSetting LIVE_RUNNING_TIME = new BooleanSetting("live_running_time", FALSE);
    /**
     * Offers TikTok's quality picker in more LIVE rooms and carries the last pick to the next
     * room; the LIVE controls patch. Read when a room builds its menu and picks its starting
     * quality, so the next room follows a change.
     */
    public static final BooleanSetting OFFER_LIVE_QUALITY = new BooleanSetting("offer_live_quality", FALSE);
    /**
     * The quality every LIVE room starts at until a pick is made this run (#57): "last" keeps
     * the last pick, otherwise one of TikTok's keys ("origin", "uhd", "hd", "sd", "ld"). The LIVE
     * controls patch, under {@link #OFFER_LIVE_QUALITY}. Read as each room picks its starting
     * quality, so no restart.
     */
    public static final StringSetting LIVE_START_QUALITY = new StringSetting(
            "live_start_quality", "last", false, Setting.parent(OFFER_LIVE_QUALITY));
    /**
     * Offers clear screen in every LIVE room's menu (#57); the LIVE controls patch. Read as a
     * room builds its menu, so the next menu follows a change.
     */
    public static final BooleanSetting OFFER_LIVE_CLEAR_SCREEN = new BooleanSetting("offer_live_clear_screen", FALSE);
    /**
     * Gives every LIVE room TikTok's full screen button, which it attaches only in LIVE Studio
     * and screen share rooms (#57); the LIVE controls patch. TikTok still shows the button only
     * while the room's video is wide. Read as each room loads its widgets, so the next room
     * follows a change.
     */
    public static final BooleanSetting OFFER_LIVE_FULL_SCREEN = new BooleanSetting("offer_live_full_screen", FALSE);
    /**
     * Keeps the playing video going in a small window when the reader leaves TikTok; the
     * Picture-in-picture patch. Read as the reader leaves, so no restart.
     */
    public static final BooleanSetting PICTURE_IN_PICTURE = new BooleanSetting("picture_in_picture", FALSE);
    /** TikTok's key for that pick ("hd", "origin" and so on), saved from its picker. Never shown. */
    public static final StringSetting REMEMBERED_LIVE_QUALITY = new StringSetting("remembered_live_quality", "");
    /**
     * Keeps the last LIVE quality picked after TikTok closes, so the first rooms after a cold
     * start open at it when their stream has it (#57); the LIVE controls patch, under
     * {@link #OFFER_LIVE_QUALITY}. Read as each room picks its starting quality, so no restart.
     * A pick is saved from either of TikTok's pickers: the newer one's setter and the older
     * LiveDefinitionSelectionDialog's applied switch, which Share > Video quality opens in rooms
     * whose stream asks for a quality button. On by default (#353): it only shows once Offer LIVE
     * quality is on, and a pick that went back to Auto after a restart read as Offer not working.
     */
    public static final BooleanSetting REMEMBER_LIVE_QUALITY = new BooleanSetting(
            "remember_live_quality", TRUE, false, Setting.parent(OFFER_LIVE_QUALITY));
    /**
     * Shows a LIVE battle's scores whole past the server's high score cap ("1M+") in the battle
     * bar, the co-host windows and the high score notice (#495); the LIVE controls patch. Read
     * each time a score is written and as a battle takes its cap, so no restart.
     */
    public static final BooleanSetting SHOW_EXACT_BATTLE_SCORES = new BooleanSetting("show_exact_battle_scores", FALSE);
    /**
     * Shows a LIVE's exact viewer count in its room instead of TikTok's rounded one; the LIVE
     * controls patch. Read each time the count is drawn, so no restart.
     */
    public static final BooleanSetting SHOW_EXACT_LIVE_VIEWERS = new BooleanSetting("show_exact_live_viewers", FALSE);
    /**
     * Keeps a LIVE preview in the feed from counting down into the room; the LIVE controls patch.
     * Read each time a preview would start its countdown, so no restart.
     */
    public static final BooleanSetting STOP_LIVE_AUTO_ENTER = new BooleanSetting("stop_live_auto_enter", FALSE);

    // Ported from Hushfeed at b05529fe9.
    /**
     * Puts an Auto tap button in LIVE rooms (#335); the LIVE controls patch. Tapping it sends taps
     * to the stream until it is tapped again or the room is left. Read as a room resumes and on the
     * chip's once-a-second check, so no restart.
     */
    public static final BooleanSetting LIVE_AUTO_TAP = new BooleanSetting("live_auto_tap", FALSE);
    /**
     * How many taps a second Auto tap sends (#335), "2" to "8"; anything else reads as 4 and more
     * than 8 as 8. Read as tapping starts, so no restart.
     */
    public static final StringSetting LIVE_AUTO_TAP_RATE = new StringSetting("live_auto_tap_rate", "4");
    /**
     * Set when the phone's speech recognition left the LIVE's sound unread, which means it
     * listens to the microphone instead (#424). Listening stays off until the switch is turned
     * off and on again. Not a choice, so a backup leaves it out.
     */
    public static final BooleanSetting LIVE_LISTEN_SOUND_IGNORED =
            new BooleanSetting("live_listen_sound_ignored", FALSE, false, false);
    /**
     * LIVE name alerts also listen to the room's sound through the phone's speech recognition
     * (#424). Starts with the next room, so no restart.
     */
    public static final BooleanSetting LIVE_NAME_ALERTS_LISTEN =
            new BooleanSetting("live_name_alerts_listen", FALSE, false, Setting.parent(LIVE_NAME_ALERTS));
    /**
     * What a LIVE recording is made from (#37): "stream" saves the room's own video, "screen" records
     * the phone's screen. Read as each recording starts, so no restart.
     */
    public static final StringSetting LIVE_RECORD_SOURCE = new StringSetting("live_record_source", "stream");

    // Ported from Hushfeed at b05529fe9.
    public static final BooleanSetting BIO_MENTION_LINKS = new BooleanSetting("bio_mention_links", TRUE);
    public static final BooleanSetting BIO_SOCIAL_LINKS = new BooleanSetting("bio_social_links", FALSE);

    // Ported from Hushfeed at b05529fe9.
    /**
     * The level the caption frame alone is drawn at: the creator's name, the date, the caption and
     * the music line (#462). 100 leaves the frame to FADE_CONTROLS_OPACITY, lower wins over it, and
     * 0 takes the frame out of sight the way a fade of 0 does.
     */
    public static final IntegerSetting FADE_CAPTION_OPACITY =
            new IntegerSetting("fade_caption_opacity", 100); // shortcut: Hushfeed clamps this to 0..100 (withRange); czyeru's IntegerSetting can't
    /**
     * How see-through the controls over the video are drawn, as a percentage: 100 leaves them as
     * TikTok draws them, lower fades the rail, caption, music row and tabs while they keep taking
     * taps, and 0 hides the rail and caption the way Clear display does (#84). In Clear display a
     * level between keeps the rail and caption in sight at that level and lets taps through them
     * to the video (VideoOverlayHider, TapThroughControls), unless FADE_IN_CLEAR_DISPLAY is off.
     */
    public static final IntegerSetting FADE_CONTROLS_OPACITY =
            new IntegerSetting("fade_controls_opacity", 100); // shortcut: Hushfeed clamps this to 0..100 (withRange); czyeru's IntegerSetting can't
    /**
     * Whether a fade between 0 and 100 keeps the controls in sight in Clear display (#84). Off,
     * Clear display takes them away as it does at 100, and the fade only reaches them outside it,
     * for those who want the fade on the feed and Clear display still clear.
     */
    public static final BooleanSetting FADE_IN_CLEAR_DISPLAY = new BooleanSetting("fade_in_clear_display", TRUE);
    public static final BooleanSetting FILTER_LOCATION_VIDEOS = new BooleanSetting("filter_location_videos", FALSE, true);
    /**
     * With See-through bottom bar, draws the tabs on a rounded see-through pill inset from the
     * bar's sides and bottom instead of nothing (#124). Only the bar's background changes, so the
     * tabs keep their places. Read on each layout.
     */
    public static final BooleanSetting FLOATING_BOTTOM_BAR = new BooleanSetting(
            "floating_bottom_bar", FALSE, false, Setting.parent(SEE_THROUGH_BOTTOM_BAR));
    /**
     * Draws TikTok's comment sheet, its TUX sheets (the share sheet, a video's long-press menu and
     * the rest), the profile's side menu and Hushfeed's own dialogs as glass (#549): a see-through
     * tint of each one's own color at Glass opacity, Pill corners' radius and the bar's thin rim,
     * with what's behind blurred on Android 12 and up (GlassSheets). Read as each sheet lays out.
     */
    public static final BooleanSetting GLASS_SHEETS = new BooleanSetting("glass_sheets", FALSE);
    /**
     * With Floating bottom bar, the corners of the pill and the lens: "standard" (12dp and 8dp),
     * "rounder" (20dp and 14dp) or "round" (half circle ends). Glass sheets and menus round at
     * 12dp, 20dp and 28dp. Read on each draw.
     */
    public static final StringSetting GLASS_CORNERS = new StringSetting(
            "glass_corners", "round", false, Setting.parentsAny(FLOATING_BOTTOM_BAR, GLASS_SHEETS));
    /**
     * With Floating bottom bar, draws the pill as glass: a lighter tint, a frost and a sheen that
     * brighten toward the top, and a rim that catches the light along the top edge (#218). Same
     * place and size as the plain pill. Read on each layout.
     */
    public static final BooleanSetting LIQUID_GLASS_BOTTOM_BAR = new BooleanSetting(
            "liquid_glass_bottom_bar", FALSE, false, Setting.parent(FLOATING_BOTTOM_BAR));
    /**
     * With Liquid glass look, how solid the glass's tint is: "clear", "light", "standard" or
     * "frosted", which scale the tint by a half, three quarters, one and 1.35. Glass sheets and
     * menus follow it too. Read on each draw.
     */
    public static final StringSetting GLASS_OPACITY = new StringSetting(
            "glass_opacity", "standard", false, Setting.parentsAny(LIQUID_GLASS_BOTTOM_BAR, GLASS_SHEETS));
    /**
     * Draws a smaller piece of glass behind the selected tab that slides to the next tab picked
     * (#231), over any of the bar's looks: the glass pill, the plain pill, the clear bar or
     * TikTok's own bar (#416). Part of the bar's background, so the tabs and their taps don't
     * move. Read on each layout.
     */
    public static final BooleanSetting GLASS_TAB_LENS = new BooleanSetting("glass_tab_lens", FALSE);
    /**
     * With Liquid glass look on Android 12 and newer, blurs the strip of video behind the glass
     * pill instead of drawing a frost over it (#231). The strip is read back from the player's
     * surface a few times a second while the pill is on screen. Without a surface to read, the
     * plain glass stays. Read on each layout.
     */
    public static final BooleanSetting GLASS_VIDEO_BLUR = new BooleanSetting(
            "glass_video_blur", FALSE, false, Setting.parent(LIQUID_GLASS_BOTTOM_BAR));
    /** The progress bar, close button and pause/speed pill TikTok draws while Clear display is on (#97). */
    public static final BooleanSetting HIDE_CLEAR_DISPLAY_CONTROLS = new BooleanSetting("hide_clear_display_controls", FALSE);
    public static final BooleanSetting HIDE_CREATION_TAGS = new BooleanSetting("hide_creation_tags", FALSE);
    /** The Add comment bar under a video opened from a profile, a hashtag or a sound, and the strip kept for it (#50). */
    public static final BooleanSetting HIDE_DETAIL_COMMENT_BAR = new BooleanSetting("hide_detail_comment_bar", FALSE);
    public static final BooleanSetting HIDE_FEED_ACTION_BAR = new BooleanSetting("hide_feed_action_bar", FALSE);
    public static final BooleanSetting HIDE_FEED_CAPTION = new BooleanSetting("hide_feed_caption", FALSE);
    public static final BooleanSetting HIDE_FEED_MUSIC = new BooleanSetting("hide_feed_music", FALSE);
    public static final BooleanSetting HIDE_FEED_REPORT_BUTTON = new BooleanSetting("hide_feed_report_button", FALSE);
    public static final BooleanSetting HIDE_FEED_SURVEYS = new BooleanSetting("hide_feed_surveys", FALSE);
    /** The All button at the end of the Following tab's story row, which opens the following list (#308). */
    public static final BooleanSetting HIDE_FOLLOWING_ALL_BUTTON = new BooleanSetting("hide_following_all_button", FALSE, true);
    /** The LIVE and stories row across the top of the Following tab and its count pill (#262). */
    public static final BooleanSetting HIDE_FOLLOWING_LIVE_ROW = new BooleanSetting("hide_following_live_row", FALSE);
    /** The Footnotes banner TikTok lays over a video that carries a note. */
    public static final BooleanSetting HIDE_FOOTNOTES = new BooleanSetting("hide_footnotes", FALSE);
    public static final BooleanSetting HIDE_FULLSCREEN_BUTTON = new BooleanSetting("hide_fullscreen_button", FALSE, true);
    public static final BooleanSetting HIDE_LIVE_BUBBLE = new BooleanSetting("hide_live_bubble", FALSE);
    public static final BooleanSetting HIDE_LIVE_ENTRANCE = new BooleanSetting("hide_live_entrance", FALSE, true);
    public static final BooleanSetting HIDE_LIVE_RING = new BooleanSetting("hide_live_ring", FALSE);
    public static final BooleanSetting HIDE_LOCATION_LABELS = new BooleanSetting("hide_location_labels", FALSE, true);
    /** The people you may know tag beside a creator's name on a video (#462). */
    public static final BooleanSetting HIDE_MAY_KNOW_TAG = new BooleanSetting("hide_may_know_tag", FALSE);
    /** The search box at the top of an opened video, with the feed's search button (#158). Read on each layout. */
    public static final BooleanSetting HIDE_OPENED_VIDEO_SEARCH = new BooleanSetting(
            "hide_opened_video_search", FALSE, false, Setting.parent(HIDE_FEED_SEARCH_BUTTON));
    /** The Back button beside that box, with it (#251). Read on each layout. */
    public static final BooleanSetting HIDE_OPENED_VIDEO_BACK = new BooleanSetting(
            "hide_opened_video_back", FALSE, false, Setting.parent(HIDE_OPENED_VIDEO_SEARCH));
    /** The play icon TikTok fades in over a video a tap has paused; the tap still pauses (#489). */
    public static final BooleanSetting HIDE_PAUSE_ICON = new BooleanSetting("hide_pause_icon", FALSE);
    public static final BooleanSetting HIDE_RAIL_COMMENTS = new BooleanSetting("hide_rail_comments", FALSE);
    public static final BooleanSetting HIDE_RAIL_COUNTS = new BooleanSetting("hide_rail_counts", FALSE);
    public static final BooleanSetting HIDE_RAIL_FAVOURITE = new BooleanSetting("hide_rail_favourite", FALSE);
    public static final BooleanSetting HIDE_RAIL_FOLLOW = new BooleanSetting("hide_rail_follow", FALSE);
    public static final BooleanSetting HIDE_RAIL_LIKE = new BooleanSetting("hide_rail_like", FALSE);
    public static final BooleanSetting HIDE_RAIL_MUSIC = new BooleanSetting("hide_rail_music", FALSE);
    public static final BooleanSetting HIDE_RAIL_SHARE = new BooleanSetting("hide_rail_share", FALSE);
    /** The chip above the progress bar saying someone you follow reposted the video (#319). */
    public static final BooleanSetting HIDE_REPOST_CHIP = new BooleanSetting("hide_repost_chip", FALSE, true);
    public static final BooleanSetting HIDE_STORY_RINGS = new BooleanSetting("hide_story_rings", FALSE);
    public static final BooleanSetting HIDE_RINGS_COMMENTS = new BooleanSetting("hide_rings_comments", TRUE,
            Setting.parentsAny(HIDE_STORY_RINGS, HIDE_LIVE_RING));
    public static final BooleanSetting HIDE_RINGS_FEED = new BooleanSetting("hide_rings_feed", TRUE,
            Setting.parentsAny(HIDE_STORY_RINGS, HIDE_LIVE_RING));
    public static final BooleanSetting HIDE_RINGS_PROFILES = new BooleanSetting("hide_rings_profiles", TRUE,
            Setting.parentsAny(HIDE_STORY_RINGS, HIDE_LIVE_RING));
    public static final BooleanSetting HIDE_STATUS_BAR = new BooleanSetting("hide_status_bar", FALSE);
    /** The Create circle at the start of the Following and Inbox story rows, while the viewer has no Story up (#309). */
    public static final BooleanSetting HIDE_STORY_CREATE = new BooleanSetting("hide_story_create", FALSE, true);
    public static final BooleanSetting HIDE_VISUAL_SEARCH = new BooleanSetting("hide_visual_search", FALSE);
    public static final BooleanSetting HIDE_WIND_DOWN_SCREENS = new BooleanSetting("hide_wind_down_screens", FALSE);
    public static final BooleanSetting IMPORTED_EMOJI_FONT = new BooleanSetting("imported_emoji_font", FALSE, true);
    public static final BooleanSetting IMPORTED_FONT = new BooleanSetting("imported_font", FALSE, true);
    /**
     * A small eye button at the top left of the main feed that draws the controls the fade covers,
     * the tabs included, at 0 while they keep taking taps, and brings them back on the next tap
     * (#374, InvisibleControls). The main feed only, out of Clear display, not under Pause.
     */
    public static final BooleanSetting INVISIBLE_CONTROLS_BUTTON = new BooleanSetting("invisible_controls_button", FALSE);
    /** Leaves the caption's frame (the name, the caption and the music line) in sight while they're invisible. */
    public static final BooleanSetting INVISIBLE_CONTROLS_KEEP_CAPTION = new BooleanSetting(
            "invisible_controls_keep_caption", FALSE, false, Setting.parent(INVISIBLE_CONTROLS_BUTTON));
    /** Leaves TikTok's Clear display progress bar and its loading line out of that hiding (#237). */
    public static final BooleanSetting KEEP_CLEAR_DISPLAY_SEEK_BAR = new BooleanSetting(
            "keep_clear_display_seek_bar", FALSE, false, Setting.parent(HIDE_CLEAR_DISPLAY_CONTROLS));
    /**
     * Sends TikTok to the background when TikTok's own daily screen-time reminder comes up,
     * instead of leaving the reminder there to be dismissed. Off by default, read at show
     * time, and it needs a daily limit set under TikTok's own Time and well-being settings
     * to have anything to react to.
     */
    public static final BooleanSetting LEAVE_ON_REST_REMINDER = new BooleanSetting(
            "leave_on_rest_reminder", FALSE);
    public static final BooleanSetting OPEN_STORY_OVER_LIVE = new BooleanSetting("open_story_over_live", FALSE);
    /**
     * With See-through bottom bar, lets a page that stops at the bar's top (Home's Community grid,
     * another tab's list) run on under the bar, its last row padded clear of the tabs (#436).
     * PageUnderBar does it on each layout and puts it back when this goes off. Off by default: it
     * moves TikTok's own pages, not just the feed's, so it's asked for.
     */
    public static final BooleanSetting PAGES_UNDER_BOTTOM_BAR = new BooleanSetting(
            "pages_under_bottom_bar", FALSE, false, Setting.parent(SEE_THROUGH_BOTTOM_BAR));
    public static final StringSetting POPUP_LABEL_PICKS = new StringSetting("popup_label_picks", "");
    /**
     * Lets the main feed's video draw up under the status bar, with the clock over it (#145).
     * VideoOverlayHider collapses the spacer TikTok keeps above each video for the bar and
     * SeeThroughStatusBar clears the bar's color while the feed is in front; both go back when
     * this goes off or Hushfeed is paused. Read on each layout.
     */
    public static final BooleanSetting SEE_THROUGH_STATUS_BAR = new BooleanSetting("see_through_status_bar", FALSE);
    /**
     * Whether the music disc turns (#68, MusicDiscSpin). TikTok reads the two settings behind it
     * once per launch, so both take a restart (Spin also lifts the holds past them, which are asked
     * on every video). Holding it still is declared first because Spin names it as the switch that
     * overrides it.
     */
    public static final BooleanSetting STOP_MUSIC_DISC_SPIN = new BooleanSetting("stop_music_disc_spin", FALSE, true);
    public static final BooleanSetting SPIN_MUSIC_DISC = new BooleanSetting("spin_music_disc", FALSE, true,
            Setting.parentNot(STOP_MUSIC_DISC_SPIN));
    /** A dark fade behind the clock while See-through status bar shows the video under it (#407). */
    public static final BooleanSetting STATUS_BAR_SHADE = new BooleanSetting("status_bar_shade", FALSE, false,
            Setting.parent(SEE_THROUGH_STATUS_BAR));
    public static final BooleanSetting SYSTEM_EMOJI = new BooleanSetting("system_emoji", FALSE, true);
    public static final BooleanSetting SYSTEM_FONT = new BooleanSetting("system_font", FALSE, true);
    public static final StringSetting TOUCH_TARGET_SCALE = new StringSetting("touch_target_scale", "1");

    // Ported from Hushfeed at b05529fe9.
    /**
     * Burn-in guard for OLED screens (BurnInGuard): "dim" draws the controls the fade covers at a
     * quarter after a few seconds without a touch, "dim_shift" also moves the window's content a
     * couple of dp every two minutes. Over the feed and an opened video only.
     */
    public static final StringSetting BURN_IN_GUARD = new StringSetting("burn_in_guard", "off");
    /** The level, in percent, Burn-in guard dims the controls to (#501). */
    public static final IntegerSetting BURN_IN_GUARD_LEVEL = new IntegerSetting("burn_in_guard_level", 25); // shortcut: Hushfeed clamps this to 0..90 (withRange); czyeru's IntegerSetting can't
    /**
     * With Floating bottom bar, how tall the pill is: "standard" fills the bar but for a hairline
     * under it and stands 4dp above its top, "compact" is 2dp slimmer on each side. The bar keeps
     * its size, so the tabs keep their taps. Read on each draw.
     */
    public static final StringSetting GLASS_BAR_HEIGHT = new StringSetting(
            "glass_bar_height", "standard", false, Setting.parent(FLOATING_BOTTOM_BAR));
    /** With Glass lens on the current tab, a tick each time the lens passes a tab. Read on each draw. */
    public static final BooleanSetting GLASS_HAPTICS = new BooleanSetting(
            "glass_haptics", FALSE, false, Setting.parent(GLASS_TAB_LENS));
    /** The tick Glass haptics plays: "short", "system", "soft" or "full" (GlassBarHaptics). */
    public static final StringSetting GLASS_HAPTIC_STYLE = new StringSetting(
            "glass_haptic_style", "system", false, Setting.parent(GLASS_HAPTICS));
    /**
     * With Glass lens on the current tab, a finger held on the pill brings the lens to it and
     * swells it, bends the blurred video under it harder and splits its light at the rim, grows
     * the tab under it and bends the tabs at its rim on Android 13 and up, and letting go wobbles
     * it all back (#440, GlassTabSlide watches the touch). Read on each touch and draw.
     */
    public static final BooleanSetting GLASS_LIQUID_HOLD = new BooleanSetting(
            "glass_liquid_hold", FALSE, false, Setting.parent(GLASS_TAB_LENS));
    /**
     * The Stories pill under the Following tab drawn as glass, with the video behind it blurred
     * on Android 12 and newer, in place of TikTok's flat gray (#409). Read on each layout.
     */
    public static final BooleanSetting GLASS_STORIES_PILL = new BooleanSetting("glass_stories_pill", FALSE);
    /**
     * With Glass lens on the current tab, a finger slid along the pill carries the lens, and
     * lifting it opens the tab it ended on (GlassTabSlide). Read on each touch.
     */
    public static final BooleanSetting GLASS_TAB_SLIDE = new BooleanSetting(
            "glass_tab_slide", FALSE, false, Setting.parent(GLASS_TAB_LENS));
    /** LIVE rooms are an activity of their own, which Hide the status bar never reached (#38). */
    public static final BooleanSetting HIDE_STATUS_BAR_IN_LIVE = new BooleanSetting("hide_status_bar_in_live", FALSE);
    /**
     * Whether that button has the controls invisible right now. It's where the reader left it, like
     * the feed's mute, so a backup doesn't carry it; it lasts across videos and restarts.
     */
    public static final BooleanSetting INVISIBLE_CONTROLS_ON = new BooleanSetting("invisible_controls_on", FALSE, false, false);
    /** Only the black strip TikTok keeps for the bar goes; the bar stays over the stream (#137). */
    public static final BooleanSetting LIVE_UNDER_STATUS_BAR = new BooleanSetting("live_under_status_bar", FALSE);
    public static final StringSetting POPUP_LABEL_CATALOG = new StringSetting("popup_label_catalog", "");
    /**
     * A vertical drag along the left edge of a feed video changes the window's brightness and along
     * the right edge the music volume. Off by default; a drag starting anywhere else is untouched.
     */
    public static final BooleanSetting SWIPE_LEVELS = new BooleanSetting("swipe_levels", FALSE);
    /**
     * What a drag along each edge strip changes: "brightness", "volume" or "speed" (the playing
     * video's speed, which needs the Playback speed patch). The left strip starts on brightness and
     * the right on volume, which is what the switch did before the strips could be chosen.
     */
    public static final StringSetting SWIPE_LEVELS_LEFT =
            new StringSetting("swipe_levels_left", "brightness", false, Setting.parent(SWIPE_LEVELS));
    public static final StringSetting SWIPE_LEVELS_RIGHT =
            new StringSetting("swipe_levels_right", "volume", false, Setting.parent(SWIPE_LEVELS));
    /** How wide each edge strip is, as a percent of the screen width. */
    public static final IntegerSetting SWIPE_LEVELS_STRIP_PERCENT =
            new IntegerSetting("swipe_levels_strip_percent", 15, false, Setting.parent(SWIPE_LEVELS)); // shortcut: Hushfeed clamps this to 5..30 (withRange); czyeru's IntegerSetting can't

    // Ported from Hushfeed at b05529fe9.
    /**
     * With Blur the video behind the bar, how strongly it blurs: "light", "standard" or "strong",
     * the three strengths of HushGram's glass tab bar. Read on each draw.
     */
    public static final StringSetting GLASS_BLUR_STRENGTH = new StringSetting(
            "glass_blur_strength", "standard", false, Setting.parent(GLASS_VIDEO_BLUR));
    /**
     * With Blur the video behind the bar on Android 13 and newer, bends the blurred video along
     * the pill's rim the way the edge of a glass lens would and lifts its colors a little (#231),
     * the look of KernelSU's liquid glass bar. A shader over the blurred strip, so nothing more is
     * read back from the video. Read on each draw.
     */
    public static final BooleanSetting GLASS_REFRACTION = new BooleanSetting(
            "glass_refraction", FALSE, false, Setting.parent(GLASS_VIDEO_BLUR));
    public static final BooleanSetting HIDE_INBOX_SUGGESTED_ACCOUNTS =
            new BooleanSetting("hide_inbox_suggested_accounts", FALSE, true);
    /** A profile's own Suggested accounts panel stays while Hide suggested accounts is on (#462). */
    public static final BooleanSetting KEEP_PROFILE_SUGGESTED_ACCOUNTS = new BooleanSetting(
            "keep_profile_suggested_accounts", FALSE, false, Setting.parent(HIDE_INBOX_SUGGESTED_ACCOUNTS));
    /** The time played and the video's length at the end of the progress bar (#90). */
    public static final BooleanSetting SEEKBAR_TIME = new BooleanSetting("seekbar_time", FALSE);

    // Ported from Hushfeed at b05529fe9.
    /**
     * Dispatches one message per selected chat a day at {@link #AUTO_STREAK_MINUTE},
     * so a streak with them keeps going on a day nobody opens the app. Off by default. See
     * AutoStreak.
     */
    public static final BooleanSetting AUTO_STREAK = new BooleanSetting("auto_streak", FALSE);
    /**
     * Sends at a different time each day, between {@link #AUTO_STREAK_MINUTE} and
     * {@link #AUTO_STREAK_LATEST_MINUTE} (#507). Off by default.
     */
    public static final BooleanSetting AUTO_STREAK_RANDOM = new BooleanSetting(
            "auto_streak_random", FALSE, false, Setting.parent(AUTO_STREAK));
    /**
     * The end of the random window, in minutes after midnight, on the same day as its start.
     * Its row names the switch to turn on the way the store region row does: Random time each
     * day while that's off, and Keep a streak going once it's on.
     */
    public static final IntegerSetting AUTO_STREAK_LATEST_MINUTE = new IntegerSetting(
            "auto_streak_latest_minute", 20 * 60, false,
            new Setting.Availability() {
                @Override public boolean isAvailable() {
                    return AUTO_STREAK.savedValue() && AUTO_STREAK_RANDOM.savedValue();
                }

                @Override public java.util.List<Setting<?>> getParentSettings() {
                    return java.util.Collections.singletonList(
                            AUTO_STREAK_RANDOM.savedValue() ? AUTO_STREAK : AUTO_STREAK_RANDOM);
                }
            }); // shortcut: Hushfeed clamps this to 0..1439 (withRange); czyeru's IntegerSetting can't
    public static final StringSetting AUTO_STREAK_MESSAGE = new StringSetting(
            "auto_streak_message", "🔥", false, Setting.parent(AUTO_STREAK));
    /** The time of day to send, in minutes after midnight. Noon leaves room for retries. */
    public static final IntegerSetting AUTO_STREAK_MINUTE = new IntegerSetting(
            "auto_streak_minute", 12 * 60, false, Setting.parent(AUTO_STREAK)); // shortcut: Hushfeed clamps this to 0..1439 (withRange); czyeru's IntegerSetting can't
    /** Handles or profile links, separated by commas or lines. */
    public static final StringSetting AUTO_STREAK_RECIPIENT =
            new StringSetting("auto_streak_recipient", "", false, Setting.parent(AUTO_STREAK));
    /**
     * Per-account recipient dispatch reservations and retries. Kept out
     * of backups: it describes one phone's sends, and a restore that carried it could stop
     * today's message on another phone or send a second one.
     */
    public static final StringSetting AUTO_STREAK_STATE =
            new StringSetting("auto_streak_state", "", false, false);
    /** Chat screen clutter. Each is off by default and read live when a chat opens. */
    public static final BooleanSetting HIDE_CHAT_CALL_BUTTONS =
            new BooleanSetting("hide_chat_call_buttons", FALSE);
    public static final BooleanSetting HIDE_FOLLOWER_NOTIFICATIONS =
            new BooleanSetting("hide_follower_notifications", FALSE);
    public static final BooleanSetting HIDE_INBOX_ACTIVITY = new BooleanSetting("hide_inbox_activity", FALSE);
    public static final BooleanSetting HIDE_INBOX_ACTIVITY_STATUS =
            new BooleanSetting("hide_inbox_activity_status", FALSE);
    public static final BooleanSetting HIDE_INBOX_ADD_PEOPLE = new BooleanSetting("hide_inbox_add_people", FALSE);
    public static final BooleanSetting HIDE_INBOX_ARCHIVE = new BooleanSetting("hide_inbox_archive", FALSE);
    public static final BooleanSetting HIDE_INBOX_BULLETIN_BOARDS =
            new BooleanSetting("hide_inbox_bulletin_boards", FALSE);
    public static final BooleanSetting HIDE_INBOX_CONVERSATIONS =
            new BooleanSetting("hide_inbox_conversations", FALSE);
    public static final StringSetting HIDE_INBOX_CUSTOM_TITLES =
            new StringSetting("hide_inbox_custom_titles", "");
    public static final BooleanSetting HIDE_INBOX_MESSAGE_REQUESTS =
            new BooleanSetting("hide_inbox_message_requests", FALSE);
    public static final BooleanSetting HIDE_INBOX_NEW_FOLLOWERS = new BooleanSetting("hide_inbox_new_followers", FALSE);
    /** The On this day memory at the front of the Inbox's stories tray (#358). */
    public static final BooleanSetting HIDE_INBOX_ON_THIS_DAY =
            new BooleanSetting("hide_inbox_on_this_day", FALSE);
    public static final BooleanSetting HIDE_INBOX_SEARCH = new BooleanSetting("hide_inbox_search", FALSE);
    public static final BooleanSetting HIDE_INBOX_SHOP = new BooleanSetting("hide_inbox_shop", FALSE);
    public static final BooleanSetting HIDE_INBOX_STORIES = new BooleanSetting("hide_inbox_stories", FALSE);
    /** LIVEs in the Inbox's stories tray from accounts the viewer doesn't follow (#449). */
    public static final BooleanSetting HIDE_INBOX_SUGGESTED_LIVES =
            new BooleanSetting("hide_inbox_suggested_lives", FALSE);
    /** Stories in the Inbox's tray from accounts the viewer doesn't follow (#462). */
    public static final BooleanSetting HIDE_INBOX_SUGGESTED_STORIES =
            new BooleanSetting("hide_inbox_suggested_stories", FALSE);
    public static final BooleanSetting HIDE_INBOX_TAKO = new BooleanSetting("hide_inbox_tako", FALSE);
    /** The Widget circle at the end of the Inbox's stories tray (#449). */
    public static final BooleanSetting HIDE_INBOX_WIDGET_GUIDE =
            new BooleanSetting("hide_inbox_widget_guide", FALSE);
    public static final BooleanSetting HIDE_MESSAGE_STREAKS =
            new BooleanSetting("hide_message_streaks", FALSE);
    /** Streak pop-ups, the in-app streak alert and the streak message TikTok drops into a chat. */
    public static final BooleanSetting HIDE_STREAK_POPUPS =
            new BooleanSetting("hide_streak_popups", FALSE);
    /**
     * #558: the kinds of notification kept out of the Inbox, as NoticeKinds keys separated by
     * commas. Read at each row bind and Activity page load. See InboxKinds.
     */
    public static final StringSetting INBOX_HIDDEN_KINDS = new StringSetting("inbox_hidden_kinds", "");
    public static final BooleanSetting INBOX_LOADED_SEARCH = new BooleanSetting("inbox_loaded_search", FALSE);
    /**
     * Keeps a chat you scrolled up in where it is when TikTok would move it to the newest message
     * on its own, like coming back from a video or sending a reply. Read on each change to the
     * chat's list. See KeepChatPlace.
     */
    public static final BooleanSetting KEEP_CHAT_PLACE =
            new BooleanSetting("keep_chat_place", FALSE);
    /**
     * Leaves a message in the chat when the other person unsends it. Messages you unsend
     * yourself are still removed. Off by default. See KeepUnsent.
     */
    public static final BooleanSetting KEEP_UNSENT_MESSAGES =
            new BooleanSetting("keep_unsent_messages", FALSE);
    public static final BooleanSetting LIMIT_BACKGROUND_TRAFFIC =
            new BooleanSetting("limit_background_traffic", FALSE, true);
    /** Adds "unsent" after the text of a message Keep unsent messages kept. On by default. See KeepUnsent. */
    public static final BooleanSetting MARK_KEPT_UNSENT_MESSAGES =
            new BooleanSetting("mark_kept_unsent_messages", TRUE);
    /**
     * Lifts the app's cap on pinned chats in the Inbox, 5 unless TikTok's server says otherwise.
     * TikTok reads the cap once per launch. See PinMoreChats.
     */
    public static final BooleanSetting PIN_MORE_CHATS =
            new BooleanSetting("pin_more_chats", FALSE, true);
    /**
     * TikTok's Main, Requests, Unread and Starred tabs above the chat list, which it otherwise
     * gives only creator and business accounts. Read when the Inbox is built. See InboxFilterTabs.
     */
    public static final BooleanSetting SHOW_INBOX_FILTERS =
            new BooleanSetting("show_inbox_filters", FALSE, true);
    /** The time under each message in a chat, read at each row bind. See MessageTimes. */
    public static final BooleanSetting SHOW_MESSAGE_TIMES =
            new BooleanSetting("show_message_times", FALSE);
    /** A message's double tap and sideways swipe in a chat, read at each gesture. */
    public static final BooleanSetting TURN_OFF_CHAT_DOUBLE_TAP =
            new BooleanSetting("turn_off_chat_double_tap", FALSE);
    public static final BooleanSetting TURN_OFF_CHAT_SWIPE_REPLY =
            new BooleanSetting("turn_off_chat_swipe_reply", FALSE);
    /**
     * Notification controls' push switch: no push setup at launch, nothing in the drawer but
     * ongoing notifications, and no wake locks but the kept ones. Push setup is a startup task,
     * so a change waits for the next launch. See PushShutoff.
     */
    public static final BooleanSetting TURN_OFF_PUSH_NOTIFICATIONS =
            new BooleanSetting("turn_off_push_notifications", FALSE, true);

    // Ported from Hushfeed at b05529fe9.
    /** The banner at the top of the Inbox that invites you to start a group chat. */
    public static final BooleanSetting HIDE_INBOX_GROUP_CHAT_BANNER =
            new BooleanSetting("hide_inbox_group_chat_banner", FALSE);

    // Ported from Hushfeed at b05529fe9.
    public static final BooleanSetting HIDE_CHAT_STICKER_BANNER =
            new BooleanSetting("hide_chat_sticker_banner", FALSE);

    // Ported from Hushfeed at b05529fe9.
    public static final BooleanSetting HIDE_OWN_PROFILE_RESTRICTION_NOTICE = new BooleanSetting("hide_own_profile_restriction_notice", FALSE, true);
    public static final BooleanSetting LOCAL_OTHER_PROFILES = new BooleanSetting("local_other_profiles", FALSE);
    public static final StringSetting LOCAL_OTHER_PROFILE_VALUES =
            new StringSetting("local_other_profile_values", "", false, false);
    public static final BooleanSetting LOCAL_PROFILE_COUNTS = new BooleanSetting("local_profile_counts", FALSE, true);
    public static final StringSetting LOCAL_PROFILE_COUNT_VALUES =
            new StringSetting("local_profile_count_values", "", true, false);
    public static final BooleanSetting LOCAL_PROFILE_VERIFIED_BADGE = new BooleanSetting("local_profile_verified_badge", FALSE, true);
    public static final BooleanSetting PROFILE_BACKGROUND = new BooleanSetting("profile_background", FALSE, true);
    public static final BooleanSetting SHOW_FOLLOW_STATUS = new BooleanSetting("show_follow_status", TRUE);
    public static final BooleanSetting SHOW_JOIN_DATE = new BooleanSetting("show_join_date", FALSE);
    public static final BooleanSetting SHOW_PROFILE_CHANGES = new BooleanSetting("show_profile_changes", FALSE);
    public static final BooleanSetting SHOW_PROFILE_VIDEO_COUNT = new BooleanSetting("show_profile_video_count", FALSE);
    public static final BooleanSetting YELLOW_PRIVATE_LISTS = new BooleanSetting("yellow_private_lists", FALSE);
}
