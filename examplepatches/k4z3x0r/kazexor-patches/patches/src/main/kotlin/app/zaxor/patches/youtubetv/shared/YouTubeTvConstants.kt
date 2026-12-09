// patches/src/main/kotlin/app/zaxor/patches/youtubetv/shared/YouTubeTvConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants for YouTube for Android TV X0R

package app.zaxor.patches.youtubetv.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object YouTubeTvConstants {
    const val PACKAGE_NAME = "com.google.android.youtube.tv"
    const val EXTENSION_FILE = "extensions/youtubetv.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/youtubetv/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}YouTubeTvCore;"
    const val WAVE_V_HELPERS_CLASS = "${EXTENSION_PREFIX}YouTubeTvWaveVHelpers;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.youtubetv.YouTubeTvSettingsActivity"

    const val SIGNATURE_SHA1 = "61226bdb57cc32c8a2a9ef71f7bc9548e95dcc0b"
    const val SIGNATURE_SHA256 = "21199d112cece428c82cb0df221da24ff8674c7a982a83a17a970eec43305b4a"

    const val CATEGORY_SETTINGS = "YouTube TV X0R · Settings"
    const val CATEGORY_PLAYBACK = "YouTube TV X0R · Ads & Playback"
    const val CATEGORY_SYSTEM = "YouTube TV X0R · TV System"

    // Keep default MOBILE formFactor so morphe-desktop applies patches cleanly on TV APKs/XAPKs.
    val COMPATIBILITY_YOUTUBE_TV = Compatibility(
        name = "YouTube for Android TV",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF0033,
        signatures = setOf(SIGNATURE_SHA256),
        targets = listOf(
            AppTarget(version = "8.03.302", minSdk = 24),
            AppTarget(version = "8.03.300", minSdk = 24),
            AppTarget(version = "8.02.300", minSdk = 24),
            AppTarget(version = "7.31.300", minSdk = 24),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object YouTubeTvFeatureId {
    const val AD_BLOCK_SCRIPTS = "ad_block_scripts"
    const val SPONSORBLOCK_TV = "sponsorblock_tv"
    const val HIDE_SHORTS_SHELF = "hide_shorts_shelf"
    const val BACKGROUND_PLAY = "background_play"
    const val PICTURE_IN_PICTURE = "picture_in_picture"
    const val FIX_VOLUME_KEYS = "fix_volume_keys"
    const val DISABLE_START_ON_BOOT = "disable_start_on_boot"
    const val DIAGNOSTICS_OVERLAY = "diagnostics_overlay"
    const val GMSCORE_SUPPORT = "gmscore_support"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    // Wave V Android TV OLED, Audio, D-Pad, A11y & Low-RAM Guards (6)
    const val OLED_BURNIN_PIXEL_SHIFT = "oled_burnin_pixel_shift"
    const val NIGHT_AUDIO_DYNAMIC_COMPRESS = "night_audio_dynamic_compress"
    const val DPAD_FAST_SEEK_MULTIPLIER = "dpad_fast_seek_multiplier"
    const val HIGH_CONTRAST_TV_CAPTIONS = "high_contrast_tv_captions"
    const val SLEEP_TIMER_TV_FADEOUT = "sleep_timer_tv_fadeout"
    const val STARTUP_MEMORY_TRIM_GUARD = "startup_memory_trim_guard"

    val ALL_IDS: Set<String> = setOf(
        AD_BLOCK_SCRIPTS,
        SPONSORBLOCK_TV,
        HIDE_SHORTS_SHELF,
        BACKGROUND_PLAY,
        PICTURE_IN_PICTURE,
        FIX_VOLUME_KEYS,
        DISABLE_START_ON_BOOT,
        DIAGNOSTICS_OVERLAY,
        GMSCORE_SUPPORT,
        CUSTOM_APP_NAME,
        CHANGE_PACKAGE_NAME,
        OLED_BURNIN_PIXEL_SHIFT,
        NIGHT_AUDIO_DYNAMIC_COMPRESS,
        DPAD_FAST_SEEK_MULTIPLIER,
        HIGH_CONTRAST_TV_CAPTIONS,
        SLEEP_TIMER_TV_FADEOUT,
        STARTUP_MEMORY_TRIM_GUARD,
    )
}
