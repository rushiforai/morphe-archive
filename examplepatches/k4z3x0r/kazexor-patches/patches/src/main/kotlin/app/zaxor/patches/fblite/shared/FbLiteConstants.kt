/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/fblite/shared/FbLiteConstants.kt
// Kotlin / Morphe Patcher / Clean-Room Facebook Lite Aurora constants & 50 feature IDs

package app.zaxor.patches.fblite.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object FbLiteConstants {
    const val PACKAGE_FBLITE = "com.facebook.lite"
    const val CLONE_PACKAGE_FBLITE = "com.facebook.lite.x0r"
    const val EXTENSION_FILE = "extensions/fblite.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/fblite/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}FbLiteHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.fblite.FbLiteSettingsActivity"
    const val APP_SHELL_TYPE = "Lcom/facebook/lite/ClientApplicationSplittedShell;"
    const val COMPONENT_FACTORY_TYPE = "Lcom/facebook/lite/splitdex/StartupAppComponentFactory;"
    const val CLASS_TRACING_LOGGER_FBLITE_TYPE =
        "Lcom/facebook/common/dextricks/classtracing/logger/ClassTracingLoggerFbLite;"
    const val CLASS_COVERAGE_LOGGER_TYPE =
        "Lcom/facebook/common/dextricks/coverage/logger/ClassCoverageLogger;"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_PRIVACY = "01 · Privacy & Ghost Mode"
    const val CATEGORY_ADS_FEED = "02 · Ads & Feed Declutter"
    const val CATEGORY_MEDIA_UX = "03 · Media & UX Tools"
    const val CATEGORY_APPEARANCE = "04 · Appearance & Themes"
    const val CATEGORY_SECURITY = "05 · Security & Vault"
    const val CATEGORY_SETUP = "06 · Setup & Coexistence"

    val COMPATIBILITY_FBLITE = Compatibility(
        name = "Facebook Lite",
        packageName = PACKAGE_FBLITE,
        appIconColor = 0x1877F2,
        targets = listOf(
            AppTarget(version = "543.0.0.6.108", minSdk = 26),
        ),
    )
}

internal object FbLiteFeatureId {
    const val SETTINGS_HUB = "fblite_settings_hub"
    const val EXTERNAL_BROWSER = "fblite_external_browser"
    const val LINK_TRACKING_STRIPPER = "fblite_link_tracking_stripper"
    const val TELEMETRY_OXYGEN_SHIELD = "fblite_telemetry_oxygen_shield"
    const val ZERO_RATED_GUARD = "fblite_zero_rated_guard"
    const val BIOMETRIC_APP_LOCK = "fblite_biometric_app_lock"
    const val RECENTS_PRIVACY_VEIL = "fblite_recents_privacy_veil"
    const val SPONSORED_FILTER = "fblite_sponsored_filter"
    const val META_AI_PURGE = "fblite_meta_ai_purge"
    const val PYMK_HIDER = "fblite_pymk_hider"
    const val KEYWORD_FILTER = "fblite_keyword_filter"
    const val UPSELL_BLOCKER = "fblite_upsell_blocker"
    const val OLED_BLACK = "fblite_oled_black"
    const val BEDTIME_DIMMER = "fblite_bedtime_dimmer"
    const val REFRESH_120HZ = "fblite_refresh_120hz"
    const val FONT_SCALE = "fblite_font_scale"
    const val KEEP_SCREEN_AWAKE = "fblite_keep_screen_awake"
    const val VIDEO_AUTO_MUTE = "fblite_video_auto_mute"
    const val EAR_VOLUME_CEILING = "fblite_ear_volume_ceiling"
    const val DOUBLE_BACK_EXIT = "fblite_double_back_exit"
    const val COLDSTART_DEV_LAB = "fblite_coldstart_dev_lab"
    const val CLONE_PACKAGE = "fblite_clone_package"
    const val CUSTOM_APP_NAME = "fblite_custom_app_name"
    const val PLAY_STORE_SHIELD = "fblite_play_store_shield"
    const val META_COEXISTENCE = "fblite_meta_coexistence"
    const val REELS_DOUBLE_TAP_SEEK = "fblite_reels_double_tap_seek"
    const val SHORT_VIDEO_SCRUBBER = "fblite_short_video_scrubber"
    const val MEDIA_DOWNLOAD_AUTONEXT = "fblite_media_download_autonext"
    const val DIRECT_CREATOR_PROFILE = "fblite_direct_creator_profile"
    const val SYSTEM_FONT_OVERRIDE = "fblite_system_font_override"
    const val COPY_TRANSLATE_STUDIO = "fblite_copy_translate_studio"
    const val DOOMSCROLL_GUARD = "fblite_doomscroll_guard"
    const val CALL_CONFIRM_SHIELD = "fblite_call_confirm_shield"
    const val NAVBAR_DECLUTTER = "fblite_navbar_declutter"
    const val UPDATE_CONSENT_SILENCER = "fblite_update_consent_silencer"
    const val BADGE_PROMO_KILLER = "fblite_badge_promo_killer"
    const val AUTO_CACHE_CLEANER = "fblite_auto_cache_cleaner"
    const val SCREENCAST_GUARD = "fblite_screencast_guard"
    const val STRICT_PERMISSION_STRIPPER = "fblite_strict_permission_stripper"
    const val TIER2_GHOST_SEEN = "fblite_tier2_ghost_seen"
    const val TIER2_PROTOCOL_ADS = "fblite_tier2_protocol_ads"
    const val TIER2_C2PA_STRIPPER = "fblite_tier2_c2pa_stripper"
    const val TIER2_PROTOCOL_PYMK = "fblite_tier2_protocol_pymk"
    const val TIER2_PROTOCOL_META_AI = "fblite_tier2_protocol_meta_ai"
    const val TIER2_IMPRESSION_TELEMETRY = "fblite_tier2_impression_telemetry"
    const val RECALLED_MESSAGE_VAULT = "fblite_recalled_message_vault"
    const val FORCE_SDR_ANTI_HDR = "fblite_force_sdr_anti_hdr"
    const val STORIES_REELS_SHELF_HIDER = "fblite_stories_reels_shelf_hider"
    const val ANTIPHISHING_PUNYCODE_GUARD = "fblite_antiphishing_punycode_guard"
    const val FLIP_TO_HIDE_PANIC = "fblite_flip_to_hide_panic"

