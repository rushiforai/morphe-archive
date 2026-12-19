package io.github.showfor.morphe.telegram.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val EXTENSION_CLASS_CONTROLLER =
        "Lio/github/showfor/morphe/telegram/extension/BandwidthController;"
    const val EXTENSION_CLASS_UI =
        "Lio/github/showfor/morphe/telegram/extension/BandwidthUiBridge;"

    val COMPATIBILITY_TELEGRAM = Compatibility(
        name = "Telegram",
        packageName = "org.telegram.messenger",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2AABEE,
        targets = listOf(
            AppTarget(version = "12.10.1"),
            AppTarget(version = "13.4.6"),
            AppTarget(version = null, isExperimental = true),
        ),
    )

    val COMPATIBILITY_TELEGRAM_WEB = Compatibility(
        name = "Telegram (Direct)",
        packageName = "org.telegram.messenger.web",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2AABEE,
        targets = listOf(
            AppTarget(version = "13.4.6"),
            AppTarget(version = "12.10.1"),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
