package app.cursedxenxz.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CRICFY = Compatibility(
        name = "CricFy TV",
        packageName = "com.cricfytv.sports",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0B7A3E,
        targets = listOf(
            AppTarget(version = "7.5")
        )
    )
}
