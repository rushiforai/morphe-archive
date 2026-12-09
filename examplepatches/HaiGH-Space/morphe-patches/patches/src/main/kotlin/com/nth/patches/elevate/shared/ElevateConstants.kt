package com.nth.patches.elevate.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Metadata & Compatibility declaration for Elevate - Brain Training (com.wonder).
 */
object ElevateConstants {
    val COMPATIBILITY_ELEVATE = Compatibility(
        name = "Elevate - Brain Training",
        packageName = "com.wonder",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x0E6BA8,
        targets = listOf(
            AppTarget(
                version = "5.268.0",
                versionCode = 3740,
                minSdk = 26
            )
        )
    )
}