    val ALL: List<String> = listOf(
        SETTINGS_HUB,
        EXTERNAL_BROWSER,
        LINK_TRACKING_STRIPPER,
        TELEMETRY_OXYGEN_SHIELD,
        ZERO_RATED_GUARD,
        BIOMETRIC_APP_LOCK,
        RECENTS_PRIVACY_VEIL,
        SPONSORED_FILTER,
        META_AI_PURGE,
        PYMK_HIDER,
        KEYWORD_FILTER,
        UPSELL_BLOCKER,
        OLED_BLACK,
        BEDTIME_DIMMER,
        REFRESH_120HZ,
        FONT_SCALE,
        KEEP_SCREEN_AWAKE,
        VIDEO_AUTO_MUTE,
        EAR_VOLUME_CEILING,
        DOUBLE_BACK_EXIT,
        COLDSTART_DEV_LAB,
        CLONE_PACKAGE,
        CUSTOM_APP_NAME,
        PLAY_STORE_SHIELD,
        META_COEXISTENCE,
        REELS_DOUBLE_TAP_SEEK,
        SHORT_VIDEO_SCRUBBER,
        MEDIA_DOWNLOAD_AUTONEXT,
        DIRECT_CREATOR_PROFILE,
        SYSTEM_FONT_OVERRIDE,
        COPY_TRANSLATE_STUDIO,
        DOOMSCROLL_GUARD,
        CALL_CONFIRM_SHIELD,
        NAVBAR_DECLUTTER,
        UPDATE_CONSENT_SILENCER,
        BADGE_PROMO_KILLER,
        AUTO_CACHE_CLEANER,
        SCREENCAST_GUARD,
        STRICT_PERMISSION_STRIPPER,
        TIER2_GHOST_SEEN,
        TIER2_PROTOCOL_ADS,
        TIER2_C2PA_STRIPPER,
        TIER2_PROTOCOL_PYMK,
        TIER2_PROTOCOL_META_AI,
        TIER2_IMPRESSION_TELEMETRY,
        RECALLED_MESSAGE_VAULT,
        FORCE_SDR_ANTI_HDR,
        STORIES_REELS_SHELF_HIDER,
        ANTIPHISHING_PUNYCODE_GUARD,
        FLIP_TO_HIDE_PANIC,
    )
}
