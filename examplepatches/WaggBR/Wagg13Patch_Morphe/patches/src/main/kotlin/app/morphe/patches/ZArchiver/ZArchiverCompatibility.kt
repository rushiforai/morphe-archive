package app.morphe.patches.zarchiver

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object ZArchiverCompatibility {
    // Travado em 1.0.10 (versionCode 101035) de propósito: o R8 renomeia classes e métodos a cada versão
    // (s0.b, b.d, ...) e os fingerprints daqui apontam direto para esses nomes. Só 1.0.10 foi conferida
    // contra o smali. APK único (APKPure), sem splits.
    val ZARCHIVER = Compatibility(
        name = "ZArchiver",
        packageName = "ru.zdevs.zarchiver",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "1.0.10", versionCode = 101035)
        )
    )
}
