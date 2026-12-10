package app.morphe.patches.photosearch

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Photo Search - Lens for finder 2.1.50 (com.bigqsys.photosearch.searchbyimage2020,
// versionCode 50), .xapk da APKPure (base + config.arm64_v8a + config.xxhdpi).
// Quase toda a lógica de assinatura e anúncios fica no SDK interno da BigQ
// (com.bigq.bqsdk.*), que NÃO é ofuscado; só as classes do app (ui/a, ui/c0...) são.
// Por isso os fingerprints ancoram em nomes de classe/método reais do SDK, e os patches
// ficam presos a esta versão exata.
internal val PHOTOSEARCH_COMPATIBILITY = Compatibility(
    name = "Photo Search",
    packageName = "com.bigqsys.photosearch.searchbyimage2020",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x4285F4,
    targets = listOf(
        AppTarget(
            version = "2.1.50",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 50),
        ),
    ),
)
