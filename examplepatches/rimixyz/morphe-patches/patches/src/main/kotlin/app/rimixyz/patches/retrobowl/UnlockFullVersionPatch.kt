package app.rimixyz.patches.retrobowl

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_RETRO_BOWL
import app.rimixyz.patches.shared.verifyTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x

private const val SERVICE = "Lcom/newstargames/retrobowl/GooglePlayBillingService;"
private const val CALLBACK = "Lcom/newstargames/retrobowl/GooglePlayBillingService\$1;"
private const val PURCHASE = "Lcom/android/billingclient/api/Purchase;"
private const val RUNNER = "Lcom/yoyogames/runner/RunnerJNILib;"

// purchaseState=0: o handler nativo compara o campo contra 0.0
// (confirmado em código e em emulador).
private const val FAKE_JSON =
    "{\"orderId\":\"GPA.1234-5678-9012-34567\",\"packageName\":\"com.newstargames.retrobowl\"," +
        "\"productId\":\"rb_full_version\",\"purchaseTime\":1735689600000," +
        "\"purchaseToken\":\"rimipatches-fake-token-rb-full-version\"," +
        "\"acknowledged\":true,\"autoRenewing\":false,\"purchaseState\":0," +
        "\"developerPayload\":\"\"}"

/** Substitui o corpo inteiro do método por [smali] com [registerCount] explícito. */
internal fun MutableMethod.replaceBody(registerCount: Int, smali: String) {
    val clazz = mutableClassDefBy(definingClass)
    val replacement = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags,
        annotations,
        hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            listOf(ImmutableInstruction10x(Opcode.NOP)),
            emptyList(),
            emptyList(),
        ),
    ).toMutable()
    replacement.addInstructions(0, smali)
    replacement.removeInstruction(replacement.instructions.lastIndex)
    check(clazz.methods.remove(this)) { "RetroBowl: falha ao substituir $definingClass->$name" }
    clazz.methods.add(replacement)
}

private const val LOAD_STORE_SYNTHESIS = """
    const/4 v0, 0x1
    sput-boolean v0, $SERVICE->m_isStoreConnected:Z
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
    invoke-static {v0, v4, v1}, $RUNNER;->jCreateDsMap([Ljava/lang/String;[Ljava/lang/String;[D)I
    move-result v0
    const/16 v1, 0x42
    invoke-static {v0, v1}, $RUNNER;->CreateAsynEventWithDSMap(II)V
    const-string v0, "inapp"
    invoke-virtual {p0, v0}, $SERVICE->queryPurchasesAsync(Ljava/lang/String;)V
    return-void
"""

/**
 * Desbloqueia a Full Version (Unlimited) sem depender da Play Store.
 *
 * Verificado em execução: o APK re-assinado não conecta na Play,
 * então `loadStore` emitia evento de falha (12006) e o jogo nunca consultava
 * compras. A correção sintetiza a conexão (campo + evento 12005), dispara a
 * consulta e chama o callback original com uma compra fake de rb_full_version —
 * ele gera o evento 12010 com o id correto, sem adivinhação.
 *
 * Detalhes confirmados em código/aparelho: purchaseState deve ser 0 (o handler
 * compara contra 0.0); QueryProducts precisa virar no-op, senão o cliente nulo
 * aborta a inicialização antes da consulta.
 */
@Suppress("unused")
val unlockFullVersionPatch = patch(
    name = "Unlock Full Version",
    description = "Unlocks the Full Version (Unlimited) for free: team and player editor, weather effects, " +
        "kickoff returns and 25 Coaching Credits.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RETRO_BOWL)

    execute {
        verifyTarget(COMPATIBILITY_RETRO_BOWL)

        // Loja "conectada" + evento 12005 + dispara a consulta patcheada.
        LoadStoreFingerprint.method.replaceBody(6, LOAD_STORE_SYNTHESIS)

        IsStoreConnectedFingerprint.method.replaceBody(2, "const/4 v0, 0x1\nreturn v0")

        // Sem cliente de billing, a consulta de produtos só lançaria NPE e
        // abortaria a inicialização antes da consulta de compras.
        QueryProductDetailsFingerprint.method.replaceBody(
            QueryProductDetailsFingerprint.method.implementation!!.registerCount,
            "return-void",
        )

        // Consulta de compras: chama o callback original com a compra fake.
        QueryPurchasesAsyncFingerprint.method.replaceBody(
            8,
            """
                const/4 v0, 0x1
                sput-boolean v0, $SERVICE->m_isStoreConnected:Z
                new-instance v1, Ljava/util/ArrayList;
                invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V
                new-instance v2, $PURCHASE;
                const-string v3, "${FAKE_JSON.replace("\"", "\\\"")}"
                const-string v4, ""
                invoke-direct {v2, v3, v4}, $PURCHASE;-><init>(Ljava/lang/String;Ljava/lang/String;)V
                invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z
                move-result v0
                new-instance v0, $CALLBACK;
                invoke-direct {v0, p0, p1}, $CALLBACK;-><init>($SERVICE;Ljava/lang/String;)V
                const/4 v2, 0x0
                invoke-virtual {v0, v2, v1}, $CALLBACK;->onQueryPurchasesResponse(Lcom/android/billingclient/api/BillingResult;Ljava/util/List;)V
                return-void
            """.trimIndent(),
        )
    }
}
