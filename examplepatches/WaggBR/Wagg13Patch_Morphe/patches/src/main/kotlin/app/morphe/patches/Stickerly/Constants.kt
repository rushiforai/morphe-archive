package app.morphe.patches.stickerly

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Sticker.ly - WASticker 3.43.1 (com.snowcorp.stickerly.android, versionCode 1034301),
// bundle .apkm do APKMirror (base + config.arm64_v8a + config.armeabi_v7a).
// O app é ofuscado (as classes do app ficam em pacotes curtos tipo droom.daro.a.*, vd.*, ee.*),
// então os patches ficam presos a esta versão exata: na 3.43.1 a ofuscação foi refeita e os
// nomes das classes do app mudaram em relação à 3.40.1. Os fingerprints se ancoram só em
// nomes que NÃO são ofuscados (SubscriptionModel e o SDK de anúncios droom.daro.*).
internal val STICKERLY_COMPATIBILITY = Compatibility(
    name = "Sticker.ly",
    packageName = "com.snowcorp.stickerly.android",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x00ADEF,
    targets = listOf(
        AppTarget(
            version = "3.43.1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1034301),
        ),
    ),
)
