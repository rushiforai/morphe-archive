// patches/src/main/kotlin/app/zaxor/patches/camscanner/shared/CamScannerConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for CamScanner X0R

package app.zaxor.patches.camscanner.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object CamScannerConstants {
    const val PACKAGE_NAME = "com.intsig.camscanner"
    const val EXTENSION_FILE = "extensions/camscanner.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/camscanner/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}CamScannerCore;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.camscanner.CamScannerSettingsActivity"

    const val CATEGORY_SETTINGS = "CamScanner X0R · Settings"
    const val CATEGORY_ADS = "CamScanner X0R · Ads & Privacy"
    const val CATEGORY_UI = "CamScanner X0R · Scanning Comfort"
    const val CATEGORY_SYSTEM = "CamScanner X0R · System"

    val COMPATIBILITY_CAMSCANNER = Compatibility(
        name = "CamScanner",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00BFA5,
        targets = listOf(
            AppTarget(version = "7.29.6.2611250000", minSdk = 26),
            AppTarget(version = "7.27.0.2609220000", minSdk = 26),
            AppTarget(version = "7.24.5.2608200000", minSdk = 26),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object CamScannerFeatureId {
    const val DISABLE_ADS = "disable_ads"
    const val DISABLE_TELEMETRY = "disable_telemetry"
    const val DISABLE_NOTIFICATIONS = "disable_notifications"
    const val PRIVACY_CURTAIN = "privacy_curtain"
    const val OLED_NIGHT_DIMMER = "oled_night_dimmer"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        DISABLE_ADS, DISABLE_TELEMETRY, DISABLE_NOTIFICATIONS, PRIVACY_CURTAIN,
        OLED_NIGHT_DIMMER, HIGH_REFRESH_RATE, KEEP_SCREEN_AWAKE, CUSTOM_APP_NAME,
        CHANGE_PACKAGE_NAME,
    )
}
