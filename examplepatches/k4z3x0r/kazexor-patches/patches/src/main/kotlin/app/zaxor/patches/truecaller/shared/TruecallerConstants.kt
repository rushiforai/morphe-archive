// patches/src/main/kotlin/app/zaxor/patches/truecaller/shared/TruecallerConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for Truecaller X0R

package app.zaxor.patches.truecaller.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object TruecallerConstants {
    const val PACKAGE_NAME = "com.truecaller"
    const val EXTENSION_FILE = "extensions/truecaller.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/truecaller/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}TruecallerCore;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.truecaller.TruecallerSettingsActivity"

    const val CATEGORY_SETTINGS = "Truecaller X0R · Settings"
    const val CATEGORY_ADS = "Truecaller X0R · Ads & Privacy"
    const val CATEGORY_UI = "Truecaller X0R · Clean Caller UI"
    const val CATEGORY_SYSTEM = "Truecaller X0R · System"

    val COMPATIBILITY_TRUECALLER = Compatibility(
        name = "Truecaller",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0087FF,
        targets = listOf(
            AppTarget(version = "26.47.6", minSdk = 26),
            AppTarget(version = "26.46.7", minSdk = 26),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object TruecallerFeatureId {
    const val DISABLE_ADS = "disable_ads"
    const val DISABLE_TELEMETRY = "disable_telemetry"
    const val DISABLE_CONTACT_UPLOAD = "disable_contact_upload"
    const val DISABLE_NAGS = "disable_nags"
    const val DISABLE_AUTO_LAUNCH = "disable_auto_launch"
    const val PRIVACY_DEFAULTS = "privacy_defaults"
    const val HIDE_EXTRA_TABS = "hide_extra_tabs"
    const val HIDE_PROMOTIONS = "hide_promotions"
    const val HIDE_AFTER_CALL = "hide_after_call"
    const val CLASSIC_CALL_LOG = "classic_call_log"
    const val AMOLED_NIGHT_COMFORT = "amoled_night_comfort"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        DISABLE_ADS, DISABLE_TELEMETRY, DISABLE_CONTACT_UPLOAD, DISABLE_NAGS,
        DISABLE_AUTO_LAUNCH, PRIVACY_DEFAULTS, HIDE_EXTRA_TABS,
        HIDE_PROMOTIONS, HIDE_AFTER_CALL, CLASSIC_CALL_LOG,
        AMOLED_NIGHT_COMFORT, CUSTOM_APP_NAME, CHANGE_PACKAGE_NAME,
    )
}
