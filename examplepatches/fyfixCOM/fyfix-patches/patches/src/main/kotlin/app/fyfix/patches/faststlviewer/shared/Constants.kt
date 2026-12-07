package app.fyfix.patches.faststlviewer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_FAST_STL_VIEWER = Compatibility(
        name = "Fast STL Viewer",
        packageName = "com.performance.meshview",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x546E7A,
        targets = listOf(
            AppTarget(version = "2.95"),
            AppTarget(version = "2.94")
        )
    )
}
