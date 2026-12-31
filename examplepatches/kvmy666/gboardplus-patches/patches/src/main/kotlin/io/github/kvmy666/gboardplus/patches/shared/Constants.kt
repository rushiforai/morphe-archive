package io.github.kvmy666.gboardplus.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY_GBOARD = Compatibility(
        name = "Gboard",
        packageName = "com.google.android.inputmethod.latin",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4285F4,
        targets = listOf(
            AppTarget(
                version = "18.6.7.1002251336-release-arm64-v8a",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 176071990),
                minSdk = 32,
            ),
        ),
    )
}
