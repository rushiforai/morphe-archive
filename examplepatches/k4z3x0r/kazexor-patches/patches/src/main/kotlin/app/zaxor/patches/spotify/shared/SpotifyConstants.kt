// patches/src/main/kotlin/app/zaxor/patches/spotify/shared/SpotifyConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Spotify X0R compatibility metadata & 68 feature IDs (69 patches)

package app.zaxor.patches.spotify.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

object SpotifyConstants {
    const val PACKAGE_NAME = "com.spotify.music"
    const val EXTENSION_FILE = "extensions/spotify.mpe"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PLAYBACK = "Playback & Audio"
    const val CATEGORY_INTERFACE = "Interface & Themes"
    const val CATEGORY_PRIVACY = "Privacy & Input"
    const val CATEGORY_SYSTEM = "Car, Widgets & System"

    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/spotify/"
    const val SETTINGS_CLASS = "${EXTENSION_PREFIX}SpotifySettings;"
    const val RUNTIME_CLASS = "${EXTENSION_PREFIX}SpotifyRuntime;"
    const val PLAYER_BRIDGE_CLASS = "${EXTENSION_PREFIX}playback/SpotifyPlayerBridge;"
    const val SHUFFLE_PLUS_CLASS = "${EXTENSION_PREFIX}playback/SpotifyShufflePlus;"
    const val PLAYBACK_EXTRAS_CLASS = "${EXTENSION_PREFIX}playback/SpotifyPlaybackExtras;"
    const val AUDIO_STUDIO_CLASS = "${EXTENSION_PREFIX}playback/SpotifyAudioStudio;"
    const val URL_CLEANER_CLASS = "${EXTENSION_PREFIX}ui/SpotifyUrlCleaner;"
    const val HOME_SCROLL_CLASS = "${EXTENSION_PREFIX}ui/SpotifyHomeScrollRestore;"
    const val HOME_LIST_BRIDGE_CLASS = "${EXTENSION_PREFIX}ui/SpotifyHomeListBridge;"
    const val SCROLL_LOCK_CLASS = "${EXTENSION_PREFIX}ui/SpotifyNowPlayingScrollLock;"
    const val MEDIA_FILTER_CLASS = "${EXTENSION_PREFIX}ui/SpotifyMediaFilter;"
    const val PLAYER_THEME_CLASS = "${EXTENSION_PREFIX}ui/SpotifyPlayerTheme;"
    const val WAVE_V_HELPERS_CLASS = "${EXTENSION_PREFIX}ui/SpotifyWaveVHelpers;"
    const val FONT_MANAGER_CLASS = "${EXTENSION_PREFIX}ui/SpotifyFontManager;"
    const val DIAGNOSTICS_CLASS = "${EXTENSION_PREFIX}SpotifyClientDiagnostics;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.spotify.SpotifySettingsActivity"

    /** Verified official Spotify AB publisher signing certificate SHA-256 (verified on 9.2.6.2785 & 9.2.4.2659). */
    const val SPOTIFY_SIGNATURE_SHA256 =
        "6505b181933344f93893d586e399b94616183f04349cb572a9e81a3335e28ffd"

    val COMPATIBILITY_SPOTIFY = Compatibility(
        name = "Spotify",
        packageName = PACKAGE_NAME,
        description = "Customize Spotify with Spotify X0R: Shuffle+, Audio Studio DSP, circular Sleep Timer, A-B Loop, Trash Bin, Home scroll restore & pull-to-refresh, Now Playing scroll lock, AMOLED & curated themes, Custom Font Studio, link sanitization, 3rd-party launcher widgets, and Android Auto host support (100% non-root).",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1DB954,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(SPOTIFY_SIGNATURE_SHA256),
        targets = listOf(
            AppTarget(
                version = "9.2.6.2785",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 149179431),
                minSdk = 26,
            ),
            AppTarget(
                version = "9.2.4.2659",
                minSdk = 26,
            ),
            AppTarget(
                version = "9.2.4.2644",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 148916300),
                minSdk = 26,
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 26,
            ),
        ),
    )
}

/**
 * Feature IDs synced 1:1 with `SpotifyPatchFeature.java` (enforced by `SpotifyExtensionSyncTest`).
 */
