/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/shared/InstagramConstants.kt
// Kotlin / Morphe Patcher / Clean-Room Instagram X0R constants & 31-feature IDs

package app.zaxor.patches.instagram.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object InstagramConstants {
    const val PACKAGE_INSTAGRAM = "com.instagram.android"
    const val CLONE_PACKAGE_INSTAGRAM = "com.instagram.android.x0r"
    const val EXTENSION_FILE = "extensions/instagram.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/instagram/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}InstagramHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.instagram.InstagramSettingsActivity"
    const val APP_SHELL_TYPE = "Lcom/instagram/app/InstagramAppShell;"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PRIVACY = "Privacy"
    const val CATEGORY_ADS_FEED = "Ads & Feed"
    const val CATEGORY_APPEARANCE = "Appearance"
    const val CATEGORY_PLAYBACK = "Playback"
    const val CATEGORY_AUDIO_FOCUS = "Audio & Focus"
    const val CATEGORY_STUDIOS = "Studios"
    const val CATEGORY_SECURITY = "Security"
    const val CATEGORY_SETUP = "Setup"

    val COMPATIBILITY_INSTAGRAM = Compatibility(
        name = "Instagram",
        packageName = PACKAGE_INSTAGRAM,
        appIconColor = 0xE1306C,
        targets = listOf(
            AppTarget(version = "458.0.0.58.163"),
        ),
    )
}

internal object InstagramFeatureId {
    const val SETTINGS_HUB = "ig_settings_hub"
    const val GHOST_STORY_VIEWER = "ig_ghost_story_viewer"
    const val GHOST_DM_READ_RECEIPT = "ig_ghost_dm_read_receipt"
    const val STEALTH_DM_TYPING = "ig_stealth_dm_typing"
    const val EPHEMERAL_SCREENSHOT_SHIELD = "ig_ephemeral_screenshot_shield"
    const val SPONSORED_FEED_REELS = "ig_sponsored_feed_reels"
    const val META_AI_PURGE = "ig_meta_ai_purge"
    const val THREADS_SUPPRESSOR = "ig_threads_suppressor"
    const val SUGGESTED_FOLLOW_HIDER = "ig_suggested_follow_hider"
    const val REELS_TAB_DECLUTTER = "ig_reels_tab_declutter"
    const val CLEAN_SHARE_URLS = "ig_clean_share_urls"
    const val ZERO_AD_ID_TELEMETRY = "ig_zero_ad_id_telemetry"
    const val TRUE_BLACK_OLED = "ig_true_black_oled"
    const val OLED_BEDTIME_VEIL = "ig_oled_bedtime_veil"
    const val REFRESH_120HZ = "ig_refresh_120hz"
    const val CUSTOM_FONT_SCALE = "ig_custom_font_scale"
    const val KEEP_SCREEN_AWAKE = "ig_keep_screen_awake"
    const val DOUBLE_BACK_EXIT = "ig_double_back_exit"
    const val MUTE_UI_HAPTICS = "ig_mute_ui_haptics"
    const val REELS_TOUCH_LOCK_VOL = "ig_reels_touch_lock_vol"
    const val AUDIO_CLARITY_EQ = "ig_audio_clarity_eq"
    const val EAR_HEALTH_CEILING = "ig_ear_health_ceiling"
    const val NOISY_AUTO_PAUSE = "ig_noisy_auto_pause"
    const val DOOMSCROLL_CURFEW = "ig_doomscroll_curfew"
    const val CAPTION_HASHTAG_VAULT = "ig_caption_hashtag_vault"
    const val BIOMETRIC_PIN_LOCK = "ig_biometric_pin_lock"
    const val RECENTS_PRIVACY_SHIELD = "ig_recents_privacy_shield"
    const val PROXY_ROUTER = "ig_proxy_router"
    const val CLONE_PACKAGE = "ig_clone_package"
    const val CUSTOM_APP_NAME = "ig_custom_app_name"
    const val PLAY_STORE_UPDATE_SHIELD = "ig_play_store_update_shield"
    const val MOBILECONFIG_DEV_LAB = "ig_mobileconfig_dev_lab"
    const val HD_MEDIA_AVATAR_SAVER = "ig_hd_media_avatar_saver"
    const val REELS_SPEED_STORY_FREEZE = "ig_reels_speed_story_freeze"
    const val ACCIDENTAL_ACTION_GUARD = "ig_accidental_action_guard"
    const val COPY_TRANSLATE_STUDIO = "ig_copy_translate_studio"
    const val RECALLED_DM_VIEWONCE_VAULT = "ig_recalled_dm_viewonce_vault"

    val ALL: List<String> = listOf(
        SETTINGS_HUB,
        GHOST_STORY_VIEWER,
        GHOST_DM_READ_RECEIPT,
        STEALTH_DM_TYPING,
        EPHEMERAL_SCREENSHOT_SHIELD,
        SPONSORED_FEED_REELS,
        META_AI_PURGE,
        THREADS_SUPPRESSOR,
        SUGGESTED_FOLLOW_HIDER,
        REELS_TAB_DECLUTTER,
        CLEAN_SHARE_URLS,
        ZERO_AD_ID_TELEMETRY,
        TRUE_BLACK_OLED,
        OLED_BEDTIME_VEIL,
        REFRESH_120HZ,
        CUSTOM_FONT_SCALE,
        KEEP_SCREEN_AWAKE,
        DOUBLE_BACK_EXIT,
        MUTE_UI_HAPTICS,
        REELS_TOUCH_LOCK_VOL,
        AUDIO_CLARITY_EQ,
        EAR_HEALTH_CEILING,
        NOISY_AUTO_PAUSE,
        DOOMSCROLL_CURFEW,
        CAPTION_HASHTAG_VAULT,
        BIOMETRIC_PIN_LOCK,
        RECENTS_PRIVACY_SHIELD,
        PROXY_ROUTER,
        CLONE_PACKAGE,
        CUSTOM_APP_NAME,
        PLAY_STORE_UPDATE_SHIELD,
        MOBILECONFIG_DEV_LAB,
        HD_MEDIA_AVATAR_SAVER,
        REELS_SPEED_STORY_FREEZE,
        ACCIDENTAL_ACTION_GUARD,
        COPY_TRANSLATE_STUDIO,
        RECALLED_DM_VIEWONCE_VAULT,
    )
}
