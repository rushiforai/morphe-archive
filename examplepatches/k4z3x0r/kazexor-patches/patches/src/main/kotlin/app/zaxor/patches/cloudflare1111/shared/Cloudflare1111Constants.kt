// patches/src/main/kotlin/app/zaxor/patches/cloudflare1111/shared/Cloudflare1111Constants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for 1.1.1.1 X0R

package app.zaxor.patches.cloudflare1111.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Cloudflare1111Constants {
    const val PACKAGE_NAME = "com.cloudflare.onedotonedotonedotone"
    const val EXTENSION_FILE = "extensions/cloudflare1111.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/cloudflare1111/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}Cloudflare1111Core;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.cloudflare1111.Cloudflare1111SettingsActivity"

    const val CATEGORY_SETTINGS = "1.1.1.1 X0R · Settings"
    const val CATEGORY_PRIVACY = "1.1.1.1 X0R · Analytics & Privacy"
    const val CATEGORY_UI = "1.1.1.1 X0R · Display Comfort"
    const val CATEGORY_SYSTEM = "1.1.1.1 X0R · System"

    val COMPATIBILITY_CLOUDFLARE_1111 = Compatibility(
        name = "1.1.1.1",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF48120,
        targets = listOf(
            AppTarget(version = "6.38.12", minSdk = 26),
            AppTarget(version = "6.38.11", minSdk = 26),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object Cloudflare1111FeatureId {
    const val DISABLE_ANALYTICS = "disable_analytics"
    const val AMOLED_NIGHT_COMFORT = "amoled_night_comfort"
    const val PRIVACY_CURTAIN = "privacy_curtain"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        DISABLE_ANALYTICS, AMOLED_NIGHT_COMFORT, PRIVACY_CURTAIN,
        HIGH_REFRESH_RATE, KEEP_SCREEN_AWAKE, CUSTOM_APP_NAME, CHANGE_PACKAGE_NAME,
    )
}
