package app.template.patches.strava.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/** Strava's APK/version compatibility window (mirrored for local imports). */
internal val COMPATIBILITY_STRAVA = Compatibility(
        name = "Strava",
        packageName = "com.strava",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFC4C02,
        targets = listOf(
            AppTarget(version = "486.9", versionCode = 12400193),
            AppTarget(version = "486.11", versionCode = 12400195),
            AppTarget(version = "490.15", versionCode = 12400619),
            AppTarget(version = "494.14", versionCode = 12401045),
        )
    )
