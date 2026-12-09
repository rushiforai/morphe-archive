/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
package app.zaxor.extension.threads.settings;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;

import app.zaxor.extension.threads.shared.settings.BaseSettings;
import app.zaxor.extension.threads.shared.settings.BooleanSetting;

/**
 * Runtime switches for all Threads X0R patches. Every switch respects Master Pause and Safe Mode.
 */
@SuppressWarnings("unused")
public class Settings extends BaseSettings {
    // Core Feed & Ads
    public static final BooleanSetting HIDE_ADS = new BooleanSetting("hushthreads_hide_ads", TRUE);
    public static final BooleanSetting HIDE_SUGGESTED_USERS = new BooleanSetting("hushthreads_hide_suggested_users", TRUE);
    public static final BooleanSetting HIDE_SEARCH_SUGGESTIONS = new BooleanSetting("hushthreads_hide_search_suggestions", TRUE);
    public static final BooleanSetting HIDE_SUGGESTED_THREADS = new BooleanSetting("hushthreads_hide_suggested_threads", TRUE);
    public static final BooleanSetting HIDE_INTEREST_PROMPTS = new BooleanSetting("hushthreads_hide_interest_prompts", TRUE);
    public static final BooleanSetting BLOCK_RETURN_REFRESH = new BooleanSetting("hushthreads_block_return_refresh", FALSE);
    public static final BooleanSetting RETURN_REFRESH_NO_LIMIT = new BooleanSetting("hushthreads_return_refresh_no_limit", FALSE);
    public static final BooleanSetting DISABLE_VIDEO_AUTOPLAY = new BooleanSetting("hushthreads_disable_video_autoplay", FALSE);
    public static final BooleanSetting MAX_IMAGE_QUALITY = new BooleanSetting("hushthreads_max_image_quality", FALSE);
    public static final BooleanSetting DISABLE_SWIPE_TO_SEARCH = new BooleanSetting("hushthreads_disable_swipe_to_search", FALSE, true);

    // Core Privacy & Links
    public static final BooleanSetting SANITIZE_SHARING_LINKS = new BooleanSetting("hushthreads_sanitize_sharing_links", TRUE);
    public static final BooleanSetting OPEN_LINKS_EXTERNALLY = new BooleanSetting("hushthreads_open_links_externally", TRUE);
    public static final BooleanSetting DISABLE_ANALYTICS = new BooleanSetting("hushthreads_disable_analytics", TRUE);
    public static final BooleanSetting DISABLE_SCREENSHOT_DETECTION = new BooleanSetting("hushthreads_disable_screenshot_detection", FALSE);
    public static final BooleanSetting SPOOF_SIM_REGION = new BooleanSetting("hushthreads_spoof_sim_region", FALSE, true);

    // Core Appearance & Interface
    public static final BooleanSetting PURE_BLACK = new BooleanSetting("hushthreads_pure_black", FALSE, true);
    public static final BooleanSetting HEADER_LOGO = new BooleanSetting("hushthreads_header_logo", FALSE, true);
    public static final BooleanSetting CUSTOM_FONT = new BooleanSetting("hushthreads_custom_font", FALSE, true);
    public static final BooleanSetting HIDE_INSTAGRAM_BUTTON = new BooleanSetting("hushthreads_hide_instagram_button", FALSE, true);
    public static final BooleanSetting HIDE_CREATE_GROUP_BUTTON = new BooleanSetting("hushthreads_hide_create_group_button", FALSE);
    public static final BooleanSetting HIDE_ACTIVITY_BADGE = new BooleanSetting("hushthreads_hide_activity_badge", FALSE, true);
    public static final BooleanSetting FLOATING_TAB_BAR = new BooleanSetting("hushthreads_floating_tab_bar", FALSE, true);
    public static final BooleanSetting HIDE_GHOST_POST_BUBBLES = new BooleanSetting("hushthreads_hide_ghost_post_bubbles", FALSE, true);
    public static final BooleanSetting FULL_SIZE_PROFILE_PICTURES = new BooleanSetting("hushthreads_full_size_profile_pictures", FALSE);

