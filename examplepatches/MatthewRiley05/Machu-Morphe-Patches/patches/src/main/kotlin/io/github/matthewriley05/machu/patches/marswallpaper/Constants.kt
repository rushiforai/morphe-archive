package io.github.matthewriley05.machu.patches.marswallpaper

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_MARS_SUPER_WALLPAPER = Compatibility(
        name = "Mars Super Wallpaper",
        packageName = "com.miui.miwallpaper.mars",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000,
        targets = listOf(
            // Official Unity release (versionCode 206000574).
            AppTarget(version = "ALPHA-2.6.574-11131423-ogl-64"),
            // Future official releases may work but are not verified.
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
