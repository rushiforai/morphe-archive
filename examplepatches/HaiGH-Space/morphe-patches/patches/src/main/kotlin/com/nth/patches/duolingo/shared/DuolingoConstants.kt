package com.nth.patches.duolingo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object DuolingoConstants {
    val COMPATIBILITY_DUOLINGO = Compatibility(
        name = "Duolingo",
        packageName = "com.duolingo",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x58CC02,
        targets = listOf(
            AppTarget(
                version = "6.107.4",
                versionCode = 2510
            )
        )
    )
}
