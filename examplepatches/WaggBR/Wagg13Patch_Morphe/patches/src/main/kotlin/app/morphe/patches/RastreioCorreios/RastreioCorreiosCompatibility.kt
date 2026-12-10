package app.morphe.patches.rastreiocorreios

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object RastreioCorreiosCompatibility {
    // Travado em 1.8.21 (versionCode 127) de propósito: o R8 renomeia as classes a cada versão
    // (ue5, uz1...), então os fingerprints foram escritos para esta build. Sempre que possível eles
    // ancoram em strings que o R8 não troca ("DEVE_EXIBIR_ADS", "Compras ainda não carregadas.").
    //
    // Aplicar no APK BASE de dentro do .xapk (com.devplank.rastreiocorreios.apk); os splits
    // (config.*.apk) não têm código e não precisam de patch.
    val RASTREIO_CORREIOS = Compatibility(
        name = "Rastreador Correios (Rastreio Black)",
        packageName = "com.devplank.rastreiocorreios",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "1.8.21", versionCode = 127)
        )
    )
}
