package app.morphe.patches.stickerly

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Sticker.ly - WASticker 3.40.1 (com.snowcorp.stickerly.android, versionCode 1034001),
// bundle .apkm do APKMirror (base + config.arm64_v8a + config.armeabi_v7a).
// O app é ofuscado (as classes do app ficam em droom.daro.a.*), então os patches ficam
// presos a esta versão exata. Os fingerprints se ancoram só em nomes que NÃO são
// ofuscados (SubscriptionModel e o SDK de anúncios droom.daro.*).
internal val STICKERLY_COMPATIBILITY = Compatibility(
    name = "Sticker.ly",
    packageName = "com.snowcorp.stickerly.android",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x00ADEF,
    targets = listOf(
        AppTarget(
            version = "3.40.1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1034001),
        ),
    ),
)
