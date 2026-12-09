// patches/src/main/kotlin/app/zaxor/patches/facebook/shared/FacebookConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Canonical Facebook X0R Wave V constants & 170 Zero-Stub Feature IDs

package app.zaxor.patches.facebook.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

internal object FacebookConstants {
    const val PACKAGE_NAME = "com.facebook.katana"
    const val EXTENSION_FILE = "extensions/facebook.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/facebook/"

    /** Excludes ALL Zaxor classes (both extension & shared-ui AuroraComponents) from host bytecode rewrites! */
    const val ZAXOR_EXTENSION_ROOT = "Lapp/zaxor/"

    /** Verified official Meta Platforms V3 (minSdk 33) & Facebook Corp V2/V3 signing certificates on 589.0.0.103.55. */
    const val FACEBOOK_CERT_V3_SHA256 =
        "911d604446084ca7f4760b775bfc160fa8702441240a7258645d7a72c4312d27"
    const val FACEBOOK_CERT_LEGACY_SHA256 =
        "e3f9e1e0cf99d0e56a055ba65e241b3399f7cea524326b0cdd6ec1327ed0fdc1"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/facebook/FacebookRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/facebook/FacebookSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/facebook/FacebookHooks;"
    const val SUPERSET_HOOKS_CLASS = "Lapp/zaxor/extension/facebook/FacebookSupersetHooks;"
    const val WAVE_O_FEED_MEDIA_HOOKS_CLASS = "Lapp/zaxor/extension/facebook/FacebookWaveOFeedMediaHooks;"
    const val WAVE_O_PLAYER_NAV_HOOKS_CLASS = "Lapp/zaxor/extension/facebook/FacebookWaveOPlayerNavHooks;"
    const val WAVE_O_INNOVATIONS_HOOKS_CLASS = "Lapp/zaxor/extension/facebook/FacebookWaveOInnovationsHooks;"
    const val WAVE_V_HOOKS_CLASS = "Lapp/zaxor/extension/facebook/FacebookWaveVHooks;"
    const val WINDOW_CONTROLLER_CLASS = "Lapp/zaxor/extension/facebook/FacebookWindowController;"
    const val TRUSTED_SELF_CLASS = "Lapp/zaxor/extension/facebook/FacebookTrustedSelf;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.facebook.FacebookSettingsActivity"
    const val OPEN_IN_APP_ACTIVITY_NAME = "app.zaxor.extension.facebook.FacebookOpenInAppActivity"
    const val OPEN_IN_APP_ACTIVITY_DESC = "Lapp/zaxor/extension/facebook/FacebookOpenInAppActivity;"
    const val SHARE_TO_CHATS_ACTIVITY_NAME = "app.zaxor.extension.facebook.FacebookShareToChatsActivity"
    const val SHARE_TO_CHATS_ACTIVITY_DESC = "Lapp/zaxor/extension/facebook/FacebookShareToChatsActivity;"

