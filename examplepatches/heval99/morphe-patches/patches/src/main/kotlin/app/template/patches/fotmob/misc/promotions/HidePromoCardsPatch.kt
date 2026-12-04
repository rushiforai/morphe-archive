package app.template.patches.fotmob.misc.promotions

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal val HIDE_PROMO_CARDS = HevalFeature(
    id = "fotmob.hide_promo_cards",
    calm = true,
    name = "Hide promo cards",
    description = "Hides the promotional cards FotMob shows in its lists.",
    category = FotMobControlsCategory.POPUPS,
)

// A Patch settings feature (2026-11-29, 242): on by default. The CardOffer producer (an R8-renamed flow
// method that is the only one constructing CardOfferAppMessage) emits a CardOfferAppMessage when the
// network result holds a CardOffer, else it falls through to the stock fallback (rating and profile
// messages). While the switch is on, the register that holds the result's CardOffer is set to null
// right before that null check, which is the stock "no card offer" path. Off, nothing changes.
@Suppress("unused")
val hidePromoCardsPatch = fotMobControls.featurePatch(HIDE_PROMO_CARDS) {
    val producer = CardOfferProducerFingerprint.method
    if (producer.implementation == null) {
        throw PatchException("FotMob CardOffer producer has no implementation")
    }
    val instructions = producer.instructions.toList()
    val construct = CardOfferProducerFingerprint.instructionMatches.single().index

    // new-instance CardOfferAppMessage, right after `if-eqz vX` on the result of NetworkResult.b().
    val newInstance = (construct downTo 0).firstOrNull {
        val instruction = instructions[it]
        instruction.opcode == Opcode.NEW_INSTANCE &&
            ((instruction as ReferenceInstruction).reference as? TypeReference)?.type == CARD_OFFER_APP_MESSAGE
    } ?: throw PatchException("FotMob CardOffer producer: no new-instance $CARD_OFFER_APP_MESSAGE before its constructor call")
    // 242 called NetworkResult's no-arg data getter (invoke-virtual, move-result-object); 243 inlined it
    // into `iget-object vX, NetworkResult->(Object field)`. Either way: the read, then `if-eqz vX`.
    val check = instructions.getOrNull(newInstance - 1)
    val moveResult = instructions.getOrNull(newInstance - 2)
    val readRef = (moveResult as? ReferenceInstruction)?.reference
    val fieldRead = moveResult?.opcode == Opcode.IGET_OBJECT && readRef is FieldReference &&
        readRef.definingClass == NETWORK_RESULT && readRef.type == "Ljava/lang/Object;"
    val getterRead = moveResult?.opcode == Opcode.MOVE_RESULT_OBJECT &&
        ((instructions.getOrNull(newInstance - 3) as? ReferenceInstruction)?.reference as? MethodReference)?.let {
            it.definingClass == NETWORK_RESULT && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
        } == true
    if (check?.opcode != Opcode.IF_EQZ || !(fieldRead || getterRead)) {
        throw PatchException(
            "FotMob CardOffer producer: expected the NetworkResult data (an Object field read or its no-arg getter) and if-eqz before new-instance; " +
                "got ${moveResult?.opcode} ${check?.opcode}",
        )
    }
    val result = (moveResult as OneRegisterInstruction).registerA
    if ((check as OneRegisterInstruction).registerA != result) {
        throw PatchException("FotMob CardOffer producer: the null check is not on the NetworkResult data getter's result")
    }
    producer.requireNoBranchTargetAt(newInstance - 1, "promo cards gate")

    producer.addHevalGate(HIDE_PROMO_CARDS.id, index = newInstance - 1) {
        val const = if (result < 16) "const/4" else "const/16"
        "$const v$result, 0x0"
    }
}
