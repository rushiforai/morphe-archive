/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.balatro.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

internal object Constants {
    const val PACKAGE_NAME = "com.playstack.balatro.android"
    const val VERSION = "1.9"
    const val VERSION_CODE = 48

    val COMPATIBILITY_BALATRO_AN1 = Compatibility(
        name = "Balatro (AN1 build)",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xC0392B,
        signatures = setOf(
            // SHA-256 of the certificate the AN1 repack is signed with (CN=A1, not Playstack).
            "1cbd2d0548bb11026d9ab4dbad4a2c9405ce796235d4003bcf0a0aed8bfe0c98",
        ),
        targets = listOf(
            AppTarget(
                version = VERSION,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to VERSION_CODE),
                description = "balatro_1.9-an1.com.apk only.",
            ),
        ),
    )
}
