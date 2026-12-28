package io.github.osamudazai666.skipintro.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val EXTENSION_CLASS = "Lio/github/osamudazai666/skipintro/SkipIntro;"

    val COMPATIBILITY_STREMIO = Compatibility(
        name = "Stremio",
        packageName = "com.stremio.one",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x8A5AAB,
        targets = listOf(
            AppTarget(version = "2.3.2", description = "Android Mobile with Auto, Undo skip and audio matching for intros and credits."),
            AppTarget(version = "2.6.1", description = "Uses Stremio’s own controls. Choose 2.3.2 for Auto and Undo skip."),
            // Newer phone releases usually keep the same player code.
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
