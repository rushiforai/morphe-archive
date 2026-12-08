package app.rimixyz.patches.retrobowl

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

private const val BILLING_RESULT = "Lcom/android/billingclient/api/BillingResult;"
private const val PURCHASE_LIST = "Ljava/util/List;"
private const val BILLING_CLIENT = "Lcom/android/billingclient/api/BillingClient;"

/**
 * Chamado pelo runner (s_iap_init) para iniciar a ponte. É o ponto mais cedo
 * onde podemos marcar a loja como conectada sem depender da Play.
 */
internal object LoadStoreFingerprint : Fingerprint(
    definingClass = "Lcom/newstargames/retrobowl/GooglePlayBillingService;",
    name = "loadStore",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        app.morphe.patcher.methodCall(definingClass = BILLING_CLIENT, name = "startConnection"),
    ),
)

/** Flag lida pelo runner (GPBilling_IsStoreConnected) e por s_do_purchase_message. */
internal object IsStoreConnectedFingerprint : Fingerprint(
    definingClass = "Lcom/newstargames/retrobowl/GooglePlayBillingService;",
    name = "isStoreConnected",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Consulta de compras. A resposta original sai no callback
 * onQueryPurchasesResponse como evento 12010. Vamos gerar esse evento
 * diretamente aqui, sem chamar a Play.
 */
internal object QueryPurchasesAsyncFingerprint : Fingerprint(
    definingClass = "Lcom/newstargames/retrobowl/GooglePlayBillingService;",
    name = "queryPurchasesAsync",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

/** Consulta de detalhes de produto — sem cliente de billing, vira no-op. */
internal object QueryProductDetailsFingerprint : Fingerprint(
    definingClass = "Lcom/newstargames/retrobowl/GooglePlayBillingService;",
    name = "queryProductDetails",
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "Ljava/lang/String;", "D"),
    filters = listOf(
        app.morphe.patcher.methodCall(definingClass = BILLING_CLIENT, name = "queryProductDetailsAsync", returnType = "V"),
    ),
)

/** Consome uma compra na Play. Substituído por resposta de sucesso sintética. */
internal object ConsumeProductFingerprint : Fingerprint(
    definingClass = "Lcom/newstargames/retrobowl/GooglePlayBillingService;",
    name = "consumeProduct",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal object VerifyPurchaseFingerprint : Fingerprint(
    definingClass = "Lcom/newstargames/retrobowl/RunnerBillingSecurity;",
    name = "verifyPurchase",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        string("BILLING: signature does not match data."),
    ),
)
