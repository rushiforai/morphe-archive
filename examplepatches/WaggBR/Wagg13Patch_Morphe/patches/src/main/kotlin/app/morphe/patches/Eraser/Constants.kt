package app.morphe.patches.eraser

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Background Eraser 36.0.0 (com.handycloset.android.eraser, versionCode 37), bundle .apkm do
// APKMirror. O app é ofuscado (R8) e não tem compra/assinatura: todos os recursos já são grátis,
// a única coisa a remover são os anúncios do AdMob (banner + intersticial).
internal val ERASER_COMPATIBILITY = Compatibility(
    name = "Background Eraser",
    packageName = "com.handycloset.android.eraser",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x0078FF,
    targets = listOf(
        AppTarget(version = "36.0.0", versionCode = 37),
    ),
)
