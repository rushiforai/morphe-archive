package app.fyfix.patches.bitlife.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BIT_LIFE = Compatibility(
        name = "BitLife",
        packageName = "com.candywriter.bitlife",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xE03000,
        targets = listOf(
            // Verified against the APK dissected for this bundle
            // (versionName 3.28.0 / versionCode 1082, minSdk 25, targetSdk 36).
            AppTarget(version = "3.28.0", versionCode = 1082, minSdk = 25),
            // Any other version: patch away at your own risk.
            AppTarget(version = null, isExperimental = true)
        )
    )
}
