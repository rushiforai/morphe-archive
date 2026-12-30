package com.nth.patches.daytracker.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object DaytrackerConstants {
    val COMPATIBILITY_DAYTRACKER = Compatibility(
        name = "Day Counter",
        packageName = "com.bitsens.daytracker",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4CAF50,
        targets = listOf(
            AppTarget(
                version = "1.45.0",
                versionCode = 359
            )
        )
    )
}
