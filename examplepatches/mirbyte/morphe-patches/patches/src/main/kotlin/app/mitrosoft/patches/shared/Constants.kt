package app.mitrosoft.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TRADINGVIEW = Compatibility(
        name = "TradingView",
        packageName = "com.tradingview.tradingviewapp",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2962FF,
        targets = listOf(
            AppTarget(
                version = "1.20.86.0.1002565"
            )
        )
    )

    val COMPATIBILITY_BLOOMBERG = Compatibility(
        name = "Bloomberg",
        packageName = "com.bloomberg.android.plus",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "6.66.0.5604504.069af9ffeb"),
            AppTarget(version = "6.70.0.5693432.0411be1ed"),
            AppTarget(version = "6.71.0.5706597.b05d0421"),
            AppTarget(version = "6.72.0.5723694.bb6a1b0d0"),
            AppTarget(version = "6.73.0.5755393.393419c64"),
            AppTarget(version = "6.73.0.5765603.63ad99ac1"),
        )
    )

    val COMPATIBILITY_BERGFEX = Compatibility(
        name = "Bergfex Tours",
        packageName = "com.bergfex.tour",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x7ED321,
        targets = listOf(
            AppTarget(
                version = "4.56.1"
            )
        )
    )
}
