package app.rimixyz.patches.retrobowl

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_RETRO_BOWL
import app.rimixyz.patches.shared.verifyTarget

private const val DS_MAP = "Lcom/yoyogames/runner/RunnerJNILib;"

private val CREDIT_SKUS = listOf(
    "credits_20", "credits_50", "credits_100", "credits_250",
    "credits_25", "credits_75", "credits_2000",
)

private fun fakeCredit(sku: String) =
    "{\"orderId\":\"GPA.4321-8765-1098-7654\",\"packageName\":\"com.newstargames.retrobowl\"," +
        "\"productId\":\"$sku\",\"purchaseTime\":1735689600000," +
        "\"purchaseToken\":\"rimipatches-fake-credit-$sku\"," +
        "\"acknowledged\":true,\"autoRenewing\":false,\"purchaseState\":0," +
        "\"developerPayload\":\"\"}"

/**
 * Coaching Credits sem pagar, também sem depender da Play.
 *
 * Emite o evento 12010 com as compras de créditos e substitui o consume por
 * uma resposta de sucesso (12007) com o mesmo token — o runner concede os
 * créditos ao processar essa resposta.
 *
 * Verificado em execução: credita na primeira abertura e de novo a
 * cada abertura seguinte (sem dedup — o saldo vai crescendo).
 */
@Suppress("unused")
val freeCoachingCreditsPatch = patch(
    name = "Free Coaching Credits",
    description = "Grants the paid Coaching Credit packs automatically each time the game launches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_RETRO_BOWL)

    execute {
        verifyTarget(COMPATIBILITY_RETRO_BOWL)

        val purchases = CREDIT_SKUS.joinToString(",") { fakeCredit(it).replace("\"", "\\\"") }

        // Loja "conectada" (evento 12005) + dispara a consulta patcheada.
        // Sem isso, o startConnection falha no APK re-assinado e o handler
        // nunca chega na consulta (verificado em emulador no patch vizinho).
        // replaceBody(6): o snippet usa v0-v4 e o loadStore original só tem 3 registers.
        LoadStoreFingerprint.method.replaceBody(
            6,
            """
                const/4 v0, 0x1
                sput-boolean v0, Lcom/newstargames/retrobowl/GooglePlayBillingService;->m_isStoreConnected:Z
                const/4 v2, 0x0
                const/4 v0, 0x1
                new-array v0, v0, [Ljava/lang/String;
                const-string v1, "id"
                aput-object v1, v0, v2
                const/4 v1, 0x1
                new-array v1, v1, [D
                const/16 v3, 0x2EE5
                int-to-double v3, v3
                aput-wide v3, v1, v2
                const/4 v4, 0x0
                invoke-static {v0, v4, v1}, $DS_MAP->jCreateDsMap([Ljava/lang/String;[Ljava/lang/String;[D)I
                move-result v0
                const/16 v1, 0x42
                invoke-static {v0, v1}, $DS_MAP->CreateAsynEventWithDSMap(II)V
                const-string v0, "inapp"
                invoke-virtual {p0, v0}, Lcom/newstargames/retrobowl/GooglePlayBillingService;->queryPurchasesAsync(Ljava/lang/String;)V
                return-void
            """.trimIndent(),
        )

        // Sem cliente de billing, QueryProducts lançaria NPE e abortaria a init.
        QueryProductDetailsFingerprint.method.addInstructions(0, "return-void")

        IsStoreConnectedFingerprint.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")

        val queryEvents = StringBuilder()
        // Evento 12010 com todas as compras de créditos.
        queryEvents.append(
            """
                const/4 v2, 0x0
                const/4 v0, 0x1
                new-array v0, v0, [Ljava/lang/String;
                const-string v1, "id"
                aput-object v1, v0, v2
                const/4 v1, 0x1
                new-array v1, v1, [D
                const/16 v3, 0x2eea
                int-to-double v3, v3
                aput-wide v3, v1, v2
                const/4 v4, 0x0
                invoke-static {v0, v4, v1}, $DS_MAP->jCreateDsMap([Ljava/lang/String;[Ljava/lang/String;[D)I
                move-result v0
                const-string v1, "response_json"
                const-string v3, "{\"success\":true,\"purchases\":[$purchases]}"
                invoke-static {v0, v1, v3}, $DS_MAP->DsMapAddString(ILjava/lang/String;Ljava/lang/String;)V
                const-string v1, "sku_type"
                const-string v3, "inapp"
                invoke-static {v0, v1, v3}, $DS_MAP->DsMapAddString(ILjava/lang/String;Ljava/lang/String;)V
                const/16 v1, 0x42
                invoke-static {v0, v1}, $DS_MAP->CreateAsynEventWithDSMap(II)V
            """.trimIndent(),
        )
        queryEvents.append("\nreturn-void")

        QueryPurchasesAsyncFingerprint.method.addInstructions(0, queryEvents.toString())

        // Consume forjado: ecoa o token recebido no evento 12007 de sucesso.
        // (move-result-object: retornos de referência; verificado em emulador.)
        ConsumeProductFingerprint.method.replaceBody(
            8,
            """
                new-instance v0, Lorg/json/JSONObject;
                invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
                const-string v1, "success"
                const/4 v2, 0x1
                invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;
                move-result-object v3
                const-string v1, "purchaseToken"
                invoke-virtual {v0, v1, p1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                move-result-object v4
                invoke-virtual {v0}, Lorg/json/JSONObject;->toString()Ljava/lang/String;
                move-result-object v5
                const/4 v2, 0x0
                const/4 v0, 0x1
                new-array v0, v0, [Ljava/lang/String;
                const-string v1, "id"
                aput-object v1, v0, v2
                const/4 v1, 0x1
                new-array v1, v1, [D
                const/16 v3, 0x2EE7
                int-to-double v3, v3
                aput-wide v3, v1, v2
                const/4 v3, 0x0
                invoke-static {v0, v3, v1}, $DS_MAP->jCreateDsMap([Ljava/lang/String;[Ljava/lang/String;[D)I
                move-result v0
                const-string v1, "response_json"
                invoke-static {v0, v1, v5}, $DS_MAP->DsMapAddString(ILjava/lang/String;Ljava/lang/String;)V
                const/16 v1, 0x42
                invoke-static {v0, v1}, $DS_MAP->CreateAsynEventWithDSMap(II)V
                return-void
            """.trimIndent(),
        )
    }
}
