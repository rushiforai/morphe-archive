package app.morphe.patches.mailru

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

val MAIL_RU_COMPATIBILITY = Compatibility(
    name = "Mail.ru",
    packageName = "ru.mail.mailapp",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x005FF9,
    targets = listOf(
        AppTarget(
            version = "15.120.1.157682",
            versionCode = 157682,
            minSdk = 26,
            description = "Почта Mail.ru для Android",
        ),
    ),
)
