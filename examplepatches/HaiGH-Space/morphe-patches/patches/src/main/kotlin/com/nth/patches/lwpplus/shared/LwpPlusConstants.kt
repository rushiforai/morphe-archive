package com.nth.patches.lwpplus.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object LwpPlusConstants {
    val COMPATIBILITY_LWPPLUS = Compatibility(
        name = "LWP+",
        packageName = "com.lb.lwp_plus",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3F51B5,
        targets = listOf(
            AppTarget(
                version = "3.83",
                versionCode = 283
            )
        )
    )
}
