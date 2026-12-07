package app.rimixyz.patches.thedaybefore

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_THEDAYBEFORE
import app.rimixyz.patches.shared.verifyTarget

/**
 * Remove anúncios concedendo o estado local do produto pago `remove_ads`.
 *
 * O árbitro é um getter puro de SharedPreferences,
 * `PrefHelper.isRemoveAds(Context)Z` (arquivo
 * "com.aboutjsp.thedaybefore.TheDayBefore", chave "pref_remove_ads"),
 * lido em 85 pontos (loadAdLayout de activities/fragments, banners,
 * interstitial/rewarded, onboarding, telas de conteúdo).
 *
 * Efeitos colaterais benéficos confirmados no código:
 * - `IconSettingActivity.p(I)Z` (ícones desbloqueados) retorna true
 *   direto quando isRemoveAds é true;
 * - `t0a.isFirstDdaySavePaywallEligible` só dispara o paywall de
 *   primeiro save D-day para quem não tem remove-ads.
 *
 * A flag persistida continua sendo escrita pelos syncs reais (Play
 * Billing do produto `remove_ads` e RevenueCat em
 * `t0a.applyEntitlements`), mas com o getter forçado as escritas não
 * importam para a exibição. Nenhum recibo/token é fabricado e o fluxo
 * real de compra permanece intacto.
 *
 * Sem PairIP nesta build. Evidência: corpo do getter, chave/arquivo e
 * trace de 85 chamadores sobre o base.apk exato v5.3.0 (REA/JADX +
 * walkers DEX em TheDayBefore-20261206-153004/analysis/).
 */
@Suppress("unused")
val removeAdsInTheDayBeforePatch = patch(
    name = "Remove ads",
    description = "Removes ads by forcing the local remove-ads state that the app checks (sold separately as a one-time purchase).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THEDAYBEFORE)

    execute {
        verifyTarget(COMPATIBILITY_THEDAYBEFORE)

        RemoveAdsFingerprint.method.returnEarly(true)
    }
}
