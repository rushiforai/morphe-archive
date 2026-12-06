package app.rimixyz.patches.autoclickerforgames

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_AUTOCLICKER_FOR_GAMES
import app.rimixyz.patches.shared.verifyTarget

/**
 * Concede o estado pago local do Auto Clicker (for Games) 1.4.9 sem compra.
 *
 * O app tem um único produto pago: a remoção de anúncios, vendida como SKU
 * in-app `autoclicker.clicker.autoclickerapp.autoclickerforgames.removeads`.
 * O árbitro local é `Lbb;->b()Z` (classes3.dex):
 * `ii2.a().getPurchaseList().contains(SKU)`, onde `ii2` é o cofre em
 * SharedPreferences `iap_sp` (`purchase_data` = JSON `{"purchaseList":[...]}`,
 * mais `purchase_token`/`purchase_order_id`/`last_purchase_time`).
 *
 * Todos os gates leem esse booleano: `bb.c(Activity)` (pode-mostrar-anúncio),
 * `op2.V(Activity, z52)` (interstitial), `AppHelper.b`, `MainActivity`,
 * `MeActivity` e mais 5 chamadores. O patch devolve `true` de cara em
 * `bb.b()` (`returnEarly`), sem fabricar compra/token/recibo: a
 * sincronização com a Play (`queryPurchases` em `di2.b`/`mx3.z`, com grace
 * de 1h sobre `last_purchase_time`) e a validação remota
 * (`POST gpay.simpledesign.ltd/api/v1/subscription/pay`, só via `je0`)
 * continuam existindo, mas não participam mais da leitura do cadeado —
 * o recurso fica liberado inclusive offline.
 *
 * Limite: a tela de compra (`RemoveAdActivity`) continua exibindo o preço
 * real via `SkuDetail`; nada muda nos fluxos de compra/restauração do
 * BillingClient, apenas a leitura do entitlement. Re-assinatura (build
 * patcheado) faz o `JNI_OnLoad` do `libsecore` falhar e o Splash mostra
 * "arquivo corrompido" — para esse caso existe o patch companheiro
 * "Disable integrity check", necessário junto deste.
 *
 * Evidência: análise estática com REA (jadx) sobre o .apks exato — corpo do
 * árbitro, cofre `ii2`, sync `mx3.z`, endpoint `op2.z` e os 10 chamadores.
 * Teste em aparelho real ainda pendente (patch novo: nasce na branch dev).
 */
@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove Ads",
    description = "Grants the paid remove-ads entitlement the app reads locally (no purchase required).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AUTOCLICKER_FOR_GAMES)

    execute {
        verifyTarget(COMPATIBILITY_AUTOCLICKER_FOR_GAMES)

        // Árbitro único do remove-ads: equivale a const/4 v0, 0x1 ; return v0
        RemoveAdsEntitlementFingerprint.method.returnEarly(true)
    }
}
