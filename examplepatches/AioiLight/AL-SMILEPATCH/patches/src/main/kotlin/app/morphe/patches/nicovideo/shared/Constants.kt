package app.morphe.patches.nicovideo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Target: jp.nicovideo.android 9.20.0 (versionCode 485), APKMirror APKM build.
     * The obfuscated class/method names used by the fingerprints in this
     * project were extracted from exactly this build and will very likely
     * change in other versions.
     */
    val COMPATIBILITY_NICOVIDEO = Compatibility(
        name = "Niconico",
        packageName = "jp.nicovideo.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xC08814,
        targets = listOf(
            AppTarget(version = "9.20.0"),
        ),
    )
}
