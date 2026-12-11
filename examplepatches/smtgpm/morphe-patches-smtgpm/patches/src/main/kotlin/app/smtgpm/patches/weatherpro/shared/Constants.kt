/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.weatherpro.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val PACKAGE_NAME = "com.mg.android"
    const val VERSION = "5.6.14"

    val COMPATIBILITY_WEATHERPRO = Compatibility(
        name = "WeatherPro",
        packageName = PACKAGE_NAME,
        // The Play Store build is a split APK (base + abi, language and density splits).
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0A3D7A,
        signatures = setOf(
            // SHA-256 of MeteoGroup's signing certificate.
            "210551a173e1ed05c45c468e81eb11209a84c26077e803c9b5e38512b4ddff67",
        ),
        targets = listOf(
            AppTarget(
                version = VERSION,
                description = "APKM bundle from apkmirror.com.",
            ),
            // The patched classes and methods keep their names in the app (not obfuscated).
            AppTarget(
                version = null,
                isExperimental = true,
                description = "Untested version.",
            ),
        ),
    )
}
