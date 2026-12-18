package com.stsmorphe.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

internal object Constants {
    const val PACKAGE_NAME = "com.humble.SlayTheSpire"
    const val TARGET_VERSION = "2.6.1"
    const val TARGET_VERSION_CODE = 2057

    val COMPATIBILITY_SLAY_THE_SPIRE = Compatibility(
        name = "Slay the Spire",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2B4C7E,
        targets = listOf(
            AppTarget(
                version = TARGET_VERSION,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to TARGET_VERSION_CODE),
                description = "Slay the Spire v2.6.1 ARM64-v8a",
            ),
        ),
    )
}
