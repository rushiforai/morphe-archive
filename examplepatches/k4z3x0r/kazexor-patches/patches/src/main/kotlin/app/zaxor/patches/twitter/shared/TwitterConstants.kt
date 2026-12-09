// patches/src/main/kotlin/app/zaxor/patches/twitter/shared/TwitterConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for Twitter / X X0R

package app.zaxor.patches.twitter.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object TwitterConstants {
    const val PACKAGE_NAME = "com.twitter.android"
    const val EXTENSION_FILE = "extensions/twitter.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/twitter/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}TwitterCore;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.twitter.TwitterSettingsActivity"

    const val CATEGORY_SETTINGS = "X / Twitter X0R · Settings"
    const val CATEGORY_ADS = "X / Twitter X0R · Ads & Privacy"
    const val CATEGORY_TIMELINE = "X / Twitter X0R · Timeline & UI"
    const val CATEGORY_SYSTEM = "X / Twitter X0R · System"

    val COMPATIBILITY_TWITTER = Compatibility(
        name = "X (Twitter)",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1DA1F2,
        targets = listOf(
            AppTarget(version = "12.48.1-prod.01", minSdk = 29),
            AppTarget(version = "12.46.1-prod.01", minSdk = 29),
            AppTarget(version = "12.19.1-release.0", minSdk = 28),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object TwitterFeatureId {
    const val REMOVE_ADS = "remove_ads"
    const val HIDE_PREMIUM_UPSELLS = "hide_premium_upsells"
    const val CLEAR_TRACKING_PARAMS = "clear_tracking_params"
    const val CUSTOM_SHARE_DOMAIN = "custom_share_domain"
    const val DISABLE_TELEMETRY = "disable_telemetry"
    const val REMOVE_VIEW_COUNT = "remove_view_count"
    const val DISABLE_CHIRP_FONT = "disable_chirp_font"
    const val DISABLE_IMMERSIVE_PLAYER = "disable_immersive_player"
    const val BLOCK_XLITE_REDIRECT = "block_xlite_redirect"
    const val DISABLE_AUTO_REFRESH = "disable_auto_refresh"
    const val AMOLED_NIGHT_COMFORT = "amoled_night_comfort"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        REMOVE_ADS, HIDE_PREMIUM_UPSELLS, CLEAR_TRACKING_PARAMS,
        CUSTOM_SHARE_DOMAIN, DISABLE_TELEMETRY, REMOVE_VIEW_COUNT,
        DISABLE_CHIRP_FONT, DISABLE_IMMERSIVE_PLAYER, BLOCK_XLITE_REDIRECT,
        DISABLE_AUTO_REFRESH, AMOLED_NIGHT_COMFORT, HIGH_REFRESH_RATE, CUSTOM_APP_NAME,
        CHANGE_PACKAGE_NAME,
    )
}