    const val FACEBOOK_APPLICATION_DESC = "Lcom/facebook/katana/app/FacebookApplication;"
    const val MAIN_TAB_ACTIVITY_DESC = "Lcom/facebook/katana/activity/FbMainTabActivity;"
    const val FRAGMENT_ACTIVITY_DESC = "Lcom/facebook/base/activity/FbFragmentActivity;"
    const val IMMERSIVE_ACTIVITY_DESC = "Lcom/facebook/katana/immersiveactivity/ImmersiveActivity;"
    const val FEED_UNIT_EDGE_DESC = "Lcom/facebook/graphql/model/GraphQLFeedUnitEdge;"
    const val FEED_STORY_CATEGORY_DESC = "Lcom/crossapp/graphql/facebook/enums/GraphQLFeedStoryCategory;"
    const val GRAPHQL_STORY_DESC = "Lcom/facebook/graphql/model/GraphQLStory;"
    const val GRAPHQL_STORY_ATTACHMENT_DESC = "Lcom/facebook/graphql/model/GraphQLStoryAttachment;"
    const val GRAPHQL_TEXT_WITH_ENTITIES_DESC = "Lcom/facebook/graphql/model/GraphQLTextWithEntities;"
    const val GRAPHQL_FEEDBACK_DESC = "Lcom/facebook/graphql/model/GraphQLFeedback;"
    const val BASE_MODEL_WITH_TREE_DESC = "Lcom/facebook/graphql/modelutil/BaseModelWithTree;"
    const val TREE_JNI_DESC = "Lcom/facebook/graphservice/tree/TreeJNI;"
    const val PROFILE_FRAGMENT_DESC = "Lcom/facebook/timeline/fragment/ProfileFragment;"
    const val NAVIGATION_CONFIG_DESC = "Lcom/facebook/navigation/tabbar/state/model/NavigationConfig;"
    const val TAB_TAG_DESC = "Lcom/facebook/navigation/tabbar/state/model/TabTag;"
    const val VIDEO_PLAYER_PARAMS_DESC = "Lcom/facebook/video/engine/api/VideoPlayerParams;"
    const val VIDEO_DATA_SOURCE_DESC = "Lcom/facebook/video/engine/api/VideoDataSource;"
    const val HERO_PLAYER_SETTING_DESC = "Lcom/facebook/video/heroplayer/setting/HeroPlayerSetting;"
    const val WORDMARK_NAVIGATION_BAR_DESC = "Lcom/facebook/navigation/navbar/legacy/search/WordmarkNavigationBar;"
    const val AUDIENCE_NETWORK_SETUP_DESC = "Lcom/facebook/audiencenetwork/AudienceNetworkRemoteAPIsSetup;"
    const val IMMUTABLE_LIST_DESC = "Lcom/google/common/collect/ImmutableList;"
    const val IMMUTABLE_LIST_BUILDER_DESC = "Lcom/google/common/collect/ImmutableList\$Builder;"
    const val BROWSER_LITE_DI_DESC = "Lcom/facebook/browser/litev2/lite/BrowserLiteDIActivity;"
    const val BROWSER_LITE_ORIG_DESC = "Lcom/facebook/browser/lite/BrowserLiteActivity;"
    const val ATTRIBUTION_PROVIDER_DESC = "Lcom/facebook/katana/provider/AttributionIdProvider\$Impl;"
    const val SCREENSHOT_OBSERVER_DESC = "Lcom/facebook/screenshot/ScreenshotContentObserver;"
    const val LIVE_SHARE_DIALOG_MODEL_DESC =
        "Lcom/facebook/facecast/display/sharedialog/utils/LiveStreamingShareDialogModel;"

    const val ORIG_META_PREFIX = "com.facebook."
    const val RENAMED_META_PREFIX = "app.zaxor.facebook."
    const val PERM_APP_COMM = "com.facebook.permission.prod.FB_APP_COMMUNICATION"
    const val PERM_RECEIVER_ACCESS = "com.facebook.receiver.permission.ACCESS"
    const val PERM_APP_COMM_FMT = "com.facebook.permission.%s.FB_APP_COMMUNICATION"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_ADS = "Ads & Commercial Blockers"
    const val CATEGORY_FEED_AI = "Feed, Reels & AI Clean-Up"
    const val CATEGORY_DOWNLOADS = "Native Media Downloads"
    const val CATEGORY_VIDEO_AUDIO = "Video Playback & Audio"
    const val CATEGORY_REELS_STORIES = "Reels & Stories Controls"
    const val CATEGORY_COMMENTS_SEARCH = "Comments, Search & Profiles"
    const val CATEGORY_CHATS_NAV = "Chats, Tabs, Menu & Sharing"
    const val CATEGORY_APPEARANCE = "Appearance, Font & Themes"
    const val CATEGORY_PRIVACY = "Privacy & Anti-Tracking"
    const val CATEGORY_MEDIA_NAV = "Display, Media & Navigation"
    const val CATEGORY_SYSTEM = "System, Security & Coexistence"
    const val CATEGORY_INNOVATIONS = "KazeXor Original Innovations"

