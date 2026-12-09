// patches/src/main/kotlin/app/zaxor/patches/netflixtv/shared/NetflixTvConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for Netflix (Android TV) X0R

package app.zaxor.patches.netflixtv.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object NetflixTvConstants {
    const val PACKAGE_NAME = "com.netflix.ninja"
    const val EXTENSION_FILE = "extensions/netflixtv.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/netflixtv/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}NetflixTvCore;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.netflixtv.NetflixTvSettingsActivity"

    const val CATEGORY_SETTINGS = "Netflix TV X0R · Settings"
    const val CATEGORY_PRIVACY = "Netflix TV X0R · Telemetry & Privacy"
    const val CATEGORY_UI = "Netflix TV X0R · TV Comfort"
    const val CATEGORY_SYSTEM = "Netflix TV X0R · System"

    val COMPATIBILITY_NETFLIX_TV = Compatibility(
        name = "Netflix (Android TV)",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE50914,
        targets = listOf(
            AppTarget(version = "13.2.2 build 27250", minSdk = 26),
            AppTarget(version = "13.0.1 build 25028", minSdk = 26),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object NetflixTvFeatureId {
    const val MINIMIZE_TELEMETRY = "minimize_telemetry"
    const val OLED_NIGHT_DIMMER = "oled_night_dimmer"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val SLEEP_TIMER = "sleep_timer"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        MINIMIZE_TELEMETRY, OLED_NIGHT_DIMMER,
        KEEP_SCREEN_AWAKE, SLEEP_TIMER, CUSTOM_APP_NAME, CHANGE_PACKAGE_NAME,
    )
}
