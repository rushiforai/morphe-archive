package app.morphe.patches.yandexmail

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

val YANDEX_MAIL_COMPATIBILITY = Compatibility(
    name = "Яндекс Почта",
    packageName = "ru.yandex.mail",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFFCC00,
    targets = listOf(
        AppTarget(
            version = "9.35.1",
            versionCode = 128759,
            minSdk = 32,
            description = "Яндекс Почта для Android",
        ),
    ),
)
