package app.morphe.patches.klikk.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_KLIKK =
        Compatibility(
            packageName = "com.angel.klikk",
            name = "Klikk",
            apkFileType = ApkFileType.APKS,
            appIconColor = 0xF20519,
            signatures = setOf("38a6da45b9097c0286b962a804d3c3d65511685fef6ead76cdcfa1690c3bb592"),
            targets = listOf(AppTarget(version = "3.8.6", versionCode = 171, minSdk = 29)),
        )
}
