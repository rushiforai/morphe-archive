// patches/src/main/kotlin/app/zaxor/patches/soundcloud/shared/SoundCloudConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / SoundCloud compatibility metadata & feature IDs

package app.zaxor.patches.soundcloud.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object SoundCloudConstants {
    const val PACKAGE_NAME = "com.soundcloud.android"
    const val EXTENSION_FILE = "extensions/soundcloud.mpe"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PLAYBACK = "Playback & Audio"
    const val CATEGORY_INTERFACE = "Interface & Themes"
    const val CATEGORY_SYSTEM = "Widgets, Privacy & System"

    const val SC_ROOT = "Lcom/soundcloud/android/"

    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/soundcloud/"
    const val SETTINGS_CLASS = "${EXTENSION_PREFIX}SoundCloudSettings;"
    const val RUNTIME_CLASS = "${EXTENSION_PREFIX}SoundCloudRuntime;"
    const val GO_CLASS = "${EXTENSION_PREFIX}SoundCloudGo;"
    const val TELEMETRY_CLASS = "${EXTENSION_PREFIX}SoundCloudTelemetry;"
    const val ACCOUNT_SWITCH_CLASS = "${EXTENSION_PREFIX}SoundCloudAccountSwitch;"
    const val AUDIO_STUDIO_CLASS = "${EXTENSION_PREFIX}audio/SoundCloudAudioStudio;"
    const val PLAYBACK_SPEED_CLASS = "${EXTENSION_PREFIX}audio/SoundCloudPlaybackSpeed;"
    const val MIX_AUDIO_CLASS = "${EXTENSION_PREFIX}audio/SoundCloudMixAudio;"
    const val STREAM_CACHE_CLASS = "${EXTENSION_PREFIX}audio/SoundCloudStreamCache;"
    const val PLAY_NEXT_CLASS = "${EXTENSION_PREFIX}audio/SoundCloudPlayNext;"
    const val FOREGROUND_GUARD_CLASS = "${EXTENSION_PREFIX}audio/SoundCloudForegroundGuard;"
    const val LISTENING_STATS_CLASS = "${EXTENSION_PREFIX}audio/SoundCloudListeningStats;"
    const val LYRICS_CLASS = "${EXTENSION_PREFIX}audio/SoundCloudLyrics;"
    const val PLAY_MODE_CLASS = "${EXTENSION_PREFIX}audio/SoundCloudPlayMode;"
    const val QUEUE_SWIPE_CLASS = "${EXTENSION_PREFIX}audio/SoundCloudQueueSwipe;"
    const val SLEEP_MENU_ITEM_CLASS = "${EXTENSION_PREFIX}sleeptimer/SleepTimerMenuItem;"
    const val HOME_SECTIONS_CLASS = "${EXTENSION_PREFIX}auto/HomeSections;"
    const val SDUI_MAPPER_CLASS = "${EXTENSION_PREFIX}auto/SduiHomeMapper;"
    const val QUEUE_EXPORT_CLASS = "${EXTENSION_PREFIX}auto/QueueExport;"
    const val LIQUID_GLASS_CLASS = "${EXTENSION_PREFIX}glass/LiquidGlassTabBar;"
    const val VI_LABELS_CLASS = "${EXTENSION_PREFIX}ui/VietnameseLabels;"
    const val NAV_TABS_CLASS = "${EXTENSION_PREFIX}ui/SoundCloudNavTabs;"
    const val WHOLE_COVER_CLASS = "${EXTENSION_PREFIX}ui/SoundCloudWholeCover;"
    const val SMOOTH_UI_CLASS = "${EXTENSION_PREFIX}ui/SoundCloudSmoothUi;"
    const val REPOSTS_CLASS = "${EXTENSION_PREFIX}ui/SoundCloudStreamReposts;"
    const val DUPLICATE_FILTER_CLASS = "${EXTENSION_PREFIX}ui/SoundCloudDuplicateFilter;"
    const val LIKES_WIDGET_FIX_CLASS = "${EXTENSION_PREFIX}ui/SoundCloudLikesWidgetFix;"
    const val WAVEFORM_COLOR_CLASS = "${EXTENSION_PREFIX}ui/SoundCloudWaveformColor;"
    const val WIDGET_HEART_CLASS = "${EXTENSION_PREFIX}ui/SoundCloudWidgetHeart;"
    const val SQUARE_WIDGET_CLASS = "${EXTENSION_PREFIX}ui/SoundCloudSquareWidget;"
    const val SQUARE_WIDGET_NAME = "app.zaxor.extension.soundcloud.ui.SoundCloudSquareWidget"
    const val STREAMING_QUALITY_INFO_CLASS = "${EXTENSION_PREFIX}ui/SoundCloudStreamingQualityInfo;"
    const val MIX_RESUME_CLASS = "${EXTENSION_PREFIX}audio/SoundCloudMixResume;"
    const val AUDIO_DEVICE_PROFILE_CLASS = "${EXTENSION_PREFIX}audio/SoundCloudDeviceAudioProfile;"
    const val PLAYER_EXTRAS_CLASS = "${EXTENSION_PREFIX}ui/SoundCloudPlayerExtras;"
    const val APP_LOCK_CLASS = "${EXTENSION_PREFIX}SoundCloudAppLock;"
    const val WAVE_V_CLASS = "${EXTENSION_PREFIX}SoundCloudWaveVController;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.soundcloud.SoundCloudSettingsActivity"

    /** Verified SoundCloud publisher SHA-256 certificate across 2026.08.26 – 2026.12.03 releases. */
    const val SOUNDCLOUD_SIGNATURE_SHA256 =
        "aff930d671fa0a57b8c41d1678cc2a8ea717075a74e346942a140afa441339d2"

    val COMPATIBILITY_SOUNDCLOUD = Compatibility(
        name = "SoundCloud",
        packageName = PACKAGE_NAME,
        description = "Discover, stream, and customize SoundCloud playback with studio DSP, themes, Vietnamese localization, synced lyrics, sleep timer, and Android Auto.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF5500,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(SOUNDCLOUD_SIGNATURE_SHA256),
        targets = listOf(
            AppTarget(version = "2026.12.03-release", minSdk = 29),
            AppTarget(version = "2026.11.20-release", minSdk = 29),
            AppTarget(version = "2026.11.02-release", minSdk = 29),
            AppTarget(version = "2026.10.28-release", minSdk = 29),
            AppTarget(version = "2026.09.09-release", minSdk = 29),
            AppTarget(version = "2026.08.26-release", minSdk = 29),
            AppTarget(version = null, isExperimental = true, minSdk = 29),
        ),
    )
}

