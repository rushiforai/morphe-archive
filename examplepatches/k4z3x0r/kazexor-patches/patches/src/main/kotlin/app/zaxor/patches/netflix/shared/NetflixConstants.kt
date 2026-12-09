// patches/src/main/kotlin/app/zaxor/patches/netflix/shared/NetflixConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Netflix compatibility metadata & feature IDs

package app.zaxor.patches.netflix.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object NetflixConstants {
    const val PACKAGE_NAME = "com.netflix.mediaclient"
    const val EXTENSION_FILE = "extensions/netflix.mpe"

    const val CATEGORY_SETUP = "Setup"
    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PLAYBACK = "Playback & Controls"
    const val CATEGORY_ADS = "Ads & Declutter"
    const val CATEGORY_APPEARANCE = "Appearance & Categories"
    const val CATEGORY_PRIVACY = "Privacy & Network"

    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/netflix/"
    const val RUNTIME_CLASS = "${EXTENSION_PREFIX}NetflixRuntime;"
    const val SETTINGS_CLASS = "${EXTENSION_PREFIX}NetflixSettings;"
    const val AUTO_SKIPPER_CLASS = "${EXTENSION_PREFIX}NetflixAutoSkipper;"
    const val ROTATION_LOCK_CLASS = "${EXTENSION_PREFIX}NetflixRotationLock;"

    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.netflix.NetflixSettingsActivity"
    const val HIDDEN_CATEGORIES_ACTIVITY = "app.zaxor.extension.netflix.HiddenCategoriesActivity"
    const val SURPRISE_ME_ACTIVITY = "app.zaxor.extension.netflix.SurpriseMeActivity"

    const val NETFLIX_CERT_SHA256_API33 =
        "86e17577ebe94bd64ff61590651863fb5a2d125f405fcbbf76ba0fe483a31d91"
    const val NETFLIX_CERT_SHA256_LEGACY =
        "363863596ea99241eb71b1a985553aa604de3ea3c5f0c546742390e682164e6b"

    val COMPATIBILITY_NETFLIX = Compatibility(
        name = "Netflix",
        packageName = PACKAGE_NAME,
        description = "Stream TV shows, movies, and documentaries with Zaxor non-root playback, declutter, privacy, and customization enhancements.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE50914,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(NETFLIX_CERT_SHA256_API33, NETFLIX_CERT_SHA256_LEGACY),
        targets = listOf(
            AppTarget(version = "9.96.0 build 10 74962", isExperimental = true, minSdk = 28),
            AppTarget(version = "9.96.0 build 7 74946", isExperimental = true, minSdk = 28),
            AppTarget(version = "9.95.0 build 3 74918", minSdk = 28),
            AppTarget(version = "9.95.0 build 3 74917", minSdk = 28),
            AppTarget(version = "9.95.0 build 3 74836", minSdk = 28),
            AppTarget(version = "9.94.0 build 2 74898", minSdk = 28),
            AppTarget(version = "9.94.0 build 2 74816", minSdk = 28),
            AppTarget(version = "9.93.0 build 8 74889", minSdk = 28),
            AppTarget(version = "9.93.0 build 8 74808", minSdk = 28),
            AppTarget(version = "9.93.0 build 7 74878", isExperimental = true, minSdk = 28),
            AppTarget(version = "9.92.0 build 9 74772", minSdk = 28),
            AppTarget(version = "9.91.0 build 10 74833", minSdk = 28),
            AppTarget(version = "9.91.0 build 10 74752", minSdk = 28),
            AppTarget(version = "9.90.1 build 12 74736", minSdk = 28),
            AppTarget(version = "9.90.0 build 10 74793", minSdk = 28),
            AppTarget(version = "9.90.0 build 10 74712", minSdk = 28),
            AppTarget(version = "9.89.0 build 14 74684", minSdk = 28),
            AppTarget(version = "9.88.0 build 7 74729", minSdk = 28),
            AppTarget(version = null, isExperimental = true, minSdk = 28),
        ),
    )
}

/**
 * Feature IDs synced 1:1 with Java {@code NetflixPatchFeature} (enforced by {@code NetflixExtensionSyncTest}).
 */
