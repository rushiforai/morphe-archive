package app.v4n1x.patches.rawcam.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_RAWCAM = Compatibility(
        name = "Native Camera",
        packageName = "com.rawcam.app",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(
                version = "1.4.8",
                versionCode = 60,
                minSdk = 26,
            ),
        ),
    )
}
