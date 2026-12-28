package app.morphe.patches.lightroom

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Lightroom 12.0.11 (versionCode 711201110). Conferido contra o smali do APK stock
// baixado do APKMirror (signer da Adobe). O alvo anterior era a 12.0.10; esta versão
// tem o PairIP removível e o estado Premium em Lkh/b;->getAccountStatus().
object LightroomCompatibility {
    val LIGHTROOM_12_0_11 = Compatibility(
        name = "Lightroom",
        packageName = "com.adobe.lrmobile",
        apkFileType = ApkFileType.APKM,
        targets = listOf(
            AppTarget(version = "12.0.11", versionCode = 711201110)
        )
    )

    // Lightroom 12.1.02 SAMSUNG GALAXY STORE ONLY (versionCode 711201400,
    // APK unico, assinado pela Adobe Touch Tools). Esta distribuicao NAO tem
    // PairIP: zero classes com/pairip no DEX, sem libpairipcore.so e sem
    // DT_NEEDED dela nas libs (conferido em 2026-12-23). Os anchors de
    // premium sao identicos aos do APKMirror 12.1.02 (Lp9;/Lg1j;/Lgv9;),
    // mas nao precisa de strip PairIP nem de patch nativo. O build
    // APKMirror/Play da mesma versao NAO e suportado: tem PairIP nativo
    // (1469 slots GOT) e nao abre re-assinado — nao declarar target aqui.
    val LIGHTROOM_12_1_02_SAMSUNG = Compatibility(
        name = "Lightroom",
        packageName = "com.adobe.lrmobile",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "12.1.02", versionCode = 711201400),
            AppTarget(version = "12.1.03", versionCode = 711201500)
        )
    )
}
