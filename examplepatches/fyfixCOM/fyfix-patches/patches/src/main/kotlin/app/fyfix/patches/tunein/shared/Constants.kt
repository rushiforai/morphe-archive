package app.fyfix.patches.tunein.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TUNEIN = Compatibility(
        name = "TuneIn Radio",
        packageName = "tunein.player",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0B3C5D,
        targets = listOf(
            // Verified against the APK dissected for this bundle
            // (versionName 43.0 / versionCode 292294, minSdk 24, targetSdk 36).
            AppTarget(version = "43.0"),
            // Any other version: patch away at your own risk.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
