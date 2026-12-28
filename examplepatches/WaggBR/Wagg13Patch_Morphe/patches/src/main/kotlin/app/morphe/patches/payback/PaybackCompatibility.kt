package app.morphe.patches.payback

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Payback 3 (net.apex_designs.pb3) é um jogo com engine nativo próprio (libpayback3.so) atrás de
// GameActivity. O DEX só contém SDK de anúncio, billing e os callbacks JNI GMS_*/GAME_*; a lógica de
// gameplay não está em bytecode. Os patches deste app tocam o que o DEX alcança (IAP/ads via
// GMS_boughtIAP e PairIP) e, na 3.0.6, o menu nativo empacota o liban0nmods.so (arm64-v8a) + overlay
// na extensão — tudo ainda entregue pelo bundle Morphe.
object PaybackCompatibility {
    val PAYBACK_3 = Compatibility(
        name = "Payback 3",
        packageName = "net.apex_designs.pb3",
        // Bundle APKCube .apks sem manifest.json: só base.apk + split_config.*.apk
        // (versão/minSdk lidos do AndroidManifest do base.apk: 3.0.6 / vc 25 / minSdk 29).
        apkFileType = ApkFileType.APKS,
        targets = listOf(
            AppTarget(version = "3.0.4", versionCode = 22),
            AppTarget(version = "3.0.6", versionCode = 25),
        ),
    )

    // 3.0.6 apenas: a .so do menu nativo (liban0nmods.so v1.6) foi construída para esta versão
    // e o overlay usa os ids de módulo do ModuleManager 1.6.
    val PAYBACK_3_306 = Compatibility(
        name = "Payback 3",
        packageName = "net.apex_designs.pb3",
        apkFileType = ApkFileType.APKS,
        targets = listOf(
            AppTarget(version = "3.0.6", versionCode = 25),
        ),
    )
}
