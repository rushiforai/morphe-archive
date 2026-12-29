package com.nth.patches.phonewalls.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object PhoneWallsConstants {
    val COMPATIBILITY_PHONEWALLS = Compatibility(
        name = "PhoneWalls",
        packageName = "com.phonewalls.stockwallpapers",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x2196F3,
        targets = listOf(
            AppTarget(
                version = "3.4.1",
                versionCode = 433
            )
        )
    )
}
