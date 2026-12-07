package app.fyfix.patches.eightballpool.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_EIGHT_BALL_POOL = Compatibility(
        name = "8 Ball Pool",
        packageName = "com.miniclip.eightballpool",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3DDC84,
        targets = listOf(
            // Verified against the APK dissected for this bundle
            // (versionName 56.36.1 / versionCode 4097, minSdk 23, targetSdk 36).
            AppTarget(version = "56.36.1", versionCode = 4097, minSdk = 23),
            // Any other version: patch away at your own risk.
            AppTarget(version = null, isExperimental = true)
        )
    )
}
