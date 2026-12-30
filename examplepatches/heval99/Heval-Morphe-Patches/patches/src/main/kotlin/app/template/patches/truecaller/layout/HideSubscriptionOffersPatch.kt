package app.template.patches.truecaller.layout

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalValueHelper
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.filterThroughHevalHelper
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import app.template.patches.truecaller.shared.toStringFields
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val FEATURE = "truecaller.hide_subscription_offers"

/** Label of the flag that hides the Upgrade category when true. */
internal const val HIDE_UPGRADE_CATEGORY_LABEL = "shouldHideUpgradeCategory"

/** Label of the flag that shows the status card's Upgrade button when true. */
internal const val UPGRADE_BUTTON_ENABLED_LABEL = "isUpgradeButtonEnabled"

// A Heval Controls feature, selected by default in the patch list and off in Patch settings until the
// user turns it on (#254). The state is built each time Settings > Premium opens, so no restart is
// needed.
@Suppress("unused")
val hideSubscriptionOffersPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = FEATURE,
        name = "Hide subscription offers",
        description = "Hides the plan purchase buttons in Settings > Premium.",
        category = TruecallerControlsCategory.PROMOTIONS,
        default = false,
    ),
    default = true,
) {
    // The Upgrade category (plan purchase buttons) is hidden when its flag is true; the status
    // card's Upgrade button is shown only while its flag is true. Subscription management rows
    // (Google Play, web cancel, refund policy, support, promo code, plan details) are not touched.
    forcePremiumSettingsFlag(HIDE_UPGRADE_CATEGORY_LABEL, hidden = true)
    forcePremiumSettingsFlag(UPGRADE_BUTTON_ENABLED_LABEL, hidden = false)
}

/**
 * Forces the boolean PremiumSettingsState field that toString() prints after "<label>=" to [hidden]
 * while [FEATURE] is on, at every store in every constructor (the default-mask constructor and
 * copy() delegate to the primary one, but any further constructor is covered too). R8 outlines the
 * data class toString, so the field is found by the replayed append order ([toStringFields]).
 */
private fun BytecodePatchContext.forcePremiumSettingsFlag(label: String, hidden: Boolean) {
    val stateClass = PremiumSettingsStateToStringFingerprint.classDef
    val fields = toStringFields(PremiumSettingsStateToStringFingerprint.method, stateClass.type)
        .filter { (name, field) -> name == label && field.type == "Z" }.map { it.second }.toSet()
    val field = fields.singleOrNull()
        ?: throw PatchException("PremiumSettingsState.toString prints $label from fields $fields")

    val helper = mutableClassDefBy(stateClass).addHevalValueHelper(FEATURE, "morpheOffers_$label", "Z") { v ->
        """
            const/4 $v, ${if (hidden) "0x1" else "0x0"}
            return $v
        """
    }

    var stores = 0
    for (constructor in stateClass.methods.filter { it.name == "<init>" && it.implementation != null }) {
        val instructions = constructor.instructions.toList()
        val indices = instructions.indices.filter { index ->
            val stored = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
            instructions[index].opcode == Opcode.IPUT_BOOLEAN && stored?.definingClass == field.definingClass &&
                stored.name == field.name && stored.type == field.type
        }
        // From the last store backwards, so the earlier indices stay valid.
        for (index in indices.reversed()) {
            constructor.filterThroughHevalHelper(index, (instructions[index] as TwoRegisterInstruction).registerA, helper)
            stores++
        }
    }
    if (stores == 0) throw PatchException("${stateClass.type} never stores $label")
}
