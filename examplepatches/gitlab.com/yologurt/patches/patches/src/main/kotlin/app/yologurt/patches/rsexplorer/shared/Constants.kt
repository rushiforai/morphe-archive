package app.yologurt.patches.rsexplorer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_RS_EXPLORER = Compatibility(
        name = "RS File Manager",
        packageName = "com.rs.explorer.filemanager",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0480F4,
        targets = listOf(
            AppTarget(version = "2.3.2"),
        )
    )
}
