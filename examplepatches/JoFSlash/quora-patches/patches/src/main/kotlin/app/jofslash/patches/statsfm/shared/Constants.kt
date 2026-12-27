package app.jofslash.patches.statsfm.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "dev.netlob.spotistats"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "58d0a244fa893dca2420da8a13cc8dd995afdf23"

    val COMPATIBILITY_STATS_FM = Compatibility(
        name = "stats.fm",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1ED760,
        targets = listOf(
            AppTarget(version = "2.19.0"),
            AppTarget(version = "2.18.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
