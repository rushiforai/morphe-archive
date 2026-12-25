package app.morphe.patches.videodownloader

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Video Downloader 2.8.0 (video.downloader.videodownloader, versionCode 180), .apks
// (base + split arm64_v8a + splits de densidade, sem manifest.json). O código do app é
// ofuscado (R8, pacote padrão: ew0, ep4, bc0...), então os nomes obfuscados valem só para
// esta versão exata; os fingerprints ancoram em classe + método + assinatura, e o patch
// fica preso a 2.8.0 (no 2.7.9 os nomes eram outros: uw0/lr4).
// O versionCode vem do AndroidManifest do base.apk e é o mesmo em qualquer ABI (o patch não toca em .so).
internal val VIDEODOWNLOADER_COMPATIBILITY = Compatibility(
    name = "Video Downloader",
    packageName = "video.downloader.videodownloader",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0xE53935,
    targets = listOf(
        AppTarget(
            version = "2.8.0",
            versionCodes = mapOf(
                SupportedAbi.ARMEABI_V7A to 180,
                SupportedAbi.ARM64_V8A to 180,
            ),
            minSdk = 29,
        ),
    ),
)