    val COMPATIBILITY_FACEBOOK = Compatibility(
        name = "Facebook",
        packageName = PACKAGE_NAME,
        description = "Customize Facebook with Facebook X0R (Aurora X0R Wave P+S+V Superset, 171 zero-stub verified patches): " +
            "Ads & Commercial (Sponsored Feed, Stories, Reels, Marketplace, Search, Profile, Affiliate Links, Ad Prefetch, Audience Network, Instant Games, Promo Notifications, Marketplace & Watch Promo Banners), " +
            "Feed & AI Clean-Up (Suggested/PYMK, PYMK in Groups & Search, Inline Reels, Create Story & Reel Cards, Meta AI Feed/Questions/Search/Comment Summaries, AI-Detected Posts, Advanced Content/Source/Language Filters, Post Prompts, Full Text, Fold Long Text, Auto-Translation Off, See Who Shared, Photo Carousel, Action Row & Menu Customizer, Confirm Like/Follow, Profile Pictures), " +
            "Native Downloads (Photo, Video, Reel, Story), " +
            "Video & Audio (Background Play, PiP, Default Quality, Video & Photo CDN Quality Policy, Keep Feed Muted, Auto-Mute Cellular Autoplay, Tap-to-Play, Resume Long Videos, Buffer & 10ms Wakeup Fix, Frame Step, Skip Silence, Pinch-to-Zoom, Keep Progress Bar), " +
            "Reels & Stories (Double-Tap Like/Skip, Hold 2x, Remember Speed, Tap Shows Controls, Newest First, Gestures, Overlays & OLED Burn-In Guard, Force Original Audio / No AI Dubbing, Followed-Only & No Mid-Cards, Hide Low-Like Reels, Hide Stars Support Pill, Stop Story Auto-Advance, Story Taps & Hold-to-Pause Sensitivity, Rings, Suggested Stories, Round Tray, Story Viewer Cleanup), " +
            "Comments, Search & Profiles (Default Sort, Full Height, Compact Comment Sheet & Nested Reply Indentation, Composer Cleanup, Auto-Expand Replies, View-Only Comments, Date Range, Posts Tab, Profile Search, Saved Button, Hide Notes, Local Friends Diff), " +
            "Chats, Nav & Menu (Chat Cleanup, Open Messenger, Local Chat Background, Share to Chats, Hide Tabs/Reels Tab, Marketplace-Only, Start Tab, Bottom-Anchored Tab Bar & Layout Control, Remove Marketplace Gap, Menu Promos, Aurora Menu Shortcuts, Likes & Reactions Shortcut, Route Instagram Links to Clone, Open in Facebook Share, Share Sheet Customizer), " +
            "Appearance & System (AMOLED Pure Black, Force Dark Mode, Custom Accent, Material You, Badge/Logo Colors, System Font, Custom Header Text, Custom Launcher Icon, App Icon in Recents, Switches Meta Can See Audit Panel, Hold Analytics/Papaya/Sensors, Hide Meta Upsells, Disable Transitions, Optimize GC Stalls, Memory-Safe Low-RAM Image Decode Cap, x86 Start, Coexist & Clone), " +
            "plus Original KazeXor Innovations (Focus Reading & Grayscale Mode, Private Bookmark Vault, Quick Copy Clean Post Text & Link, Feed Scroll Position Bookmark, Anti-Doomscroll Guard, Quiet Hours Automator, Spoiler Shield Regex/Expiry, Pre-Upload EXIF Stripper, Audio Loudness/A-B Loop/Sleep Timer, Link Forensics Sheet, VIP/Groups Feed Lenses, Battery/Thermal Governor, Smart Cache Budget Trimmer, A11y Ergonomics). " +
            "100% non-root, zero hardcoded Redex names.",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x0866FF,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(FACEBOOK_CERT_V3_SHA256, FACEBOOK_CERT_LEGACY_SHA256),
        targets = listOf(
            AppTarget(
                version = "589.0.0.103.55",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 707827228,
                ),
                minSdk = 30,
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 26,
            ),
        ),
    )
}

internal object FacebookFeatureId {
    // 1. Ads & Commercial Blockers (11)
    const val HIDE_SPONSORED_POSTS = "hide_sponsored_posts"
    const val HIDE_SPONSORED_STORIES = "hide_sponsored_stories"
    const val BLOCK_AD_PREFETCH = "block_ad_prefetch"
    const val DISABLE_AUDIENCE_NETWORK = "disable_audience_network"
    const val BLOCK_INSTANT_GAMES_ADS = "block_instant_games_ads"
    const val HIDE_SPONSORED_PROFILE_POSTS = "hide_sponsored_profile_posts"
    const val BLOCK_PROMO_NOTIFICATIONS = "block_promo_notifications"
    const val HIDE_SPONSORED_REELS = "hide_sponsored_reels"
    const val HIDE_SPONSORED_MARKETPLACE = "hide_sponsored_marketplace"
    const val HIDE_SPONSORED_SEARCH = "hide_sponsored_search"
    const val HIDE_AFFILIATE_LINKS = "hide_affiliate_links"

