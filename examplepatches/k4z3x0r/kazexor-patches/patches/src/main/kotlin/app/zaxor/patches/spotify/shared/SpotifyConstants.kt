/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/shared/SpotifyConstants.kt
// Kotlin / Morphe Patcher / Spotify compatibility metadata & 1:1 synced feature IDs (own RE of 9.2.8.2987)

package app.zaxor.patches.spotify.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object SpotifyConstants {
    const val PACKAGE_NAME = "com.spotify.music"
    const val EXTENSION_FILE = "extensions/spotify.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/spotify/"
    const val RUNTIME_CLASS = "${EXTENSION_PREFIX}SpotifyRuntime;"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}SpotifyHooks;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.spotify.SpotifySettingsActivity"
    const val APPLICATION_CLASS = "Lcom/spotify/music/SpotifyApplication;"

    // Verified with apksigner on com.spotify.music 9.2.8.2987 (CN=Spotify, O=Spotify, Stockholm).
    const val SPOTIFY_CERT_SHA256 =
        "6505b181933344f93893d586e399b94616183f04349cb572a9e81a3335e28ffd"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_ADS = "Ads & Upsell"
    const val CATEGORY_HOME = "Home & Navigation"
    const val CATEGORY_AUDIO = "Playback & Audio"
    const val CATEGORY_LYRICS_VAULT = "Lyrics, Car & Vault"
    const val CATEGORY_APPEARANCE = "Appearance"
    const val CATEGORY_PRIVACY = "Privacy"
    const val CATEGORY_SETUP = "Setup & Coexistence"

    val COMPATIBILITY_SPOTIFY = Compatibility(
        name = "Spotify",
        packageName = PACKAGE_NAME,
        description = "Listen to music and podcasts with KazeXor Aurora v5.1 Hub, clean-room declutter, audio ergonomics and privacy enhancements.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1DB954,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(SPOTIFY_CERT_SHA256),
        targets = listOf(
            AppTarget(version = "9.2.8.2987", minSdk = 24),
            AppTarget(version = null, isExperimental = true, minSdk = 24),
        ),
    )
}

/** Synced 1:1 with Java SpotifyPatchFeature enum (verified by SpotifyPatchLogicTest). */
object SpotifyFeatureId {
    const val X0R_SETTINGS_HUB = "x0r_settings_hub"
    const val HIDE_PREMIUM_TAB = "hide_premium_tab"
    const val BLOCK_IN_APP_MESSAGES = "block_in_app_messages"
    const val EMPTY_ESPERANTO_AD_QUEUE = "empty_esperanto_ad_queue"
    const val HIDE_HOME_BRAND_ADS_PROMOS = "hide_home_brand_ads_promos"
    const val HIDE_WATCH_FEED_STORIES = "hide_watch_feed_stories"
    const val SUPPRESS_PLAYER_UPSELLS = "suppress_player_upsells"
    const val BLOCK_VIDEO_AD_CACHING = "block_video_ad_caching"
    const val HOME_PULL_TO_REFRESH = "home_pull_to_refresh"
    const val HIDE_CONCERTS_MERCH = "hide_concerts_merch"
    const val HIDE_CREATE_TAB = "hide_create_tab"
    const val DISABLE_SMART_SHUFFLE = "disable_smart_shuffle"
    const val HIDE_AUDIOBOOKS_PODCAST_HERO = "hide_audiobooks_podcast_hero"
    const val RAISE_PIN_LIMIT = "raise_pin_limit"
    const val LOCAL_QUICK_PINS_DOCK = "local_quick_pins_dock"
    const val DOUBLE_BACK_EXIT = "double_back_exit"
    const val DISABLE_CANVAS_LOOPS = "disable_canvas_loops"
    const val OLED_BLACK_THEME = "oled_black_theme"
    const val OLED_NIGHT_VEIL = "oled_night_veil"
    const val HIGH_REFRESH_120HZ = "high_refresh_120hz"
    const val MUTE_UI_HAPTICS = "mute_ui_haptics"
    const val SMART_SLEEP_TIMER_PRO = "smart_sleep_timer_pro"
    const val PER_DEVICE_AUDIO_PROFILES = "per_device_audio_profiles"
    const val EAR_HEALTH_GUARD = "ear_health_guard"
    const val AUDIO_CLARITY_EQ = "audio_clarity_eq"
    const val TOUCH_LOCK_VOL_SKIP = "touch_lock_vol_skip"
    const val NOISY_AUTO_PAUSE_SHIELD = "noisy_auto_pause_shield"
    const val FORCE_AUDIO_CAPTURE = "force_audio_capture"
    const val KEEP_AWAKE_ENHANCED_LYRICS = "keep_awake_enhanced_lyrics"
    const val DRIVING_DESK_HUD = "driving_desk_hud"
    const val PERSONAL_TRACK_NOTES_VAULT = "personal_track_notes_vault"
    const val LISTENING_STATS_CURFEW = "listening_stats_curfew"
    const val SANITIZE_SHARE_LINKS = "sanitize_share_links"
    const val ZERO_AD_ID_PRIVACY = "zero_ad_id_privacy"
    const val BIOMETRIC_PIN_APP_LOCK = "biometric_pin_app_lock"
    const val RECENTS_PRIVACY_SHIELD = "recents_privacy_shield"
    const val PER_APP_PROXY_ROUTER = "per_app_proxy_router"
    const val ENABLE_THIRD_PARTY_WIDGETS = "enable_third_party_widgets"
    const val CLONE_PACKAGE = "clone_package"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val REMOTE_CONFIG_FLAG_LAB = "remote_config_flag_lab"
    const val LYRICS_LRC_EXPORTER = "lyrics_lrc_exporter"
    const val CUSTOM_SPEED_STUDIO = "custom_speed_studio"
}
