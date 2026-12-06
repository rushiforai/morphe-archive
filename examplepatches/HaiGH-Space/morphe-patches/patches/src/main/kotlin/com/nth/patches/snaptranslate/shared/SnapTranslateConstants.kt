package com.nth.patches.snaptranslate.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object SnapTranslateConstants {
    val COMPATIBILITY_SNAP_TRANSLATE = Compatibility(
        name = "Tap Translate Screen - EZ Screen Translator",
        packageName = "com.tap_to_translate.snap_translate",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4285F4,
        targets = listOf(
            AppTarget(
                version = "1.127",
                versionCode = 127
            )
        )
    )
}
