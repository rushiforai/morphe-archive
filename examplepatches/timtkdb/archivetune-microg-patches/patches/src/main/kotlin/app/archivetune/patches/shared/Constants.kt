package app.archivetune.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ARCHIVETUNE = Compatibility(
        name = "ArchiveTune",
        packageName = "moe.rukamori.archivetune",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x6750A4,
        targets = listOf(
            // Newest first. Only versions checked against their real release APKs (FOSS and GMS) are listed.
            AppTarget(version = "16.1.0"),
        ),
    )

    /**
     * Any ArchiveTune version. Only for patches whose fingerprints rely on nothing but text the app itself shows
     * and plain Java calls, so they keep matching across versions until that text changes.
     */
    val COMPATIBILITY_ARCHIVETUNE_ANY_VERSION = Compatibility(
        name = "ArchiveTune",
        packageName = "moe.rukamori.archivetune",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x6750A4,
        targets = listOf(
            AppTarget(version = null),
        ),
    )
}
