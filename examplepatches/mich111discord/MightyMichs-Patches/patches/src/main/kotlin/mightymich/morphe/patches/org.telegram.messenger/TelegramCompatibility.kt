package mightymich.morphe.patches.org.telegram.messenger

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object TelegramCompatibility {
    val TELEGRAM = Compatibility(
        name = "Telegram",
        packageName = "org.telegram.messenger",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2AABEE,
        targets = listOf(
            AppTarget(version = "13.4.6"),
            AppTarget(version = "13.4.5", isExperimental = true),
            AppTarget(version = "13.4.4", isExperimental = true),
            AppTarget(version = "13.3.0", isExperimental = true),
        ),
    )
}
