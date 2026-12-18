/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/amazonmusic/shared/AmazonMusicConstants.kt

package app.zaxor.patches.amazonmusic.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object AmazonMusicConstants {
    const val PACKAGE_NAME = "com.amazon.mp3"
    const val CLONE_PACKAGE_NAME = "com.amazon.mp3.x0r"
    const val EXTENSION_FILE = "extensions/amazonmusic.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/amazonmusic/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}AmazonMusicHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.amazonmusic.AmazonMusicSettingsActivity"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_DECLUTTER = "01 · Ad-Free & Declutter"
    const val CATEGORY_PRIVACY = "02 · Privacy & Stealth"
    const val CATEGORY_UX = "03 · Audio DSP & Hardware UX"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY = Compatibility(
        name = "Amazon Music",
        packageName = PACKAGE_NAME,
        description = "Amazon Music with KazeXor clean-room Aurora suite: Aurora v6.0 Control Hub, Android 16 safe launcher shortcut, Non-Root 5-Band EQ / BassBoost / Loudness DSP, Logarithmic Sleep Fade-Out Timer, Ear Health Ceiling, Ad SDK & Telemetry Shield, Clean Amazon Share URL Sanitizer, True Black OLED, 120Hz Lock & Side-by-Side Clone (non-root).",
        appIconColor = 0x00A8E1,
        targets = listOf(
            AppTarget(version = null, minSdk = 28),
        ),
    )
}

internal object AmazonMusicFeatureId {
    const val SETTINGS_HUB = "am_settings_hub"
    const val AD_INTERSTITIAL_BLOCKER = "am_ad_blocker"
    const val UPSELL_DECLUTTER = "am_upsell_declutter"
    const val LINK_SANITIZER = "am_link_sanitizer"
    const val ANTIPHISHING_GUARD = "am_antiphishing_guard"
    const val TELEMETRY_SHIELD = "am_telemetry_shield"
    const val RECENTS_PRIVACY_VEIL = "am_recents_veil"
    const val AUDIO_DSP_STUDIO = "am_audio_dsp_studio"
    const val EAR_HEALTH_CEILING = "am_ear_health_ceiling"
    const val SLEEP_FADEOUT_TIMER = "am_sleep_fadeout_timer"
    const val OLED_BLACK = "am_oled_black"
    const val BEDTIME_DIMMER = "am_bedtime_dimmer"
    const val REFRESH_120HZ = "am_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "am_keep_awake"
    const val DOUBLE_BACK_EXIT = "am_double_back_exit"
    const val CLONE_PACKAGE = "am_clone_package"
}
