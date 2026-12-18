/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/shared/MapsConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor Maps X0R constants & compatibility targets

package app.zaxor.patches.maps.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

internal object MapsConstants {
    const val PACKAGE_NAME = "com.google.android.apps.maps"
    const val EXTENSION_FILE = "extensions/maps.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/"
    const val RUNTIME_CLASS = "Lapp/zaxor/extension/maps/MapsX0RRuntime;"
    const val API_IDENTITY_BRIDGE_CLASS = "Lapp/zaxor/extension/maps/MapsApiIdentityBridge;"
    const val THEME_ENGINE_CLASS = "Lapp/zaxor/extension/maps/MapsThemeAndShapeEngine;"
    const val OFFLINE_ENGINE_CLASS = "Lapp/zaxor/extension/maps/MapsCommunityAlertsAndOfflineEngine;"
    const val PREFS_CLASS = "Lapp/zaxor/extension/maps/ZaxorMapsPrefs;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.maps.MapsX0RSettingsActivity"
    const val OLED_POWER_SAVER_ACTIVITY_NAME = "app.zaxor.extension.maps.MapsOledPowerSaverActivity"

    /** Official Google LLC Maps signing certificate fingerprints (legacy lineage & Android 13+ V3 rotated key). */
    const val GOOGLE_MAPS_LEGACY_SHA1 = "38918a453d07199354f8b19af05ec6562ced5788"
    const val GOOGLE_MAPS_LEGACY_SHA256 = "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83"
    const val GOOGLE_MAPS_V3_SHA1 = "bd32424203e0fb25f36b57e5aa356f9bdd1da998"
    const val GOOGLE_MAPS_V3_SHA256 = "7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053"

    const val MAPS_LATEST_VERSION = "26.50.01.1037654286"
    const val MAPS_LATEST_VERSION_CODE = 1068929364

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_COCKPIT = "01 · Cockpit HUD & Road-Trip"
    const val CATEGORY_DISPLAY = "02 · Display, Thermal & Audio"
    const val CATEGORY_PRIVACY = "03 · Privacy & Security"
    const val CATEGORY_SYSTEM = "04 · System & Coexistence"

    /** Official Google LLC Maps signing certificates (minSdk 33+ and legacy lineage). */
    val GOOGLE_MAPS_SIGNATURES = setOf(
        "7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053",
        "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83",
        "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d",
    )

    val COMPATIBILITY_MAPS = Compatibility(
        name = "Google Maps",
        packageName = PACKAGE_NAME,
        description = "100% Clean-Room Maps Aurora: Aurora v5.1 Hub, Android 18 Guard, Live GPS HUD & Slope, Fuel/EV Range, GPX, Privacy Lock & Coexistence.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x14B8A6,
        formFactor = FormFactor.MOBILE,
        signatures = GOOGLE_MAPS_SIGNATURES,
        targets = listOf(
            AppTarget(
                version = MAPS_LATEST_VERSION,
                versionCodes = SupportedAbi.entries.associateWith { MAPS_LATEST_VERSION_CODE },
                minSdk = 29,
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 29,
            ),
        ),
    )
}
