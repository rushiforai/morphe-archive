package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_APP_KILLER = Compatibility(
        name = "App Killer",
        packageName = "com.killapps.closeapps.closerunningapps",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0CC080,
        targets = listOf(
            AppTarget(version = "1.0.63"),
            AppTarget(version = "1.0.66"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
