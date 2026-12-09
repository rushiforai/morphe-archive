package com.zax4r0.morphe.patches.instagram.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi.ARM64_V8A

internal object Constants {
    val COMPATIBILITY_INSTAGRAM = Compatibility(
        name = "Instagram",
        packageName = "com.instagram.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFC483C,
        targets = listOf(
            AppTarget(
                version = "447.0.0.55.81",
                versionCodes = mapOf(
                    ARM64_V8A to 385311895,
                ),
            ),
            AppTarget(
                version = null,
                isExperimental = true,
            ),
        ),
    )
}
