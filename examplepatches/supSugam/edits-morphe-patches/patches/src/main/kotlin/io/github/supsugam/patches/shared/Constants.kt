package io.github.supsugam.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

internal object Constants {
    val COMPATIBILITY_BASEL = Compatibility(
        name = "Edits",
        packageName = "com.instagram.basel",
        apkFileType = ApkFileType.APK,
        signatures = setOf(
            "5367570bad488d8da6a0fab78d9766a1a4c23c3c70fac0ad2e91c8f0bd58b432",
        ),
        targets = listOf(
            AppTarget(
                version = "410.0.0.62.71",
                minSdk = 28,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 861001207),
            ),
        ),
    )
}
