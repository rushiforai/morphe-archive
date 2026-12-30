package com.nth.patches.duocards.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object DuocardsConstants {
    val COMPATIBILITY_DUOCARDS = Compatibility(
        name = "DuoCards",
        packageName = "com.duocards.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x3B82F6,
        targets = listOf(
            AppTarget(
                version = "1.21.3",
                versionCode = 12103
            )
        )
    )
}
