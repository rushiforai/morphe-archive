package io.github.matthewriley05.machu.patches.geometrywallpaper

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_GEOMETRY_SUPER_WALLPAPER = Compatibility(
        name = "Geometry Super Wallpaper",
        packageName = "com.miui.miwallpaper.geometry",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000,
        targets = listOf(
            // Official Unity release (versionCode 207000574).
            AppTarget(version = "ALPHA-2.7.574-11141619-vulkan"),
            // Future official releases may work but are not verified.
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
