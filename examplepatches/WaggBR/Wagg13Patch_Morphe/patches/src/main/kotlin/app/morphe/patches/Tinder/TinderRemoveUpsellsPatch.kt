package app.morphe.patches.tinder.upsells

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Port 17.46.1 (análise estática).
 *
 * Mensagens patrocinadas: o observer de lifecycle agora é uma classe FUNDIDA pelo R8 (`Lkkm;`, campo `a`
 * seleciona o ramo via `packed-switch`; implementa `DefaultLifecycleObserver`). Um `return-void` no início
 * desativaria os outros observers fundidos, então o retorno entra logo antes do `const-string` do ad unit
 * `/7214/mat.tinder`, que só existe no ramo do anúncio.
 *
 * Fora desta porta (a 17.46.1 removeu/renomeou as âncoras; ver docs/tinder-notes.md):
 *  - Boost upsell (`boost/domain/usecase/e`): coberto por "Tinder Remove Upsell Dialogs" (layout boost_upsell_dialog).
 *  - Likes You modal (`likesyoumodal/lifecycle/a`): ainda sem âncora confirmada.
 */
private const val SPONSORED_AD_UNIT = "/7214/mat.tinder"

private object SponsoredMessageFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    strings = listOf(SPONSORED_AD_UNIT),
)

@Suppress("unused")
val tinderRemoveUpsellsPatch = bytecodePatch(
    name = "Tinder Remove Upsells",
    description = "Removes sponsored chat messages.",
    default = true,
) {
    compatibleWith(TinderCompatibility.TINDER_17_46_1)
    dependsOn(spoofSignaturePatch)

    execute {
        SponsoredMessageFingerprint.method.apply {
            val adUnitIndex = implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as StringReference).string == SPONSORED_AD_UNIT
            }
            check(adUnitIndex >= 0) { "Tinder: const-string $SPONSORED_AD_UNIT não encontrado" }
            addInstructions(adUnitIndex, "return-void")
        }
    }
}
