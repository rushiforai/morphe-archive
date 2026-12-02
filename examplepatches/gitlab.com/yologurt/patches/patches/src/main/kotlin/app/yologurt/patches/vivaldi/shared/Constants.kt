package app.yologurt.patches.vivaldi.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_VIVALDI = Compatibility(
        name = "Vivaldi",
        packageName = "com.vivaldi.browser",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xEF3939,
        targets = listOf(
            AppTarget(version = "8.3.4192.96"),
        )
    )
}
