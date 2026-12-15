package app.zdrgon.patches.accessdots.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ACCESS_DOTS = Compatibility(
        name = "Access Dots",
        packageName = "you.in.spark.access.dots",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x00BFA5,
        targets = listOf(
            AppTarget(version = "AD_4.6_BETA")
        )
    )
}
