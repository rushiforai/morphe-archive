package mightymich.morphe.patches.com.adobe.psmobile

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Unlock Adobe Photoshop Express premium (issue #48).
 * GrowthSDK EntitlementUtils + isPremium gates. Soft-success.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Photoshop Express Premium",
    description = "Forces local premium / entitlement checks so paid tools and " +
        "exports unlock offline. Cloud features may still require Adobe login. Soft-success.",
    default = true,
) {
    compatibleWith(PhotoshopExpressCompatibility.PHOTOSHOP_EXPRESS)

    execute {
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        var hits = 0
        val seen = mutableSetOf<String>()

        val markers = listOf(
            "EntitlementUtils",
            "AppEntitlementStatus",
            "EntitlementInfo",
            "isPremium",
            "isSubscribedUser",
            "isEntitled",
            "SUBSCRIPTION",
        )

        val forceTrue = setOf(
            "isPremium", "isSubscribedUser", "isEntitled", "isSubscribed",
            "hasPremium", "isPaid", "isUnlocked", "canUsePremium",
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
                    t.startsWith("Lcom/google")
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
                        if (n in forceTrue ||
                            nl.contains("premium") ||
                            nl.contains("entitled") ||
                            nl.contains("subscribed")
                        ) {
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
