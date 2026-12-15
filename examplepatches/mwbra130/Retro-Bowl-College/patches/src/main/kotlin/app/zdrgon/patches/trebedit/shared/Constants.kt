package app.zdrgon.patches.trebedit.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TREBEDIT = Compatibility(
        name = "TrebEdit",
        packageName = "com.teejay.trebedit",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x516172,
        targets = listOf(
            AppTarget(version = "3.6.9")
        )
    )
}
