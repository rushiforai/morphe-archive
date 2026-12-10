package app.morphe.patches.rastreiocorreioslardev

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object RastreioCorreiosLardevCompatibility {
    // Este é OUTRO app que o "Rastreador Correios (Rastreio Black)" (com.devplank.*, pasta
    // RastreioCorreios): é o "Rastreio Correios" da Lardev, em Compose, sem PairIP, APK único.
    //
    // Travado em 3.0.1 (versionCode 84) de propósito: o R8 renomeia as classes a cada versão
    // (o7.i, r7.j...), então os fingerprints foram escritos para esta build. Eles ancoram no
    // literal "pro" e em MobileAdsInitProvider.attachInfo (nome fixado pelo manifest).
    val RASTREIO_CORREIOS_LARDEV = Compatibility(
        name = "Rastreio Correios (Lardev)",
        packageName = "br.com.lardev.android.rastreiocorreios",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "3.0.1", versionCode = 84)
        )
    )
}