internal object SpotifyFeatureId {
    // Section 1: Playback, Queue & Audio Studio (19)
    const val SHUFFLE_PLUS = "shuffle_plus"
    const val SHUFFLE_FROM_CAR_CONTROLS = "shuffle_from_car_controls"
    const val DISABLE_SMART_SHUFFLE_DEFAULT = "disable_smart_shuffle_default"
    const val AUTO_SKIP_EXPLICIT = "auto_skip_explicit"
    const val AUTO_SKIP_VIDEO = "auto_skip_video"
    const val TRASH_BIN = "trash_bin"
    const val KEEP_REPEAT_ONE = "keep_repeat_one"
    const val RANDOM_SONG_PICKER = "random_song_picker"
    const val SLEEP_TIMER_STUDIO = "sleep_timer_studio"
    const val AB_LOOP = "ab_loop"
    const val AUDIO_STUDIO_DSP = "audio_studio_dsp"
    const val PLAYBACK_SPEED_ZEPHYR = "playback_speed_zephyr"
    const val PLAY_ALONG_WITH_OTHER_APPS = "play_along_with_other_apps"
    const val AUTO_PAUSE_NOISY = "auto_pause_noisy"
    const val SHAKE_CONTROLS = "shake_controls"
    const val ENABLE_VOCAL_REMOVAL = "enable_vocal_removal"
    const val QUEUE_PLAYLIST_POWER_TOOLS = "queue_playlist_power_tools"
    const val PER_DEVICE_EQ_PROFILES = "per_device_eq_profiles"
    const val LONG_TRACK_RESUME_SEEK = "long_track_resume_seek"
    const val SKIP_SONG_PARTS = "skip_song_parts"
    const val QUEUE_TIME_CALCULATOR = "queue_time_calculator"
    const val PLAY_NEXT_QUEUE = "play_next_queue"
    const val FOCUS_POMODORO_TIMER = "focus_pomodoro_timer"
    const val SLEEP_TIMER_GENTLE_FADEOUT = "sleep_timer_gentle_fadeout"
    const val QUEUE_SNAPSHOT_EXPORT = "queue_snapshot_export"

    // Section 2: Interface, Navigation & Themes (21)
    const val RESTORE_HOME_SCROLL = "restore_home_scroll"
    const val HOME_PULL_TO_REFRESH = "home_pull_to_refresh"
    const val NOW_PLAYING_SCROLL_LOCK = "now_playing_scroll_lock"
    const val CUSTOM_THEME_PALETTE = "custom_theme_palette"
    const val DARK_AMOLED_PLAYER = "dark_amoled_player"
    const val CUSTOM_FONT_STUDIO = "custom_font_studio"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val HIDE_PODCASTS_FILTER = "hide_podcasts_filter"
    const val HIDE_VIDEO_SHELVES = "hide_video_shelves"
    const val AUDIO_ONLY_MODE = "audio_only_mode"
    const val BLOCK_COVER_IMAGES = "block_cover_images"
    const val SCREEN_COMFORT_DIMMER = "screen_comfort_dimmer"
    const val FLOATING_SETTINGS_PILL = "floating_settings_pill"
    const val HIDE_CREATE_BUTTON = "hide_create_button"
    const val LYRICS_STUDIO_COMFORT = "lyrics_studio_comfort"
    const val HIDE_CONCERTS_PROMOS = "hide_concerts_promos"
    const val ENABLE_LYRICS_TRANSLATION = "enable_lyrics_translation"
    const val HIDE_CAMPFIRE_NUDGES = "hide_campfire_nudges"
    const val HIDE_NPV_COMMENTS_POLLS = "hide_npv_comments_polls"
    const val HIDE_CLIPS_MERCH_MINICHAT = "hide_clips_merch_minichat"
    const val HD_COVER_ART_SAVER = "hd_cover_art_saver"
    const val GRAYSCALE_FOCUS_MODE = "grayscale_focus_mode"
    const val PIN_HOME_SHORTCUTS = "pin_home_shortcuts"
    const val METERED_DATA_ARTWORK_GUARD = "metered_data_artwork_guard"
    const val HIGH_CONTRAST_NOW_PLAYING = "high_contrast_now_playing"

    // Section 3: Privacy, Navigation & Input (9)
    const val SANITIZE_SHARING_LINKS = "sanitize_sharing_links"
    const val LOCAL_LISTENING_STATS = "local_listening_stats"
    const val BIOMETRIC_APP_LOCK = "biometric_app_lock"
    const val CONFIRM_BEFORE_EXIT = "confirm_before_exit"
    const val DISABLE_HAPTICS = "disable_haptics"
    const val VOLUME_KEY_TRACK_SKIP = "volume_key_track_skip"
    const val EAR_HEALTH_GUARD = "ear_health_guard"
    const val TRACK_NOTES_VAULT = "track_notes_vault"
    const val PER_APP_PROXY_ROUTER = "per_app_proxy_router"

    // Section 4: Car, Widgets & System (8)
    const val FIX_THIRD_PARTY_WIDGETS = "fix_third_party_widgets"
    const val ANDROID_AUTO_SUPPORT = "android_auto_support"
    const val ORIENTATION_CAR_MODE = "orientation_car_mode"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"
    const val DISABLE_PLAY_AUTO_UPDATES = "disable_play_auto_updates"
    const val DIAGNOSE_CLIENT = "diagnose_client"
    const val STORAGE_CACHE_CLEANER = "storage_cache_cleaner"
    const val BLUETOOTH_AUTO_RESUME_GUARD = "bluetooth_auto_resume_guard"
}
