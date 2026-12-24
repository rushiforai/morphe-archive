package app.streetview.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY_STREET_VIEW = Compatibility(
        name = "Street View",
        packageName = "com.google.android.street",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4285F4,
        targets = listOf(
            AppTarget(
                version = "2.0.0.484371618",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 66899
                )
            )
        )
    )
}
