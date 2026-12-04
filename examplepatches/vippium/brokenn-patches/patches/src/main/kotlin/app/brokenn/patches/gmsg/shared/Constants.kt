package app.brokenn.patches.gmsg.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_GMSG = Compatibility(
        name = "Google Messages",
        packageName = "com.google.android.apps.messaging",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1A73E8,
        formFactor = FormFactor.MOBILE,

        targets = listOf(AppTarget(version = null))
    )
}
