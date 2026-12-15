package app.zdrgon.patches.nonogram.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_NONOGRAM = Compatibility(
        name = "Nonogram.com",
        packageName = "com.easybrain.nonogram",

        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x2B4C7E,
        targets = listOf(
            AppTarget(version = "5.35.0"),
        ),
    )
}
