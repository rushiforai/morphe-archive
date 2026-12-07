/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.vpnify.premium

import app.fyfix.patches.vpnify.fix.signature.spoofSignaturePatch
import app.fyfix.patches.vpnify.shared.Constants.COMPATIBILITY_VPNIFY
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium, removes ads and the free session time limit.",
) {
    compatibleWith(COMPATIBILITY_VPNIFY)
    dependsOn(spoofSignaturePatch)

    execute {
        SubscriptionActiveFingerprint.method.returnEarly(true)
        AutoRenewingSubscriptionFingerprint.method.returnEarly(true)

        val premiumActivatedType = PremiumActivatedTitleFingerprint.match()
            .instructionMatches.first()
            .getInstruction<ReferenceInstruction>()
            .getReference<TypeReference>()!!
            .type

        premiumActivatedCallbackFingerprint(premiumActivatedType).match().apply {
            method.removeInstruction(instructionMatches.last().index)
        }
    }
}
