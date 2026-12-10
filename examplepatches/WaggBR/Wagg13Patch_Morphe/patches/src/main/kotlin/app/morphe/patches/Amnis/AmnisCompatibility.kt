package app.morphe.patches.amnis

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Amnis - Torrent Player 1.0.18 (versionCode 9010018), bundle split (base + config.*),
// instalado via .xapk da APKPure. O app é ofuscado (R8): nomes de classe e método mudam a cada
// versão, então os fingerprints ancoram em literais ("show_ads", "remove_ads") e na assinatura.
internal val AMNIS_COMPATIBILITY = Compatibility(
    name = "Amnis",
    packageName = "com.amnis",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x3F8CFF,
    targets = listOf(
        AppTarget(
            version = "1.0.18",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 9010018),
        ),
    ),
)