    // Core Downloads & Posts
    public static final BooleanSetting SAVE_MEDIA = new BooleanSetting("hushthreads_save_media", TRUE);
    public static final BooleanSetting DOWNLOAD_COMPATIBLE = new BooleanSetting("hushthreads_download_compatible", FALSE);
    public static final BooleanSetting HIDE_LIKE_BUTTON = new BooleanSetting("hushthreads_hide_like_button", FALSE, true);
    public static final BooleanSetting HIDE_REPLY_BUTTON = new BooleanSetting("hushthreads_hide_reply_button", FALSE, true);
    public static final BooleanSetting HIDE_REPOST_BUTTON = new BooleanSetting("hushthreads_hide_repost_button", FALSE, true);
    public static final BooleanSetting HIDE_SHARE_BUTTON = new BooleanSetting("hushthreads_hide_share_button", FALSE, true);
    public static final BooleanSetting HIDE_SAVE_BUTTON = new BooleanSetting("hushthreads_hide_save_button", FALSE, true);
    public static final BooleanSetting COPY_TEXT = new BooleanSetting("hushthreads_copy_text", TRUE);
    public static final BooleanSetting EXACT_POST_TIMES = new BooleanSetting("hushthreads_exact_post_times", FALSE);
    public static final BooleanSetting CHECK_FOR_RELEASES = new BooleanSetting("hushthreads_check_releases", FALSE);
    public static final BooleanSetting FILTER_COMMENTS = new BooleanSetting("hushthreads_filter_comments", FALSE);
    public static final BooleanSetting HIDE_COMMENT_LINKS = new BooleanSetting("hushthreads_hide_comment_links", FALSE);

    // Threads X0R Feed Trends, Promos & Advanced Post Filters (all opt-in OFF by default)
    public static final BooleanSetting HIDE_FEED_TRENDS = new BooleanSetting("zaxor_threads_hide_feed_trends", FALSE);
    public static final BooleanSetting HIDE_FEED_COMMUNITIES = new BooleanSetting("zaxor_threads_hide_feed_communities", FALSE);
    public static final BooleanSetting HIDE_FEED_UPSELLS = new BooleanSetting("zaxor_threads_hide_feed_upsells", FALSE);
    public static final BooleanSetting HIDE_FEED_CROSS_APP = new BooleanSetting("zaxor_threads_hide_feed_cross_app", FALSE);

    public static final BooleanSetting FILTER_FEED_POSTS = new BooleanSetting("zaxor_threads_filter_feed_posts", FALSE);
    public static final BooleanSetting HIDE_FEED_REPOSTS = new BooleanSetting("zaxor_threads_hide_feed_reposts", FALSE);
    public static final BooleanSetting HIDE_FEED_QUOTES = new BooleanSetting("zaxor_threads_hide_feed_quotes", FALSE);
    public static final BooleanSetting HIDE_FEED_LINKS = new BooleanSetting("zaxor_threads_hide_feed_links", FALSE);
    public static final BooleanSetting HIDE_AI_LABELED_POSTS = new BooleanSetting("zaxor_threads_hide_ai_labeled_posts", FALSE);
    public static final BooleanSetting HIDE_GHOST_FEED_POSTS = new BooleanSetting("zaxor_threads_hide_ghost_feed_posts", FALSE);
    public static final BooleanSetting HIDE_VERIFIED_POSTS = new BooleanSetting("zaxor_threads_hide_verified_posts", FALSE);

    public static final BooleanSetting HIDE_META_AI_PROMPTS = new BooleanSetting("zaxor_threads_hide_meta_ai_prompts", FALSE);
    public static final BooleanSetting AUTO_REVEAL_SPOILERS = new BooleanSetting("zaxor_threads_auto_reveal_spoilers", FALSE);
    public static final BooleanSetting DISABLE_VIDEO_LOOPING = new BooleanSetting("zaxor_threads_disable_video_looping", FALSE);
    public static final BooleanSetting CUSTOM_SHARE_DOMAIN = new BooleanSetting("zaxor_threads_custom_share_domain", FALSE);

    // Threads X0R DM Ghost Mode & Privacy
    public static final BooleanSetting DM_HIDE_TYPING = new BooleanSetting("zaxor_threads_dm_hide_typing", FALSE);
    public static final BooleanSetting DM_HIDE_READ_RECEIPTS = new BooleanSetting("zaxor_threads_dm_hide_read_receipts", FALSE);
    public static final BooleanSetting HIDE_VERIFIED_BADGES = new BooleanSetting("zaxor_threads_hide_verified_badges", FALSE, true);
    public static final BooleanSetting CUSTOM_ACCENT_COLOR = new BooleanSetting("zaxor_threads_custom_accent_color", FALSE);
    public static final BooleanSetting APP_LOCK = new BooleanSetting("zaxor_threads_app_lock", FALSE);
    public static final BooleanSetting RECENTS_PRIVACY_SHIELD = new BooleanSetting("zaxor_threads_recents_privacy_shield", FALSE);
    public static final BooleanSetting ALLOW_SCREENSHOTS = new BooleanSetting("zaxor_threads_allow_screenshots", FALSE);
    public static final BooleanSetting PER_APP_PROXY = new BooleanSetting("zaxor_threads_per_app_proxy", FALSE, true);

