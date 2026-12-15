package app.zdrgon.patches.alwaysonedge.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ALWAYS_ON_EDGE = Compatibility(
        name = "Always On Edge",
        packageName = "com.used.aoe",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x00E676,
        targets = listOf(
            AppTarget(version = "9.8.0")
        )
    )
}
