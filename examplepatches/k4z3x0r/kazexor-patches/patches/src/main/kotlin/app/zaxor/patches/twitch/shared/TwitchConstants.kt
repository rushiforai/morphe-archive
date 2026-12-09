// patches/src/main/kotlin/app/zaxor/patches/twitch/shared/TwitchConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for Twitch X0R

package app.zaxor.patches.twitch.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object TwitchConstants {
    const val PACKAGE_NAME = "tv.twitch.android.app"
    const val EXTENSION_FILE = "extensions/twitch.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/twitch/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}TwitchCore;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.twitch.TwitchSettingsActivity"

    const val CATEGORY_SETTINGS = "Twitch X0R · Settings"
    const val CATEGORY_ADS = "Twitch X0R · Ads & Privacy"
    const val CATEGORY_PLAYER = "Twitch X0R · Player & Chat"
    const val CATEGORY_SYSTEM = "Twitch X0R · System"

    val COMPATIBILITY_TWITCH = Compatibility(
        name = "Twitch",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x9146FF,
        targets = listOf(
            AppTarget(version = "32.3.0", minSdk = 32),
            AppTarget(version = "32.0.0", minSdk = 30),
            AppTarget(version = "31.9.0", minSdk = 30),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object TwitchFeatureId {
    const val BLOCK_ADS = "block_ads"
    const val DISABLE_ANALYTICS = "disable_analytics"
    const val BLOCK_UPDATE_PROMPTS = "block_update_prompts"
    const val SLEEP_TIMER = "sleep_timer"
    const val AMOLED_NIGHT_COMFORT = "amoled_night_comfort"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        BLOCK_ADS, DISABLE_ANALYTICS, BLOCK_UPDATE_PROMPTS, SLEEP_TIMER,
        AMOLED_NIGHT_COMFORT, HIGH_REFRESH_RATE, KEEP_SCREEN_AWAKE, CUSTOM_APP_NAME,
        CHANGE_PACKAGE_NAME,
    )
}
