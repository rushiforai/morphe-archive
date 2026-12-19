package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_DIALER = Compatibility(
        name = "Phone by Google",
        packageName = "com.google.android.dialer",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1A73E8,
        targets = listOf(
            AppTarget(
                version = "248.0.1022333004-go"
            )
        )
    )
}