internal object NetflixFeatureId {
    const val BYPASS_TAMPER = "bypass_tamper"
    const val AUTO_SKIP = "auto_skip"
    const val SKIP_STILL_WATCHING = "skip_still_watching"
    const val DISABLE_PAUSE_TIMEOUT = "disable_pause_timeout"
    const val BACKGROUND_PLAYBACK = "background_playback"
    const val ENABLE_PIP = "enable_pip"
    const val DISABLE_AUTOPLAY = "disable_autoplay"
    const val RESPECT_ROTATION_LOCK = "respect_rotation_lock"
    const val KEEP_BRIGHTNESS = "keep_brightness"
    const val CUSTOM_HOLD_SPEED = "custom_hold_speed"
    const val CUSTOM_SEEK_STEP = "custom_seek_step"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val SKIP_ADS = "skip_ads"
    const val HIDE_PAUSE_ADS = "hide_pause_ads"
    const val REMOVE_NAV_TABS = "remove_nav_tabs"
    const val HIDE_GAMES_ROWS = "hide_games_rows"
    const val HIDDEN_CATEGORIES = "hidden_categories"
    const val AMOLED_DARK_THEME = "amoled_dark_theme"
    const val ENABLE_SPLIT_SCREEN = "enable_split_screen"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val BLOCK_TELEMETRY = "block_telemetry"
    const val HIDE_DEVICE_IDS = "hide_device_ids"
    const val BYPASS_FORCED_UPDATE = "bypass_forced_update"
    const val BYPASS_SSL_PINNING = "bypass_ssl_pinning"
    const val UNLOCK_CODECS_HDR = "unlock_codecs_hdr"
    const val DECLUTTER_HOME_FEED = "declutter_home_feed"
    const val OFFLINE_DOWNLOAD_TWEAKS = "offline_download_tweaks"
    const val PLAYER_SWIPE_GESTURES = "player_swipe_gestures"
    const val ALLOW_SCREENSHOTS = "allow_screenshots"
    const val UNLOCK_CATALOG_LANGUAGES = "unlock_catalog_languages"
    const val AUTO_SELECT_PROFILE = "auto_select_profile"
    const val CUSTOM_SUBTITLE_STYLE = "custom_subtitle_style"
    const val PERSISTENT_PLAYBACK_SPEED = "persistent_playback_speed"
    const val HIDE_CONTENT_ADVISORY = "hide_content_advisory"
    const val DISABLE_POST_PLAY_SHRINK = "disable_post_play_shrink"
    const val BLOCK_UMA_POPUPS = "block_uma_popups"
    const val SANITIZE_SHARE_LINKS = "sanitize_share_links"
    const val AUDIO_VOLUME_BOOST = "audio_volume_boost"
    const val HIDE_PLAYER_BUTTONS = "hide_player_buttons"
    const val DEFAULT_VIDEO_ZOOM = "default_video_zoom"
    const val REMOVE_BITRATE_CAP = "remove_bitrate_cap"
    const val PREFERRED_LANGUAGE = "preferred_language"
    const val DISABLE_HAPTIC_FEEDBACK = "disable_haptic_feedback"
    const val DISABLE_PLAY_STORE_UPDATES = "disable_play_store_updates"
    const val SKIP_STARTUP_SPLASH = "skip_startup_splash"
    const val CUSTOM_CONTROLS_TIMEOUT = "custom_controls_timeout"
    const val PLAYER_ORIENTATION = "player_orientation"
    const val CINEMA_NIGHT_FILTER = "cinema_night_filter"
    const val PLAYER_AB_LOOP = "player_ab_loop"
    const val APP_REFRESH_RATE = "app_refresh_rate"
    const val MUTE_FEED_TRAILERS = "mute_feed_trailers"
    const val DISABLE_SMART_DOWNLOADS = "disable_smart_downloads"
    const val BLOCK_PROMO_NOTIFICATIONS = "block_promo_notifications"
    const val HIDE_RATING_PROMPT = "hide_rating_prompt"
    const val NETWORK_PROXY = "network_proxy"
    const val HORIZONTAL_SWIPE_SEEK = "horizontal_swipe_seek"
    const val PLAYER_TOUCH_LOCK = "player_touch_lock"
    const val WATCH_TIME_GUARD = "watch_time_guard"
    const val APP_LOCK = "app_lock"
    const val DOUBLE_BACK_EXIT = "double_back_exit"
    const val EAR_HEALTH_GUARD = "ear_health_guard"
    const val PER_DEVICE_AUDIO_PROFILES = "per_device_audio_profiles"
    const val AUTO_PAUSE_NOISY = "auto_pause_noisy"
    const val VOLUME_KEY_SEEK = "volume_key_seek"
    const val SCENE_BOOKMARKS = "scene_bookmarks"
    const val AUDIO_CHANNEL_BALANCE = "audio_channel_balance"
    const val WATCHLIST_NOTES = "watchlist_notes"
    const val GRAYSCALE_BROWSE_MODE = "grayscale_browse_mode"
    const val CUSTOM_BROWSE_FONT_SCALE = "custom_browse_font_scale"
    const val STORAGE_ARTWORK_CLEANER = "storage_artwork_cleaner"

    // Wave V Original Non-Root Innovations (5)
    const val NF_NIGHT_DIALOGUE_LEVELER = "nf_night_dialogue_leveler"
    const val NF_BINGE_SESSION_BREAK_GUARD = "nf_binge_session_break_guard"
    const val NF_HIGH_CONTRAST_SUBTITLE_BOX = "nf_high_contrast_subtitle_box"
    const val NF_THERMAL_PLAYBACK_GOVERNOR = "nf_thermal_playback_governor"
    const val NF_LOCAL_WATCH_NOTES_VAULT = "nf_local_watch_notes_vault"
}