    // 2. Feed, Reels & AI Clean-Up (28)
    const val HIDE_SUGGESTED_POSTS = "hide_suggested_posts"
    const val HIDE_FEED_REELS = "hide_feed_reels"
    const val HIDE_META_AI = "hide_meta_ai"
    const val HIDE_STORIES_TRAY = "hide_stories_tray"
    const val HIDE_MEMORIES_CARDS = "hide_memories_cards"
    const val BLOCK_RETURN_REFRESH = "block_return_refresh"
    const val HIDE_POSTS_BY_KEYWORDS = "hide_posts_by_keywords"
    const val FOLLOWING_FEED_HOME = "following_feed_home"
    const val HIDE_SEEN_POSTS = "hide_seen_posts"
    const val KEEP_POST_DATES = "keep_post_dates"
    const val HIDE_META_AI_COMMENT_SUMMARIES = "hide_meta_ai_comment_summaries"
    const val HIDE_CARRIER_BANNERS = "hide_carrier_banners"
    const val HIDE_REEL_INTEREST_PROMPTS = "hide_reel_interest_prompts"
    const val HIDE_AI_DETECTED_POSTS = "hide_ai_detected_posts"
    const val HIDE_META_AI_POST_QUESTIONS = "hide_meta_ai_post_questions"
    const val HIDE_META_AI_SEARCH = "hide_meta_ai_search"
    const val ADVANCED_FEED_FILTERS = "advanced_feed_filters"
    const val HIDE_POST_PROMPTS = "hide_post_prompts"
    const val SHOW_FULL_POST_TEXT = "show_full_post_text"
    const val FOLD_LONG_TEXT = "fold_long_text"
    const val DISABLE_AUTO_TRANSLATION = "disable_auto_translation"
    const val SEE_WHO_SHARED = "see_who_shared"
    const val FEED_PHOTO_CAROUSEL = "feed_photo_carousel"
    const val HIDE_FEEDS_HEADER = "hide_feeds_header"
    const val POST_ACTION_BUTTONS = "post_action_buttons"
    const val POST_MENU_ITEMS_FILTER = "post_menu_items_filter"
    const val CONFIRM_LIKE_FOLLOW = "confirm_like_follow"
    const val PROFILE_PICTURES_STYLE = "profile_pictures_style"

    // 3. Native Media Downloads (4)
    const val DOWNLOAD_PHOTO = "download_photo"
    const val DOWNLOAD_VIDEO = "download_video"
    const val DOWNLOAD_REEL = "download_reel"
    const val DOWNLOAD_STORY = "download_story"

    // 4. Video Playback & Audio (11)
    const val VIDEO_BACKGROUND_PLAY = "video_background_play"
    const val VIDEO_PICTURE_IN_PICTURE = "video_picture_in_picture"
    const val DEFAULT_PLAYBACK_QUALITY = "default_playback_quality"
    const val KEEP_FEED_VIDEOS_MUTED = "keep_feed_videos_muted"
    const val VIDEO_TAP_TO_PLAY = "video_tap_to_play"
    const val RESUME_LONG_VIDEOS = "resume_long_videos"
    const val VIDEO_BUFFER_TUNING = "video_buffer_tuning"
    const val VIDEO_FRAME_STEP = "video_frame_step"
    const val VIDEO_SKIP_SILENCE = "video_skip_silence"
    const val PINCH_TO_ZOOM = "pinch_to_zoom"
    const val KEEP_PROGRESS_BAR = "keep_progress_bar"

    // 5. Reels & Stories Controls (16)
    const val DISABLE_DOUBLE_TAP_LIKE = "disable_double_tap_like"
    const val REELS_DOUBLE_TAP_SKIP = "reels_double_tap_skip"
    const val REELS_HOLD_2X_SPEED = "reels_hold_2x_speed"
    const val KEEP_REEL_SPEED = "keep_reel_speed"
    const val REELS_TAP_SHOWS_CONTROLS = "reels_tap_shows_controls"
    const val NEWEST_REELS_FIRST = "newest_reels_first"
    const val REELS_POST_GESTURES = "reels_post_gestures"
    const val CLEANUP_REELS_OVERLAYS = "cleanup_reels_overlays"
    const val REELS_PLAYBACK_BEHAVIOR = "reels_playback_behavior"
    const val REELS_FEED_QUALITY_FILTER = "reels_feed_quality_filter"
    const val STOP_STORY_AUTO_ADVANCE = "stop_story_auto_advance"
    const val STORY_VIEWER_TAPS = "story_viewer_taps"
    const val HIDE_STORY_RINGS = "hide_story_rings"
    const val HIDE_SUGGESTED_STORIES = "hide_suggested_stories"
    const val ROUND_STORIES_TRAY = "round_stories_tray"
    const val CLEANUP_STORY_VIEWER = "cleanup_story_viewer"

    // 6. Comments, Search & Profile Tools (10)
    const val DEFAULT_COMMENT_ORDER = "default_comment_order"
    const val FULL_HEIGHT_COMMENTS = "full_height_comments"
    const val COMMENT_COMPOSER_CLEANUP = "comment_composer_cleanup"
    const val COMMENT_ACTIONS_THREADS = "comment_actions_threads"
    const val SEARCH_DATE_RANGE = "search_date_range"
    const val SEARCH_POSTS_TAB = "search_posts_tab"
    const val PROFILE_SEARCH_SHORTCUT = "profile_search_shortcut"
    const val SEARCH_SAVED_BUTTON = "search_saved_button"
    const val HIDE_PROFILE_NOTES = "hide_profile_notes"
    const val LOCAL_FRIENDS_DIFF = "local_friends_diff"

