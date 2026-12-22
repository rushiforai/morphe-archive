package app.morphe.patches.nicovideo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Targets: jp.nicovideo.android 9.20.0 (versionCode 485),
     * 9.21.0 (versionCode 486), 9.22.0 (versionCode 487) and
     * 9.22.1 (versionCode 488), APKMirror APKM builds.
     * The fingerprints in this project are anchor-based and do not use
     * obfuscated class/method names, so they match both builds (and are
     * expected to survive future renames); each target listed here was
     * verified individually.
     */
    val COMPATIBILITY_NICOVIDEO = Compatibility(
        name = "Niconico",
        packageName = "jp.nicovideo.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xC08814,
        targets = listOf(
            AppTarget(version = "9.20.0"),
            AppTarget(version = "9.21.0"),
            AppTarget(version = "9.22.0"),
            AppTarget(version = "9.22.1"),
        ),
    )
}
