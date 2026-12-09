// patches/src/main/kotlin/app/zaxor/patches/candycrushsaga/shared/CandyCrushConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for Candy Crush Saga X0R

package app.zaxor.patches.candycrushsaga.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object CandyCrushConstants {
    const val PACKAGE_NAME = "com.king.candycrushsaga"
    const val EXTENSION_FILE = "extensions/candycrushsaga.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/candycrushsaga/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}CandyCrushCore;"
    const val SERVER_RESPONSES_CLASS = "${EXTENSION_PREFIX}CandyServerResponses;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.candycrushsaga.CandyCrushSettingsActivity"

    const val CATEGORY_SETTINGS = "Candy Crush X0R · Settings"
    const val CATEGORY_ADS = "Candy Crush X0R · Ads & Privacy"
    const val CATEGORY_UI = "Candy Crush X0R · Clean Gameplay UI"
    const val CATEGORY_SYSTEM = "Candy Crush X0R · System"

    val COMPATIBILITY_CANDY_CRUSH = Compatibility(
        name = "Candy Crush Saga",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF4081,
        targets = listOf(
            AppTarget(version = "1.342.1.1", minSdk = 24),
            AppTarget(version = "1.341.2.1", minSdk = 24),
            AppTarget(version = "1.340.0.1", minSdk = 24),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object CandyCrushFeatureId {
    const val HIDE_ADS = "hide_ads"
    const val DISABLE_TRACKING = "disable_tracking"
    const val REMOVE_AD_OFFERS = "remove_ad_offers"
    const val REMOVE_OFFER_POPUPS = "remove_offer_popups"
    const val DISABLE_EVENTS = "disable_events"
    const val REMOVE_RATING_PROMPTS = "remove_rating_prompts"
    const val DISABLE_NOTIFICATIONS = "disable_notifications"
    const val PARKED_ANDROID_AUTO = "parked_android_auto"
    const val OLED_NIGHT_DIMMER = "oled_night_dimmer"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        HIDE_ADS,
        DISABLE_TRACKING,
        REMOVE_AD_OFFERS,
        REMOVE_OFFER_POPUPS,
        DISABLE_EVENTS,
        REMOVE_RATING_PROMPTS,
        DISABLE_NOTIFICATIONS,
        PARKED_ANDROID_AUTO,
        OLED_NIGHT_DIMMER,
        CUSTOM_APP_NAME,
        CHANGE_PACKAGE_NAME,
    )
}
