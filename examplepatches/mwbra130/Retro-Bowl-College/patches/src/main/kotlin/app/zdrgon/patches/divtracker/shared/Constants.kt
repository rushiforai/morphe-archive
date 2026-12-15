package app.zdrgon.patches.divtracker.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_DIVTRACKER = Compatibility(
        name = Strings.APP_NAME,
        packageName = "com.divtracker.stockapp",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x2E7D32,
        targets = listOf(AppTarget("1.37.1")),
    )
}
