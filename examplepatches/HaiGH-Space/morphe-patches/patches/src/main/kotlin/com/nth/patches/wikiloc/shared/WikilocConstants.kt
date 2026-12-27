package com.nth.patches.wikiloc.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object WikilocConstants {
    val COMPATIBILITY_WIKILOC = Compatibility(
        name = "Wikiloc - Trails of the World",
        packageName = "com.wikiloc.wikilocandroid",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4CAF50,
        targets = listOf(
            AppTarget(
                version = "3.66.13",
                versionCode = 1482
            )
        )
    )
}
