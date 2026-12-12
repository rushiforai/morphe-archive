package com.nth.patches.foxit.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object FoxitConstants {
    val COMPATIBILITY_FOXIT = Compatibility(
        name = "Foxit PDF Editor",
        packageName = "com.foxit.mobile.pdf.lite",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xA236B2,
        signatures = setOf(
            "1ad0de1d9554c53f6c453a4b7a891f11efdef09b7493c38dbfa73e4c4f94fc8f"
        ),
        targets = listOf(
            AppTarget(
                version = "2026.6.0.1026.0325",
                versionCode = 407
            )
        )
    )
}
