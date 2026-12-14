package app.adrianoowo.patches.creative.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CREATIVE = Compatibility(
        name = "Creative",
        packageName = "com.creative.apps.creative",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFA502F,
        targets = listOf(
            AppTarget(
                version = "2.11.08",
                minSdk = 29,
            ),
            AppTarget(
                version = null,
                minSdk = 29,
                isExperimental = true,
            ),
        ),
    )
}
