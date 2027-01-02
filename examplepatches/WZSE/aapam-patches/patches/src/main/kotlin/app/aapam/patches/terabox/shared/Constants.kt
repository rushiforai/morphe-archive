package app.aapam.patches.terabox.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TERABOX = Compatibility(
        packageName = "com.dubox.drive",
        name = "TeraBox",
        description = "TeraBox: Cloud Storage Space",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(
                version = "4.31.0",
                minSdk = 24,
            ),
        ),
    )
}
