package app.fyfix.patches.zedge.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ZEDGE = Compatibility(
        name = "Zedge",
        packageName = "net.zedge.android",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x6830D8,
        signatures = setOf(
            "6aca431c0dbb8384fb5e53dd9e078406feeb92b23c8fe09b21ff7f6802be12d7"
        ),
        targets = listOf(
            // Verified against the XAPK dissected for this bundle
            // (versionName 9.46.1 / versionCode 94600100, minSdk 29, targetSdk 36).
            AppTarget(version = "9.46.1", versionCode = 94600100, minSdk = 29),
            // Any other version: patch away at your own risk.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
