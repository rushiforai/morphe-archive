package app.morphe.patches.torquelite.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TORQUE_LITE = Compatibility(
        name = "Torque Lite",
        packageName = "org.prowl.torquefree",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1B1B1B,
        targets = listOf(
            AppTarget(version = "1.2.22"),
        ),
    )
}
