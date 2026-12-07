package app.notknownn.patches.smartlauncher

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SMART_LAUNCHER = Compatibility(
        name = "Smart Launcher",
        packageName = "ginlemon.flowerfree",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(
                version = "6.6 build 030"
            )
        )
    )
}
