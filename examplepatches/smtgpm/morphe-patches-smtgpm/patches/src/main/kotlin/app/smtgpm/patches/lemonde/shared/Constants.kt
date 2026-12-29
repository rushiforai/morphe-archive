/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.lemonde.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

internal object Constants {
    const val PACKAGE_NAME = "com.lemonde.androidapp"
    const val VERSION = "9.31.1"
    const val VERSION_CODE = 910020242

    val COMPATIBILITY_LEMONDE = Compatibility(
        name = "Le Monde",
        packageName = PACKAGE_NAME,
        // The Play Store build is a split APK (base + abi, language and density splits).
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        signatures = setOf(
            // SHA-256 of Le Monde's signing certificate.
            "336442fd1215ad47bca178808e1da6a875a79bbe1c62f6d5aea6e44ae76d6dff",
        ),
        targets = listOf(
            AppTarget(
                version = VERSION,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to VERSION_CODE),
                description = "APKM bundle from apkmirror.com.",
            ),
            // The patches only use classes that keep their name (see AppClasses.kt).
            AppTarget(
                version = null,
                isExperimental = true,
                description = "Untested version.",
            ),
        ),
    )
}
