package app.morphe.patches.glassify

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Glassify - Widgets & Themes 1.6.1 (versionCode 316), .xapk da APKPure (base + splits
// config.arm64_v8a / config.en / config.mdpi).
// O app é ofuscado (R8): os nomes de classe (hk4, n3...) mudam a cada versão, então os
// patches ficam presos a esta versão exata e ancoram em strings estáveis.
internal val GLASSIFY_COMPATIBILITY = Compatibility(
    name = "Glassify",
    packageName = "com.mahmoudzadah.glassifywidgets",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x4FC3F7,
    targets = listOf(
        AppTarget(
            version = "1.6.1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 316),
        ),
    ),
)
