package arpit.morphe.patches.bestronger.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BESTRONGER = Compatibility(
        name = "Home workouts BeStronger",
        packageName = "com.shvagerfm.bestronger",
        // Google Play ships the app as an APKS split set (base APK plus ABI,
        // density and locale splits). The base APK carries no native libraries and
        // declares `requiredSplitTypes="base__abi,base__density"` with
        // `com.android.vending.splits.required=true`, so it is not installable on
        // its own; the whole split set is the patch input.
        apkFileType = ApkFileType.APKS_REQUIRED,
        // Brand red of the launcher icon artwork.
        appIconColor = 0xFF4134,
        targets = listOf(
            AppTarget(
                // Version and versionCode of the Google Play bundle.
                version = "7.8.2",
                versionCode = 683,
            )
        )
    )
}
