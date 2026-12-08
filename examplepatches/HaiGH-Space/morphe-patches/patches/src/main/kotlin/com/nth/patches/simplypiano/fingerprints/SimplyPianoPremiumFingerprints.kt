package com.nth.patches.simplypiano.fingerprints

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Dynamic fingerprint matching Simply Piano premium entitlement check method (is_premium).
 * Anchored via unique string literal "duo_debug_flow_is_premium_profile".
 */
object SimplyPianoPremiumCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("duo_debug_flow_is_premium_profile")
)

/**
 * Dynamic fingerprint matching Simply Piano active subscription check method.
 * Anchored via field reference to MembershipInfo#daysRemaining.
 */
object SimplyPianoActiveSubscriptionFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    custom = { method, _ ->
        val instructions = try {
            method.implementation?.instructions?.toList().orEmpty()
        } catch (_: Throwable) {
            emptyList()
        }
        instructions.any { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference?.toString().orEmpty()
            ref.contains("Lcom/joytunes/simplypiano/account/MembershipInfo;->daysRemaining")
        }
    }
)
