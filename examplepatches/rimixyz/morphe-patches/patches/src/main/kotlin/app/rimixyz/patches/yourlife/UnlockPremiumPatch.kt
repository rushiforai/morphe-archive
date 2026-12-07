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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Devolve 4 direto: G() é static ()I, então v0 é registrador local livre
// (o corpo original usa vários registradores para o Iterator).
private const val RETURN_ALL_TRIPS = """
    const/4 v0, 0x4
    return v0
"""

/**
 * Concede os estados pagos locais do YourLife Simulator v1.1.3:
 * 1. `y5/g.i` (ad-free): o próprio app já concede rewarded sem exibir o
 *    anúncio para quem tem o no-ads (`y5/g.h` chama o callback com true) —
 *    forçar i() estende isso e suprime os intersticiais gateados por ele;
 * 2. `e6/n.a` (forever_pass): expiração sempre válida — cobre o 2º ramo de
 *    `y5/g.i` e `career/d.B()`;
 * 3. `classes/o.w` (doubleSpeedForever): velocidade 2× sempre ligada — o
 *    toggle da loja (`A5/c`) e o rótulo do HUD (`yourlife/w`) leem a pref
 *    direto, então os dois também são forçados para "ligado";
 * 4. `fin/g.U` (pack fin possuído): libera investor_plus (juros ×0,8 em
 *    `fin/g.F`), admin_forever e os demais packs fin lidos via U.
 *
 * Deliberadamente NÃO tocados:
 * - BillingClient real, RSA local (`yourlife/e.f`) e servidor
 *   `verifyPurchase`: nenhum recibo/assinatura é fabricado; os fluxos de
 *   compra/restauração continuam intactos (e vazios após re-assinatura, como
 *   esperado — o consumo é local);
 * - escritores de estado (`classes/z.n/l/m`, sets de `e6/n`): o applier de
 *   cloud save (`Z6/j.m`/`classes/j` sobre o snapshot Firestore) pode zerar
 *   esse estado em login/restore — os predicados forçados são imunes a isso;
 * - leitores diretos do Set de possuídos fora de `fin/g.U` (events/b.o,
 *   Y5/q.y0, S5/c.c): sem corpo confirmado nesta sessão, ficam de fora;
 * - boosts permanentes de renda/multiplicador (`perm_*` via diamantes) e o
 *   saldo de diamantes: exigem replaceBody/`z.r()` e localização do saldo —
 *   pendência documentada, não promessa deste patch.
 *
 * Limite conhecido (cosmético): a loja (GameStoreFragment.g0) e Settings
 * leem o estado cru (`z.n`, Set `c`) para exibir "comprar"/✓ — com o patch,
 * o botão de `no_more_ads` pode continuar visível mesmo com anúncios
 * suprimidos. Não tocar na UI sem teste em aparelho.
 *
 * Sem PairIP nesta build. Evidência: corpos de `y5/g.i`, `y5/g.h`,
 * `e6/n.a`, `career/d.B`, `classes/o.w`, `fin/g.U`, `fin/g.F`,
 * `yourlife/e.f/d`, `yourlife/b.c` e traces de consumidores sobre o
 * base.apk exato v1.1.3 (REA/JADX + dexdump em
 * YourLifeLifeSimulator-20261206-171119/analysis/).
 */
@Suppress("unused")
val unlockPremiumInYourLifePatch = patch(
    name = "Unlock premium",
    description = "Unlocks the paid states the app checks locally: ad-free and rewarded ads (no-ads product and forever pass), double speed forever, and owned fin packs. Do not combine with Remove paid content — choose one profile.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOURLIFE)

    execute {
        verifyTarget(COMPATIBILITY_YOURLIFE)

        AdFreeFingerprint.method.returnEarly(true)
        ForeverPassFingerprint.method.returnEarly(true)
        DoubleSpeedForeverFingerprint.method.returnEarly(true)
        SpeedToggleFingerprint.method.forceSpeedToggleOn()
        HudSpeedLabelFingerprint.method.forceHudSpeedLabel()
        FinOwnedPackFingerprint.method.returnEarly(true)
    }
}

/**
 * Conta as 4 viagens pagas como possuídas (`shop/d.G()` -> 4) e força o
 * predicado de posse de viagem (`Y5/q.y0` -> true, cobre id ou `trips_all`).
 *
 * Confirmado em código que `G()` NÃO trava destinos: os consumidores são o
 * placar de prestígio da loja (`shop/b.x` componente `c6/j.e`, gravado em
 * `shopPrestige` por `shop/d.C0`), o contador de carimbos do passaporte na
 * Shopping (G + tripsFeitas)/16 (`events/b.o`) e um limiar de prestígio na
 * compra/upgrade da loja (`v6/y.e`). O efeito real do patch é: carimbos
 * máximos no passaporte e +2–3 pontos no componente de viagens do
 * prestígio (teto 10). As viagens em si continuam dependendo do save
 * (ShopState.trips/tomadas) — este patch não as concede.
 */
@Suppress("unused")
val unlockTripsInYourLifePatch = patch(
    name = "Unlock all trips",
    description = "Counts every trip as owned, raising the passport stamps and the shop prestige travel score. Do not combine with Remove paid content.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOURLIFE)

    execute {
        verifyTarget(COMPATIBILITY_YOURLIFE)

        TripsOwnedCountFingerprint.method.addInstructions(0, RETURN_ALL_TRIPS.trimIndent())
        TripsOwnedPredicateFingerprint.method.returnEarly(true)
    }
}

private fun MutableMethod.forceSpeedToggleOn() {
    val invokeIdx = instructions.indexOfFirst { ins ->
        ins.opcode == Opcode.INVOKE_VIRTUAL &&
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == "Lcom/holandastudios/yourlife/classes/o;" && it.name == "w"
            } == true
    }
    check(invokeIdx >= 0) { "YourLife: o.w() não encontrado no toggle de velocidade" }

    val xorIdx = (invokeIdx + 1 until minOf(invokeIdx + 4, instructions.size))
        .firstOrNull { idx -> instructions[idx].opcode == Opcode.XOR_INT_2ADDR }
        ?: error("YourLife: xor do toggle de velocidade não encontrado")

    val reg = (instructions[xorIdx] as TwoRegisterInstruction).registerA
    replaceInstruction(xorIdx, "const/4 v$reg, 0x1")
}

private fun MutableMethod.forceHudSpeedLabel() {
    val strIdx = instructions.indexOfFirst { ins ->
        ins.opcode == Opcode.CONST_STRING &&
            ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ==
            "doubleSpeedForever"
    }
    check(strIdx >= 0) { "YourLife: doubleSpeedForever não encontrado no HUD de velocidade" }

    val getIdx = (strIdx + 1 until minOf(strIdx + 5, instructions.size)).firstOrNull { idx ->
        val ins = instructions[idx]
        ins.opcode == Opcode.INVOKE_INTERFACE &&
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getBoolean"
    } ?: error("YourLife: getBoolean de doubleSpeedForever não encontrado no HUD")

    val moveIdx = getIdx + 1
    check(instructions[moveIdx].opcode == Opcode.MOVE_RESULT) {
        "YourLife: move-result esperado após getBoolean no HUD"
    }
    val reg = (instructions[moveIdx] as OneRegisterInstruction).registerA
    replaceInstruction(moveIdx, "const/4 v$reg, 0x1")
}