/**
 * Feature IDs synced 1:1 with `SoundCloudPatchFeature.java` (enforced by `SoundCloudExtensionSyncTest`).
 */
internal object SoundCloudFeatureId {
    // Playback & Audio Studio (12)
    const val SOFTWARE_EQUALIZER = "software_equalizer"
    const val PLAYBACK_SPEED_PITCH = "playback_speed_pitch"
    const val SLEEP_TIMER = "sleep_timer"
    const val SMOOTH_CROSSFADE = "smooth_crossfade"
    const val PLAY_ALONG_WITH_OTHER_APPS = "play_along_with_other_apps"
    const val AUTO_PAUSE_NOISY = "auto_pause_noisy"
    const val ANDROID_AUTO_HOME_QUEUE = "android_auto_home_queue"
    const val STREAM_CACHE_CONTROL = "stream_cache_control"
    const val FIX_PLAY_NEXT_ORDER = "fix_play_next_order"
    const val HIDE_POPUP_COMMENTS = "hide_popup_comments"
    const val FIX_NOTIFICATION_ARTWORK = "fix_notification_artwork"
    const val FIX_FOREGROUND_SERVICE = "fix_foreground_service"

    // Interface, Localization & Themes (12)
    const val VIETNAMESE_LANGUAGE = "vietnamese_language"
    const val LIQUID_GLASS_TAB_BAR = "liquid_glass_tab_bar"
    const val AMOLED_DARK_THEME = "amoled_dark_theme"
    const val MATERIAL_YOU_THEME = "material_you_theme"
    const val CUSTOM_WAVEFORM_COLOR = "custom_waveform_color"
    const val WHOLE_COVER_PLAYER = "whole_cover_player"
    const val CUSTOMIZE_BOTTOM_BAR = "customize_bottom_bar"
    const val HIDE_FEED_REPOSTS = "hide_feed_reposts"
    const val HIDE_CAST_ICON = "hide_cast_icon"
    const val HIDE_MESSAGE_ICON = "hide_message_icon"
    const val PERFORMANCE_SMOOTH_UI = "performance_smooth_ui"
    const val HIDE_IMPORT_BANNER = "hide_import_banner"

