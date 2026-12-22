package app.morphe.patches.rustore

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

val RUSTORE_COMPATIBILITY = Compatibility(
    name = "RuStore",
    packageName = "ru.vk.store",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x0077FF,
    targets = listOf(
        AppTarget(
            version = "1.117.1.0",
            versionCode = 1117100,
            minSdk = 26,
            description = "Магазин приложений RuStore",
        ),
    ),
)
