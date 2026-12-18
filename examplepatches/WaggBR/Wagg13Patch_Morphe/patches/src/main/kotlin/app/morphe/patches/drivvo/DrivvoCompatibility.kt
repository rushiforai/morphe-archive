package app.morphe.patches.drivvo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object DrivvoCompatibility {
    // Travado em 14.3 (versionCode 269) de propósito: o R8 renomeia as classes a cada versão
    // (a classe de assinatura é `Ll7;` nesta build). Os fingerprints foram conferidos contra o smali desta build.
    //
    // Aplicar no base.apk de dentro do .apks (com.drivvo ... base.apk). Os splits (config.*.apk)
    // não têm código e não precisam de patch.
    val DRIVVO = Compatibility(
        name = "Drivvo",
        packageName = "br.com.ctncardoso.ctncar",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "14.3", versionCode = 269)
        )
    )
}