    // 7. Chats, Navigation, Menu & Sharing (14)
    const val CLEANUP_CHAT_LIST = "cleanup_chat_list"
    const val OPEN_MESSENGER_ROUTING = "open_messenger_routing"
    const val LOCAL_CHAT_BACKGROUND = "local_chat_background"
    const val SHARE_TO_FACEBOOK_CHATS = "share_to_facebook_chats"
    const val HIDE_NAV_TABS = "hide_nav_tabs"
    const val HIDE_REELS_TAB = "hide_reels_tab"
    const val MARKETPLACE_ONLY_MODE = "marketplace_only_mode"
    const val OPEN_ON_CHOSEN_TAB = "open_on_chosen_tab"
    const val TAB_BAR_LAYOUT_CONTROL = "tab_bar_layout_control"
    const val REMOVE_MARKETPLACE_GAP = "remove_marketplace_gap"
    const val HIDE_MENU_PROMOTIONS = "hide_menu_promotions"
    const val MENU_AURORA_AND_SHORTCUTS = "menu_aurora_and_shortcuts"
    const val OPEN_IN_FACEBOOK_SHARE = "open_in_facebook_share"
    const val SHARE_SHEET_CUSTOMIZER = "share_sheet_customizer"

    // 8. Appearance, Typography & Themes (7)
    const val FORCE_DARK_MODE = "force_dark_mode"
    const val CUSTOM_ACCENT_COLOR = "custom_accent_color"
    const val MATERIAL_YOU_THEME = "material_you_theme"
    const val BADGE_LOGO_TAB_COLORS = "badge_logo_tab_colors"
    const val USE_SYSTEM_FONT = "use_system_font"
    const val HOME_HEADER_TEXT = "home_header_text"
    const val CUSTOM_LAUNCHER_ICON = "custom_launcher_icon"

    // 9. Privacy & Anti-Tracking (13)
    const val BLOCK_AD_TELEMETRY = "block_ad_telemetry"
    const val BLOCK_SCREENSHOT_DETECTION = "block_screenshot_detection"
    const val SANITIZE_SHARING_LINKS = "sanitize_sharing_links"
    const val OPEN_LINKS_EXTERNALLY = "open_links_externally"
    const val ALLOW_SCREENSHOTS = "allow_screenshots"
    const val HIDE_CHAT_READ_RECEIPTS = "hide_chat_read_receipts"
    const val HIDE_TYPING_INDICATOR = "hide_typing_indicator"
    const val DONT_SAVE_SEARCH_HISTORY = "dont_save_search_history"
    const val DONT_SEND_REEL_WATCH_HISTORY = "dont_send_reel_watch_history"
    const val SKIP_LOCATION_PROMPTS = "skip_location_prompts"
    const val VIEW_STORIES_ANONYMOUSLY = "view_stories_anonymously"
    const val ORIGINAL_CHAT_MEDIA = "original_chat_media"
    const val HOLD_ANALYTICS_SENSOR_UPLOADS = "hold_analytics_sensor_uploads"

    // 10. Display, Media & Navigation (10)
    const val DISABLE_HDR_BRIGHTNESS = "disable_hdr_brightness"
    const val LIQUID_GLASS_TAB_BAR = "liquid_glass_tab_bar"
    const val UPLOAD_STORIES_HD = "upload_stories_hd"
    const val LONGER_STORY_MUSIC = "longer_story_music"
    const val SAVE_FILES_TO_DOWNLOADS = "save_files_to_downloads"
    const val TAG_SUGGESTIONS_ONLY_AT = "tag_suggestions_only_at"
    const val HIDE_REELS_TAB_DOT = "hide_reels_tab_dot"
    const val HIDE_TAB_BADGES = "hide_tab_badges"
    const val SELLER_VIEW_PROFILE = "seller_view_profile"
    const val HIDE_GET_MESSENGER_CARD = "hide_get_messenger_card"

