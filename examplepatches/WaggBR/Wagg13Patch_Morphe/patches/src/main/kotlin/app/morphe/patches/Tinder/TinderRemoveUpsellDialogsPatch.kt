package app.morphe.patches.tinder.upsells

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import app.morphe.patches.tinder.findMethodsWithLiterals
import app.morphe.patches.tinder.mutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Port 17.46.1 (análise estática; âncoras conferidas também no repo kazexor-patches).
 *  - SecretAdmirerUpsellDialogFragment: nome preservado (a superclasse é lida do próprio dex).
 *  - Headless/Primetime upsell: deixaram de ser DialogFragment, agora são Activities (nomes preservados):
 *    fechamos a Activity logo depois do `super.onCreate(Bundle)`.
 *  - Boost upsell: DialogFragment achado pelo layout `boost_upsell_dialog` (R8 renomeou a classe).
 *  - MyLikes (Platinum) e `mylikes/domain/usecase/d`: removidos na 17.46.1.
 */
private object SecretAdmirerUpsellFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/feature/secretadmirer/internal/view/SecretAdmirerUpsellDialogFragment;",
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
)

private val UPSELL_ACTIVITIES = listOf(
    "Lcom/tinder/headlesspurchaseupsell/internal/view/HeadlessPurchaseUpsellActivity;",
    "Lcom/tinder/primetimeboostupsell/internal/view/PrimetimeBoostUpsellActivity;",
)

/** `DialogFragment.dismissAllowingStateLoss()` via superclasse real e retorna view nula. */
private fun dismissDialog(superclass: String) = """
    invoke-virtual {p0}, $superclass->dismissAllowingStateLoss()V
    const/4 p1, 0x0
    return-object p1
"""

@Suppress("unused")
val tinderRemoveUpsellDialogsPatch = bytecodePatch(
    name = "Tinder Remove Upsell Dialogs",
    description = "Removes upsell pop-ups such as Boost, Primetime Boost, and Secret Admirer.",
    default = true,
) {
    compatibleWith(TinderCompatibility.TINDER_17_46_1)
    dependsOn(spoofSignaturePatch)

    execute {
        // 1) Secret Admirer
        SecretAdmirerUpsellFingerprint.method.addInstructions(
            0,
            dismissDialog(SecretAdmirerUpsellFingerprint.classDef.superclass!!),
        )

        // 2) Headless purchase + Primetime boost: Activities
        // Na 17.46.1 o super.onCreate(Bundle) foi renomeado/inlined pelo R8: onCreate começa com
        // invoke-virtual I0(Bundle)V (que chama o super). Aceitamos super/virtual/direct com
        // retorno V e parâmetro (Bundle) como âncora (mesma descoberta do kazexor-patches).
        UPSELL_ACTIVITIES.forEach { type ->
            val onCreate = mutableClassDefBy(type).methods.single {
                it.name == "onCreate" && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
            }
            val superCall = onCreate.implementation!!.instructions.indexOfFirst { insn ->
                (insn.opcode == Opcode.INVOKE_SUPER ||
                    insn.opcode == Opcode.INVOKE_VIRTUAL ||
                    insn.opcode == Opcode.INVOKE_DIRECT) &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.returnType == "V" &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
                    } == true
            }
            check(superCall >= 0) { "$type->onCreate sem chamada (Bundle)V de super/init" }
            onCreate.addInstructions(
                superCall + 1,
                """
                    invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                    return-void
                """,
            )
        }

        // 3) Boost upsell dialog, localizado pelo layout (o nome R8 muda a cada build)
        val boostLayout = resourceId(ResourceType.LAYOUT, "boost_upsell_dialog").toInt()
        val boost = findMethodsWithLiterals(boostLayout) { _, m -> m.name == "onCreateView" }
            .also { check(it.size == 1) { "Boost upsell dialog: esperava 1 onCreateView, achei ${it.size}" } }
            .single()
        mutable(boost).addInstructions(0, dismissDialog(boost.classDef.superclass!!))
    }
}
