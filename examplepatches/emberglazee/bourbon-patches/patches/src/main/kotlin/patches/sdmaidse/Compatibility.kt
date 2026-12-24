package patches.sdmaidse

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_SDMAIDSE = Compatibility(
    name = "SD Maid SE",
    packageName = "eu.darken.sdmse",
    // Recommendation only; both the GitHub FOSS APK and Google Play APKM are accepted.
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4CAF50, // green
    // emptySet() = accept any signing key, so Manager lists an installed SD Maid SE as patchable.
    signatures = emptySet(),
    targets = listOf(
        // 2.3.0-rc0 (versionCode 20300000): official GitHub FOSS APK and Google Play APKM both target
        // the same package/version; the patch picks UpgradeRepoFoss or UpgradeRepoGplay by presence.
        AppTarget(
            version = "2.3.0-rc0",
            versionCode = 20300000,
            minSdk = 26,
        ),
    ),
)
