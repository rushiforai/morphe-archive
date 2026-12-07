package com.hfbauman.patches.colgate

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object ColgateConstants {
    val COMPATIBILITY_COLGATE_CONNECT = Compatibility(
        name = "Colgate Connect",
        packageName = "com.colgate.hum",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE21836,
        targets = listOf(
            AppTarget(
                version = "2.27.0"
            )
        )
    )
}
