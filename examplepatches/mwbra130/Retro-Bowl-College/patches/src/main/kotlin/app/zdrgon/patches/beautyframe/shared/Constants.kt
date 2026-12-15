package app.zdrgon.patches.beautyframe.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BEAUTY_FRAME = Compatibility(
        name = "Beauty Frame",
        packageName = "com.torukmakto.beautyframe",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x0C2C54,
        targets = listOf(
            AppTarget(version = "1.5.0")
        )
    )
}
