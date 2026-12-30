package app.southstar21.patches.youtubemusic.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_YOUTUBE_MUSIC = Compatibility(
        name = "YouTube Music",
        packageName = "com.google.android.apps.youtube.music",
        // For every version alike. A plain APK is recommended, not required, so Morphe Manager takes
        // an APKM too (APKMirror has 9.35.54 as one), after a warning when Morphe Patches are ticked.
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF0033,
        targets = listOf(
            // Only these versions are offered. Many hooks find obfuscated code by its shape (the
            // layout style, the Litho children and element encoding, the audio sink's volume, the
            // seek bar's heights, the player state), so on any other version a patch can fail to
            // apply or hook a method that only looks the same (on 9.46.51, Player tweaks loses its
            // seek bar, times and button sizes). Unlike Instagram, there's no "any version" target.
            //
            // The newest version Morphe Patches call stable, the one to recommend (from their 2.9).
            AppTarget(
                version = "9.40.51",
            ),
            // The stable version of Morphe Patches 2.8, which don't know 9.40.51 yet.
            AppTarget(
                version = "9.35.54",
            ),
            // Experimental in Morphe Patches too: Morphe Manager offers it once experimental
            // versions are on.
            AppTarget(
                version = "9.51.51",
                isExperimental = true,
            ),
        ),
    )
}
