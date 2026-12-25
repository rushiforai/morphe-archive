package app.morphe.patches.payback

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Payback 3 (net.apex_designs.pb3) é um jogo com engine nativo próprio (libpayback3.so) atrás de
// GameActivity. O DEX só contém SDK de anúncio, billing e os callbacks JNI GMS_*/GAME_*; a lógica de
// gameplay não está em bytecode. Por isso os patches deste app tocam apenas o que o DEX alcança
// (IAP/ads via GMS_boughtIAP e PairIP), não as funções nativas do mod de referência.
object PaybackCompatibility {
    val PAYBACK_3 = Compatibility(
        name = "Payback 3",
        packageName = "net.apex_designs.pb3",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "3.0.4", versionCode = 22),
        ),
    )
}
