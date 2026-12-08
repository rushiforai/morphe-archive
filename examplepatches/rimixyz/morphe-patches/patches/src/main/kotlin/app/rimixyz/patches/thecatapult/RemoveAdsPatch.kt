package app.rimixyz.patches.thecatapult

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_THECATAPULT
import app.rimixyz.patches.shared.verifyTarget

/**
 * Remove anúncios concedendo o efeito do produto pago `buy_noads`.
 *
 * A decisão mora no IL2CPP (`Status_Scene.status_NoADS`, chave PlayerPrefs
 * `status_noads`), mas a criação/carregamento de interstitial e banner
 * cruza obrigatoriamente a ponte Java do plugin MAX
 * (`MaxUnityPlugin.loadInterstitial/showInterstitial/loadBanner/showBanner`).
 * Retornar cedo nesses quatro estáticos impede criação, carga e exibição
 * de interstitial/banner sem tocar na inicialização do SDK nem no
 * rewarded opt-in (`loadRewardedAd`/`showRewardedAd`, preservados como no
 * estado pago).
 *
 * Teste em aparelho (protótipo manual equivalente, 2026-12-07): com os
 * quatro métodos neutralizados, 60s de menu sem nenhuma criação de
 * `MaxInterstitialAd` e sem `OnInterstitialLoadedEvent` (baseline original
 * criava em ~10s), com `OnRewardedAdLoadedEvent` presente.
 *
 * Sem PairIP nesta build. Evidência completa em
 * The-Catapult-20261207-140943/analysis/ (cadeia IL2CPP + A/B runtime +
 * corpos DEX via REA/JADX sobre o base.apk exato v1.4.1).
 */
@Suppress("unused")
val removeAdsInTheCatapultPatch = patch(
    name = "Remove ads",
    description = "Removes interstitial and banner ads by blocking their load/show calls in the MAX plugin bridge, granting the local effect of the paid remove-ads purchase. Rewarded ads are untouched.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THECATAPULT)

    execute {
        verifyTarget(COMPATIBILITY_THECATAPULT)

        LoadInterstitialFingerprint.method.returnEarly()
        ShowInterstitialFingerprint.method.returnEarly()
        LoadBannerFingerprint.method.returnEarly()
        ShowBannerFingerprint.method.returnEarly()
    }
}
