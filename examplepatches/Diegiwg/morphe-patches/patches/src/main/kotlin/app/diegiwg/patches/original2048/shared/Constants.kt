package app.diegiwg.patches.original2048.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_ORIGINAL2048 = Compatibility(
        name = "2048",
        packageName = "com.androbaby.original2048",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF5F2E8,
        targets = listOf(
            AppTarget(
                version = "3.7",
                minSdk = 32,
            ),
        ),
    )
}
