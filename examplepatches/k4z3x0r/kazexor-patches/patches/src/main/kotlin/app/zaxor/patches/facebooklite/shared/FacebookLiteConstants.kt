// patches/src/main/kotlin/app/zaxor/patches/facebooklite/shared/FacebookLiteConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for Facebook Lite X0R

package app.zaxor.patches.facebooklite.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object FacebookLiteConstants {
    const val PACKAGE_NAME = "com.facebook.lite"
    const val EXTENSION_FILE = "extensions/facebooklite.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/facebooklite/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}FacebookLiteCore;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.facebooklite.FacebookLiteSettingsActivity"

    const val CATEGORY_SETTINGS = "Facebook Lite X0R · Settings"
    const val CATEGORY_ADS = "Facebook Lite X0R · Ads & Privacy"
    const val CATEGORY_UI = "Facebook Lite X0R · Feed & Typography"
    const val CATEGORY_SYSTEM = "Facebook Lite X0R · System"

    val COMPATIBILITY_FACEBOOK_LITE = Compatibility(
        name = "Facebook Lite",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1877F2,
        targets = listOf(
            AppTarget(version = "536.0.0.11.107", minSdk = 24),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object FacebookLiteFeatureId {
    const val DISABLE_INAPP_BROWSER = "disable_inapp_browser"
    const val USE_SYSTEM_FONT = "use_system_font"
    const val META_COEXISTENCE = "meta_coexistence"
    const val DISABLE_TRACKING = "disable_tracking"
    const val AMOLED_NIGHT_COMFORT = "amoled_night_comfort"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        DISABLE_INAPP_BROWSER, USE_SYSTEM_FONT, META_COEXISTENCE,
        DISABLE_TRACKING, AMOLED_NIGHT_COMFORT,
        HIGH_REFRESH_RATE, CUSTOM_APP_NAME, CHANGE_PACKAGE_NAME,
    )
}
