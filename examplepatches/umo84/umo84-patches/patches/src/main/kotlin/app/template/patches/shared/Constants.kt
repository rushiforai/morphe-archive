package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Telegram-only compatibility definitions for this personal/testing repository.
 */
object Constants {
    val TELEGRAM_COMPATIBILITY = Compatibility(
        name = "Telegram",
        packageName = "org.telegram.messenger",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2CA5E0,
        targets = listOf(AppTarget(version = "13.3.1", versionCode = 73461))
    )

    /**
     * Telegram Android with the audited 13.4.3 (build 74031) target plus the previous 13.3.1
     * target. Only patches whose 13.4.3 hooks have been verified against the 13.4.3 DEX use this;
     * the remaining patches keep [TELEGRAM_COMPATIBILITY] so they are not offered for 13.4.3.
     */
    val TELEGRAM_COMPATIBILITY_LATEST = Compatibility(
        name = "Telegram",
        packageName = "org.telegram.messenger",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2CA5E0,
        targets = listOf(
            AppTarget(version = "13.4.6", versionCode = 74211),
            AppTarget(version = "13.4.4", versionCode = 74071),
            AppTarget(version = "13.4.3", versionCode = 74031),
            AppTarget(version = "13.3.1", versionCode = 73461),
        )
    )

    val TELEGRAM_PLUS_COMPATIBILITY = Compatibility(
        name = "Telegram Plus",
        packageName = "org.telegram.plus",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2CA5E0,
        targets = listOf(AppTarget(version = "13.1.1.1", versionCode = 22648))
    )

    val TELEGRAM_WEB_COMPATIBILITY = Compatibility(
        name = "Telegram Web",
        packageName = "org.telegram.messenger.web",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2CA5E0,
        targets = listOf(AppTarget(version = "13.3.1", versionCode = 73469))
    )
}