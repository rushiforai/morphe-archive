package app.jofslash.patches.tradingview.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.tradingview.tradingviewapp"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "ecd756d635373c9d2c16bd6352c7c579d7084cf0"

    val COMPATIBILITY_TRADINGVIEW = Compatibility(
        name = "TradingView",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x131722,
        targets = listOf(
            AppTarget(version = "1.20.88.2.1002635"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
