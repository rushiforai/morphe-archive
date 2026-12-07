package app.fyfix.patches.tempmail.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TEMP_MAIL = Compatibility(
        name = "Temp Mail",
        packageName = "com.tempmail",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x16C887,
        targets = listOf(
            // Verified against the XAPK dissected for this bundle
            // (versionName 4.12 / versionCode 292, minSdk 26, targetSdk 36).
            AppTarget(version = "4.12"),
            // Any other version: patch away at your own risk.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
