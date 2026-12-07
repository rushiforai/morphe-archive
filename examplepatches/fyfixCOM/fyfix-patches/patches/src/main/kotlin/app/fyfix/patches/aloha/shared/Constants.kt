package app.fyfix.patches.aloha.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ALOHA = Compatibility(
        name = "Aloha Browser",
        packageName = "com.aloha.browser",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1C1D26,
        targets = listOf(
            // Verified against the XAPK dissected for this bundle
            // (versionName 8.14.1 / versionCode 829141, minSdk 32, targetSdk 36).
            AppTarget(version = "8.14.1"),
            // Any other version: patch away at your own risk.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
