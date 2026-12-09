// patches/src/main/kotlin/app/zaxor/patches/line/shared/LineConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for LINE X0R

package app.zaxor.patches.line.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object LineConstants {
    const val PACKAGE_NAME = "jp.naver.line.android"
    const val EXTENSION_FILE = "extensions/line.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/line/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}LineCore;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.line.LineSettingsActivity"

    const val CATEGORY_SETTINGS = "LINE X0R · Settings"
    const val CATEGORY_ADS = "LINE X0R · Ads & Privacy"
    const val CATEGORY_UI = "LINE X0R · Clean Messaging UI"
    const val CATEGORY_SYSTEM = "LINE X0R · System"

    val COMPATIBILITY_LINE = Compatibility(
        name = "LINE",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x06C755,
        targets = listOf(
            AppTarget(version = "26.19.2", minSdk = 30),
            AppTarget(version = "26.19.0", minSdk = 30),
            AppTarget(version = "26.18.2", minSdk = 30),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object LineFeatureId {
    const val HIDE_AD_VIEWS = "hide_ad_views"
    const val BLOCK_ANALYTICS = "block_analytics"
    const val HIDE_NEW_BADGES = "hide_new_badges"
    const val AMOLED_NIGHT_COMFORT = "amoled_night_comfort"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val PRIVACY_CURTAIN = "privacy_curtain"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        HIDE_AD_VIEWS, BLOCK_ANALYTICS, HIDE_NEW_BADGES,
        AMOLED_NIGHT_COMFORT, HIGH_REFRESH_RATE, PRIVACY_CURTAIN, CUSTOM_APP_NAME,
        CHANGE_PACKAGE_NAME,
    )
}
