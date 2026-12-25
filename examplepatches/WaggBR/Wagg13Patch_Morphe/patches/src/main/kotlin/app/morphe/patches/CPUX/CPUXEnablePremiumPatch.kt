package app.morphe.patches.cpux

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// ============================================================================
// VERSÃO SUPORTADA: 4.1.8 (versionCode 418).
//
// Como o app decide "premium" (= sem anúncios; SKUs 1yearadfree / lifetimeadfree):
//  - c9 (wrapper de DataStore) guarda as chaves "is_ad_free" (c9.h), "ad_free_expiry"
//    (c9.i), "yearly_purchase_time" (c9.j) e "premium_purchase_time" (c9.k).
//  - c9.b = u8(data, 0) -> t8.e case 0: combina as 4 chaves num único Boolean e é
//    O fluxo que realmente governa a UI:
//      * MainActivity.n() grava o primeiro valor em MainActivity.i (flag estática)
//        e só inicia AdMob/AppLovin quando false (lu2/g0);
//      * cs6.T (StateFlow lido por ge4 antes de carregar AdMob e MaxNativeAdLoader)
//        e f9/w18/ms1/rs1 também vêm de c9.b.
//  - x8.e case 0 = u8(data, 1) -> c9.c: lê só c9.h (usado por f9). Manter também
//    forçado para cobrir esse fluxo.
//  - O patch anterior só mudava x8.e e por isso não desligava os anúncios.
//  - comprador: a única entrada na tela "Sem anúncios" (IapActivity) é o item
//    "Ad-Free" montado em mf1.d case 0 (click -> uf1(context, 4) -> IapActivity).
//    Esconder o item e encerrar IapActivity no onCreate remove os planos e botões
//    "Comprar" sem deixar o fluxo de compra acessível.
//
// Inserção: logo após o move-result-object do Boolean.valueOf (nunca em alvo de
// desvio), no registrador do resultado que alimenta o emit seguinte. Só insere
// nos fluxos; no item de menu e no IapActivity substitui/insere ponto de saída.
// ============================================================================

private const val C9 = "Lc9;"

private object AdFreeCombinedReadFingerprint : Fingerprint(
    definingClass = "Lt8;",
    name = "e",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lg71;"),
    filters = listOf(
        fieldAccess(definingClass = C9, name = "h", opcode = Opcode.SGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "valueOf"),
    ),
)

private object AdFreeReadFingerprint : Fingerprint(
    definingClass = "Lx8;",
    name = "e",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lg71;"),
    filters = listOf(
        fieldAccess(definingClass = C9, name = "h", opcode = Opcode.SGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "valueOf"),
    ),
)

private object AdFreeMenuItemFingerprint : Fingerprint(
    definingClass = "Lmf1;",
    name = "d",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(string("Ad-Free")),
)

private object IapActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/abs/cpu_z_advance/activity/IapActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

@Suppress("unused")
val cpuxEnablePremiumPatch = bytecodePatch(
    name = "Enable premium",
    description = "Enables the ad-free (premium) state without a purchase: removes ads and hides the purchase screen and buttons.",
    default = true,
) {
    dependsOn(cpuxDisableLicenseCheckPatch)
    compatibleWith(CPUXCompatibility.CPUX)

    execute {
        listOf(AdFreeCombinedReadFingerprint, AdFreeReadFingerprint).forEach { fingerprint ->
            val match = fingerprint.match()
            val valueOfIndex = match.instructionMatches.last().index
            val moveResultIndex = valueOfIndex + 1
            val moveResult = match.method.getInstruction(moveResultIndex)
            if (moveResult.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("CPU X: expected move-result-object after Boolean.valueOf in ${match.method.name} (unsupported version)")
            }
            val register = (moveResult as OneRegisterInstruction).registerA

            match.method.addInstructions(
                moveResultIndex + 1,
                "sget-object v$register, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;",
            )
        }

        val menuItem = AdFreeMenuItemFingerprint.match()
        val stringIndex = menuItem.instructionMatches.single().index
        val composeCallIndex = (stringIndex + 1..stringIndex + 4).firstOrNull { index ->
            val instruction = menuItem.method.getInstruction(index)
            instruction.opcode == Opcode.INVOKE_STATIC &&
                (instruction as ReferenceInstruction).reference.let { ref ->
                    ref is MethodReference && ref.definingClass == "Lzr7;" && ref.name == "P"
                }
        } ?: throw PatchException("CPU X: Ad-Free Compose item call not found (unsupported version)")
        menuItem.method.replaceInstruction(composeCallIndex, "nop")

        val onCreate = IapActivityOnCreateFingerprint.method
        if (onCreate.getInstruction(0).opcode != Opcode.INVOKE_SUPER) {
            throw PatchException("CPU X: IapActivity.onCreate does not start with invoke-super (unsupported version)")
        }
        onCreate.addInstructions(
            1,
            """
                invoke-virtual {p0}, Lcom/abs/cpu_z_advance/activity/IapActivity;->finish()V
                return-void
            """.trimIndent(),
        )
    }
}
