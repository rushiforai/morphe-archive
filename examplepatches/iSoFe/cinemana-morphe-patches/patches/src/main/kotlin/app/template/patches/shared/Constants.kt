package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CINEMANA = Compatibility(
        name = "Cinemana",
        packageName = "com.shabakaty.cinemana",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(
                version = "5.3.3"
            )
        )
    )
}
