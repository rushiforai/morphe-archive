/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/facebook/shared/FacebookConstants.kt
// Kotlin / Morphe Patcher / Clean-Room Facebook 590.1.0.55.111 constants & 52 feature IDs

package app.zaxor.patches.facebook.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object FacebookConstants {
    const val PACKAGE_FACEBOOK = "com.facebook.katana"
    const val CLONE_PACKAGE_FACEBOOK = "com.facebook.katana.x0r"
    const val EXTENSION_FILE = "extensions/facebook.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/facebook/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}FacebookHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.facebook.FacebookSettingsActivity"
    const val APP_CLASS = "Lcom/facebook/katana/app/FacebookApplication;"
    const val FB_USER_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"
    const val TIGON_REQUEST_BUILDER = "Lcom/facebook/tigon/iface/TigonRequestBuilder;"
    const val BROWSER_LITE_ACTIVITY = "Lcom/facebook/browser/lite/BrowserLiteActivity;"
    const val BROWSER_LITE_SHEET_ACTIVITY = "Lcom/facebook/browser/lite/BrowserLiteInMainProcessBottomSheetActivity;"
    const val BROWSER_LITE_DI_ACTIVITY = "Lcom/facebook/browser/litev2/lite/BrowserLiteDIActivity;"
    const val BROWSER_LITE_DI_TRANSPARENT_ACTIVITY = "Lcom/facebook/browser/litev2/lite/BrowserLiteDITransparentActivity;"
    const val ANALYTICS_LOGGER_CLASS = "Lcom/facebook/cameracore/mediapipeline/services/analyticslogger/implementation/AnalyticsLoggerImpl;"
    const val DEFAULT_FALCO_ACS_PROVIDER = "Lcom/facebook/analytics2/logger/interfaces/DefaultFalcoAcsProvider;"
    const val AUDIENCE_NETWORK_EXPORTED_ACTIVITY = "Lcom/facebook/ads/internal/ipc/AudienceNetworkExportedActivity;"
    const val AUDIENCE_NETWORK_ACTIVITY = "Lcom/facebook/ads/AudienceNetworkActivity;"
    const val APP_BADGING_INITIALIZER = "Lcom/facebook/katana/notification/impl/AppBadgingInitializer;"
    const val APP_BADGING_INITIALIZER_LEGACY = "Lcom/facebook/notifications/badging/AppBadgingInitializer;"

    const val CERT_API33 = "911d604446084ca7f4760b775bfc160fa8702441240a7258645d7a72c4312d27"
    const val CERT_LEGACY = "e3f9e1e0cf99d0e56a055ba65e241b3399f7cea524326b0cdd6ec1327ed0fdc1"
    const val CERT_PLAY_LINEAGE = "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_PRIVACY = "01 · Privacy & Stealth"
    const val CATEGORY_FEED = "02 · Feed & Ad Declutter"
    const val CATEGORY_MEDIA_UX = "03 · Appearance & UX"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY_FACEBOOK = Compatibility(
        name = "Facebook",
        packageName = PACKAGE_FACEBOOK,
        description = "Meta Facebook 590.1.0.55.111 with KazeXor 24-patch clean-room Aurora suite: External Browser Redirect, Tracking Link Sanitizer, Anti-Phishing Shield, Sponsored & Meta AI Declutter, OLED Pure Black, 120Hz, Biometric App Lock, and Aurora v6.0 Control Hub.",
        appIconColor = 0x1877F2,
        signatures = setOf(CERT_API33, CERT_LEGACY, CERT_PLAY_LINEAGE),
        targets = listOf(
            AppTarget(version = "590.1.0.55.111", minSdk = 30),
        ),
    )
}

