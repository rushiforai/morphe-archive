package mightymich.morphe.patches.com.basel.mangra

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Unlock Mangra Pro (RevenueCat + app isPro).
 *
 * App: com.basel.mangra 1.5+ / 1.7 (versionCode 33+).
 * Billing: RevenueCat (EntitlementInfo / SubscriptionInfo / CustomerInfo).
 * App flag: isPro.
 *
 * Soft-success: paywall UI may still appear; core Pro gates should pass.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Mangra Pro by forcing RevenueCat isActive gates and " +
        "app isPro flags. Soft-success on 1.5+ / 1.7.",
    default = true,
) {
    compatibleWith(MangraCompatibility.MANGRA)

    execute {
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        var hits = 0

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

        val exactTargets = listOf(
            "Lcom/revenuecat/purchases/EntitlementInfo;" to "isActive",
            "Lcom/revenuecat/purchases/EntitlementInfo;" to "getWillRenew",
            "Lcom/revenuecat/purchases/SubscriptionInfo;" to "isActive",
            "Lcom/revenuecat/purchases/utils/DateActive;" to "isActive",
        )
        for ((cls, name) in exactTargets) {
            if (forceTrue(cls, name)) hits++
        }

        val seen = mutableSetOf<String>()
        val markers = listOf(
            "EntitlementInfo",
            "EntitlementInfos",
            "SubscriptionInfo",
            "CustomerInfo",
            "activeEntitlements",
            "isPro=",
            "Entitlement changed",
            "Mangra Pro",
            "demo tier",
            "BillingConfig",
            "isActive",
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
                val interesting =
                    t.contains("revenuecat") ||
                        t.contains("purchases") ||
                        t.contains("basel") ||
                        t.contains("mangra") ||
                        t.contains("Entitlement") ||
                        t.contains("CustomerInfo") ||
                        t.contains("Billing")
                if (!interesting) {
                    if (t.startsWith("Landroid") || t.startsWith("Landroidx") ||
                        t.startsWith("Ljava") || t.startsWith("Lkotlin") ||
                        t.startsWith("Lcom/google") || t.startsWith("Lcom/facebook")
                    ) {
                        continue
                    }
                }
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
                        when {
                            n == "isActive" || nl == "isactive" ||
                                nl == "getisactive" ||
                                (nl.contains("isactive") && !nl.contains("network")) -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            n == "getWillRenew" || nl == "getwillrenew" ||
                                nl == "willrenew" -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            n == "isPro" || nl == "ispro" || nl == "getispro" ||
                                nl.contains("ispremium") || nl.contains("haspremium") ||
                                nl == "ispremium" || nl == "haspro" -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }
}
