package mightymich.morphe.patches.com.adobe.lrmobile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Unlock Adobe Lightroom premium (soft). Issue #70: hard Lr4/a broke on 12.x.
 * Cloud AI quotas may still require a real Adobe account.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Lightroom Premium",
    description = "Forces local premium / paid entitlement checks so exports and " +
        "paid tools unlock offline. Cloud AI quotas may still apply. Soft-success.",
    default = true,
) {
    compatibleWith(LightroomCompatibility.LIGHTROOM)

    execute {
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        var hits = 0
        val seen = mutableSetOf<String>()

        try {
            val legacy = Fingerprint(
                definingClass = "Lr4/a;",
                name = "f",
                returnType = "Z",
            )
            legacy.method.addInstructions(0, returnTrue)
            hits++
        } catch (_: Exception) {
        }

        val markers = listOf(
            "isPremiumUser", "_isPremiumUser", "isPremiumAccount",
            "isPaidUser", "PremiumFeatureUnlock", "getPremiumFeatureUnlock",
            "isEntitled", "isPremium",
        )

        val forceTrueNames = setOf(
            "isPremiumUser", "isPremiumAccount", "isPaidUser", "isPremium",
            "isEntitled", "hasPremium", "hasActiveSubscription", "isSubscribed",
            "isPurchased", "isUnlocked", "canExport", "canUsePremium",
            "isFeatureUnlocked", "getIsPremium", "getIsPaid",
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
                    t.startsWith("Lcom/google") || t.startsWith("Lcom/android")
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
                    if (method.parameterTypes.size > 1) continue
                    if (method.returnType != "Z") continue

                    val n = method.name
                    val nl = n.lowercase()
                    try {
                        if (n in forceTrueNames ||
                            nl.contains("premium") ||
                            nl.contains("paiduser") ||
                            nl.contains("entitled") ||
                            nl.contains("subscribed") ||
                            (nl.startsWith("is") && nl.contains("paid"))
                        ) {
                            if (nl.contains("free") || (nl.contains("trial") && nl.contains("only"))) {
                                continue
                            }
                            method.addInstructions(0, returnTrue)
                            hits++
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }
}
