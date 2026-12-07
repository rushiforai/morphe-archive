package app.fyfix.patches.quitzilla.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_QUITZILLA = Compatibility(
        name = "Quitzilla",
        packageName = "com.despdev.quitzilla",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x7E57C2,
        targets = listOf(
            AppTarget(version = "3.0.2")
        )
    )
}
