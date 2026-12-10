package app.morphe.patches.cpuz

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object CPUZCompatibility {
    // Travado em 1.60 (versionCode 60) de propósito: o R8 renomeia as classes a cada versão
    // (MainActivity e MobileAdsInitProvider mantêm o nome; ly, iy, fi0 não), então os
    // fingerprints foram escritos e conferidos contra o dex desta build.
    val CPUZ = Compatibility(
        name = "CPU-Z",
        packageName = "com.cpuid.cpu_z",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "1.60", versionCode = 60)
        )
    )
}
