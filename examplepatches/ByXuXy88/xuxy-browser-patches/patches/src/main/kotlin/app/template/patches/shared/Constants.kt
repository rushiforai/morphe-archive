// Adapted from heval99/Heval-Morphe-Patches (GPL-3.0), v3.3.0.
// https://github.com/heval99/Heval-Morphe-Patches/blob/v3.3.0/patches/src/main/kotlin/app/template/patches/shared/Constants.kt
// Copyright (C) 2026 heval99 and contributors.
// Modified by ByXuXy88 for XuXy Browser Patches, December 2026: retained Firefox compatibility only and set the verified archive version codes.

package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY_FIREFOX = Compatibility(
        name = "Firefox",
        packageName = "org.mozilla.firefox",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF7139, // The icon's orange.
        signatures = setOf("a78b62a5165b4494b2fead9e76a280d22d937fee6251aece599446b2ea319b04"), // O=Mozilla Corporation
        targets = listOf(
            AppTarget(
                version = "161.0.1",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 2016199482,
                    SupportedAbi.X86_64 to 2016199486,
                ),
            ),
        ),
    )
}
