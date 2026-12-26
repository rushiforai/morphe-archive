package app.lowmist.patches.patches.telegramx

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_TELEGRAM_X = Compatibility(
    name = "Telegram X",
    packageName = "org.thunderdog.challegram",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x3F73A8,
    targets = listOf(
        AppTarget(version = "0.29.2.1834-arm64-v8a"),
        AppTarget(version = "0.29.1.1817-arm64-v8a")
    )
)