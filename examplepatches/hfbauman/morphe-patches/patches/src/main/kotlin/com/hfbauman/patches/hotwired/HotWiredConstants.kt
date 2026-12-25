package com.hfbauman.patches.hotwired

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object HotWiredConstants {
    val COMPATIBILITY_HOTWIRED = Compatibility(
        name = "HotWired",
        packageName = "com.hotwired.mec",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE65100,
        targets = listOf(
            AppTarget(
                version = "1.1.4"
            )
        )
    )
}
