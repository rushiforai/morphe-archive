package app.badminton.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BADMINTON = Compatibility(
        name = "Badminton 27",
        packageName = "com.projecthibiya.badminton",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x2E7D32,
        targets = listOf(
            AppTarget(version = "1.2.1"),
        )
    )
}
