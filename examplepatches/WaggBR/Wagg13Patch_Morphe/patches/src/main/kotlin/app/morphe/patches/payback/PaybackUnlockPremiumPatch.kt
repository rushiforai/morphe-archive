package app.morphe.patches.payback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

// ============================================================================
// VERSÃO SUPORTADA: 3.0.4 (versionCode 22).
//
// O jogo (engine nativo libpayback3.so) consulta as compras por JNI chamando o
// método Java PaybackActivity.GMS_boughtIAP(String) com os SKUs declarados em
// iapNames = {coin300, coin650, coin1400, coin3000, coin_unlimited, noads}. O
// método só devolve iapPurchased[i], que num APK limpo é sempre false.
//
// Este patch injeta no índice 0 de GMS_boughtIAP: se o SKU recebido for
// "coin_unlimited" ou "noads", devolve true (o jogo concede moedas ilimitadas e
// desliga os anúncios pelos caminhos oficiais); para qualquer outro SKU — inclusive
// os pacotes de moedas consumíveis — cai no código original via ExternalLabel,
// preservando o fluxo de billing normal.
//
// REGRA: só ADICIONA instruções no índice 0 (nunca apaga). Um único label (:orig),
// resolvido por ExternalLabel para a instrução original 0; nenhum label interno no
// bloco (patcher-notes §3.2). GMS_boughtIAP tem registers=7 (v0..v6); p1=str em v6.
// A constante é o receiver do equals, então SKU null devolve false sem NPE.
// ============================================================================

private const val PAYBACK_ACTIVITY = "Lnet/apex_designs/pb3/PaybackActivity;"

private object GmsBoughtIapFingerprint : Fingerprint(
    definingClass = PAYBACK_ACTIVITY,
    name = "GMS_boughtIAP",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

@Suppress("unused")
val paybackUnlockPremiumPatch = bytecodePatch(
    name = "Unlock Purchased",
    description = "Marks the unlimited-coins and remove-ads purchases as owned.",
    default = true,
) {
    compatibleWith(PaybackCompatibility.PAYBACK_3)
    dependsOn(paybackDisablePairipPatch)

    execute {
        val method = GmsBoughtIapFingerprint.method
        method.addInstructionsWithLabels(
            0,
            """
                const-string v0, "coin_unlimited"
                invoke-virtual {v0, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                const-string v1, "noads"
                invoke-virtual {v1, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v2
                or-int/2addr v0, v2
                if-eqz v0, :orig
                const/4 v0, 0x1
                return v0
            """,
            ExternalLabel("orig", method.getInstruction(0)),
        )
    }
}
