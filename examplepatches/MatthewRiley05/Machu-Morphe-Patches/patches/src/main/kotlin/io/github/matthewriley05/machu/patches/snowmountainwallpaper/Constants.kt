package io.github.matthewriley05.machu.patches.snowmountainwallpaper

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SNOW_MOUNTAIN_SUPER_WALLPAPER = Compatibility(
        name = "Snow Mountain Super Wallpaper",
        packageName = "com.miui.miwallpaper.snowmountain",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000,
        targets = listOf(
            // Official release (versionCode 207000575).
            AppTarget(version = "ALPHA-2.7.575-12301939-vulkan"),
            // Future official releases may work but are not verified.
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
