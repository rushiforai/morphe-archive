package dev.betterclient.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_NOTHINGX = Compatibility(
        name = "Nothing X",
        packageName = "com.nothing.smartcenter",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF0045,
        targets = listOf(
            AppTarget(
                version = null
            )
        )
    )
}