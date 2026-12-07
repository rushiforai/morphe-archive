package app.pitchmod.patches.spotify

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val EXTENSION = "Lp/PitchModRate;"

/**
 * Tested on 9.2.2.2593 and 9.2.4.2659. Nothing depends on that build: code and native hooks are found by
 * content, obfuscated names are passed to the extension at patch time, and each optional
 * part turns itself off when a build lacks what it needs. Other versions are experimental.
 */
val COMPATIBILITY_SPOTIFY = Compatibility(
    name = "Spotify",
    packageName = "com.spotify.music",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1ED760,
    targets = listOf(AppTarget(version = "9.2.4.2659"), AppTarget(version = "9.2.2.2593"), AppTarget(version = null, isExperimental = true)),
)
