package app.terryblossom.shiftboard.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SHIFTBOARD = Compatibility(
        name = "シフトボード",
        packageName = "jp.co.recruit.shiftboard",
        // ShiftBoard is distributed as an App Bundle. Uptodown lists recent versions as XAPK;
        // the plain "APK" is only the bundle base and needs its config splits to install.
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x00AF00,
        targets = listOf(
            // Verified with the 6.4.1 APK (versionCode 60401, minSdk 32 / targetSdk 36).
            AppTarget(
                version = "6.4.1",
                minSdk = 32,
                description = "Verified APK (versionCode 60401)."
            ),
            // Verified with the 5.96.0 APK (versionCode 59600, minSdk 28).
            AppTarget(
                version = "5.96.0",
                minSdk = 28,
                description = "Verified APK (versionCode 59600)."
            ),
            // Newer versions (e.g. 5.99.0 on Uptodown) are not tested.
            AppTarget(
                version = null,
                isExperimental = true,
                description = "Untested app versions. The patch only relies on the Settings activity and its setContentView call."
            )
        )
    )
}
