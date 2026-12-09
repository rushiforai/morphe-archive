package app.msgpatches.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_MESSENGER = Compatibility(
        name = "Messenger",
        packageName = "com.facebook.orca",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0084FF,
        targets = listOf(
            AppTarget(version = "589.0.0.118.98")
        )
    )
}
