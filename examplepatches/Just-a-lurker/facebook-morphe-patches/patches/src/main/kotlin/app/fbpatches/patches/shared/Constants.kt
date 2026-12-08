package app.fbpatches.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY_FACEBOOK = Compatibility(
        name = "Facebook",
        packageName = "com.facebook.katana",
        // APKMirror ships this version as an .apkm bundle.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1877F2,
        targets = listOf(
            AppTarget(
                version = "589.0.0.103.55",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 707827137,
                    SupportedAbi.ARMEABI_V7A to 707827136,
                ),
                minSdk = 30,
            )
        )
    )
}
