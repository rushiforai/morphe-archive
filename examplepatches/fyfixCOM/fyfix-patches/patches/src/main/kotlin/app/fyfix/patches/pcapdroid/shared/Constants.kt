package app.fyfix.patches.pcapdroid.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_PCAPDROID = Compatibility(
        name = "PCAPdroid",
        packageName = "com.emanuelef.remote_capture",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3F51B5,
        targets = listOf(
            AppTarget(version = "2.0.5")
        )
    )
}
