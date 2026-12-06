package app.rimixyz.patches.autoclickerforgames

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val REMOVE_ADS_SKU =
    "autoclicker.clicker.autoclickerapp.autoclickerforgames.removeads"
private const val PURCHASE_DATA = "Lcom/android/billing/data/PurchaseData;"

/**
 * Árbitro único do estado pago. `Lbb;->b()Z` (classes3.dex) devolve
 * `Lii2;->a().getPurchaseList().contains(REMOVE_ADS_SKU)`, onde `Lii2;` é o
 * cofre em SharedPreferences `iap_sp` (chave `purchase_data`). O nome DEX
 * `Lbb;` é o da 1.4.9; os filtros por string/invoke protegem contra
 * re-renomeação do R8 em updates.
 */
internal object RemoveAdsEntitlementFingerprint : Fingerprint(
    definingClass = "Lbb;",
    name = "b",
    returnType = "Z",
    parameters = emptyList(),
    isStatic = true,
    // Ordem dos filtros = ordem das instruções no corpo (invoke ii2.a -> const-string SKU).
    filters = listOf(
        methodCall(definingClass = "Lii2;", name = "a", returnType = PURCHASE_DATA),
        string(REMOVE_ADS_SKU),
    ),
)

private const val SD_DECODER = "Lltd/sd/decode/Decoder;"

/**
 * Inicializador nativo do fornecedor: `Lltd/sd/decode/Decoder;-><clinit>`
 * carrega `libsecore.so` e grava `Decoder.a=true` no sucesso (ou `false` no
 * catch). O `JNI_OnLoad` da lib valida o ambiente (assinatura) e retorna
 * `JNI_ERR` em APK reassinado; com `a=false`, o `SplashActivity.q` mostra o
 * diálogo "arquivo corrompido" e aborta a abertura.
 */
internal object IntegrityNativeLoadFingerprint : Fingerprint(
    definingClass = SD_DECODER,
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    // Ordem dos filtros = ordem das instruções no corpo (const-string -> loadLibrary).
    filters = listOf(
        string("secore"),
        methodCall(definingClass = "Ljava/lang/System;", name = "loadLibrary"),
    ),
)
