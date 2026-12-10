package app.morphe.patches.ometv

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object OmeTVCompatibility {
    // Travado em 605116 (versionCode 605116) de propósito: o patch só mexe no
    // AndroidManifest, mas as chaves de telemetria foram conferidas contra o código desta build.
    //
    // Aplicar no APK BASE de dentro do .xapk (omegle.tv.apk); os splits (config.*.apk) não têm
    // código nem manifest de componentes e não precisam de patch.
    val OMETV = Compatibility(
        name = "OmeTV",
        packageName = "omegle.tv",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "605116", versionCode = 605116)
        )
    )
}
