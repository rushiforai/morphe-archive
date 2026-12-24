package app.itu.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ITU_MOBIL = Compatibility(
        name = "İTÜ Mobil",
        packageName = "com.v2.itumobil",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1E3A8A,
        targets = listOf(
            AppTarget(version = "4.2.1")
        )
    )
}
