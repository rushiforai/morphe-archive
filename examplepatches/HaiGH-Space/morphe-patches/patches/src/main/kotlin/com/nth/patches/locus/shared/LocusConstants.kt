package com.nth.patches.locus.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object LocusConstants {
    val COMPATIBILITY_LOCUS = Compatibility(
        name = "Locus Map",
        packageName = "menion.android.locus",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(
                version = "4.37.1",
                versionCode = 1229
            )
        )
    )
}
