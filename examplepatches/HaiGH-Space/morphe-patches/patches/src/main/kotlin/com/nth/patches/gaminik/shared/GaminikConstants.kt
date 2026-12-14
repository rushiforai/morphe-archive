package com.nth.patches.gaminik.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object GaminikConstants {
    val COMPATIBILITY_GAMINIK = Compatibility(
        name = "Gaminik",
        packageName = "com.gaminik.i18n",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF6B00,
        targets = listOf(
            AppTarget(
                version = "6.1.1",
                versionCode = 843
            )
        )
    )
}