    // Threads X0R Display, Ergonomics & System
    public static final BooleanSetting HIGH_REFRESH_RATE = new BooleanSetting("zaxor_threads_high_refresh_rate", FALSE);
    public static final BooleanSetting DISABLE_HDR_BOOST = new BooleanSetting("zaxor_threads_disable_hdr_boost", FALSE);
    public static final BooleanSetting OLED_NIGHT_DIMMER = new BooleanSetting("zaxor_threads_oled_night_dimmer", FALSE);
    public static final BooleanSetting CUSTOM_UI_FONT_SCALE = new BooleanSetting("zaxor_threads_custom_ui_font_scale", FALSE, true);
    public static final BooleanSetting KEEP_SCREEN_AWAKE = new BooleanSetting("zaxor_threads_keep_screen_awake", FALSE);
    public static final BooleanSetting DISABLE_HAPTIC_FEEDBACK = new BooleanSetting("zaxor_threads_disable_haptic_feedback", FALSE);
    public static final BooleanSetting ALLOW_LANDSCAPE_SPLIT_SCREEN = new BooleanSetting("zaxor_threads_allow_landscape_split_screen", FALSE);
    public static final BooleanSetting DOUBLE_BACK_TO_EXIT = new BooleanSetting("zaxor_threads_double_back_to_exit", FALSE);

    // Threads X0R Wave 4: Media, Feed, Navigation Tabs, Interaction Guards & Wellbeing
    public static final BooleanSetting VIDEO_PLAYBACK_SPEED = new BooleanSetting("zaxor_threads_video_playback_speed", FALSE);
    public static final BooleanSetting DEFAULT_VIDEO_AUDIO = new BooleanSetting("zaxor_threads_default_video_audio", FALSE);
    public static final BooleanSetting DEFAULT_HOME_FEED = new BooleanSetting("zaxor_threads_default_home_feed", FALSE, true);
    public static final BooleanSetting HIGH_QUALITY_UPLOADS = new BooleanSetting("zaxor_threads_high_quality_uploads", FALSE);
    public static final BooleanSetting STRIP_UPLOAD_EXIF_GPS = new BooleanSetting("zaxor_threads_strip_upload_exif_gps", FALSE);
    public static final BooleanSetting HIDE_TAB_SEARCH = new BooleanSetting("zaxor_threads_hide_tab_search", FALSE, true);
    public static final BooleanSetting HIDE_TAB_CREATE = new BooleanSetting("zaxor_threads_hide_tab_create", FALSE, true);
    public static final BooleanSetting HIDE_TAB_ACTIVITY = new BooleanSetting("zaxor_threads_hide_tab_activity", FALSE, true);
    public static final BooleanSetting HIDE_TAB_INBOX = new BooleanSetting("zaxor_threads_hide_tab_inbox", FALSE, true);
    public static final BooleanSetting HIDE_ENGAGEMENT_COUNTS = new BooleanSetting("zaxor_threads_hide_engagement_counts", FALSE);
    public static final BooleanSetting CONFIRM_LIKE = new BooleanSetting("zaxor_threads_confirm_like", FALSE);
    public static final BooleanSetting CONFIRM_REPOST = new BooleanSetting("zaxor_threads_confirm_repost", FALSE);
    public static final BooleanSetting CONSCIOUS_USAGE_GATE = new BooleanSetting("zaxor_threads_conscious_usage_gate", FALSE);

    // Threads X0R Wave J: Monochrome Reading & Local Drafts Vault
    public static final BooleanSetting GRAYSCALE_READING_MODE = new BooleanSetting("zaxor_threads_grayscale_reading_mode", FALSE);
    public static final BooleanSetting LOCAL_NOTES_VAULT = new BooleanSetting("zaxor_threads_local_notes_vault", FALSE);

    // Threads X0R Wave V: Wellbeing, Offline Post Vault, A11y Timestamps, Metered Media Guard & EXIF Strip
    public static final BooleanSetting THREADS_ANTI_DOOMSCROLL_TIMER = new BooleanSetting("zaxor_threads_anti_doomscroll_timer", FALSE);
    public static final BooleanSetting THREADS_OFFLINE_POST_VAULT = new BooleanSetting("zaxor_threads_offline_post_vault", FALSE);
    public static final BooleanSetting THREADS_HIGH_CONTRAST_TIMESTAMPS = new BooleanSetting("zaxor_threads_high_contrast_timestamps", FALSE);
    public static final BooleanSetting THREADS_METERED_MEDIA_GUARD = new BooleanSetting("zaxor_threads_metered_media_guard", FALSE);
    public static final BooleanSetting THREADS_PRE_UPLOAD_EXIF_STRIP = new BooleanSetting("zaxor_threads_pre_upload_exif_strip", FALSE);

    static {
        // Security controls must stay active even under Master Pause, CrashGuard Safe Mode,
        // or the external hushthreads-safe-mode marker file so pause can never bypass App Lock.
        app.zaxor.extension.threads.shared.settings.Setting.keepWhenPaused(
                APP_LOCK,
                RECENTS_PRIVACY_SHIELD);
        SettingsUpgrade.onSwitchesLoaded(Settings.class);
    }
}
