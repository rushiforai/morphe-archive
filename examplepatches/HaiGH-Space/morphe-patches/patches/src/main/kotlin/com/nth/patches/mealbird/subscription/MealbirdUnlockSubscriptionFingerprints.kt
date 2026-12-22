package com.nth.patches.mealbird.subscription

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Dynamic fingerprints for Mealbird (app.mealbird) subscription unlock.
 * Avoids hardcoding any obfuscated class, method, or field names so it withstands app updates.
 */

/**
 * Matches AccessManager.isAccessGranted() -> boolean method.
 * Anchored dynamically by searching for the class containing "accountPurchase.userId" / "creatorAccess.redeemed"
 * strings and finding its zero-parameter boolean method.
 */
internal object MealbirdIsAccessGrantedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    custom = { method, classDef ->
        if (classDef.type.startsWith("Lcom/superwall/sdk/") || classDef.type.startsWith("Landroid/")) {
            false
        } else {
            val classHasAccessStrings = classDef.methods.any { m ->
                try {
                    m.implementation?.instructions?.any { inst ->
                        val ref = (inst as? ReferenceInstruction)?.reference?.toString().orEmpty()
                        ref.contains("accountPurchase.userId") || ref.contains("creatorAccess.redeemed")
                    } == true
                } catch (_: Throwable) {
                    false
                }
            }
            classHasAccessStrings && method.returnType == "Z" && method.parameterTypes.isEmpty()
        }
    }
)

/**
 * Matches Superwall SubscriptionStatus evaluator method -> internal status enum/object.
 * Anchored dynamically via references to Superwall SDK's SubscriptionStatus.Active and SubscriptionStatus.Inactive.
 * Excludes Superwall SDK internal classes so it strictly matches Mealbird's app wrapper method.
 */
internal object MealbirdGetSubscriptionStatusFingerprint : Fingerprint(
    parameters = emptyList(),
    custom = { method, classDef ->
        if (classDef.type.startsWith("Lcom/superwall/sdk/")) {
            false
        } else {
            val instructions = try {
                method.implementation?.instructions?.toList().orEmpty()
            } catch (_: Throwable) {
                emptyList()
            }
            val refs = instructions.mapNotNull {
                (it as? ReferenceInstruction)?.reference?.toString()
            }
            refs.any { it.contains("com/superwall/sdk/models/entitlements/SubscriptionStatus\$Active") } &&
            refs.any { it.contains("com/superwall/sdk/models/entitlements/SubscriptionStatus\$Inactive") }
        }
    }
)
