package app.mydsu.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_MYDSU = Compatibility(
        name = "MyDSU",
        packageName = "com.ristocloudgroup.mydsu",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE30613,
        targets = listOf(
            AppTarget(
                version = null,
                minSdk = 32
            ),
            AppTarget(
                version = "2026.3.10",
                minSdk = 32
            )
        )
    )
}
