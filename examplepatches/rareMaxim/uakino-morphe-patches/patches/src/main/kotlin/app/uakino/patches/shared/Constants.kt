package app.uakino.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_UAKINO = Compatibility(
        name = "UAKino",
        packageName = "ua.kino",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1E88E5,
        targets = listOf(
            // Перевірені версії.
            AppTarget(version = "1.16"), // versionCode 29
            AppTarget(version = "1.15"), // versionCode 28
            // Новіші версії: fingerprints спираються на рядки, тож, імовірно, працюватимуть.
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
