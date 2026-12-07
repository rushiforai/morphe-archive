package app.fyfix.patches.glassify.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_GLASSIFY = Compatibility(
        name = "Glassify",
        packageName = "com.mahmoudzadah.glassifywidgets",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x455A64,
        targets = listOf(
            // Verified against the APK dissected for this bundle
            // (versionName 1.7.1 / versionCode 337, minSdk 30, targetSdk 36).
            AppTarget(version = "1.7.1"),
            // Any other version: patch away at your own risk.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
