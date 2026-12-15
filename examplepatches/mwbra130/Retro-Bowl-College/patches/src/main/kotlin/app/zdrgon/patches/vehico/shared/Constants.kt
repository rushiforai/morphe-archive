package app.zdrgon.patches.vehico.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_VEHICO = Compatibility(
        name = Strings.APP_NAME,
        packageName = "com.optimageeks.vehico_app",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x0090D0,
        targets = listOf(AppTarget(version = "1.2.38", isExperimental = false)),
    )
}
