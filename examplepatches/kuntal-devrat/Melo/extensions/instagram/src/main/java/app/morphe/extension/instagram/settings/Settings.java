/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
*/
package app.morphe.extension.instagram.settings;

import static app.morphe.extension.instagram.settings.RestartPolicy.REQUIRED;
import static app.morphe.extension.instagram.settings.RestartPolicy.NOT_REQUIRED;
import app.morphe.extension.instagram.patches.download.DownloadFileNameFormatter;

public class Settings {
    public static final BooleanSetting PIKO_DEBUG = new BooleanSetting("piko_debug", false, REQUIRED);
    public static final BooleanSetting MATERIAL_YOU_THEME = new BooleanSetting("material_you_theme", false, NOT_REQUIRED);
    public static final BooleanSetting AMOLED_THEME = new BooleanSetting("amoled_theme", false, NOT_REQUIRED);
    public static final StringSetting MATERIAL_YOU_SEED_COLOR =
            new StringSetting("material_you_seed_color", "", NOT_REQUIRED);
    public static final StringSetting MATERIAL_YOU_LIGHT_COLOR =
            new StringSetting("material_you_seed_color_light", "common", NOT_REQUIRED);
    public static final StringSetting MATERIAL_YOU_DARK_COLOR =
            new StringSetting("material_you_seed_color_dark", "common", NOT_REQUIRED);
    public static final BooleanSetting MATERIAL_YOU_WHITE_BACKGROUND =
            new BooleanSetting("material_you_white_background", false, NOT_REQUIRED);
    public static final StringSetting INSTAGRAM_THEME_MODE =
            new StringSetting("instagram_theme_mode", "-1", NOT_REQUIRED);
    public static final BooleanSetting INSTAGRAM_THEME_MODE_SYNCHRONIZED =
            new BooleanSetting("instagram_theme_mode_synchronized", false, NOT_REQUIRED);
    // It should be true always. It will be handled upon opening the piko settings for the first time.
    public static final BooleanSetting FIRST_TIME_PIKO = new BooleanSetting("first_time_piko", true, NOT_REQUIRED);

