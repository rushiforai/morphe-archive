/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/threads/shared/ThreadsConstants.kt

package app.zaxor.patches.threads.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object ThreadsConstants {
    const val PACKAGE_NAME = "com.instagram.barcelona"
    const val CLONE_PACKAGE_NAME = "com.instagram.barcelona.x0r"
    const val EXTENSION_FILE = "extensions/threads.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/threads/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}ThreadsHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.threads.ThreadsSettingsActivity"
    const val APP_CLASS = "Lcom/instagram/barcelona/app/BarcelonaAppShell;"

    const val CERT_1 = "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"
    const val CERT_2 = "5367570bad488d8da6a0fab78d9766a1a4c23c3c70fac0ad2e91c8f0bd58b432"
    const val CERT_3 = "8f38da6b4dc34b1900353bde4630043198cbe3ef7214151f86679cd000c90500"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_DECLUTTER = "01 · Ad-Free & Declutter"
    const val CATEGORY_PRIVACY = "02 · Privacy & Stealth"
    const val CATEGORY_UX = "03 · Appearance & Hardware UX"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY = Compatibility(
        name = "Threads",
        packageName = PACKAGE_NAME,
        description = "Threads with KazeXor 19-patch clean-room Aurora suite: Ad-ID Removal, Re-Signed Integrity & Notification Fix, Anti-Screenshot Detection, Incognito Search, SIM Spoofer, Video Autoplay/Looping Control, Max Image Quality, Floating Tab Bar, Hold to Repost, Trust User CA, and Aurora v6.0 Control Hub.",
        appIconColor = 0x101010,
        signatures = setOf(CERT_1, CERT_2, CERT_3),
        targets = listOf(
            AppTarget(version = "459.0.0.50.69", minSdk = 28),
        ),
    )
}

internal object ThreadsFeatureId {
    const val SETTINGS_HUB = "th_settings_hub"
    const val EXTERNAL_BROWSER = "th_external_browser"
    const val META_AI_DECLUTTER = "th_meta_ai_declutter"
    const val LINK_SANITIZER = "th_link_sanitizer"
    const val ANTIPHISHING_GUARD = "th_antiphishing_guard"
    const val TELEMETRY_SHIELD = "th_telemetry_shield"
    const val BIOMETRIC_APP_LOCK = "th_biometric_lock"
    const val RECENTS_PRIVACY_VEIL = "th_recents_veil"
    const val FLIP_TO_HIDE_PANIC = "th_flip_panic"
    const val OLED_BLACK = "th_oled_black"
    const val BEDTIME_DIMMER = "th_bedtime_dimmer"
    const val REFRESH_120HZ = "th_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "th_keep_awake"
    const val DOUBLE_BACK_EXIT = "th_double_back_exit"
    const val CLONE_PACKAGE = "th_clone_package"
    const val CUSTOM_APP_NAME = "th_custom_app_name"
    const val PLAY_STORE_SHIELD = "th_play_store_shield"
    const val CROSS_APP_PROMO_HIDER = "th_cross_app_promo_hider"
    const val SUGGESTED_FEED_FILTER = "th_suggested_feed_filter"
    const val SPOILER_MUTE_SHIELD = "th_spoiler_mute_shield"
    const val LINK_SHIM_UNWRAPPER = "th_link_shim_unwrapper"
    const val REPOST_SPAM_DECLUTTER = "th_repost_spam_declutter"
    const val THREAD_UNROLL_COPY = "th_thread_unroll_copy"
    const val MEDIA_CAROUSEL_VOICE_SAVER = "th_media_carousel_voice_saver"
    const val SIMILAR_ACCOUNTS_HIDER = "th_similar_accounts_hider"
    const val HIDE_VANITY_COUNTERS = "th_hide_vanity_counters"
    const val DISABLE_PROFILE_SWIPE = "th_disable_profile_swipe"
    const val EXACT_TIMESTAMP_CLARITY = "th_exact_timestamp_clarity"
    const val DISABLE_AUTOPLAY_CLIPS = "th_disable_autoplay_clips"
    const val HIDE_FEDIVERSE_BANNERS = "th_hide_fediverse_banners"
    const val HIDE_THREAD_STARTER_PROMPTS = "th_hide_starter_prompts"
    const val DISABLE_DOUBLETAP_LIKE = "th_disable_doubletap_like"
    const val QUIET_QUOTE_NOTIFICATIONS = "th_quiet_quote_notifs"
    const val HIDE_RECOMMENDED_REPLIES = "th_hide_recommended_replies"
    const val CLEAN_XMT_SHARE_URL = "th_clean_xmt_share_url"
    const val DISABLE_IG_APP_REDIRECT = "th_disable_ig_app_redirect"
    const val HIDE_IG_CROSSPOST_PROMPT = "th_hide_ig_crosspost_prompt"
    const val DISABLE_TAB_RETAP_REFRESH = "th_disable_tab_retap_refresh"
    const val CLEAN_PROFILE_BIO_LINKS = "th_clean_profile_bio_links"
    const val DISABLE_PRECISE_LOCATION = "th_disable_precise_location"
    const val INCOGNITO_CLIPBOARD = "th_incognito_clipboard"
    const val EXIF_METADATA_SCRUBBER = "th_exif_metadata_scrubber"
    const val ZERO_AD_ID = "th_zero_ad_id"
    const val RESIGNED_INTEGRITY_GUARD = "th_resigned_integrity_guard"
    const val DISABLE_SCREENSHOT_DETECTION = "th_disable_screenshot_detection"
    const val INCOGNITO_SEARCH_HISTORY = "th_incognito_search_history"
    const val SPOOF_SIM_REGION = "th_spoof_sim_region"
    const val BLOCK_BG_FEED_REFRESH = "th_block_bg_feed_refresh"
    const val DISABLE_VIDEO_AUTOPLAY = "th_disable_video_autoplay"
    const val DISABLE_VIDEO_LOOPING = "th_disable_video_looping"
    const val MAX_IMAGE_QUALITY = "th_max_image_quality"
    const val HOLD_TO_REPOST = "th_hold_to_repost"
    const val HIDE_POST_BUTTONS = "th_hide_post_buttons"
    const val FILTER_COMMENTS = "th_filter_comments"
    const val HIDE_GHOST_POST_BUBBLES = "th_hide_ghost_post_bubbles"
    const val HIDE_INTEREST_PROMPTS = "th_hide_interest_prompts"
    const val HIDE_NOTIFICATION_PROMPTS = "th_hide_notification_prompts"
    const val HIDE_CREATE_GROUP_BTN = "th_hide_create_group_btn"
    const val HIDE_INSTAGRAM_BTN = "th_hide_instagram_btn"
    const val FLOATING_TAB_BAR = "th_floating_tab_bar"
    const val FULL_SIZE_PROFILE_PICS = "th_full_size_profile_pics"
    const val REMOVE_SHARE_TARGETS = "th_remove_share_targets"
    const val TRUST_USER_CERTS = "th_trust_user_certs"
    const val CUSTOM_TYPOGRAPHY = "th_custom_typography"
    const val CUSTOM_LAUNCHER_ICON = "th_custom_launcher_icon"
    const val DISABLE_SWIPE_TO_SEARCH = "th_disable_swipe_to_search"
}
