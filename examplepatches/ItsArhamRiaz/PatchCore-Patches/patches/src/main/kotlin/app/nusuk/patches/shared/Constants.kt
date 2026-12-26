package app.nusuk.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_NUSUK = Compatibility(
        name = "Nusuk",
        packageName = "com.moh.nusukapp",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1A6B4A,
        targets = listOf(
            AppTarget(
                version = "17.8.1"
            ),
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
