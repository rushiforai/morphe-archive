package app.zaxor.patches.maps.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    const val MAPS_PACKAGE_NAME = "com.google.android.apps.maps"
    const val MAPS_LATEST_VERSION = "26.49.00.1032234246"
    const val MAPS_LATEST_VERSION_CODE = 1068916962
    const val MAPS_STABLE_VERSION = "26.47.00.1022347503"
    const val MAPS_STABLE_VERSION_CODE = 1068892333
    const val MAPS_COMPAT_2644_VERSION = "26.44.06.1006895251"
    const val MAPS_COMPAT_2644_VERSION_CODE = 1068856906

    const val CATEGORY_CORE = "Core & Accounts"
    const val CATEGORY_CUSTOMIZATION = "Customization & Appearance"
    const val CATEGORY_PRIVACY = "Ads, Clutter & Privacy"
    const val CATEGORY_NAVIGATION = "Navigation & HUD"
    const val CATEGORY_SAFETY = "Safety Cameras & Voice"
    const val CATEGORY_OFFLINE = "Offline & Local Saved"
    const val CATEGORY_AUTO_MEDIA = "Android Auto & Media"

    /** Official Google LLC Maps signing certificates (minSdk 33+ and minSdk 24-32). */
    val GOOGLE_MAPS_SIGNATURES = setOf(
        "7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053",
        "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83",
    )

    /** Official Google LLC Maps builds verified end-to-end against DEX, resources, SDK, and real device. */
    val COMPATIBILITY_MAPS = Compatibility(
        name = "Google Maps",
        packageName = MAPS_PACKAGE_NAME,
        description = "Real-time GPS navigation, traffic, offline maps, safety cameras, Android Auto, and live in-app customization.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4285F4,
        formFactor = FormFactor.MOBILE,
        signatures = GOOGLE_MAPS_SIGNATURES,
        targets = listOf(
            AppTarget(
                version = MAPS_LATEST_VERSION,
                versionCodes = SupportedAbi.entries.associateWith { MAPS_LATEST_VERSION_CODE },
                minSdk = 29,
            ),
            AppTarget(
                version = MAPS_STABLE_VERSION,
                versionCodes = SupportedAbi.entries.associateWith { MAPS_STABLE_VERSION_CODE },
                minSdk = 29,
            ),
            AppTarget(
                version = MAPS_COMPAT_2644_VERSION,
                versionCodes = SupportedAbi.entries.associateWith { MAPS_COMPAT_2644_VERSION_CODE },
                minSdk = 29,
            ),
        ),
    )

    /** Alias retained for internal helpers. */
    val COMPATIBILITY_MAPS_2644 = COMPATIBILITY_MAPS
}
