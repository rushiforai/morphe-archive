package app.morphe.patches.rootchecker

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object RootCheckerCompatibility {
    // Travado em 6.5.13 (versionCode 212) de propósito: o R8 renomeia classes e métodos a cada versão
    // (lk0, i91, ...) e o fingerprint das flags de compra aponta direto para Llk0;. Só 6.5.13 foi
    // conferida contra o smali. APK único (APKPure), sem splits.
    val ROOT_CHECKER = Compatibility(
        name = "Root Checker",
        packageName = "com.joeykrim.rootcheck",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "6.5.13", versionCode = 212)
        )
    )
}
