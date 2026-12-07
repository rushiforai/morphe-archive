package app.rimixyz.patches.yourlife

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_YOURLIFE
import app.rimixyz.patches.shared.verifyTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Jogo cru: remove tudo que é pago/interrompido por compra, sem conceder
 * nada de graça (o oposto dos patches Unlock/Free store — usar UM ou outro,
 * nunca os dois ao mesmo tempo).
 *
 * 1. `ui/store/z.j` (funil único de compra Play) vira no-op: nenhum fluxo
 *    do Play abre, nenhum SKU é concedido;
 * 2. compra com diamantes (`yourlife/P.run`): a comparação de saldo é
 *    forçada para "suficiente" (some o diálogo de recarga/oferta) e a
 *    chamada ao servidor (`z5/f.j`) vira `nop` — sem débito, sem grant;
 * 3. `GameStoreFragment.g0` (construtor da loja) retorna na hora: a aba
 *    Compras abre vazia, sem packs, diamantes nem seção forever;
 * 4. `y5/g.h` (porta do rewarded) retorna na hora: nenhum anúncio
 *    recompensado é carregado/exibido/concedido.
 *
 * Os predicados de posse NÃO são tocados: conteúdo premium continua
 * bloqueado (forever pass expirado, z.n false, sets vazios) — só que sem
 * loja para comprar. O cartão de oferta na home pode continuar visível;
 * o toque cai no resumo (L.c) ou na loja vazia, e comprar não faz nada.
 *
 * `default = false`: opt-in explícito no manager. Sem PairIP nesta build.
 * Evidência: corpos de `ui/store/z.j`, `yourlife/P.run` (case diamantes),
 * `GameStoreFragment.g0` e `y5/g.h` sobre o base.apk exato v1.1.3
 * (REA/JADX + dexdump).
 */
@Suppress("unused")
val removePaidContentInYourLifePatch = patch(
    name = "Remove paid content",
    description = "Raw game: empties the store, disables Play and diamond purchases, and stops rewarded ads. Paid content stays locked instead of being granted. Do not combine with Unlock premium or Free store.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOURLIFE)

    execute {
        verifyTarget(COMPATIBILITY_YOURLIFE)

        StoreBuyFingerprint.method.returnEarly()
        GameStoreViewFingerprint.method.addInstructions(
            0,
            "const/4 v0, 0x0\nreturn-object v0",
        )
        GameStoreBuilderFingerprint.method.returnEarly()
        RewardedShowFingerprint.method.returnEarly()

        val diamondBuy = DiamondBuyFingerprint.method
        diamondBuy.forceDiamondSufficientBalance()
        diamondBuy.nopDiamondServerCall()
    }
}

private fun MutableMethod.forceDiamondSufficientBalance() {
    val igetIdx = instructions.indexOfFirst { ins ->
        ins.opcode == Opcode.IGET_WIDE &&
            ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                it.definingClass == "Lcom/holandastudios/yourlife/classes/z;" && it.name == "i"
            } == true
    }
    check(igetIdx >= 0) { "YourLife: saldo de diamantes não encontrado em P.run" }

    val cmpIdx = (igetIdx + 1 until minOf(igetIdx + 4, instructions.size))
        .firstOrNull { idx -> instructions[idx].opcode == Opcode.CMP_LONG }
        ?: return // já forçado pelo Free store aplicado antes — nada a fazer

    val reg = (instructions[cmpIdx] as TwoRegisterInstruction).registerA
    replaceInstruction(cmpIdx, "const/4 v$reg, 0x1")
}

private fun MutableMethod.nopDiamondServerCall() {
    val invokeIdx = instructions.indexOfFirst { ins ->
        ins.opcode == Opcode.INVOKE_STATIC &&
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == "Lz5/f;" && it.name == "j"
            } == true
    }
    if (invokeIdx < 0) return // Free store já substituiu a chamada — combinado, o Free store vence nos diamantes (documentado no patch)

    replaceInstruction(invokeIdx, "nop")
}
