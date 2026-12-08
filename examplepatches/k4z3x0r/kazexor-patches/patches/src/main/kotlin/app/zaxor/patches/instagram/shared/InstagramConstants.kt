// patches/src/main/kotlin/app/zaxor/patches/instagram/shared/InstagramConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Instagram X0R compatibility metadata & 101 feature IDs

package app.zaxor.patches.instagram.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object InstagramConstants {
    const val PACKAGE_NAME = "com.instagram.android"
    const val EXTENSION_FILE = "extensions/instagram.mpe"

    const val CATEGORY_SETUP = "Setup & Coexistence"
    const val CATEGORY_SETTINGS = "Settings & Power Tools"
    const val CATEGORY_PRIVACY = "Privacy & Ghost Mode"
    const val CATEGORY_ADS_AI = "Ads & Meta AI"
    const val CATEGORY_FEED = "Feed & Distraction-Free"
    const val CATEGORY_REELS = "Reels Controls"
    const val CATEGORY_STORIES = "Stories Controls"
    const val CATEGORY_DM = "Direct Messages"
    const val CATEGORY_MEDIA = "Media, Instants & Creation"
    const val CATEGORY_APPEARANCE = "Appearance & Display"
    const val CATEGORY_TRACKING = "Telemetry & System"

    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/instagram/"
    const val RUNTIME_CLASS = "${EXTENSION_PREFIX}InstagramRuntime;"
    const val SETTINGS_CLASS = "${EXTENSION_PREFIX}InstagramSettings;"
    const val SIGNATURE_CLASS = "${EXTENSION_PREFIX}InstagramSignature;"
    const val NETWORK_FEED_CLASS = "${EXTENSION_PREFIX}InstagramNetworkAndFeedHelpers;"
    const val PRIVACY_DM_CLASS = "${EXTENSION_PREFIX}InstagramPrivacyAndDmHelpers;"
    const val MEDIA_CLASS = "${EXTENSION_PREFIX}InstagramMediaAndCreationHelpers;"
    const val APPEARANCE_CLASS = "${EXTENSION_PREFIX}InstagramAppearanceAndSystemHelpers;"
    const val INTERACTION_GUARDS_CLASS = "${EXTENSION_PREFIX}InstagramInteractionGuards;"
    const val SUPERSET_HOOKS_CLASS = "${EXTENSION_PREFIX}InstagramSupersetHooks;"

    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.instagram.InstagramSettingsActivity"

    const val APP_CLASS = "Lcom/instagram/app/InstagramAppShell;"
    const val COMPONENT_FACTORY_CLASS = "Lcom/instagram/process/instagram/Ig4aAppComponentFactory;"
    const val MAIN_ACTIVITY_CLASS = "Lcom/instagram/mainactivity/InstagramMainActivity;"
    const val TIGON_SERVICE_LAYER = "Lcom/instagram/api/tigon/TigonServiceLayer;"
    const val USER_SESSION = "Lcom/instagram/common/session/UserSession;"
    const val MEDIA_CLASS_IG = "Lcom/instagram/feed/media/Media;"
    const val USER_CLASS_IG = "Lcom/instagram/user/model/User;"
    const val MEDIA_OPTION = "Lcom/instagram/feed/media/mediaoption/MediaOption\$Option;"
    const val FRAGMENT_ACTIVITY = "Landroidx/fragment/app/FragmentActivity;"
    const val BASE_PRISM_COLORS = "Lcom/instagram/compose/core/theme/BasePrismColors;"
    const val BASE_PRISM_COLORS_V2 = "Lcom/instagram/compose/core/theme/BasePrismColorsV2;"
    const val LIVE_TREE_JNI = "Lcom/instagram/pando/livetree/LiveTreeJNI;"

    // Verified official Meta signing certificates for com.instagram.android (apksigner verify --print-certs)
    const val IG_CERT_SHA256_ROTATED =
        "3a10c50c18ba937506c2875e9047be74f8fd8b86fae2ff9feaa50a81fcb4c014"
    const val IG_CERT_SHA256_LEGACY =
        "5f3e50f435583c9ae626302a71f7340044087a7e2c60adacfc254205a993e305"

    val COMPATIBILITY_INSTAGRAM = Compatibility(
        name = "Instagram",
        packageName = PACKAGE_NAME,
        description = "Instagram X0R — 128 non-root modular patches: Ghost Mode (incl. Blend & Gallery GPS privacy), verified MediaStore HD & DM voice downloads, VP9-over-AV1 preference, KeepInChat View Once replay, Ad & Meta AI & Plus Upsell removal, Advertising ID stripping, Skip contacts/location popups, Hide Instants, Primary/General tabs, Split Notes row, Hide Community Standards reminder, Loop Story, Smooth story opening, Exact story timestamps, Pinch zoom Reels, Keep Reels & Home top bars, Hide 2x popup, Hide activity bubbles, Hide profile Notes, Stop tab swiping, Open comments without keyboard, Back leaves Home, Hide post audio/tag icons, Hide comment emoji row, EXIF/GPS upload scrubber, Confirm guards, Profile Follows-You badge, TextureView Glass over videos, x86 translated start fix, PBKDF2 + Biometric App Lock, per-app ProxySelector, AMOLED & Accent Studio, and bilingual VI/EN Obsidian Aurora Glass hub.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE1306C,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(IG_CERT_SHA256_ROTATED, IG_CERT_SHA256_LEGACY),
        targets = listOf(
            AppTarget(version = "457.0.0.55.73", minSdk = 28),
            AppTarget(version = null, isExperimental = true, minSdk = 28),
        ),
    )
}

