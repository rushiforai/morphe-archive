package app.hamu86.patches.twitch.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TWITCH = Compatibility(
        name = "Twitch",
        packageName = "tv.twitch.android.app",
        // Twitch is an APK bundle (.apkm) on APKMirror.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x9146FF,
        targets = listOf(
            // Tested versions.
            AppTarget(
                version = "32.5.0"
            ),
            AppTarget(
                version = "32.2.0"
            ),
            // The patches only use player classes that are not obfuscated,
            // so other versions are expected to work.
            AppTarget(
                version = null,
                isExperimental = true
            ),
        )
    )
}
