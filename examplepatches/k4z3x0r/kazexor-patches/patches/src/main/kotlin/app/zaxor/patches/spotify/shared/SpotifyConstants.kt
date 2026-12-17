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

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_ADS = "01 · Ads & Upsell Blocker"
    const val CATEGORY_AUDIO = "02 · Playback & Audio DSP"
    const val CATEGORY_HOME = "03 · Home & Navigation"
    const val CATEGORY_LYRICS_VAULT = "04 · Lyrics, Car & Vault"
    const val CATEGORY_APPEARANCE = "05 · Appearance & OLED"
    const val CATEGORY_PRIVACY = "06 · Privacy & Security"
    const val CATEGORY_SETUP = "07 · Setup & Coexistence"

    val COMPATIBILITY_SPOTIFY = Compatibility(
        name = "Spotify",
        packageName = PACKAGE_NAME,
        description = "Listen to music and podcasts with KazeXor Aurora v6.0 Hub, clean-room declutter, hidden lab switches, audio ergonomics and privacy enhancements.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1DB954,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(
            SPOTIFY_CERT_SHA256,
            "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d",
        ),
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
    const val BLOCK_PLAYLIST_ADS_TRACKERS = "block_playlist_ads_trackers"
    const val SMART_AUDIO_AD_AUTO_MUTE = "smart_audio_ad_auto_mute"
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
    const val SPOOF_APK_SIGNATURE = "spoof_apk_signature"
    const val ANDROID_AUTO_CAR_BRIDGE = "android_auto_car_bridge"
    const val NOW_PLAYING_SCROLL_LOCK = "now_playing_scroll_lock"
    const val TRUE_RANDOM_SHUFFLE_PLUS = "true_random_shuffle_plus"
    const val CUSTOM_ACCENT_THEME_STUDIO = "custom_accent_theme_studio"
    const val ULTRA_LITE_IMAGE_BLOCKER = "ultra_lite_image_blocker"
    const val VINYL_PITCH_REVERB_DSP = "vinyl_pitch_reverb_dsp"
    const val LAN_SERVER_AUDIO_STREAMER = "lan_server_audio_streamer"
    const val STEREO_BALANCE_MONO_STUDIO = "stereo_balance_mono_studio"
    const val CROSS_PLATFORM_SONGLINK = "cross_platform_songlink"
    const val FOCUS_POMODORO_TIMER = "focus_pomodoro_timer"
    const val HD_ARTWORK_METADATA_SAVER = "hd_artwork_metadata_saver"
    const val AUDIOPHILE_DAC_TELEMETRY = "audiophile_dac_telemetry"
    const val SMART_TRACK_AUTO_SKIPPER = "smart_track_auto_skipper"
    const val INSTANT_BLACKLIST_BUTTON = "instant_blacklist_button"
    const val TRACK_AB_LOOP_REPEATER = "track_ab_loop_repeater"
    const val SAFE_OFFLINE_CACHE_CLEANER = "safe_offline_cache_cleaner"
    const val PODCAST_EPISODE_BOOKMARKS = "podcast_episode_bookmarks"
    const val OFFLINE_MINI_WRAPPED = "offline_mini_wrapped"
    const val DEDICATED_BASS_BOOST_DSP = "dedicated_bass_boost_dsp"
    const val FADE_IN_MORNING_ALARM = "fade_in_morning_alarm"
    const val BT_MULTIPOINT_LOOP_GUARD = "bt_multipoint_loop_guard"
    const val AUDIO_FOCUS_AUTO_RESUME = "audio_focus_auto_resume"
    const val DAY_NIGHT_AUDIO_SCHEDULER = "day_night_audio_scheduler"
    const val ANKI_LYRIC_FLASHCARDS = "anki_lyric_flashcards"
    const val SHAKE_TO_SKIP_GESTURE = "shake_to_skip_gesture"
    const val LOW_BATTERY_ECO_GUARD = "low_battery_eco_guard"
    const val SESSION_M3U_QUEUE_BACKUP = "session_m3u_queue_backup"
    const val COMPACT_NOW_PLAYING_TICKER = "compact_now_playing_ticker"
    const val LRCLIB_SYNCED_LYRICS_FETCHER = "lrclib_synced_lyrics_fetcher"
    const val ROUNDY_UI_SOFT_CORNERS = "roundy_ui_soft_corners"
    const val UPDATE_NAG_VERSION_SHIELD = "update_nag_version_shield"
    const val CLONE_PACKAGE = "clone_package"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val REMOTE_CONFIG_FLAG_LAB = "remote_config_flag_lab"
    const val LYRICS_LRC_EXPORTER = "lyrics_lrc_exporter"
    const val CUSTOM_SPEED_STUDIO = "custom_speed_studio"
    const val PODCAST_SPONSORS = "podcast_sponsors"
    const val LAB_KARAOKE_VOCAL_REMOVAL = "lab_karaoke_vocal_removal"
    const val LAB_TRANSCRIPT_VIDEO_PIP = "lab_transcript_video_pip"
    const val LAB_PLAYBACK_UX_SUITE = "lab_playback_ux_suite"
    const val LAB_DJ_CAR_SIGNIFIERS = "lab_dj_car_signifiers"
    const val LAB_AUTOMIX_CROSSFADE = "lab_automix_crossfade"
    const val LAB_MUSIC_VIDEOS_SUITE = "lab_music_videos_suite"
    const val LAB_LYRICS_PRO_SUITE = "lab_lyrics_pro_suite"
    const val LAB_JAM_SOCIAL_SUITE = "lab_jam_social_suite"
    const val LAB_DIRECT_CHAT_MINICHAT = "lab_direct_chat_minichat"
    const val LAB_DJ_MIXING_AI_PLAYLIST = "lab_dj_mixing_ai_playlist"
    const val LAB_SNAKE_POWER_GESTURES = "lab_snake_power_gestures"
    const val LAB_SOCIAL_CURATOR_COMMENTS = "lab_social_curator_comments"
    const val LAB_VISUAL_ICONS_COLORS = "lab_visual_icons_colors"
    const val LAB_BEAT_REPEAT_PRO_QUEUE = "lab_beat_repeat_pro_queue"
    const val LAB_IMPORT_BLENDS_FILTERS = "lab_import_blends_filters"
    const val LAB_SMART_GLASSES_WEAR = "lab_smart_glasses_wear"
    const val LAB_INTERNAL_DEBUG_SUITE = "lab_internal_debug_suite"
}
