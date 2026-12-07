package app.fyfix.patches.zarchiver.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ZARCHIVER = Compatibility(
        name = "ZArchiver",
        packageName = "ru.zdevs.zarchiver",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x8D6E63,
        targets = listOf(
            AppTarget(version = "1.0.10")
        )
    )
}
