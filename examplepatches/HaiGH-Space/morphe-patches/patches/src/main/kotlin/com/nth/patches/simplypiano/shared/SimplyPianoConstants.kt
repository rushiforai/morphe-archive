package com.nth.patches.simplypiano.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object SimplyPianoConstants {
    val COMPATIBILITY_SIMPLY_PIANO = Compatibility(
        name = "Simply Piano",
        packageName = "com.joytunes.simplypiano",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x00A8E8,
        targets = listOf(
            AppTarget(
                version = "7.33.11",
                versionCode = 5294
            )
        )
    )
}
