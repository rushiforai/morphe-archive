package app.morphe.patches.hellokittyworld

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch

// Hello Kitty World 8.7 — no ads.
//
// Os ads sao agendados pelo codigo nativo (AdsManager, IL2CPP): mediacao LevelPlay +
// SuperAwesome, interstitial entre fases, rewarded videos com callback de recompensa, banner
// e cross-promo. Em vez de fabricar callbacks (risco de reentrar na maquina de estados
// nativa antes do chamador marcar "anuncio em andamento" — a mesma armadilha documentada no
// PvZFree), o patch faz o jogo seguir os proprios caminhos de "sem anuncio disponivel":
// as checagens de readiness retornam false e o fluxo proprio assume —
// DisplayRewardedVideo ja chama OnFailedOrClosed quando nada esta carregado, e
// DisplayAdFromWaterfall segue para o fallback sem mostrar interstitial.
//
//   IsInterstitialReady(bool)          -> false
//   IsRewardedVideoReady()              -> false
//   IsIronSourceRewardLoaded()          -> false (assinaturas do par estendidas ao byte 21;
//   IsIronSourceInterstitialLoaded()       os 16 bytes iniciais sao identicos)
//   IsBannerEnabled()                   -> false
//   ShowBanner()                        -> no-op
//
// Cross-promo (DisplayCrossPromotion) e as tentativas de load em background do LevelPlay
// continuam; se o cross-promo aparecer em device, vira um patch v2. Recompensa de rewarded
// video nao e entregue (o usuario ve o prompt falhar graciosamente); "skip com recompensa"
// exigiria fabricar o callback de reward — avaliar em device antes.
//
// Assinaturas: inicio exato de cada funcao no libil2cpp.so 8.7 (arm64-v8a), unicas no
// binario inteiro (findUnique recusa aplicar caso nao bata byte a byte).
val helloKittyWorldRemoveAdsPatch = rawResourcePatch(
    name = "Remove ads",
    description = "Skips interstitials, rewarded videos and banners; the game follows its own no-ad flow.",
    default = true,
) {
    dependsOn(helloKittyWorldDisableLicenseCheckPatch)
    compatibleWith(HELLO_KITTY_WORLD_COMPATIBILITY)

    execute {
        val lib = get(HK_LIB) ?: throw PatchException("HelloKitty: $HK_LIB not found.")
        val bytes = lib.readBytes()

        val falseRet = intArrayOf(A64.MOV_W0_0, A64.RET)
        // AdsManager.IsInterstitialReady(bool): return false
        bytes.patchFunction(SIG_IS_INTERSTITIAL_READY, "AdsManager.IsInterstitialReady", falseRet)
        // AdsManager.IsRewardedVideoReady(): return false
        bytes.patchFunction(SIG_IS_REWARDED_VIDEO_READY, "AdsManager.IsRewardedVideoReady", falseRet)
        // AdsManager.IsIronSourceRewardLoaded(): return false
        bytes.patchFunction(SIG_IS_IRONSOURCE_REWARD_LOADED, "AdsManager.IsIronSourceRewardLoaded", falseRet)
        // AdsManager.IsIronSourceInterstitialLoaded(): return false
        bytes.patchFunction(SIG_IS_IRONSOURCE_INTERSTITIAL_LOADED, "AdsManager.IsIronSourceInterstitialLoaded", falseRet)
        // AdsManager.IsBannerEnabled(): return false
        bytes.patchFunction(SIG_IS_BANNER_ENABLED, "AdsManager.IsBannerEnabled", falseRet)
        // AdsManager.ShowBanner(): no-op
        bytes.patchFunction(SIG_SHOW_BANNER, "AdsManager.ShowBanner", intArrayOf(A64.RET))

        lib.writeBytes(bytes)
    }
}