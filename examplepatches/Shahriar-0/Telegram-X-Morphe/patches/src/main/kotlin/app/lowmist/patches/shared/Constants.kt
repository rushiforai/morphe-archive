package app.lowmist.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    /**
     * The package of all extension code for Telegram X, as it is written in smali.
     */
    const val EXTENSION_PACKAGE = "Lapp/lowmist/extension/telegramx"

    val COMPATIBILITY_TELEGRAM_X = Compatibility(
        name = "Telegram X",
        packageName = "org.thunderdog.challegram",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3F73A8,
        // The certificate of the releases on GitHub, Uptodown and Google Play.
        signatures = setOf("eb801a303294ba02a84d030ebb1216c438ac985ad4b89208e32d7a7190dcdd33"),
        targets = listOf(
            AppTarget(version = "0.29.3.1840-arm64-v8a", minSdk = 33),
            AppTarget(version = "0.29.3.1840-arm", minSdk = 33),
            // Android 7.0–9.0 (Nougat, Oreo, Pie).
            AppTarget(version = "0.29.3.1840-nop-arm", minSdk = 24)
        )
    )
}
