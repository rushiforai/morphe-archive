package app.morphe.patches.blackmagiccamera

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object BlackmagicCameraCompatibility {
    // Versão única suportada: 3.6.1.0001 (versionCode 26121004). Substitui a 3.5.2.0029
    // (26111003), seguindo o mesmo padrão do bump 3.3.2 -> 3.5.2: os fingerprints com nomes
    // R8 mudam a cada versão, então manter as duas exigiria um fingerprint por versão.
    //
    // O app é GRATUITO: não há Play Billing, anúncios nem SDK de telemetria (conferido: nenhuma
    // string/classe de firebase, crashlytics, analytics, billing). A 3.5.2 adiciona o PairIP
    // (com.pairip.*), que é um checador de integridade/licença da distribuição, não uma trava
    // de recurso pago. Por isso os patches aqui continuam sendo de recursos escondidos,
    // privacidade e incômodos, não de "premium".
    //
    // Distribuído como bundle de splits (APKM: base + ABI/idioma/densidade, APKMirror).
    val BLACKMAGIC_CAMERA = Compatibility(
        name = "Blackmagic Camera",
        packageName = "com.blackmagicdesign.android.blackmagiccam",
        apkFileType = ApkFileType.APKM,
        targets = listOf(
            AppTarget(version = "3.6.1.0001", versionCode = 26121004, minSdk = 33),
        )
    )
}
