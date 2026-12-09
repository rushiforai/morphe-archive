package app.ghostknow.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TRANSOCKS = Compatibility(
        name = "穿梭",
        packageName = "com.fobwifi.normal",
        // 穿梭 ships as a split APK archive (.apks).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1890FF,
        signatures = setOf(
            // CN=transocks
            "67888267da7e5b3041f79ed81892c2a0617b0818b32e2f6cdd30d3f102ce3505",
        ),
        targets = listOf(
            // Any newer release is accepted experimentally: class and method names are
            // not obfuscated so fingerprints should survive minor updates.
            AppTarget(
                version = null,
                minSdk = 24,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "4.4.6",
                minSdk = 24,
            ),
        ),
    )
}
