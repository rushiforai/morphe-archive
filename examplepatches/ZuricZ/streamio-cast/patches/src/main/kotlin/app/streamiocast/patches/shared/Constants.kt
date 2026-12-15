package app.streamiocast.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Stremio for Android phones (the 2.x Kotlin/Compose rewrite).
     * APKMirror ships it as a split bundle (.apkm), so the file type must be APKM
     * for Morphe Manager to send users to the right download.
     */
    val COMPATIBILITY_STREMIO = Compatibility(
        name = "Stremio",
        packageName = "com.stremio.one",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x7B5BF5,
        targets = listOf(
            AppTarget(version = "2.7.0", minSdk = 29),
        )
    )
}
