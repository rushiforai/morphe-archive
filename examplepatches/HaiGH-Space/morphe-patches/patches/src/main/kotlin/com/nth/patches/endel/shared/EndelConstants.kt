package com.nth.patches.endel.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object EndelConstants {
    val COMPATIBILITY_ENDEL = Compatibility(
        name = "Endel",
        packageName = "com.endel.endel",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x111111,
        targets = listOf(
            AppTarget(
                version = "3.140.313",
                versionCode = 314031300,
                minSdk = 24
            )
        )
    )
}