/**
 * All 127 Feature IDs synced 1:1 with Java {@code InstagramPatchFeature}
 * (enforced strictly by {@code InstagramExtensionSyncTest}).
 */
internal object InstagramFeatureId {
    // 1. Setup, Coexistence & Integrity (7)
    const val RESTORE_TRUST = "restore_trust"
    const val INSTALL_BESIDE_META_APPS = "install_beside_meta_apps"
    const val REMOVE_BUILD_EXPIRED_POPUP = "remove_build_expired_popup"
    const val DISABLE_PLAY_AUTO_UPDATES = "disable_play_auto_updates"
    const val CLONE_INSTAGRAM = "clone_instagram"
    const val GMSCORE_SUPPORT = "gmscore_support"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val TRANSLATED_START_X86 = "translated_start_x86"

    // 2. Power Tools & Diagnostics (4)
    const val UNLOCK_DEVELOPER_OPTIONS = "unlock_developer_options"
    const val MOBILECONFIG_OVERRIDE_ENGINE = "mobileconfig_override_engine"
    const val CLEAR_MEDIA_CACHE_TOOL = "clear_media_cache_tool"
    const val OFFLINE_USAGE_INSIGHTS = "offline_usage_insights"

    // 3. Privacy & Ghost Mode (16)
    const val GHOST_STORIES = "ghost_stories"
    const val GHOST_LIVE = "ghost_live"
    const val GHOST_DM_SEEN = "ghost_dm_seen"
    const val MARK_READ_AFTER_REPLY = "mark_read_after_reply"
    const val GHOST_TYPING = "ghost_typing"
    const val GHOST_ONLINE_STATUS = "ghost_online_status"
    const val GHOST_INSTANTS = "ghost_instants"
    const val GHOST_DM_VISUAL_MEDIA = "ghost_dm_visual_media"
    const val GHOST_FEED_HISTORY = "ghost_feed_history"
    const val BLOCK_SCREENSHOT_DETECTION = "block_screenshot_detection"
    const val ALLOW_SCREENSHOTS = "allow_screenshots"
    const val SANITIZE_SHARE_LINKS = "sanitize_share_links"
    const val CUSTOM_SHARING_DOMAIN = "custom_sharing_domain"
    const val OPEN_LINKS_EXTERNALLY = "open_links_externally"
    const val APP_BIOMETRIC_LOCK = "app_biometric_lock"
    const val APP_PROXY_ROUTER = "app_proxy_router"
    const val CONFIRM_BEFORE_FOLLOW = "confirm_before_follow"
    const val DONT_SAVE_RECENT_SEARCHES = "dont_save_recent_searches"
    const val HIDE_GALLERY_LOCATIONS = "hide_gallery_locations"
    const val GHOST_BLEND_VISITS = "ghost_blend_visits"

