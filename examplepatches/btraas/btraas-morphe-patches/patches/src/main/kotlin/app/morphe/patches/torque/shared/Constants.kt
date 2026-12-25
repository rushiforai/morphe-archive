package app.morphe.patches.torque.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TORQUE_PRO = Compatibility(
        name = "Torque Pro",
        packageName = "org.prowl.torque",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1B1B1B,
        targets = listOf(
            AppTarget(version = "1.8.202"),
        ),
    )
}
