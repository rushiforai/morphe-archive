package app.morphe.patches.rustoretv

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

val RUSTORE_TV_COMPATIBILITY = Compatibility(
    name = "RuStore TV",
    packageName = "ru.vk.store.tv",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x0077FF,
    targets = listOf(
        AppTarget(
            version = "1.117.0.3",
            versionCode = 1117003,
            minSdk = 26,
            description = "RuStore для Android TV",
        ),
    ),
)
