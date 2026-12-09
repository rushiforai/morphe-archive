// patches/src/main/kotlin/app/zaxor/patches/telegram/shared/TelegramConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for Telegram X0R

package app.zaxor.patches.telegram.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object TelegramConstants {
    const val PACKAGE_NAME = "org.telegram.messenger"
    const val PACKAGE_NAME_WEB = "org.telegram.messenger.web"
    const val EXTENSION_FILE = "extensions/telegram.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/telegram/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}TelegramCore;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.telegram.TelegramSettingsActivity"

    const val CATEGORY_SETTINGS = "Telegram X0R · Settings"
    const val CATEGORY_ADS = "Telegram X0R · Ads & Privacy"
    const val CATEGORY_UI = "Telegram X0R · Experience & UI"
    const val CATEGORY_SYSTEM = "Telegram X0R · System"

    val COMPATIBILITY_TELEGRAM = Compatibility(
        name = "Telegram",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2AABEE,
        targets = listOf(
            AppTarget(version = "13.4.6", minSdk = 28),
            AppTarget(version = "13.4.4", minSdk = 28),
            AppTarget(version = "13.3.1", minSdk = 28),
            AppTarget(version = null, isExperimental = true),
        ),
    )

    val COMPATIBILITY_TELEGRAM_WEB = Compatibility(
        name = "Telegram (Direct Web APK)",
        packageName = PACKAGE_NAME_WEB,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x229ED9,
        targets = listOf(
            AppTarget(version = "13.4.6", minSdk = 28),
            AppTarget(version = "13.4.4", minSdk = 28),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object TelegramFeatureId {
    const val HIDE_ADS = "hide_ads"
    const val HIDE_SPONSORED_PROXY = "hide_sponsored_proxy"
    const val DISABLE_ANALYTICS = "disable_analytics"
    const val HIDE_COMMERCE_UPSELLS = "hide_commerce_upsells"
    const val HIDE_RECOMMENDATIONS = "hide_recommendations"
    const val HIDE_STORIES = "hide_stories"
    const val DISABLE_UPDATE_PROMPTS = "disable_update_prompts"
    const val STRIP_LINK_TRACKING = "strip_link_tracking"
    const val EXACT_NUMBERS = "exact_numbers"
    const val PRIVACY_SCREEN_CURTAIN = "privacy_screen_curtain"
    const val AMOLED_NIGHT_COMFORT = "amoled_night_comfort"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val DOUBLE_BACK_EXIT = "double_back_exit"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        HIDE_ADS,
        HIDE_SPONSORED_PROXY,
        DISABLE_ANALYTICS,
        HIDE_COMMERCE_UPSELLS,
        HIDE_RECOMMENDATIONS,
        HIDE_STORIES,
        DISABLE_UPDATE_PROMPTS,
        STRIP_LINK_TRACKING,
        EXACT_NUMBERS,
        PRIVACY_SCREEN_CURTAIN,
        AMOLED_NIGHT_COMFORT,
        KEEP_SCREEN_AWAKE,
        DOUBLE_BACK_EXIT,
        CUSTOM_APP_NAME,
        CHANGE_PACKAGE_NAME,
    )
}