    // 11. System, Security & Coexistence (15)
    const val AMOLED_DARK_THEME = "amoled_dark_theme"
    const val OLED_DIMMER_120HZ = "oled_dimmer_120hz"
    const val BIOMETRIC_APP_LOCK = "biometric_app_lock"
    const val FLOATING_PILL_BACK_GUARD = "floating_pill_back_guard"
    const val TURN_OFF_HAPTICS = "turn_off_haptics"
    const val USE_SYSTEM_EMOJI = "use_system_emoji"
    const val STOP_UPDATE_PROMPTS = "stop_update_prompts"
    const val DISABLE_PLAY_STORE_UPDATES = "disable_play_store_updates"
    const val COEXIST_META_RESTORE_TRUST = "coexist_meta_restore_trust"
    const val FIX_INTERNAL_LINKS = "fix_internal_links"
    const val CHANGE_PACKAGE_NAME = "change_package_name"
    const val HIDE_META_UPSELLS = "hide_meta_upsells"
    const val DISABLE_SCREEN_TRANSITIONS = "disable_screen_transitions"
    const val X86_TRANSLATED_START = "x86_translated_start"
    const val OPTIMIZE_SUPPRESS_GC_STALLS = "optimize_suppress_gc_stalls"

    // 12. KazeXor Original Innovations (12)
    const val FB_FOCUS_READING_MODE = "fb_focus_reading_mode"
    const val FB_LOCAL_BOOKMARK_VAULT = "fb_local_bookmark_vault"
    const val FB_DOOMSCROLL_GUARD = "fb_doomscroll_guard"
    const val FB_QUIET_HOURS_SCHEDULER = "fb_quiet_hours_scheduler"
    const val FB_SPOILER_SHIELD_MUTES = "fb_spoiler_shield_mutes"
    const val FB_UPLOAD_EXIF_STRIPPER = "fb_upload_exif_stripper"
    const val FB_MEDIA_AUDIO_TOOLS = "fb_media_audio_tools"
    const val FB_LINK_FORENSICS_SHEET = "fb_link_forensics_sheet"
    const val FB_FEED_FOCUS_LENSES = "fb_feed_focus_lenses"
    const val FB_BATTERY_THERMAL_GOVERNOR = "fb_battery_thermal_governor"
    const val FB_SMART_CACHE_TRIMMER = "fb_smart_cache_trimmer"
    const val FB_A11Y_ERGONOMICS = "fb_a11y_ergonomics"

    // 13. Wave P Fresh Upstream Sync (HushFacebook Dec 7-8, 2026) (7)
    const val FB_HIDE_LOW_LIKE_REELS = "fb_hide_low_like_reels"
    const val FB_APP_ICON_IN_RECENTS = "fb_app_icon_in_recents"
    const val FB_VIEW_ONLY_COMMENTS = "fb_view_only_comments"
    const val FB_HIDE_STARS_SUPPORT_PILL = "fb_hide_stars_support_pill"
    const val FB_LIKES_REACTIONS_SHORTCUT = "fb_likes_reactions_shortcut"
    const val FB_ROUTE_IG_LINKS_TO_CLONE = "fb_route_ig_links_to_clone"
    const val FB_META_VISIBILITY_AUDIT_LIST = "fb_meta_visibility_audit_list"

    // 14. Wave V Parity & Original Capabilities (12)
    const val FB_BOTTOM_ANCHORED_TAB_BAR = "fb_bottom_anchored_tab_bar"
    const val FB_COMMENT_SHEET_COMPACT_OPTIONS = "fb_comment_sheet_compact_options"
    const val FB_HIDE_MARKETPLACE_WATCH_BANNERS = "fb_hide_marketplace_watch_banners"
    const val FB_MEDIA_CDN_QUALITY_PREFERENCE = "fb_media_cdn_quality_preference"
    const val FB_STORY_HOLD_PAUSE_SENSITIVITY = "fb_story_hold_pause_sensitivity"
    const val FB_HIDE_PYMK_GROUPS_SEARCH = "fb_hide_pymk_groups_search"
    const val FB_QUICK_COPY_POST_CLEAN = "fb_quick_copy_post_clean"
    const val FB_COMPACT_COMMENT_REPLIES = "fb_compact_comment_replies"
    const val FB_AUTO_MUTE_CELLULAR_VIDEOS = "fb_auto_mute_cellular_videos"
    const val FB_HIDE_CREATE_STORY_REEL_CARDS = "fb_hide_create_story_reel_cards"
    const val FB_LOW_RAM_IMAGE_DECODE_CAP = "fb_low_ram_image_decode_cap"
    const val FB_FEED_SCROLL_POSITION_BOOKMARK = "fb_feed_scroll_position_bookmark"