internal object FacebookFeatureId {
    const val SETTINGS_HUB = "fb_settings_hub"
    const val EXTERNAL_BROWSER = "fb_external_browser"
    const val LINK_TRACKING_STRIPPER = "fb_link_tracking_stripper"
    const val ANTIPHISHING_GUARD = "fb_antiphishing_guard"
    const val TELEMETRY_SHIELD = "fb_telemetry_shield"
    const val BIOMETRIC_APP_LOCK = "fb_biometric_app_lock"
    const val RECENTS_PRIVACY_VEIL = "fb_recents_privacy_veil"
    const val FLIP_TO_HIDE_PANIC = "fb_flip_to_hide_panic"
    const val SPONSORED_FILTER = "fb_sponsored_filter"
    const val META_AI_PURGE = "fb_meta_ai_purge"
    const val PYMK_HIDER = "fb_pymk_hider"
    const val REELS_STORIES_HIDER = "fb_reels_stories_hider"
    const val KEYWORD_FILTER = "fb_keyword_filter"
    const val BADGE_PROMO_SILENCER = "fb_badge_promo_silencer"
    const val OLED_BLACK = "fb_oled_black"
    const val BEDTIME_DIMMER = "fb_bedtime_dimmer"
    const val REFRESH_120HZ = "fb_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "fb_keep_screen_awake"
    const val VIDEO_AUDIO_GUARD = "fb_video_audio_guard"
    const val DOOMSCROLL_GUARD = "fb_doomscroll_guard"
    const val DOUBLE_BACK_EXIT = "fb_double_back_exit"
    const val CLONE_PACKAGE = "fb_clone_package"
    const val CUSTOM_APP_NAME = "fb_custom_app_name"
    const val PLAY_STORE_SHIELD = "fb_play_store_shield"
    const val SCREENSHOT_DETECTOR_SHIELD = "fb_screenshot_detector_shield"
    const val SUGGESTED_GROUPS_DECLUTTER = "fb_suggested_groups_declutter"
    const val AUTO_REFRESH_GUARD = "fb_auto_refresh_guard"
    const val QUICK_TEXT_COPY = "fb_quick_text_copy"
    const val REELS_AUTO_MUTE = "fb_reels_auto_mute"
    const val FORCE_HD_PHOTO = "fb_force_hd_photo"
    const val STEALTH_TYPING_STORY_SEEN = "fb_stealth_typing_story_seen"
    const val DISABLE_SWIPE_CAMERA_REELS = "fb_disable_swipe_camera_reels"
    const val COMMENT_SORT_NEWEST = "fb_comment_sort_newest"
    const val SEARCH_SUGGEST_CLEANER = "fb_search_suggest_cleaner"
    const val HIDE_ACTIVE_ONLINE_BAR = "fb_hide_active_online_bar"
    const val DISABLE_FULLSCREEN_WATCH_JUMP = "fb_disable_watch_jump"
    const val HIDE_BOOST_SELLER_NAGS = "fb_hide_boost_seller_nags"
    const val DOMAIN_PREVIEW_TOAST = "fb_domain_preview_toast"
    const val HIDE_MEMORIES_EVENTS_CARDS = "fb_hide_memories_events"
    const val DISABLE_INAPP_NOTIFY_SOUND = "fb_disable_inapp_sound"
    const val COMPACT_COMPOSER_BAR = "fb_compact_composer_bar"
    const val LOW_DATA_CELLULAR_SAVER = "fb_low_data_cellular"
    const val HIDE_REELS_SPONSORED_OVERLAY = "fb_hide_reels_sponsored_overlay"
    const val DISABLE_LIVE_SCROLL_AUDIO = "fb_disable_live_scroll_audio"
    const val CLIPBOARD_LINK_CLEANER = "fb_clipboard_link_cleaner"
    const val DISABLE_SEARCH_VIDEO_AUTOPLAY = "fb_disable_search_video_autoplay"
    const val HIDE_CREATOR_FOLLOW_CARDS = "fb_hide_creator_follow_cards"
    const val COMMENT_PHISHING_LINK_GUARD = "fb_comment_phishing_guard"
    const val META_FAMILY_COEXISTENCE = "fb_meta_family_coexistence"
    const val VIVO_LAUNCHER_BADGE_SYNC = "fb_vivo_launcher_badge_sync"
    const val HD_MEDIA_REELS_SAVER = "fb_hd_media_reels_saver"
    const val LIVE_ICON_NATIVE_LABS = "fb_live_icon_native_labs"
}
