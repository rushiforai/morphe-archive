/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/waze/shared/WazeConstants.kt

package app.zaxor.patches.waze.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object WazeConstants {
    const val PACKAGE_NAME = "com.waze"
    const val CLONE_PACKAGE_NAME = "com.waze.x0r"
    const val EXTENSION_FILE = "extensions/waze.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/waze/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}WazeHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.waze.WazeSettingsActivity"
    const val APP_CLASS = "Lcom/waze/mobile/WazeMobileApplication;"

    const val CERT_1 = "03637f6c5d8f604e6fdb79a6ffbfa578de4e318f8da22fc6106665247f8807d7"
    const val CERT_2 = "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_DECLUTTER = "01 · Ad-Free & Declutter"
    const val CATEGORY_PRIVACY = "02 · Privacy & Stealth"
    const val CATEGORY_UX = "03 · Appearance & Hardware UX"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY = Compatibility(
        name = "Waze",
        packageName = PACKAGE_NAME,
        description = "Waze Navigation with KazeXor 14-patch clean-room Aurora suite: External Browser Redirect, Ad-ID Telemetry Silencer, Keep Screen Awake Navigation, OLED Pure Black, 120Hz, Biometric App Lock, and Aurora v6.0 Control Hub.",
        appIconColor = 0x33CCFF,
        signatures = setOf(CERT_1, CERT_2),
        targets = listOf(
            AppTarget(version = "5.30.0.0", minSdk = 32),
        ),
    )
}

internal object WazeFeatureId {
    const val SETTINGS_HUB = "wz_settings_hub"
    const val EXTERNAL_BROWSER = "wz_external_browser"
    const val LINK_SANITIZER = "wz_link_sanitizer"
    const val ANTIPHISHING_GUARD = "wz_antiphishing_guard"
    const val TELEMETRY_SHIELD = "wz_telemetry_shield"
    const val BIOMETRIC_APP_LOCK = "wz_biometric_lock"
    const val RECENTS_PRIVACY_VEIL = "wz_recents_veil"
    const val FLIP_TO_HIDE_PANIC = "wz_flip_panic"
    const val OLED_BLACK = "wz_oled_black"
    const val BEDTIME_DIMMER = "wz_bedtime_dimmer"
    const val REFRESH_120HZ = "wz_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "wz_keep_awake"
    const val DOUBLE_BACK_EXIT = "wz_double_back_exit"
    const val CLONE_PACKAGE = "wz_clone_package"
    const val CUSTOM_APP_NAME = "wz_custom_app_name"
    const val PLAY_STORE_SHIELD = "wz_play_store_shield"
    const val STOP_AD_PIN_HIDER = "wz_stop_ad_pin_hider"
    const val HUD_NIGHT_BRIGHTNESS = "wz_hud_night_brightness"
    const val THERMAL_SAFETY_MONITOR = "wz_thermal_safety_monitor"
    const val DRIVING_RATING_SILENCER = "wz_driving_rating_silencer"
    const val HUD_COCKPIT_SPEEDOMETER = "wz_hud_cockpit_speedometer"
    const val PASSENGER_TYPING_GUARD = "wz_passenger_typing_guard"
    const val AUTO_BRIGHTNESS_DAY_NIGHT = "wz_auto_brightness_day_night"
    const val HIDE_PARTNER_PROMO_POPUPS = "wz_hide_partner_promos"
    const val HIGH_VISIBILITY_NIGHT_ROUTE = "wz_high_vis_night_route"
    const val REPORT_MOOD_CLUTTER_HIDER = "wz_report_mood_clutter"
    const val VOICE_CLARITY_AUDIO_DUCK = "wz_voice_clarity_duck"
    const val LOW_BATTERY_OLED_SAVER = "wz_low_battery_oled_saver"
    const val HIDE_INBOX_OFFERS_BADGE = "wz_hide_inbox_offers_badge"
    const val DISABLE_SUGGESTED_DEST_POPUP = "wz_disable_suggested_dest"
    const val SMOOTH_120HZ_MAP_PANNING = "wz_smooth_120hz_map"
    const val TUNNEL_LOW_SIGNAL_UI_GUARD = "wz_tunnel_low_signal_guard"
    const val HIDE_CALENDAR_PLAN_NAGS = "wz_hide_calendar_plan_nags"
    const val CLEAN_ETA_SHARE_URL = "wz_clean_eta_share_url"
    const val LONG_TRIP_HEAT_ALERT = "wz_long_trip_heat_alert"
    const val HIDE_AUDIO_BANNER_OVERLAP = "wz_hide_audio_banner_overlap"
    const val HIDE_RECENT_SEARCH_CLUTTER = "wz_hide_recent_search"
    const val HIGHWAY_OLED_ANTIBURNIN = "wz_highway_oled_antiburnin"
    const val GEO_URI_SHARE_CONVERTER = "wz_geo_uri_share_converter"
    const val MIRRORED_WINDSHIELD_HUD = "wz_mirrored_windshield_hud"
    const val ALERT_DISTANCE_BOOST = "wz_alert_distance_boost"
    const val SPEED_CAM_SOUND_ALWAYS = "wz_speed_cam_sound_always"
    const val AVG_SPEED_ZONE_BAR = "wz_avg_speed_zone_bar"
    const val ENFORCEMENT_FLOCK_ALERTS = "wz_enforcement_flock_alerts"
    const val EARLY_LANE_GUIDANCE = "wz_early_lane_guidance"
    const val NATIVE_MAP_FPS = "wz_native_map_fps"
    const val DISABLE_REROUTE_SUGGESTION = "wz_disable_reroute_suggestion"
    const val BRIEF_VOICE_GUIDANCE = "wz_brief_voice_guidance"
    const val DISABLE_AI_ASSISTANT = "wz_disable_ai_assistant"
    const val UNLOCK_ALL_MOODS = "wz_unlock_all_moods"
    const val UNIVERSAL_AUDIO_PARTNER = "wz_universal_audio_partner"
    const val AA_ALLOW_ALL_HOSTS = "wz_aa_allow_all_hosts"
    const val AA_INSTRUMENT_CLUSTER = "wz_aa_instrument_cluster"
    const val AA_RECONNECT_KEEPALIVE = "wz_aa_reconnect_keepalive"
    const val SYSTEM_TTS_NAVIGATION = "wz_system_tts_nav"
    const val MINIMIZE_SEARCH_BAR = "wz_minimize_search_bar"
    const val SKIP_RESUME_DRIVE = "wz_skip_resume_drive"
    const val PIP_NAVIGATION = "wz_pip_navigation"
    const val BROADCAST_NAV_DATA = "wz_broadcast_nav_data"
    const val SPEEDOMETER_PRO_GEARSLIP = "wz_speedometer_pro_gearslip"
    const val MAP_SKIN_THEME_OVERRIDE = "wz_map_skin_theme_override"
}
