package app.zdrgon.patches.goatlas.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_GOATLAS = Compatibility(
        name = Strings.APP_NAME,
        packageName = "app.goatlas.mobile",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x43A047,
        targets = listOf(AppTarget("1.12.2")),
    )
}
