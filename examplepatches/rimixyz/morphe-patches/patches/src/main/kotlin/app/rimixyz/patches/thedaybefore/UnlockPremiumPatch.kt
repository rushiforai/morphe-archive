package app.rimixyz.patches.thedaybefore

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_THEDAYBEFORE
import app.rimixyz.patches.shared.verifyTarget

/**
 * Concede o estado premium da assinatura (entitlement `basic`) lido
 * pelo app através do predicado local do RevenueCat.
 *
 * O árbitro é `t0a.isEntitlementActive(CustomerInfo,String)Z`
 * (`getEntitlements().get(id) != null && isActive()`), usado com os ids
 * literais "basic" (assinatura) e "removedAd". Consumidores confirmados:
 * - `t0a.hasAdRemovalEntitlement` (= removedAd OU basic):
 *   `applyEntitlements` então grava `PrefHelper.setRemoveAds(true)`
 *   (a assinatura também remove anúncios — aqui o patch de remove-ads
 *   já cobre a exibição; este ponto mantém o estado consistente);
 * - `CustomerCenterMainFragment.a.invoke2(CustomerInfo)`: resume o
 *   continuation com `isEntitlementActive(ci, ENTITLEMENT_BASIC)` —
 *   é o status de assinatura da central do cliente.
 *
 * Limite conhecido: `Lvc0.invoke` (lambda multi-caso) lê o
 * `CustomerInfo` direto no case da More-tab (visibilidade do container
 * de paywall e status/expiração). Forçar esse invoke quebraria os
 * outros cases do switch, então o cartão de assinatura da More-tab
 * pode continuar exibindo o estado real mesmo com este patch — fica
 * como pendência documentada, não como efeito deste patch.
 * O modo de verificação do RevenueCat configurado pelo app também não
 * foi confirmado; estados dependentes de revalidação remota podem
 * divergir do predicado local.
 *
 * Nenhum `CustomerInfo`, recibo ou resposta de servidor é fabricado:
 * apenas o predicado local do app passa a dizer "ativo".
 *
 * Sem PairIP nesta build. Evidência: corpos de `isEntitlementActive`,
 * `hasAdRemovalEntitlement`, `applyEntitlements` e do invoke2 do
 * CustomerCenter sobre o base.apk exato v5.3.0 (REA/JADX).
 */
@Suppress("unused")
val unlockPremiumInTheDayBeforePatch = patch(
    name = "Unlock premium",
    description = "Unlocks the premium subscription state (basic entitlement) the app checks through RevenueCat.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THEDAYBEFORE)

    execute {
        verifyTarget(COMPATIBILITY_THEDAYBEFORE)

        EntitlementActiveFingerprint.method.returnEarly(true)
    }
}