    val ALL: List<String> = listOf(
        // 1. Ads (11)
        HIDE_SPONSORED_POSTS,
        HIDE_SPONSORED_STORIES,
        BLOCK_AD_PREFETCH,
        DISABLE_AUDIENCE_NETWORK,
        BLOCK_INSTANT_GAMES_ADS,
        HIDE_SPONSORED_PROFILE_POSTS,
        BLOCK_PROMO_NOTIFICATIONS,
        HIDE_SPONSORED_REELS,
        HIDE_SPONSORED_MARKETPLACE,
        HIDE_SPONSORED_SEARCH,
        HIDE_AFFILIATE_LINKS,
        // 2. Feed & AI (28)
        HIDE_SUGGESTED_POSTS,
        HIDE_FEED_REELS,
        HIDE_META_AI,
        HIDE_STORIES_TRAY,
        HIDE_MEMORIES_CARDS,
        BLOCK_RETURN_REFRESH,
        HIDE_POSTS_BY_KEYWORDS,
        FOLLOWING_FEED_HOME,
        HIDE_SEEN_POSTS,
        KEEP_POST_DATES,
        HIDE_META_AI_COMMENT_SUMMARIES,
        HIDE_CARRIER_BANNERS,
        HIDE_REEL_INTEREST_PROMPTS,
        HIDE_AI_DETECTED_POSTS,
        HIDE_META_AI_POST_QUESTIONS,
        HIDE_META_AI_SEARCH,
        ADVANCED_FEED_FILTERS,
        HIDE_POST_PROMPTS,
        SHOW_FULL_POST_TEXT,
        FOLD_LONG_TEXT,
        DISABLE_AUTO_TRANSLATION,
        SEE_WHO_SHARED,
        FEED_PHOTO_CAROUSEL,
        HIDE_FEEDS_HEADER,
        POST_ACTION_BUTTONS,
        POST_MENU_ITEMS_FILTER,
        CONFIRM_LIKE_FOLLOW,
        PROFILE_PICTURES_STYLE,
        // 3. Downloads (4)
        DOWNLOAD_PHOTO,
        DOWNLOAD_VIDEO,
        DOWNLOAD_REEL,
        DOWNLOAD_STORY,
        // 4. Video & Audio (11)
        VIDEO_BACKGROUND_PLAY,
        VIDEO_PICTURE_IN_PICTURE,
        DEFAULT_PLAYBACK_QUALITY,
        KEEP_FEED_VIDEOS_MUTED,
        VIDEO_TAP_TO_PLAY,
        RESUME_LONG_VIDEOS,
        VIDEO_BUFFER_TUNING,
        VIDEO_FRAME_STEP,
        VIDEO_SKIP_SILENCE,
        PINCH_TO_ZOOM,
        KEEP_PROGRESS_BAR,
        // 5. Reels & Stories (16)
        DISABLE_DOUBLE_TAP_LIKE,
        REELS_DOUBLE_TAP_SKIP,
        REELS_HOLD_2X_SPEED,
        KEEP_REEL_SPEED,
        REELS_TAP_SHOWS_CONTROLS,
        NEWEST_REELS_FIRST,
        REELS_POST_GESTURES,
        CLEANUP_REELS_OVERLAYS,
        REELS_PLAYBACK_BEHAVIOR,
        REELS_FEED_QUALITY_FILTER,
        STOP_STORY_AUTO_ADVANCE,
        STORY_VIEWER_TAPS,
        HIDE_STORY_RINGS,
        HIDE_SUGGESTED_STORIES,
        ROUND_STORIES_TRAY,
        CLEANUP_STORY_VIEWER,
        // 6. Comments, Search & Profiles (10)
        DEFAULT_COMMENT_ORDER,
        FULL_HEIGHT_COMMENTS,
        COMMENT_COMPOSER_CLEANUP,
        COMMENT_ACTIONS_THREADS,
        SEARCH_DATE_RANGE,
        SEARCH_POSTS_TAB,
        PROFILE_SEARCH_SHORTCUT,
        SEARCH_SAVED_BUTTON,
        HIDE_PROFILE_NOTES,
        LOCAL_FRIENDS_DIFF,
        // 7. Chats, Nav, Menu & Share (14)
        CLEANUP_CHAT_LIST,
        OPEN_MESSENGER_ROUTING,
        LOCAL_CHAT_BACKGROUND,
        SHARE_TO_FACEBOOK_CHATS,
        HIDE_NAV_TABS,
        HIDE_REELS_TAB,
        MARKETPLACE_ONLY_MODE,
        OPEN_ON_CHOSEN_TAB,
        TAB_BAR_LAYOUT_CONTROL,
        REMOVE_MARKETPLACE_GAP,
        HIDE_MENU_PROMOTIONS,
        MENU_AURORA_AND_SHORTCUTS,
        OPEN_IN_FACEBOOK_SHARE,
        SHARE_SHEET_CUSTOMIZER,
        // 8. Appearance (7)
        FORCE_DARK_MODE,
        CUSTOM_ACCENT_COLOR,
        MATERIAL_YOU_THEME,
        BADGE_LOGO_TAB_COLORS,
        USE_SYSTEM_FONT,
        HOME_HEADER_TEXT,
        CUSTOM_LAUNCHER_ICON,
        // 9. Privacy (13)
        BLOCK_AD_TELEMETRY,
        BLOCK_SCREENSHOT_DETECTION,
        SANITIZE_SHARING_LINKS,
        OPEN_LINKS_EXTERNALLY,
        ALLOW_SCREENSHOTS,
        HIDE_CHAT_READ_RECEIPTS,
        HIDE_TYPING_INDICATOR,
        DONT_SAVE_SEARCH_HISTORY,
        DONT_SEND_REEL_WATCH_HISTORY,
        SKIP_LOCATION_PROMPTS,
        VIEW_STORIES_ANONYMOUSLY,
        ORIGINAL_CHAT_MEDIA,
        HOLD_ANALYTICS_SENSOR_UPLOADS,
        // 10. Display & Media (10)
        DISABLE_HDR_BRIGHTNESS,
        LIQUID_GLASS_TAB_BAR,
        UPLOAD_STORIES_HD,
        LONGER_STORY_MUSIC,
        SAVE_FILES_TO_DOWNLOADS,
        TAG_SUGGESTIONS_ONLY_AT,
        HIDE_REELS_TAB_DOT,
        HIDE_TAB_BADGES,
        SELLER_VIEW_PROFILE,
        HIDE_GET_MESSENGER_CARD,
        // 11. System & Coexist (15)
        AMOLED_DARK_THEME,
        OLED_DIMMER_120HZ,
        BIOMETRIC_APP_LOCK,
        FLOATING_PILL_BACK_GUARD,
        TURN_OFF_HAPTICS,
        USE_SYSTEM_EMOJI,
        STOP_UPDATE_PROMPTS,
        DISABLE_PLAY_STORE_UPDATES,
        COEXIST_META_RESTORE_TRUST,
        FIX_INTERNAL_LINKS,
        CHANGE_PACKAGE_NAME,
        HIDE_META_UPSELLS,
        DISABLE_SCREEN_TRANSITIONS,
        X86_TRANSLATED_START,
        OPTIMIZE_SUPPRESS_GC_STALLS,
        // 12. KazeXor Original Innovations (12)
        FB_FOCUS_READING_MODE,
        FB_LOCAL_BOOKMARK_VAULT,
        FB_DOOMSCROLL_GUARD,
        FB_QUIET_HOURS_SCHEDULER,
        FB_SPOILER_SHIELD_MUTES,
        FB_UPLOAD_EXIF_STRIPPER,
        FB_MEDIA_AUDIO_TOOLS,
        FB_LINK_FORENSICS_SHEET,
        FB_FEED_FOCUS_LENSES,
        FB_BATTERY_THERMAL_GOVERNOR,
        FB_SMART_CACHE_TRIMMER,
        FB_A11Y_ERGONOMICS,
        // 13. Wave P Fresh Upstream Sync (7)
        FB_HIDE_LOW_LIKE_REELS,
        FB_APP_ICON_IN_RECENTS,
        FB_VIEW_ONLY_COMMENTS,
        FB_HIDE_STARS_SUPPORT_PILL,
        FB_LIKES_REACTIONS_SHORTCUT,
        FB_ROUTE_IG_LINKS_TO_CLONE,
        FB_META_VISIBILITY_AUDIT_LIST,
        // 14. Wave V Parity & Original Capabilities (12)
        FB_BOTTOM_ANCHORED_TAB_BAR,
        FB_COMMENT_SHEET_COMPACT_OPTIONS,
        FB_HIDE_MARKETPLACE_WATCH_BANNERS,
        FB_MEDIA_CDN_QUALITY_PREFERENCE,
        FB_STORY_HOLD_PAUSE_SENSITIVITY,
        FB_HIDE_PYMK_GROUPS_SEARCH,
        FB_QUICK_COPY_POST_CLEAN,
        FB_COMPACT_COMMENT_REPLIES,
        FB_AUTO_MUTE_CELLULAR_VIDEOS,
        FB_HIDE_CREATE_STORY_REEL_CARDS,
        FB_LOW_RAM_IMAGE_DECODE_CAP,
        FB_FEED_SCROLL_POSITION_BOOKMARK,
    )
}
