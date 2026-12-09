// patches/src/main/kotlin/app/zaxor/patches/subwaysurfers/shared/SubwaySurfersConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for Subway Surfers X0R

package app.zaxor.patches.subwaysurfers.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object SubwaySurfersConstants {
    const val PACKAGE_NAME = "com.kiloo.subwaysurf"
    const val EXTENSION_FILE = "extensions/subwaysurfers.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/subwaysurfers/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}SubwaySurfersCore;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.subwaysurfers.SubwaySurfersSettingsActivity"

    const val CATEGORY_SETTINGS = "Subway Surfers X0R · Settings"
    const val CATEGORY_ADS = "Subway Surfers X0R · Ads & Privacy"
    const val CATEGORY_UI = "Subway Surfers X0R · Display & Comfort"
    const val CATEGORY_SYSTEM = "Subway Surfers X0R · System"

    val COMPATIBILITY_SUBWAY_SURFERS = Compatibility(
        name = "Subway Surfers",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00B0FF,
        targets = listOf(
            AppTarget(version = "3.72.10", minSdk = 24),
            AppTarget(version = "3.72.0", minSdk = 24),
            AppTarget(version = "3.71.0", minSdk = 24),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object SubwaySurfersFeatureId {
    const val REMOVE_ADS = "remove_ads"
    const val DISABLE_TRACKING = "disable_tracking"
    const val DISABLE_NOTIFICATIONS = "disable_notifications"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val OLED_NIGHT_DIMMER = "oled_night_dimmer"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val PARKED_ANDROID_AUTO = "parked_android_auto"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        REMOVE_ADS,
        DISABLE_TRACKING,
        DISABLE_NOTIFICATIONS,
        HIGH_REFRESH_RATE,
        OLED_NIGHT_DIMMER,
        KEEP_SCREEN_AWAKE,
        PARKED_ANDROID_AUTO,
        CUSTOM_APP_NAME,
        CHANGE_PACKAGE_NAME,
    )
}
