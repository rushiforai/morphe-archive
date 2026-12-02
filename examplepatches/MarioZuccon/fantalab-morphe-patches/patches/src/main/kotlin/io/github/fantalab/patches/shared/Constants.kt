/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Target declaration for FantaLab Manager. The stock app ships as an APKM split bundle, but the
 * file type is only a recommendation, so a base APK is accepted too.
 */
internal val COMPATIBILITY = Compatibility(
    name = "FantaLab Manager",
    packageName = "com.fantalab.app",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x0B6E4F,
    signatures = setOf(
        // SHA-256 of the signing certificate of the stock 2.11.6 APK.
        "62839b49d5c56f48a6f086f42fa31920922dc66e9f084ea6028c55327ddfd81b"
    ),
    targets = listOf(
        AppTarget(
            version = "2.11.6",
            versionCode = 457,
            minSdk = 24,
            description = "Version installed on the test device (versionCode 457).",
        )
    ),
)
