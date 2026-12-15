package app.zdrgon.patches.shadowboxing.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SHADOW_BOXING = Compatibility(
        name = Strings.APP_NAME,
        packageName = "com.marcgg.boxing",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1A1A1A,
        targets = listOf(AppTarget("1.13.0")),
    )
}
