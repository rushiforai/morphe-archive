// patches/src/main/kotlin/app/zaxor/patches/picsart/shared/PicsArtConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for PicsArt X0R

package app.zaxor.patches.picsart.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object PicsArtConstants {
    const val PACKAGE_NAME = "com.picsart.studio"
    const val EXTENSION_FILE = "extensions/picsart.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/picsart/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}PicsArtCore;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.picsart.PicsArtSettingsActivity"

    const val CATEGORY_SETTINGS = "PicsArt X0R · Settings"
    const val CATEGORY_ADS = "PicsArt X0R · Ads & Privacy"
    const val CATEGORY_UI = "PicsArt X0R · Editor Comfort"
    const val CATEGORY_SYSTEM = "PicsArt X0R · System"

    val COMPATIBILITY_PICSART = Compatibility(
        name = "PicsArt",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xC209C1,
        targets = listOf(
            AppTarget(version = "30.9.5", minSdk = 26),
            AppTarget(version = "30.7.8", minSdk = 26),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object PicsArtFeatureId {
    const val REMOVE_ADS = "remove_ads"
    const val HIDE_TRY_PRO_BADGE = "hide_try_pro_badge"
    const val DISABLE_TRACKING = "disable_tracking"
    const val OLED_NIGHT_DIMMER = "oled_night_dimmer"
    const val HIGH_REFRESH_AWAKE = "high_refresh_awake"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        REMOVE_ADS, HIDE_TRY_PRO_BADGE, DISABLE_TRACKING,
        OLED_NIGHT_DIMMER, HIGH_REFRESH_AWAKE, CUSTOM_APP_NAME, CHANGE_PACKAGE_NAME,
    )
}