    // 4. Ads, Sponsorships & Meta AI (10)
    const val HIDE_FEED_ADS = "hide_feed_ads"
    const val HIDE_REELS_STORIES_ADS = "hide_reels_stories_ads"
    const val HIDE_SUGGESTED_POSTS = "hide_suggested_posts"
    const val HIDE_PAID_PARTNERSHIPS = "hide_paid_partnerships"
    const val HIDE_META_AI = "hide_meta_ai"
    const val HIDE_AI_LABELED_CONTENT = "hide_ai_labeled_content"
    const val HIDE_MADE_WITH_EDITS = "hide_made_with_edits"
    const val HIDE_AD_DATA_REMINDERS = "hide_ad_data_reminders"
    const val HIDE_SHOPPING_AND_PROMOS = "hide_shopping_and_promos"
    const val HIDE_NOTIFICATION_PROMPTS = "hide_notification_prompts"

    // 5. Feed, Home & Distraction-Free (8)
    const val LIMIT_FEED_TO_FOLLOWING = "limit_feed_to_following"
    const val HIDE_HOME_FEED = "hide_home_feed"
    const val HIDE_REELS_IN_FEED = "hide_reels_in_feed"
    const val HIDE_EXPLORE_GRID = "hide_explore_grid"
    const val HIDE_STORIES_TRAY = "hide_stories_tray"
    const val HIDE_SUGGESTED_STORIES = "hide_suggested_stories"
    const val HIDE_COMMENTS_EVERYWHERE = "hide_comments_everywhere"
    const val HIDE_LIKE_COUNTS = "hide_like_counts"
    const val DISABLE_DOUBLE_TAP_LIKE = "disable_double_tap_like"
    const val CONFIRM_BEFORE_LIKE = "confirm_before_like"
    const val STOP_SWIPE_TO_CREATE = "stop_swipe_to_create"
    const val HIDE_PROFILE_SUGGESTED_ACCOUNTS = "hide_profile_suggested_accounts"
    const val SKIP_COLLECTIONS_TRAY = "skip_collections_tray"
    const val KEEP_HOME_SCROLL_PLACE = "keep_home_scroll_place"

    // 6. Reels Controls (4)
    const val DISABLE_REELS_COMPLETELY = "disable_reels_completely"
    const val DISABLE_ENDLESS_REELS_SCROLL = "disable_endless_reels_scroll"
    const val KEEP_SCREEN_ON_VIDEO = "keep_screen_on_video"
    const val CONSCIOUS_SCROLL_GATE = "conscious_scroll_gate"
    const val STOP_VIDEO_LOOPING = "stop_video_looping"
    const val DISABLE_VIDEO_AUTOPLAY = "disable_video_autoplay"
    const val START_MEDIA_WITH_SOUND = "start_media_with_sound"

    // 7. Stories Controls (3)
    const val DISABLE_STORY_SWIPE_UP = "disable_story_swipe_up"
    const val STORY_MENTION_INDICATOR = "story_mention_indicator"
    const val DISABLE_HIGHLIGHTS = "disable_highlights"
    const val STOP_STORY_AUTO_ADVANCE = "stop_story_auto_advance"
    const val KEEP_STORIES_PLAYING_ON_ZOOM = "keep_stories_playing_on_zoom"

    // 8. Direct Messages & Chat (6)
    const val KEEP_DM_SCROLL_POSITION = "keep_dm_scroll_position"
    const val HIDE_NOTES_TRAY = "hide_notes_tray"
    const val DISABLE_DISAPPEARING_SWIPE = "disable_disappearing_swipe"
    const val MAKE_EPHEMERAL_PERMANENT = "make_ephemeral_permanent"
    const val HIDE_DM_SUGGESTED_ACCOUNTS = "hide_dm_suggested_accounts"
    const val CHAT_ONLY_MODE = "chat_only_mode"
    const val CONFIRM_BEFORE_CALL = "confirm_before_call"

