package app.morphe.patches.stickermaker

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Own Sticker Maker for WhatsApp ("StickerMaker - WASticker") 1.30.80
// (customstickermaker.whatsappstickers.personalstickersforwhatsapp, versionCode 80002),
// .xapk da APKPure (base + config.arm64_v8a + config.xxhdpi).
// O código é ofuscado (R8 + strings criptografadas em nativo), então os nomes de classe dos
// fingerprints (Le61;, Lp03;, Lxv4;, Lg10;) valem só para esta versão exata.
internal val STICKERMAKER_COMPATIBILITY = Compatibility(
    name = "StickerMaker - WASticker",
    packageName = "customstickermaker.whatsappstickers.personalstickersforwhatsapp",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x25D366,
    targets = listOf(
        AppTarget(
            version = "1.30.80",
            versionCodes = mapOf(
                SupportedAbi.ARM64_V8A to 80002,
            ),
        ),
    ),
)
