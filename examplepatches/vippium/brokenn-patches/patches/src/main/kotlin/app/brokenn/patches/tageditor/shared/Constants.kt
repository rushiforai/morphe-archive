package app.brokenn.patches.tageditor.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

val COMPATIBILITY_TAGEDITOR = Compatibility(
    name = "Automatic Tag Editor",
    packageName = "com.fillobotto.mp3tagger",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x00A0A0,
    formFactor = FormFactor.MOBILE,
    targets = listOf(
        AppTarget(version = "2.4.6")
    )
)
