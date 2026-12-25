package app.morphe.patches.cpux

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object CPUXCompatibility {
    // Travado em 4.1.8 (versionCode 418) de propósito: o R8 renomeia as classes a cada versão
    // (c9, x8, cs6...), então os fingerprints foram conferidos contra o dex desta build.
    // App "CPU X - Device & System info" (com.abs.cpu_z_advance), NÃO é o CPU-Z da CPUID
    // (com.cpuid.cpu_z, pacote CPUZ deste repo). Distribuído como bundle de splits (APKM).
    // Único recurso pago: remoção de anúncios (SKUs 1yearadfree e lifetimeadfree).
    val CPUX = Compatibility(
        name = "CPU X",
        packageName = "com.abs.cpu_z_advance",
        apkFileType = ApkFileType.APKM,
        targets = listOf(
            AppTarget(version = "4.1.8", versionCode = 418, minSdk = 29),
        ),
    )
}
