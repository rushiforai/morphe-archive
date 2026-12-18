package app.morphe.patches.fdroid

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object FDroidCompatibility {
    // Travado em 2.0.3 (versionCode 2000053) de propósito: a 2.0 é uma reescrita em Compose e os
    // fingerprints daqui apontam para lambdas geradas pelo compilador (Settings$lambda$1$4$1$0...),
    // cuja numeração muda a cada alteração de código. Só 2.0.3 foi conferida contra o smali.
    // O app não é ofuscado (R8 sem renomear), então classes e métodos abaixo são nomes reais.
    // APK único (F-Droid oficial), sem splits.
    val FDROID = Compatibility(
        name = "F-Droid",
        packageName = "org.fdroid.fdroid",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "2.0.3", versionCode = 2000053)
        )
    )
}
