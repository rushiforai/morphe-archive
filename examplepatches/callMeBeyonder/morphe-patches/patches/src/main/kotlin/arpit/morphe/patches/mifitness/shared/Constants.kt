package arpit.morphe.patches.mifitness.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_MIFITNESS = Compatibility(
        name = "Mi Fitness",
        packageName = "com.xiaomi.wearable",
        // Google Play ships the app as an APKS split bundle: the base APK declares
        // `requiredSplitTypes="base__abi,base__density"` and carries no native
        // libraries, while the arm64-v8a and xxhdpi splits are mandatory. The whole
        // container is the patch input.
        apkFileType = ApkFileType.APKS_REQUIRED,
        // Orange accent of the launcher icon (#FF5B2C).
        appIconColor = 0xFF5B2C,
        signatures = setOf(
            // Current (v3.1) Xiaomi signer certificate SHA-256 (apksigner verify).
            "3fb18466b99ce7dcf5b85d4c326d88b04e076671a01259a143969905d54e0f1a",
        ),
        targets = listOf(
            AppTarget(
                version = "3.60.0i",
                versionCode = 360000,
            ),
        ),
    )
}
