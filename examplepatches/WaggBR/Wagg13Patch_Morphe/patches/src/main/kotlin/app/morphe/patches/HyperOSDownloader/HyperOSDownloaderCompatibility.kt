package app.morphe.patches.hyperosdownloader

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object HyperOSDownloaderCompatibility {
    // Travado em 6.1.0 (versionCode 196) de propósito: o app é Flutter (toda a lógica de
    // negócio roda em Dart AOT dentro de libapp.so), e as poucas classes Java/Kotlin que
    // sobram no classes.dex (PairIP, SDK nativo do RevenueCat) são renomeadas pelo R8 a cada
    // build, então os fingerprints abaixo foram escritos e conferidos contra o smali desta
    // versão específica (nomes de classe como Ltc0;, Lsc0;, Lc92; não são estáveis entre
    // versões).
    //
    // Baixado do APKMirror como 4 partes (base + splits de ABI/densidade/idioma); aplicar só
    // no APK base (en.hyperosdownloader_6.1.0-196...apk), os splits não têm código.
    val HYPEROS_DOWNLOADER = Compatibility(
        name = "HyperOS Downloader",
        packageName = "en.hyperosdownloader",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "6.1.0", versionCode = 196)
        )
    )
}
