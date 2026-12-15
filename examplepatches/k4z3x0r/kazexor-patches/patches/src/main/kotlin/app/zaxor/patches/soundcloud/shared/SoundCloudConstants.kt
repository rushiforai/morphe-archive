/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/soundcloud/shared/SoundCloudConstants.kt

package app.zaxor.patches.soundcloud.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object SoundCloudConstants {
    const val PACKAGE_NAME = "com.soundcloud.android"
    const val CLONE_PACKAGE_NAME = "com.soundcloud.android.x0r"
    const val EXTENSION_FILE = "extensions/soundcloud.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/soundcloud/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}SoundCloudHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.soundcloud.SoundCloudSettingsActivity"
    const val APP_CLASS = "Lcom/soundcloud/android/app/RealSoundCloudApplication;"

    const val CERT_1 = "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"
    const val CERT_2 = "aff930d671fa0a57b8c41d1678cc2a8ea717075a74e346942a140afa441339d2"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_DECLUTTER = "01 · Ad-Free & Declutter"
    const val CATEGORY_PRIVACY = "02 · Privacy & Stealth"
    const val CATEGORY_UX = "03 · Appearance & Hardware UX"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY = Compatibility(
        name = "SoundCloud",
        packageName = PACKAGE_NAME,
        description = "SoundCloud with KazeXor 14-patch clean-room Aurora suite: 4-SDK Interstitial Ad Blocker (Amazon APS/DTB, Meta, Google), Upsell Banner Declutter, OLED Pure Black, 120Hz, Biometric App Lock, and Aurora v6.0 Control Hub.",
        appIconColor = 0xFF5500,
        signatures = setOf(CERT_1, CERT_2),
        targets = listOf(
            AppTarget(version = "2026.12.04-release", minSdk = 32),
        ),
    )
}

internal object SoundCloudFeatureId {
    const val SETTINGS_HUB = "sc_settings_hub"
    const val AD_INTERSTITIAL_BLOCKER = "sc_ad_blocker"
    const val LINK_SANITIZER = "sc_link_sanitizer"
    const val ANTIPHISHING_GUARD = "sc_antiphishing_guard"
    const val TELEMETRY_SHIELD = "sc_telemetry_shield"
    const val BIOMETRIC_APP_LOCK = "sc_biometric_lock"
    const val RECENTS_PRIVACY_VEIL = "sc_recents_veil"
    const val FLIP_TO_HIDE_PANIC = "sc_flip_panic"
    const val OLED_BLACK = "sc_oled_black"
    const val BEDTIME_DIMMER = "sc_bedtime_dimmer"
    const val REFRESH_120HZ = "sc_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "sc_keep_awake"
    const val DOUBLE_BACK_EXIT = "sc_double_back_exit"
    const val CLONE_PACKAGE = "sc_clone_package"
    const val CUSTOM_APP_NAME = "sc_custom_app_name"
    const val PLAY_STORE_SHIELD = "sc_play_store_shield"
    const val GO_UPSELL_BLOCKER = "sc_go_upsell_blocker"
    const val STREAM_REPOST_DECLUTTER = "sc_stream_repost_declutter"
    const val WAVEFORM_COMMENT_HIDER = "sc_waveform_comment_hider"
    const val SLEEP_FADEOUT_TIMER = "sc_sleep_fadeout_timer"
    const val AUDIO_VOLUME_CEILING = "sc_audio_volume_ceiling"
    const val AUTO_SKIP_SHORT_PREVIEWS = "sc_auto_skip_short_previews"
    const val BASS_NIGHT_NORMALIZER = "sc_bass_night_normalizer"
    const val COVER_ART_METADATA_SAVER = "sc_cover_art_metadata_saver"
    const val DISABLE_STATION_AUTOPLAY = "sc_disable_station_autoplay"
    const val HIDE_FAN_SUPPORT_PROMOS = "sc_hide_fan_support_promos"
    const val COMPACT_OLED_MINIPLAYER = "sc_compact_oled_miniplayer"
    const val DUPLICATE_REPOST_DEDUP = "sc_duplicate_repost_dedup"
    const val MOBILE_DATA_CACHE_GUARD = "sc_mobile_data_cache_guard"
    const val HIDE_MERCH_TICKET_LINKS = "sc_hide_merch_tickets"
    const val DISABLE_CANVAS_VIDEO_LOOPS = "sc_disable_canvas_loops"
    const val HIDE_WHO_TO_FOLLOW_HOME = "sc_hide_who_to_follow"
    const val HEADPHONE_DISCONNECT_GUARD = "sc_headphone_disconnect_guard"
    const val CLEAN_TRACK_SHARE_URL = "sc_clean_track_share_url"
    const val HIDE_QUEUE_UPSELL_BANNER = "sc_hide_queue_upsell_banner"
    const val BLUETOOTH_CAR_VOLUME_GUARD = "sc_bluetooth_car_volume_guard"
    const val HIDE_RELATED_UPSELL_ROWS = "sc_hide_related_upsell_rows"
    const val QUEUE_END_SLEEP_STOP = "sc_queue_end_sleep_stop"
    const val LOW_BRIGHTNESS_OLED_PLAYER = "sc_low_brightness_oled_player"
}
