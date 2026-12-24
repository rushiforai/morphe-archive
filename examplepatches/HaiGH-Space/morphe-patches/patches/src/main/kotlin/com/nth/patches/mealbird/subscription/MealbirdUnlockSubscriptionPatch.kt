package com.nth.patches.mealbird.subscription

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.nth.patches.mealbird.shared.MealbirdConstants.COMPATIBILITY_MEALBIRD
import com.nth.patches.shared.misc.pairip.licensecheck.removePairipProtectionPatch

@Suppress("unused")
val mealbirdUnlockSubscriptionPatch = patch(
    name = "Unlock subscription",
    description = "Unlocks subscription and features for Mealbird.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MEALBIRD)
    dependsOn(removePairipProtectionPatch)

    execute {
        // 1. Force AccessManager.isAccessGranted() to return true
        MealbirdIsAccessGrantedFingerprint.method.returnEarly(true)

        // 2. Force Superwall SubscriptionStatus evaluator to return Active status enum/object
        val statusMethod = MealbirdGetSubscriptionStatusFingerprint.method
        val instructions = statusMethod.implementation?.instructions?.toList().orEmpty()

        val activeStatusFieldRef = instructions.firstNotNullOfOrNull { inst ->
            val fieldRef = (inst as? ReferenceInstruction)?.reference as? FieldReference
            if (fieldRef != null && (fieldRef.type == statusMethod.returnType || fieldRef.definingClass == statusMethod.returnType)) {
                fieldRef
            } else {
                null
            }
        } ?: throw PatchException("Could not find Active subscription status field reference in Superwall status evaluator (${statusMethod.definingClass}.${statusMethod.name})")

        statusMethod.addInstructions(
            0,
            """
                sget-object v0, $activeStatusFieldRef
                return-object v0
            """.trimIndent()
        )
    }
}
