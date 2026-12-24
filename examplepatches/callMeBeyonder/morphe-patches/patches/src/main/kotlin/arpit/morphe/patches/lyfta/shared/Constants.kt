package arpit.morphe.patches.lyfta.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_LYFTA = Compatibility(
        name = "Lyfta",
        packageName = "com.lyfta",
        // Google Play ships the app as an APKS split set (base APK plus ABI and
        // density splits). The base manifest declares
        // `requiredSplitTypes="base__abi,base__density"` and
        // `com.android.vending.splits.required=true`, so a bare base APK is neither
        // installable nor runnable; the whole split set is the patch input.
        apkFileType = ApkFileType.APKS_REQUIRED,
        // Black background of the launcher icon.
        appIconColor = 0x000000,
        signatures = setOf(
            // Google Play signing certificate SHA-256.
            "2a24cdac2d16961d3978b89cd5e62d6c796e437c06bea2a553d6ac4f5fd3b0eb",
        ),
        targets = listOf(
            AppTarget(
                // Version and versionCode of the Google Play bundle.
                version = "1.628",
                versionCode = 628,
                // The base manifest declares `minSdkVersion 32`.
                minSdk = 32,
            ),
        ),
    )
}
