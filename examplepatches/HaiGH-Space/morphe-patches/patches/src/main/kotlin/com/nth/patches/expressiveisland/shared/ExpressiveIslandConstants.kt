package com.nth.patches.expressiveisland.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object ExpressiveIslandConstants {
    val COMPATIBILITY_EXPRESSIVE_ISLAND = Compatibility(
        name = "Expressive Island",
        packageName = "app.expressiveisland",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF5722,
        targets = listOf(
            AppTarget(
                version = "0.1.29",
                versionCode = 52
            ),
            AppTarget(
                version = "0.1.46",
                versionCode = 69
            )
        )
    )
}
