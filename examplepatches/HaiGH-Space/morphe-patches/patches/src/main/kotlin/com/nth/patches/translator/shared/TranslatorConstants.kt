package com.nth.patches.translator.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object TranslatorConstants {
    val COMPATIBILITY_TRANSLATOR = Compatibility(
        name = "Bubble Screen Translate",
        packageName = "com.niven.translator",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4285F4,
        targets = listOf(
            AppTarget(
                version = "4.5.9",
                versionCode = 133
            )
        )
    )
}
