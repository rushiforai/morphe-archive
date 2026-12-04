package app.brokenn.patches.oto.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_OTO = Compatibility(
        name = "Oto Music",
        packageName = "com.piyush.music",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE91E63,
        formFactor = FormFactor.MOBILE,
        targets = listOf(
            AppTarget(version = "5.1.8")
        )
    )
}
