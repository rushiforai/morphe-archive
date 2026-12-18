package app.morphe.patches.speedtest

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object SpeedtestCompatibility {
    // Travado em 7.1.6 (versionCode 267026) de propósito: o R8 renomeia classes e métodos a cada versão
    // (ads.e, purchase.google.H, ...) e os fingerprints daqui só foram conferidos contra o smali desta
    // versão. APK único (APKPure), sem splits.
    val SPEEDTEST = Compatibility(
        name = "Speedtest",
        packageName = "org.zwanoo.android.speedtest",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3A7CF5,
        targets = listOf(
            AppTarget(version = "7.1.6", versionCode = 267026)
        )
    )
}