    public static final BooleanSetting DISABLE_ADS = new BooleanSetting("disable_ads", true, REQUIRED);
    public static final BooleanSetting OPEN_LINKS_EXTERNALLY = new BooleanSetting("open_links_externally", true, NOT_REQUIRED);
    public static final BooleanSetting SANITIZE_SHARE_LINKS = new BooleanSetting("sanitize_share_links", true, NOT_REQUIRED);
    public static final StringSetting CUSTOM_SHARING_DOMAIN = new StringSetting("custom_sharing_domain", "", NOT_REQUIRED);
    public static final BooleanSetting HIDE_SUGGESTED_CONTENT = new BooleanSetting("hide_suggested_content", true, REQUIRED);
    public static final BooleanSetting HIDE_META_AI = new BooleanSetting("hide_meta_ai", true, REQUIRED);
    public static final BooleanSetting DEVELOPER_OPTIONS = new BooleanSetting("enable_developer_options", true, NOT_REQUIRED);
    // One switch for the Instagram Plus / Aura feature gates, instead of hunting developer flags.
    public static final BooleanSetting LOCAL_PLUS = new BooleanSetting("local_instagram_plus", false, REQUIRED);
    public static final BooleanSetting DIRECTLY_OPEN_METACONFIG = new BooleanSetting("directly_open_metaconfig",true, NOT_REQUIRED);
    public static final BooleanSetting LIMIT_FOLLOWING_FEED = new BooleanSetting("limit_following_feed", false, REQUIRED);
    public static final BooleanSetting HIDE_FEED_POSTS = new BooleanSetting("hide_feed_posts", false, REQUIRED);
    public static final BooleanSetting TURN_ON_ALL_GHOST_MODES = new BooleanSetting("turn_on_all_ghost_modes", false, NOT_REQUIRED);
    public static final BooleanSetting VIEW_STORIES_ANONYMOUSLY = new BooleanSetting("view_stories_anonymously", false, NOT_REQUIRED);
    public static final BooleanSetting PAUSE_REELS_WATCH_HISTORY = new BooleanSetting("pause_reels_watch_history", false, NOT_REQUIRED);
    public static final BooleanSetting VIEW_LIVE_ANONYMOUSLY = new BooleanSetting("view_live_anonymously", false, NOT_REQUIRED);
    public static final BooleanSetting DISABLE_SCREENSHOT_DETECTION = new BooleanSetting("disable_screenshot_detection", false, NOT_REQUIRED);
    public static final BooleanSetting VIEW_DM_ANONYMOUSLY = new BooleanSetting("view_dm_anonymously", false, NOT_REQUIRED);
    public static final BooleanSetting KEEP_CHATS_READ_LOCALLY = new BooleanSetting("keep_chats_read_locally", false, NOT_REQUIRED);
    public static final BooleanSetting MARK_AS_READ_AFTER_REPLY = new BooleanSetting("mark_as_read_after_reply", false, NOT_REQUIRED);
    public static final BooleanSetting INSTANTS_DOWNLOAD = new BooleanSetting("instants_download", false, NOT_REQUIRED);
    public static final BooleanSetting INSTANTS_GALLERY_UPLOAD = new BooleanSetting("instants_gallery_upload", false, NOT_REQUIRED);
    public static final BooleanSetting INSTANTS_CONFIRM_BEFORE_SEND = new BooleanSetting("instants_confirm_before_send", false, NOT_REQUIRED);
    public static final BooleanSetting INSTANTS_ALLOW_LONG_VIDEOS = new BooleanSetting("instants_allow_long_videos", false, NOT_REQUIRED);
    public static final BooleanSetting INSTANTS_FULL_QUALITY = new BooleanSetting("instants_full_quality", false, NOT_REQUIRED);
    public static final StringSetting INSTANTS_TRANSCODE_BITRATE = new StringSetting("instants_transcode_bitrate", "6", NOT_REQUIRED);
    public static final StringSetting INSTANTS_TRANSCODE_FRAME_RATE = new StringSetting("instants_transcode_frame_rate", "30", NOT_REQUIRED);
    public static final BooleanSetting UPLOAD_STORIES_AT_FULL_QUALITY = new BooleanSetting("upload_stories_at_full_quality", false, NOT_REQUIRED);
    public static final StringSetting UPLOAD_QUALITY_APPLIES_TO = new StringSetting("upload_quality_applies_to", "stories", NOT_REQUIRED);
    public static final StringSetting UPLOAD_VIDEO_BITRATE = new StringSetting("upload_video_bitrate", "0", NOT_REQUIRED);
    public static final StringSetting UPLOAD_VIDEO_RESOLUTION = new StringSetting("upload_video_resolution", "0", NOT_REQUIRED);
    public static final StringSetting UPLOAD_FRAME_RATE = new StringSetting("upload_frame_rate", "0", NOT_REQUIRED);
    public static final StringSetting UPLOAD_PHOTO_QUALITY = new StringSetting("upload_photo_quality", "0", NOT_REQUIRED);
    public static final StringSetting UPLOAD_PHOTO_SIZE = new StringSetting("upload_photo_size", "0", NOT_REQUIRED);
    public static final BooleanSetting SAVE_DELETED_MESSAGES = new BooleanSetting("save_deleted_messages", false, NOT_REQUIRED);
    public static final BooleanSetting SHOW_DELETED_MESSAGES_IN_CHAT = new BooleanSetting("show_deleted_messages_in_chat", false, NOT_REQUIRED);
    public static final BooleanSetting DISABLE_STORIES = new BooleanSetting("disable_stories", false, REQUIRED);
    public static final BooleanSetting DISABLE_HIGHLIGHTS = new BooleanSetting("disable_highlights", false, NOT_REQUIRED);
    public static final BooleanSetting HIDE_STORIES_TRAY = new BooleanSetting("hide_stories_tray", false, REQUIRED);
    public static final BooleanSetting HIDE_HIDDEN_REQUESTS = new BooleanSetting("hide_hidden_requests", false, NOT_REQUIRED);
    public static final BooleanSetting DISABLE_EXPLORE = new BooleanSetting("disable_explore", false, REQUIRED);
    public static final BooleanSetting DISABLE_COMMENTS = new BooleanSetting("disable_comments", false, REQUIRED);
    public static final BooleanSetting FOLLOW_BACK_INDICATOR = new BooleanSetting("follow_back_indicator", true, NOT_REQUIRED);
    public static final BooleanSetting FOLLOW_BACK_COLOR_INDICATOR = new BooleanSetting("follow_back_color_indicator", true, NOT_REQUIRED);
    public static final BooleanSetting FOLLOW_LIST_NON_FOLLOWER_BADGE = new BooleanSetting("follow_list_non_follower_badge", true, NOT_REQUIRED);
    public static final BooleanSetting VIEW_STORY_MENTIONS = new BooleanSetting("view_story_mentions", true, REQUIRED);
    public static final BooleanSetting DISABLE_STORY_FLIPPING = new BooleanSetting("disable_story_flipping", false, NOT_REQUIRED);
    public static final BooleanSetting DISABLE_STORY_SWIPE_UP_REPLY = new BooleanSetting("disable_story_swipe_up_reply", false, NOT_REQUIRED);
    public static final BooleanSetting LOOP_STORY = new BooleanSetting("loop_story", false, NOT_REQUIRED);
    public static final BooleanSetting HIDE_STORY_FOLLOW_BUTTON = new BooleanSetting("hide_story_follow_button", false, NOT_REQUIRED);
    public static final BooleanSetting FIX_STORY_POSITION = new BooleanSetting("fix_story_position", true, NOT_REQUIRED);
    public static final BooleanSetting ROUNDED_STORY_CORNERS = new BooleanSetting("rounded_story_corners", false, NOT_REQUIRED);
    public static final StringSetting ROUNDED_STORY_CORNER_RADIUS = new StringSetting("rounded_story_corner_radius", "16", NOT_REQUIRED);
    public static final BooleanSetting ROUNDED_REEL_CORNERS = new BooleanSetting("rounded_reel_corners", false, NOT_REQUIRED);
    public static final StringSetting ROUNDED_REEL_CORNER_RADIUS = new StringSetting("rounded_reel_corner_radius", "16", NOT_REQUIRED);
    public static final StringSetting CUSTOMISE_STORY_TIMESTAMP = new StringSetting("customise_story_timestamp", "default", REQUIRED);
    public static final BooleanSetting UNLIMITED_REPLAYS = new BooleanSetting("unlimited_replays", false, REQUIRED);
    public static final BooleanSetting DISABLE_DISAPPEARING_MESSAGES_GESTURE = new BooleanSetting("disable_disappearing_messages_gesture", false, REQUIRED);
    public static final BooleanSetting SEND_KEYBOARD_GIFS = new BooleanSetting("send_keyboard_gifs", true, NOT_REQUIRED);
    public static final BooleanSetting EPHEMERAL_MEDIA_CAPTION = new BooleanSetting("ephemeral_media_caption", false, NOT_REQUIRED);
    public static final ButtonLocationSetting HIDE_LIKE_BUTTON_SURFACES =
            new ButtonLocationSetting("hide_like_button_surfaces", "hide_likes", REQUIRED, true);
    public static final ButtonLocationSetting HIDE_SHARE_BUTTON_SURFACES =
            new ButtonLocationSetting("hide_share_button_surfaces", "hide_share_button", NOT_REQUIRED, true);
    public static final ButtonLocationSetting HIDE_SAVE_BUTTON_SURFACES =
            new ButtonLocationSetting("hide_save_button_surfaces", "hide_save_buttons", NOT_REQUIRED, false);
    public static final ButtonLocationSetting HIDE_RESHARE_BUTTON_SURFACES =
            new ButtonLocationSetting("hide_reshare_button_surfaces", "hide_reshare_button", NOT_REQUIRED, false);
    public static final BooleanSetting INBOX_LOCK = new BooleanSetting("inbox_lock", false, REQUIRED);
    public static final BooleanSetting INBOX_LOCK_NOTIFICATIONS = new BooleanSetting("inbox_lock_notifications", false, NOT_REQUIRED);
    public static final BooleanSetting APP_LOCK = new BooleanSetting("app_lock", false, NOT_REQUIRED);
    public static final StringSetting APP_LOCK_TIMEOUT = new StringSetting("app_lock_timeout", "0", NOT_REQUIRED);
    public static final BooleanSetting HIDDEN_CHATS = new BooleanSetting("hidden_chats", false, REQUIRED);
    public static final BooleanSetting HIDDEN_CHATS_MUTE = new BooleanSetting("hidden_chats_mute", true, NOT_REQUIRED);
    public static final BooleanSetting HIDE_REELS_FOLLOW_BUTTON = new BooleanSetting("hide_reels_follow_button", false, NOT_REQUIRED);
    public static final BooleanSetting HIDE_REELS_COMMENT_BAR = new BooleanSetting("hide_reels_comment_bar", false, NOT_REQUIRED);
    public static final BooleanSetting REEL_SEEK_BAR = new BooleanSetting("reel_seek_bar", false, NOT_REQUIRED);
    public static final BooleanSetting SWIPE_CHAT_MEDIA = new BooleanSetting("swipe_chat_media", false, NOT_REQUIRED);
    public static final BooleanSetting SWIPE_CHAT_REELS = new BooleanSetting("swipe_chat_reels", false, NOT_REQUIRED);
    public static final BooleanSetting STOP_AFTER_CHAT_REELS = new BooleanSetting("stop_after_chat_reels", false, NOT_REQUIRED);
    public static final BooleanSetting ONLY_RECEIVED_CHAT_REELS = new BooleanSetting("only_received_chat_reels", false, NOT_REQUIRED);
    public static final BooleanSetting MESSAGES_AFTER_CHAT_REELS = new BooleanSetting("messages_after_chat_reels", false, NOT_REQUIRED);
    public static final BooleanSetting BLOCK_CHAT_REELS = new BooleanSetting("block_chat_reels", false, NOT_REQUIRED);
    public static final BooleanSetting REEL_SEEK_BAR_THUMB = new BooleanSetting("reel_seek_bar_thumb", false, NOT_REQUIRED);
    public static final BooleanSetting REEL_SEEK_BAR_PHOTOS = new BooleanSetting("reel_seek_bar_photos", false, NOT_REQUIRED);
    public static final BooleanSetting REEL_NO_LONG_PRESS_MENU = new BooleanSetting("reel_no_long_press_menu", false, NOT_REQUIRED);
    public static final StringSetting REEL_SEEK_BAR_OFFSET_DP = new StringSetting("reel_seek_bar_offset_dp", "0", NOT_REQUIRED);
    public static final StringSetting REEL_SEEK_BAR_TOUCH_HEIGHT = new StringSetting("reel_seek_bar_touch_height", "0", NOT_REQUIRED);
    public static final BooleanSetting IMPROVE_IMAGE_VIEWING = new BooleanSetting("improve_image_viewing", false, REQUIRED);
    public static final BooleanSetting RESUME_REELS_AFTER_SCROLLING = new BooleanSetting("resume_reels_after_scrolling", false, NOT_REQUIRED);
    public static final BooleanSetting FIND_REEL_ORIGIN = new BooleanSetting("find_reel_origin", false, NOT_REQUIRED);
    public static final BooleanSetting FIND_REEL_ORIGIN_ON_TAP = new BooleanSetting("find_reel_origin_on_tap", false, NOT_REQUIRED);
    public static final BooleanSetting COMMENT_COPY_BUTTON = new BooleanSetting("comment_copy_button", true, NOT_REQUIRED);
    public static final BooleanSetting COMMENT_TAP_NO_REPLY = new BooleanSetting("comment_tap_no_reply", false, NOT_REQUIRED);
    public static final BooleanSetting COMMENT_SAVE_MEDIA_BUTTON = new BooleanSetting("comment_save_media_button", true, NOT_REQUIRED);
    public static final BooleanSetting HIDE_GROUP_CREATION_BUTTON_ON_SHARESHEET = new BooleanSetting("hide_group_creation_button_on_sharesheet", true, NOT_REQUIRED);
    public static final BooleanSetting DISABLE_REELS_SCROLLING = new BooleanSetting("disable_reels_scrolling", false, REQUIRED);
    public static final BooleanSetting DISABLE_SWIPE_TO_CREATE = new BooleanSetting("disable_swipe_to_create", false, NOT_REQUIRED);
    public static final StringSetting FOCUS_LOCK_DURATION_MINUTES = new StringSetting("focus_lock_duration_minutes", "10080", NOT_REQUIRED);
    // Epoch millis. "0" means not locked.
    public static final StringSetting FOCUS_LOCK_UNTIL = new StringSetting("focus_lock_until", "0", NOT_REQUIRED);
    // Layout the stored lock was written with, so an older one can be retired. See FocusLock.
    public static final StringSetting FOCUS_LOCK_FORMAT = new StringSetting("focus_lock_format", "", NOT_REQUIRED);
    // Epoch millis of the pending unlock request. "0" means none.
    public static final StringSetting FOCUS_LOCK_UNLOCK_REQUESTED_AT = new StringSetting("focus_lock_unlock_requested_at", "0", NOT_REQUIRED);
    public static final BooleanSetting REMOVE_EMPTY_BOTTOM_SPACE = new BooleanSetting("remove_empty_bottom_space", true, REQUIRED);
    public static final BooleanSetting GLASS_NAVIGATION_BAR = new BooleanSetting("glass_navigation_bar", false, REQUIRED);
    public static final BooleanSetting HIDE_SETTINGS_FROM_PROFILE = new BooleanSetting("hide_settings_from_profile", false, NOT_REQUIRED);
    public static final BooleanSetting GLASS_SOLID = new BooleanSetting("liquid_glass_solid", false, NOT_REQUIRED);
    public static final BooleanSetting GLASS_SOUTHSTAR21_STYLE = new BooleanSetting("liquid_glass_southstar21_style", false, NOT_REQUIRED);
    public static final BooleanSetting GLASS_EXTEND_CONTENT = new BooleanSetting("liquid_glass_extend_content", true, REQUIRED);
    public static final BooleanSetting GLASS_SHRINK_ON_SCROLL = new BooleanSetting("liquid_glass_shrink_on_scroll", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_SWITCH_AFTER_GLIDE = new BooleanSetting("liquid_glass_switch_after_glide", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_HAPTICS = new BooleanSetting("liquid_glass_haptics", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_BLUR_VIDEOS = new BooleanSetting("liquid_glass_blur_videos", true, REQUIRED);
    public static final BooleanSetting GLASS_BOTTOM_BLUR = new BooleanSetting("liquid_glass_bottom_blur", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_EFFECTS = new BooleanSetting("glass_effects_enabled", true, REQUIRED);
    public static final BooleanSetting GLASS_HEADER_BLUR = new BooleanSetting("liquid_glass_header_blur", true, REQUIRED);
    public static final BooleanSetting GLASS_HEADER_BUTTONS = new BooleanSetting("liquid_glass_header_buttons", true, REQUIRED);
    public static final BooleanSetting GLASS_WHITE_HEADER_TITLE = new BooleanSetting("liquid_glass_white_header_title", false, NOT_REQUIRED);
    public static final BooleanSetting GLASS_REELS_FULL_SCREEN = new BooleanSetting("liquid_glass_reels_full_screen", false, NOT_REQUIRED);
    public static final BooleanSetting GLASS_SOLID_REELS = new BooleanSetting("liquid_glass_solid_reels", false, REQUIRED);
    public static final BooleanSetting GLASS_SHARE_MENU = new BooleanSetting("liquid_glass_share_menu", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_SHARE_BUTTONS = new BooleanSetting("glass_look_share_buttons", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_COMMENTS = new BooleanSetting("liquid_glass_comments", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_COMMENTS_FIELD = new BooleanSetting("glass_look_comments_field", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_OTHER_SHEETS = new BooleanSetting("liquid_glass_other_sheets", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_MODAL_SHEETS = new BooleanSetting("liquid_glass_modal_sheets", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_EXPLORE_SEARCH = new BooleanSetting("liquid_glass_explore_search", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_EXTRA_HEADERS = new BooleanSetting("liquid_glass_extra_headers", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_DM_THREAD = new BooleanSetting("liquid_glass_dm_thread", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_STORY_BAR = new BooleanSetting("liquid_glass_story_bar", true, NOT_REQUIRED);
    public static final BooleanSetting STORIES_THICKER_PROGRESS_BAR = new BooleanSetting("stories_thicker_progress_bar", false, NOT_REQUIRED);
    public static final BooleanSetting GLASS_FEED_PILLS = new BooleanSetting("liquid_glass_feed_pills", true, NOT_REQUIRED);
    public static final BooleanSetting GLASS_AMBIENT_LIGHT = new BooleanSetting("liquid_glass_ambient_light", true, NOT_REQUIRED);
    public static final StringSetting GLASS_BLUR_RADIUS = new StringSetting("liquid_glass_blur_radius", "4", NOT_REQUIRED);
    public static final StringSetting GLASS_REFRACTION = new StringSetting("liquid_glass_refraction", "60", NOT_REQUIRED);
    public static final StringSetting GLASS_OPACITY = new StringSetting("liquid_glass_opacity", "55", NOT_REQUIRED);
    public static final StringSetting GLASS_TINT = new StringSetting("liquid_glass_tint", "0", NOT_REQUIRED);
    public static final BooleanSetting GLASS_TILT_LIGHT = new BooleanSetting("liquid_glass_tilt_light", false, NOT_REQUIRED);
    public static final StringSetting GLASS_PILL_HEIGHT = new StringSetting("liquid_glass_height", "52", NOT_REQUIRED);
    public static final StringSetting GLASS_SIDE_MARGIN = new StringSetting("liquid_glass_side_margin", "22", NOT_REQUIRED);
    public static final StringSetting GLASS_ROUNDNESS = new StringSetting("liquid_glass_roundness", "100", NOT_REQUIRED);
    public static final BooleanSetting ROUNDED_POST_CORNERS = new BooleanSetting("rounded_post_corners", false, NOT_REQUIRED);
    public static final StringSetting ROUNDED_POST_CORNER_RADIUS = new StringSetting("rounded_post_corner_radius", "16", NOT_REQUIRED);
    public static final BooleanSetting CAROUSEL_PEEK = new BooleanSetting("carousel_peek", false, NOT_REQUIRED);
    public static final BooleanSetting DISABLE_TYPING_STATUS = new BooleanSetting("disable_typing_status", false, NOT_REQUIRED);
    public static final BooleanSetting HIDE_NOTES_TRAY = new BooleanSetting("hide_notes_tray", false, REQUIRED);
    public static final BooleanSetting ENABLE_NOTES_CUSTOM_TEXT_COLOR = new BooleanSetting("enable_notes_custom_text_color", false, NOT_REQUIRED);
    public static final BooleanSetting NOTES_CUSTOM_TEXT_COLOR_ENABLED = new BooleanSetting("notes_custom_text_color_enabled", false, NOT_REQUIRED);
    public static final StringSetting NOTES_CUSTOM_TEXT_COLOR_HEX = new StringSetting("notes_custom_text_color_hex", "#FFFFFF", NOT_REQUIRED);
    public static final BooleanSetting NOTES_CUSTOM_BUBBLE_COLOR_ENABLED = new BooleanSetting("notes_custom_bubble_color_enabled", false, NOT_REQUIRED);
    public static final StringSetting NOTES_CUSTOM_BUBBLE_COLOR_HEX = new StringSetting("notes_custom_bubble_color_hex", "#FF4081", NOT_REQUIRED);
    public static final BooleanSetting DISABLE_VIDEO_AUTOPLAY = new BooleanSetting("disable_video_autoplay", false, NOT_REQUIRED);
    public static final StringSetting CHANGE_LIKE_ANIMATION = new StringSetting("change_like_animation", "ARES_LIKE_ACTIVATION", REQUIRED);
    public static final StringSetting CUSTOMISE_STORY_RING_SIZE = new StringSetting("customise_story_ring_size", "100", REQUIRED);
    public static final BooleanSetting ENABLE_MORE_OPTIONS_ON_POST = new BooleanSetting("enable_more_option_on_post", true, NOT_REQUIRED);
    public static final BooleanSetting USE_SYSTEM_FONT = new BooleanSetting("use_system_font", false, REQUIRED);

    public static final BooleanSetting DISABLE_DOUBLE_TAP_LIKE_POST = new BooleanSetting("disable_double_tap_like_post", false, NOT_REQUIRED);
    public static final BooleanSetting DISABLE_DOUBLE_TAP_LIKE_REEL = new BooleanSetting("disable_double_tap_like_reel", false, NOT_REQUIRED);
    public static final BooleanSetting DISABLE_DOUBLE_TAP_LIKE_COMMENT = new BooleanSetting("disable_double_tap_like_comment", false, NOT_REQUIRED);
    public static final BooleanSetting DISABLE_DOUBLE_TAP_LIKE_MESSAGE = new BooleanSetting("disable_double_tap_like_message", false, NOT_REQUIRED);

    public static final BooleanSetting ENABLE_DOWNLOAD = new BooleanSetting("enable_download", true, REQUIRED);
    public static final BooleanSetting FEED_DOWNLOAD_BUTTON = new BooleanSetting("feed_download_button", true, NOT_REQUIRED);
    public static final BooleanSetting REEL_DOWNLOAD_BUTTON = new BooleanSetting("reel_download_button", true, NOT_REQUIRED);
    public static final BooleanSetting STORY_DOWNLOAD_BUTTON = new BooleanSetting("story_download_button", true, NOT_REQUIRED);
    public static final BooleanSetting ENABLE_DIRECT_DOWNLOAD = new BooleanSetting("enable_direct_download", false, REQUIRED);
    public static final BooleanSetting DM_MEDIA_SAVE = new BooleanSetting("dm_media_save", false, NOT_REQUIRED);
    public static final StringSetting DOWNLOAD_CONFLICT_POLICY = new StringSetting("download_conflict_policy", "rename", NOT_REQUIRED);
    public static final BooleanSetting DOWNLOAD_USERNAME_FOLDER = new BooleanSetting("download_username_folder", false, NOT_REQUIRED);
    public static final BooleanSetting EMBED_DOWNLOAD_METADATA = new BooleanSetting("embed_download_metadata", false, NOT_REQUIRED);
    public static final BooleanSetting PREFER_DASH_FORMAT = new BooleanSetting("prefer_dash_format", true, NOT_REQUIRED);
    public static final BooleanSetting DASH_AUDIO_AAC_LC = new BooleanSetting("dash_audio_aac_lc", false, NOT_REQUIRED);
    public static final BooleanSetting COMPATIBLE_VIDEO_FORMAT = new BooleanSetting("compatible_video_format", false, NOT_REQUIRED);
    public static final BooleanSetting CONVERT_VIDEO_TO_H264 = new BooleanSetting("convert_video_to_h264", false, NOT_REQUIRED);
    public static final StringSetting DOWNLOAD_FILE_NAME_TEMPLATE =
            new StringSetting("download_file_name_template", DownloadFileNameFormatter.DEFAULT_TEMPLATE, NOT_REQUIRED);
    // Should be kept empty by default as its handled in `StorageUtils.java`
    public static final StringSetting CUSTOM_DOWNLOAD_PATH = new StringSetting("custom_download_path", "", NOT_REQUIRED);
    public static final StringSetting EXTERNAL_DOWNLOADER_PACKAGE_NAME = new StringSetting("external_downloader_package_name", "", NOT_REQUIRED);
    public static final BooleanSetting DOWNLOAD_WITH_EXTERNAL_DOWNLOADER = new BooleanSetting("download_with_external_downloader", true, NOT_REQUIRED);

    public static final BooleanSetting HIDE_NAVIGATION_FEED = new BooleanSetting("hide_navigation_feed", false, NOT_REQUIRED);
    public static final BooleanSetting HIDE_NAVIGATION_REELS = new BooleanSetting("hide_navigation_reels", false, NOT_REQUIRED);
    public static final BooleanSetting HIDE_NAVIGATION_DIRECT = new BooleanSetting("hide_navigation_direct", false, NOT_REQUIRED);
    public static final BooleanSetting HIDE_NAVIGATION_SEARCH = new BooleanSetting("hide_navigation_search", false, NOT_REQUIRED);
    public static final BooleanSetting HIDE_NAVIGATION_CREATE = new BooleanSetting("hide_navigation_create", false, NOT_REQUIRED);
    public static final StringSetting NAVIGATION_TABS = new StringSetting("navigation_tabs", "", REQUIRED);
    public static final BooleanSetting HIDE_HOME_CREATE_BUTTON = new BooleanSetting("hide_home_create_button", false, NOT_REQUIRED);
    public static final BooleanSetting HIDE_HOME_NOTIFICATIONS_BUTTON = new BooleanSetting("hide_home_notifications_button", false, NOT_REQUIRED);

    public static final StringSetting ACTION_BAR_MAIN_FEED = new StringSetting("action_bar_main_feed", "", REQUIRED);
    public static final StringSetting ACTION_BAR_USER_PROFILE = new StringSetting("action_bar_user_profile", "", REQUIRED);
    public static final StringSetting ACTION_BAR_CHAT = new StringSetting("action_bar_chat_buttons", "", REQUIRED);
    public static final StringSetting ACTION_BAR_INBOX = new StringSetting("action_bar_inbox", "", REQUIRED);

    public static final BooleanSetting ENABLE_MARK_CHAT_AS_READ = new BooleanSetting("enable_mark_chat_as_read", true, NOT_REQUIRED);

    public static final StringSetting FILTER_STORY_BY_TYPE = new StringSetting("filter_story_by_type", "", NOT_REQUIRED);
    public static final StringSetting FILTER_STORY_BY_USER_TYPE = new StringSetting("filter_story_by_user_type", "", NOT_REQUIRED);

    public static final StringSetting FILTER_STORY_MIN_STORY_ITEMS = new StringSetting("filter_story_min_story_items", "1", NOT_REQUIRED);
    public static final StringSetting FILTER_STORY_MAX_STORY_ITEMS = new StringSetting("filter_story_max_story_items", "9999", NOT_REQUIRED);

    public static BooleanSetting hideSuggestedAccounts() {
        // Only the dedicated patch hides accounts by default.
        return new BooleanSetting("disable_discover_people", SettingsStatus.disableDiscoverPeople, REQUIRED);
    }
}
