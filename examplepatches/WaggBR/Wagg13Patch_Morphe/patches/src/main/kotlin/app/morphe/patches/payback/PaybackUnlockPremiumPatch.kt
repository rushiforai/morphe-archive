package app.morphe.patches.payback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

// ============================================================================
// VERSÕES SUPORTADAS: 3.0.4 (vc 22) e 3.0.6 (vc 25).
//
// O jogo (engine nativo libpayback3.so) consulta as compras por JNI com os SKUs
// declarados em iapNames = {coin300, coin650, coin1400, coin3000, coin_unlimited,
// noads}. O contrato JNI mudou entre versões:
//   - 3.0.4: PaybackActivity.GMS_boughtIAP(String)Z  -> iapPurchased[i] (boolean)
//   - 3.0.6: PaybackActivity.GMS_ownsIAP(String)I    -> 1 comprado / 0 não / -1
//     inventory ainda não carregado (quando iapOwnedKnown == true e não-consumível)
//
// Em ambas, retornar "comprado" para "coin_unlimited" e "noads" concede moedas
// ilimitadas e desliga os anúncios pelos caminhos oficiais do jogo. Para qualquer
// outro SKU (inclusive os pacotes consumíveis), cai no código original via
// ExternalLabel, preservando o fluxo de billing normal.
//
// REGRA: só ADICIONA instruções no índice 0 (nunca apaga). Um único label (:orig)
// apontando para a instrução original 0; nenhum label interno no bloco
// (patcher-notes §3.2). Os dois métodos têm registers=7 (v0..v6), p1=str em v6.
// A constante é o receiver do equals, então SKU null devolve false sem NPE.
// ============================================================================

private const val PAYBACK_ACTIVITY = "Lnet/apex_designs/pb3/PaybackActivity;"

/** 3.0.4 (vc 22): boolean GMS_boughtIAP(String). */
private object GmsBoughtIapFingerprint : Fingerprint(
    definingClass = PAYBACK_ACTIVITY,
    name = "GMS_boughtIAP",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

/** 3.0.6 (vc 25): int GMS_ownsIAP(String) — 1 = owned. */
private object GmsOwnsIapFingerprint : Fingerprint(
    definingClass = PAYBACK_ACTIVITY,
    name = "GMS_ownsIAP",
    returnType = "I",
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
        // Formas antigas e nova são mutuamente exclusivas: exatamente uma por APK.
        val forms = listOf(GmsBoughtIapFingerprint to "Z", GmsOwnsIapFingerprint to "I")
        val matches = forms.mapNotNull { (fp, _) ->
            runCatching { fp.method }.getOrNull()?.let { fp to it }
        }
        check(matches.size == 1) {
            "Esperava exatamente 1 método de consulta IAP, achei ${matches.size}: " +
                matches.map { (_, m) -> "${m.definingClass}->${m.name}${m.returnType}" }
        }

        val (_, method) = matches.single()
        val retSmali = when (method.returnType) {
            "Z" -> "const/4 v0, 0x1"
            "I" -> "const/4 v0, 0x1"
            else -> throw IllegalStateException("Retorno inesperado de IAP: ${method.returnType}")
        }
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
                $retSmali
                return v0
            """,
            ExternalLabel("orig", method.getInstruction(0)),
        )
    }
}
