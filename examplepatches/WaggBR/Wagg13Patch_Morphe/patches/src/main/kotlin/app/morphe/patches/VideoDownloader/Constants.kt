package app.morphe.patches.videodownloader

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Video Downloader 2.7.9 (video.downloader.videodownloader, versionCode 179), .xapk da APKPure
// (base + config.armeabi_v7a + config.hdpi). O código do app é ofuscado (R8, pacote padrão:
// uw0, lr4, kx2...), então os nomes abaixo valem só para esta versão exata; os fingerprints
// ancoram em classe + método + assinatura, e o patch fica preso a 2.7.9.
// O versionCode vem do manifest.json do xapk e é o mesmo em qualquer ABI (o patch não toca em .so).
internal val VIDEODOWNLOADER_COMPATIBILITY = Compatibility(
    name = "Video Downloader",
    packageName = "video.downloader.videodownloader",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0xE53935,
    targets = listOf(
        AppTarget(
            version = "2.7.9",
            versionCodes = mapOf(
                SupportedAbi.ARMEABI_V7A to 179,
                SupportedAbi.ARM64_V8A to 179,
            ),
        ),
    ),
)
