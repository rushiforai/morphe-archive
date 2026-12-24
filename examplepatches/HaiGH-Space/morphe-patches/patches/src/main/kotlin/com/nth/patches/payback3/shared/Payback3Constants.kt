package com.nth.patches.payback3.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Payback3Constants {
    val COMPATIBILITY_PAYBACK3 = Compatibility(
        name = "Payback 3",
        packageName = "net.apex_designs.pb3",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(
                version = "3.0.5",
                versionCode = 24,
                minSdk = 29
            )
        )
    )
}
