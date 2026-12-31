package app.waylo.patches.podcastaddict

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_PODCAST_ADDICT = Compatibility(
        name = "Podcast Addict",
        packageName = "com.bambuna.podcastaddict",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF4511E,
        targets = listOf(
            // Versions the patch has been tested against. Newest first, so Morphe suggests it.
            AppTarget(
                version = "2026.18.1" // tested on device with the app's own swipe actions off
            ),
            AppTarget(
                version = "2026.17.1" // build 21890. Tested with the app's own swipe actions (added in 2026.17) off.
            ),
            AppTarget(
                version = "2026.16" // build 21869
            ),
            AppTarget(
                version = "2026.15" // tested on device; no APK checked with the Morphe CLI
            ),
            AppTarget(
                version = "2026.14.1" // build 21853, RecyclerView based lists
            ),
            AppTarget(
                version = "2026.14" // build 21833
            ),
            AppTarget(
                version = "2026.7" // build 21719
            ),
            // The fingerprints avoid obfuscated names, so later versions are expected to work.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
