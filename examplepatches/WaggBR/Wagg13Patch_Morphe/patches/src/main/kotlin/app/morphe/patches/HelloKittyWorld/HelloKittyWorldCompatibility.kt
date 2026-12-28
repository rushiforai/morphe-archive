package app.morphe.patches.hellokittyworld

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Hello Kitty World 8.7 (versionCode 233), split bundle (.apks: base + config.arm64_v8a +
// UnityDataAssetPack). O jogo inteiro (shop, moeda, IAP, ads) roda no nativo
// lib/arm64-v8a/libil2cpp.so (Unity IL2CPP); o DEX tem encanamento de SDK (Unity player,
// ironSource/LevelPlay, AdMob, Play Billing) e o pacote do próprio jogo só tem R/BuildConfig,
// além do anti-tamper PairIP (com.pairip.application.Application + licensecheck, sem
// libpairipcore.so/VMRunner) que abre o Play Store em APK re-assinado — neutralizado pelo
// patch oculto DisableLicenseCheck, dependência de todos os patches visíveis.
// Por isso os patches de jogabilidade são machine-code patches na biblioteca nativa
// (rawResourcePatch) e existem só para arm64-v8a e esta versão exata: eles procuram o corpo
// original de cada função e se recusam a aplicar se os bytes não baterem.
// A validação é 100% client-side (RE com Il2CppDumper + Kuna, 12 funções decompiladas):
// nenhum endpoint de receipt, nenhum save em nuvem; IAPService.IsOwned é um HashSet local,
// OnPurchaseConfirmed concede localmente e CurrencyManager é local.
internal val HELLO_KITTY_WORLD_COMPATIBILITY = Compatibility(
    name = "Hello Kitty World",
    packageName = "com.taptaptales.hellokittyandfriends",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0xE91E63,
    targets = listOf(
        AppTarget(
            version = "8.7",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 233),
        ),
    ),
)