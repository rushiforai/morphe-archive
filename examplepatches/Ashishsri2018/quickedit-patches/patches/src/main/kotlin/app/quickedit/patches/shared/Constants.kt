package app.quickedit.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_QUICKEDIT = Compatibility(
        name = "QuickEdit Text Editor",
        packageName = "com.rhmsoft.edit",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4C60DC,
        signatures = setOf(
            "b67b7353c0b834c814539220ae707a401d1a1a4747b78a020bcb75ead03c93ce"
        ),
        targets = listOf(
            AppTarget(
                version = "1.12.13",
                minSdk = 24
            )
        )
    )
}