    // Widgets, Stats, Privacy & System (8)
    const val WIDGET_HEART_TINT = "widget_heart_tint"
    const val LISTENING_STATS = "listening_stats"
    const val CLEAN_TRACKING_URLS = "clean_tracking_urls"
    const val DISABLE_SCREENSHOT_SHARE = "disable_screenshot_share"
    const val BATTERY_OPTIMIZATION = "battery_optimization"
    const val SCREEN_COMFORT = "screen_comfort"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val LOWER_MIN_SDK = "lower_min_sdk"
    const val SOUNDCLOUD_GO = "soundcloud_go"
    const val REMOVE_PLAY_SERVICES_DIALOG = "remove_play_services_dialog"
    const val AUTO_SKIP_PREVIEWS = "auto_skip_previews"
    const val AB_LOOP = "ab_loop"
    const val SILENCE_SKIPPER = "silence_skipper"
    const val HIDE_FEED_PROMOTED = "hide_feed_promoted"
    const val SHAKE_CONTROLS = "shake_controls"
    const val DISABLE_TELEMETRY = "disable_telemetry"
    const val DISABLE_CONSENT_POPUP = "disable_consent_popup"
    const val REMOVE_PHONE_PERMISSION = "remove_phone_permission"
    const val BLOCK_IN_APP_PROMOS = "block_in_app_promos"
    const val HIDE_DUPLICATE_RECOMMENDATIONS = "hide_duplicate_recommendations"
    const val SYNCED_LYRICS = "synced_lyrics"
    const val PLAY_MODE_NOTIFICATION = "play_mode_notification"
    const val QUEUE_SWIPE_ACTIONS = "queue_swipe_actions"
    const val FIX_LIKES_WIDGET = "fix_likes_widget"
    const val LEGACY_EDGE_TO_EDGE_FIX = "legacy_edge_to_edge_fix"
    const val CHANGE_PACKAGE_NAME = "change_package_name"
    const val STOP_IDLE_DISCOVER_ANIMATIONS = "stop_idle_discover_animations"
    const val SEARCH_LIKES_BY_LYRICS = "search_likes_by_lyrics"
    const val SQUARE_PLAYER_WIDGET = "square_player_widget"
    const val MULTI_ACCOUNT_SWITCHER = "multi_account_switcher"
    const val CURATED_THEME_PALETTE = "curated_theme_palette"
    const val STREAMING_QUALITY_INFO = "streaming_quality_info"
    const val MIX_RESUME_POSITION = "mix_resume_position"
    const val OUTPUT_DEVICE_AUDIO_PROFILE = "output_device_audio_profile"
    const val PLAYER_QUICK_DOCK = "player_quick_dock"
    const val ARTWORK_DOUBLE_TAP_SEEK = "artwork_double_tap_seek"
    const val APP_LOCK = "app_lock"
    const val EAR_HEALTH_GUARD = "ear_health_guard"
    const val HD_COVER_ART_SAVER = "hd_cover_art_saver"
    const val DOUBLE_BACK_EXIT = "double_back_exit"
    const val VOLUME_KEY_TRACK_SKIP = "volume_key_track_skip"
    const val ARTIST_TRACK_BLOCKLIST = "artist_track_blocklist"
    const val TRACK_BOOKMARKS = "track_bookmarks"
    const val TRASH_BIN = "trash_bin"
    const val DISPLAY_STUDIO = "display_studio"
    const val CRASH_LOG_DIAGNOSTICS = "crash_log_diagnostics"
    const val FOCUS_POMODORO_TIMER = "focus_pomodoro_timer"
    const val FILTER_HOME_SECTIONS = "filter_home_sections"
    const val HIDE_UPLOAD_AND_BELL_ICONS = "hide_upload_and_bell_icons"

    // Wave V Original Non-Root Innovations (5)
    const val SC_SLEEP_TIMER_FADEOUT = "sc_sleep_timer_fadeout"
    const val SC_METERED_ARTWORK_GUARD = "sc_metered_artwork_guard"
    const val SC_LOCAL_QUEUE_SNAPSHOT = "sc_local_queue_snapshot"
    const val SC_HIGH_CONTRAST_WAVEFORM = "sc_high_contrast_waveform"
    const val SC_BT_AUTO_RESUME_GUARD = "sc_bt_auto_resume_guard"
}
