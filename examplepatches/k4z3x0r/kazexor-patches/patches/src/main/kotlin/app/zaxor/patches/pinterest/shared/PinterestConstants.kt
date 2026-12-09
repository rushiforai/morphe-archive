// patches/src/main/kotlin/app/zaxor/patches/pinterest/shared/PinterestConstants.kt
// Kotlin / Morphe Patcher 2.7 / Shared constants & targets for Pinterest X0R
// Portions derived from SouBryan/pinterest-morphed & SysAdminDoc/HushPinterest (GPL-3.0).

package app.zaxor.patches.pinterest.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object PinterestConstants {
    const val PACKAGE_NAME = "com.pinterest"
    const val EXTENSION_MPE = "extensions/pinterest.mpe"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/pinterest/PinterestRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/pinterest/PinterestSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/pinterest/PinterestHooks;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.pinterest.PinterestSettingsActivity"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_ADS = "Ads"
    const val CATEGORY_FEED = "Feed"
    const val CATEGORY_PRIVACY = "Privacy"
    const val CATEGORY_SYSTEM = "System"

    val COMPATIBILITY_PINTEREST = Compatibility(
        name = "Pinterest",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE60023,
        signatures = setOf("341d6881b1ecf38361fbf8c8fbae0aa516b45375c39ef5e78b161869acc1bcfa"),
        targets = listOf(
            AppTarget(version = "14.46.0", minSdk = 29),
            AppTarget(version = "14.45.0", minSdk = 29),
            AppTarget(version = "14.44.0", minSdk = 29),
            AppTarget(version = "14.30.0", minSdk = 29),
            AppTarget(version = "14.25.0", minSdk = 28),
        ),
    )
}

internal enum class PinterestFeatureId(val id: String) {
    HIDE_PROMOTED_PINS("hide_promoted_pins"),
    HIDE_AD_VIEWS("hide_ad_views"),
    HIDE_SHOPPING_PINS("hide_shopping_pins"),
    DISABLE_GMA_AND_SANDBOX("disable_gma_and_sandbox"),
    DISABLE_APPSFLYER("disable_appsflyer"),
    DISABLE_BUGSNAG("disable_bugsnag"),
    DISABLE_FIREBASE_ANALYTICS("disable_firebase_analytics"),
    DISABLE_GOOGLE_ENGAGE("disable_google_engage"),
    SANITIZE_COPY_LINKS("sanitize_copy_links"),
    SANITIZE_SHARING_LINKS("sanitize_sharing_links"),
    DISABLE_SCREENSHOT_DETECTION("disable_screenshot_detection"),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield"),
    DISPLAY_COMFORT("display_comfort"),
    FLOATING_PILL_AND_DIAG("floating_pill_and_diag"),
    CLONE_PACKAGE_BRANDING("clone_package_branding"),
}
