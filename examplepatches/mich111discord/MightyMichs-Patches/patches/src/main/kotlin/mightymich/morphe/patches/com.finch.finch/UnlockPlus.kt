package mightymich.morphe.patches.com.finch.finch

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Finch (com.finch.finch) — Unlock Finch Plus.
 *
 * Soft-success (issue #114): older builds threw when RC fingerprints missed.
 * Now always succeeds; patches any RevenueCat / isPlus / isPro boolean found.
 *
 * Note: Finch is Flutter-heavy; some Plus UI may still read libapp.so. Pure
 * server-gated content may still require a network grant.
 */
@Suppress("unused")
val unlockPlusPatch = bytecodePatch(
    name = "Unlock Plus",
    description = "Forces RevenueCat Plus entitlement and local isPlus/isPro checks. Soft-success.",
    default = true,
) {
    compatibleWith(FinchCompatibility.FINCH)

    execute {
        var hits = 0
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """

        fun forceTrue(definingClass: String, name: String): Boolean {
            return try {
                val fp = Fingerprint(
                    definingClass = definingClass,
                    name = name,
                    returnType = "Z",
                    parameters = emptyList(),
                )
                fp.method.addInstructions(0, returnTrue)
                true
            } catch (_: Exception) {
                false
            }
        }

        val targets = listOf(
            "Lcom/revenuecat/purchases/EntitlementInfo;" to "isActive",
            "Lcom/revenuecat/purchases/EntitlementInfo;" to "getWillRenew",
            "Lcom/revenuecat/purchases/SubscriptionInfo;" to "isActive",
            "Lcom/revenuecat/purchases/utils/DateActive;" to "isActive",
        )
        for ((cls, name) in targets) {
            if (forceTrue(cls, name)) hits++
        }

        val seen = mutableSetOf<String>()
        val markers = listOf(
            "EntitlementInfo",
            "activeEntitlements",
            "identifier(\"plus\")",
            "isPlus",
            "isPro",
            "hasPlus",
            "Finch Plus",
            "CustomerInfo",
        )
        for (marker in markers) {
            val defs = try {
                classDefByStrings(marker)
            } catch (_: Exception) {
                emptyList()
            }
            for (def in defs) {
                if (!seen.add(def.type)) continue
                val t = def.type
                if (t.startsWith("Landroid") || t.startsWith("Landroidx") ||
                    t.startsWith("Ljava") || t.startsWith("Lkotlin") ||
                    t.startsWith("Lcom/google") || t.startsWith("Lcom/facebook")
                ) continue
                if (AccessFlags.INTERFACE.isSet(def.accessFlags)) continue
                val clazz = try {
                    mutableClassDefBy(def)
                } catch (_: Exception) {
                    continue
                }
                for (method in clazz.methods) {
                    if (AccessFlags.ABSTRACT.isSet(method.accessFlags)) continue
                    if (AccessFlags.NATIVE.isSet(method.accessFlags)) continue
                    if (method.returnType != "Z") continue
                    if (method.parameterTypes.size > 1) continue
                    val n = method.name
                    val nl = n.lowercase()
                    try {
                        when {
                            n == "isActive" || n == "getWillRenew" ||
                                nl == "isactive" || nl == "getwillrenew" ||
                                nl == "isplus" || nl == "ispro" || nl == "hasplus" ||
                                nl.contains("ispremium") || nl.contains("haspremium") ||
                                nl.contains("issubscribed") -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }

        // Soft-success: never throw
    }
}
