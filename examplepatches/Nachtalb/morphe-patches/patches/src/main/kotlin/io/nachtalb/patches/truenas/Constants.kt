package io.nachtalb.patches.truenas

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_TRUENAS_COMPANION = Compatibility(
    name = "TrueNAS Companion",
    packageName = "com.ilytysm.truenas",
    // Only on Google Play, which delivers split APKs.
    apkFileType = ApkFileType.APKS,
    appIconColor = 0x0095D5,
    targets = listOf(AppTarget(version = "1.0")),
)
