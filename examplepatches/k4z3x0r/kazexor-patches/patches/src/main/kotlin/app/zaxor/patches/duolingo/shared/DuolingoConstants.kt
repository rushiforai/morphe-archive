// patches/src/main/kotlin/app/zaxor/patches/duolingo/shared/DuolingoConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for Duolingo X0R

package app.zaxor.patches.duolingo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object DuolingoConstants {
    const val PACKAGE_NAME = "com.duolingo"
    const val EXTENSION_FILE = "extensions/duolingo.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/duolingo/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}DuolingoCore;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.duolingo.DuolingoSettingsActivity"

    const val CATEGORY_SETTINGS = "Duolingo X0R · Settings"
    const val CATEGORY_PRIVACY = "Duolingo X0R · Privacy & Ad SDKs"
    const val CATEGORY_UI = "Duolingo X0R · Theme & Study"
    const val CATEGORY_SYSTEM = "Duolingo X0R · System"

    val COMPATIBILITY_DUOLINGO = Compatibility(
        name = "Duolingo",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x58CC02,
        targets = listOf(
            AppTarget(version = "6.107.4", minSdk = 26),
            AppTarget(version = "6.106.7", minSdk = 26),
            AppTarget(version = "6.106.6", minSdk = 26),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object DuolingoFeatureId {
    const val DISABLE_TRACKING = "disable_tracking"
    const val AMOLED_DARK_THEME = "amoled_dark_theme"
    const val DISABLE_DYNAMIC_ICON = "disable_dynamic_icon"
    const val DISABLE_NOTIFICATIONS = "disable_notifications"
    const val STUDY_FOCUS_TIMER = "study_focus_timer"
    const val OLED_NIGHT_DIMMER = "oled_night_dimmer"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        DISABLE_TRACKING, AMOLED_DARK_THEME, DISABLE_DYNAMIC_ICON,
        DISABLE_NOTIFICATIONS, STUDY_FOCUS_TIMER, OLED_NIGHT_DIMMER, HIGH_REFRESH_RATE,
        KEEP_SCREEN_AWAKE, CUSTOM_APP_NAME, CHANGE_PACKAGE_NAME,
    )
}
