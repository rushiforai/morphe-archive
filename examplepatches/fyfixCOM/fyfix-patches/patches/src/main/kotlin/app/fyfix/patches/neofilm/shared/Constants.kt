package app.fyfix.patches.neofilm.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_NEOFILM = Compatibility(
        name = "NeoFilm",
        packageName = "com.zerodev.neofilm",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x141414,
        targets = listOf(
            // Verified against the XAPK dissected for this bundle
            // (versionName 1.7.1 / versionCode 55, minSdk 26, targetSdk 36).
            AppTarget(version = "1.7.1", versionCode = 55, minSdk = 26),
            // Any other version: patch away at your own risk.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
