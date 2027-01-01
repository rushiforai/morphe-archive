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

    val COMPATIBILITY_BALATRO_PLAY = Compatibility(
        name = "Balatro (Play Store)",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xC0392B,
        signatures = setOf("9d1204d01eee35e39765e31eb6e0bafce8218e13fd6df939c7ab10b0fcd6bf17"),
        targets = listOf(
            AppTarget(
                version = "1.8",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 47),
                isExperimental = true,
                description = "Startup failed after re-signing on Android 14. Emulator testing only.",
            ),
        ),
    )

    val COMPATIBILITY_BALATRO_REPACK = Compatibility(
        name = "Balatro (AN1 or APKVision)",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xC0392B,
        signatures = setOf(
            // Repack signing certificates, not Playstack.
            "1cbd2d0548bb11026d9ab4dbad4a2c9405ce796235d4003bcf0a0aed8bfe0c98",
            "a54b28d5675941c1d39d6937b4f8e4c69966dede417aca2785bd8dc840c8d1d8",
        ),
        targets = listOf(
            AppTarget(
                version = VERSION,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to VERSION_CODE),
                description = "AN1 or APKVision repack, build 48.",
            ),
        ),
    )
}
