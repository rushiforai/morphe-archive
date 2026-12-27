package com.nth.patches.chillwallpaper.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object ChillWallpaperConstants {
    val COMPATIBILITY_CHILL_WALLPAPER = Compatibility(
        name = "Chill Wallpaper",
        packageName = "com.chilllive.chillwallpaperproject",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x673AB7,
        targets = listOf(
            AppTarget(
                version = "2.1.2",
                versionCode = 20100201
            )
        )
    )
}