    // 9. Media Download, Instants & Creation (7)
    const val DOWNLOAD_MEDIA_HD = "download_media_hd"
    const val SAVE_PROFILE_PICTURE = "save_profile_picture"
    const val SAVE_INSTANTS_MEDIA = "save_instants_media"
    const val EXTERNAL_DOWNLOADER_HANDOFF = "external_downloader_handoff"
    const val FULL_RESOLUTION_UPLOADS = "full_resolution_uploads"
    const val PRESERVE_POST_CAPTION = "preserve_post_caption"
    const val PASSIVE_FOLLOWER_TRACKER = "passive_follower_tracker"
    const val DOWNLOAD_DM_VOICE_AND_MEDIA = "download_dm_voice_and_media"
    const val STRIP_UPLOAD_EXIF_GPS = "strip_upload_exif_gps"
    const val PREFER_VP9_OVER_AV1 = "prefer_vp9_over_av1"

    // 10. Navigation, Appearance & Display (9)
    const val AMOLED_PURE_BLACK = "amoled_pure_black"
    const val ACCENT_COLOR_STUDIO = "accent_color_studio"
    const val LIQUID_GLASS_TAB_BAR = "liquid_glass_tab_bar"
    const val CUSTOMIZE_NAV_TABS = "customize_nav_tabs"
    const val FORCE_SDR_DISPLAY = "force_sdr_display"
    const val SCREEN_REFRESH_RATE = "screen_refresh_rate"
    const val AMOLED_NIGHT_DIMMER = "amoled_night_dimmer"
    const val CUSTOM_HOME_HEADER = "custom_home_header"
    const val HIDE_INSTAGRAM_POPUPS = "hide_instagram_popups"
    const val HIDE_PROFILE_THREADS_BUTTON = "hide_profile_threads_button"
    const val ALLOW_LANDSCAPE_SPLIT_SCREEN = "allow_landscape_split_screen"
    const val SHOW_FOLLOWS_YOU_BADGE = "show_follows_you_badge"
    const val VIDEO_TEXTURE_GLASS = "video_texture_glass"
    const val REMOVE_BOTTOM_SPACE = "remove_bottom_space"

    // 11. Telemetry, Notifications & System (5)
    const val BLOCK_TELEMETRY_TRACKERS = "block_telemetry_trackers"
    const val BLOCK_CRASH_DIAGNOSTICS = "block_crash_diagnostics"
    const val FORCE_NOTIFICATION_GROUPING = "force_notification_grouping"
    const val STOP_BACKGROUND_WAKEUPS = "stop_background_wakeups"
    const val HIDE_CLUTTER_UFI_BUTTONS = "hide_clutter_ufi_buttons"
    const val DISABLE_HAPTICS = "disable_haptics"
    const val DOUBLE_BACK_EXIT = "double_back_exit"
    const val FIX_NOTIFICATION_REGISTRATION_CRASH = "fix_notification_registration_crash"

    // 12. Wave M Superset Expansion (20)
    const val HIDE_INSTANTS = "hide_instants"
    const val INBOX_TABS = "inbox_tabs"
    const val SPLIT_NOTES_ROW = "split_notes_row"
    const val HIDE_KINDNESS_REMINDER = "hide_kindness_reminder"
    const val HIDE_PLUS_UPSELL = "hide_plus_upsell"
    const val SKIP_SETUP_POPUPS = "skip_setup_popups"
    const val LOOP_STORY = "loop_story"
    const val SMOOTH_STORY_OPEN = "smooth_story_open"
    const val SHOW_STORY_EXACT_TIME = "show_story_exact_time"
    const val PINCH_ZOOM_REELS = "pinch_zoom_reels"
    const val KEEP_REELS_TOP_BAR = "keep_reels_top_bar"
    const val HIDE_REEL_FAST_PLAY_LABEL = "hide_reel_fast_play_label"
    const val HIDE_ACTIVITY_BUBBLES = "hide_activity_bubbles"
    const val HIDE_PROFILE_NOTES = "hide_profile_notes"
    const val STOP_TAB_SWIPING = "stop_tab_swiping"
    const val OPEN_COMMENTS_NO_KEYBOARD = "open_comments_no_keyboard"
    const val KEEP_HOME_TOP_BAR = "keep_home_top_bar"
    const val BACK_LEAVES_HOME = "back_leaves_home"
    const val HIDE_FEED_AUDIO_ICON = "hide_feed_audio_icon"
    const val HIDE_COMMENT_EMOJI_ROW = "hide_comment_emoji_row"
}
