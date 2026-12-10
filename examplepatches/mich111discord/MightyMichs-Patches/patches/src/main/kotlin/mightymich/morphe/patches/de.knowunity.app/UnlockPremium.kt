package mightymich.morphe.patches.de.knowunity.app

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Unlock Knowunity Pro / Max (Flutter + RevenueCat).
 *
 * Anchors on 6.49.6:
 *  - isPro / isMax / isActive
 *  - PremiumStatus / UserPremiumStatusOverride
 *  - EntitlementInfo / CustomerInfo (RevenueCat)
 *
 * Soft-success. Server-side AI quotas / web checkout state may still limit
 * some cloud features. Prefer local Pro gates for study tools.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Knowunity Pro (and optional Max flags) via local " +
        "isPro / isMax / RevenueCat isActive gates. Soft-success on 6.49.6.",
    default = true,
) {
    compatibleWith(KnowunityCompatibility.KNOWUNITY)

    val unlockPro by booleanOption(
        key = "unlockPro",
        default = true,
        title = "Unlock Pro",
        description = "Force Pro / isPro style entitlement flags.",
    )

    val unlockMax by booleanOption(
        key = "unlockMax",
        default = false,
        title = "Unlock Max (experimental)",
        description = "Also force isMax-style flags. Max is legacy for many accounts.",
    )

    execute {
        val doPro = unlockPro == true
        val doMax = unlockMax == true
        if (!doPro && !doMax) return@execute

        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        var hits = 0
        val seen = mutableSetOf<String>()

        val markers = listOf(
            "isPro",
            "isMax",
            "isActive",
            "PremiumStatus",
            "UserPremiumStatusOverride",
            "PremiumStatusFlagState",
            "EntitlementInfo",
            "EntitlementInfos",
            "CustomerInfo",
            "isPremiumFeatureInPlanProvider",
            "isProPaywallRedundantProvider",
            "isMaxUpsellPaywallProvider",
            "ALREADY_PREMIUM",
            "premium-pro",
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
                ) {
                    continue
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
                        val isProGate = n == "isPro" || nl == "ispro" ||
                            nl == "ispremium" || nl == "haspremium" ||
                            nl == "haspro" || nl == "isactive" ||
                            nl == "issentitled" || nl == "issubscribed" ||
                            (nl.contains("premium") && (nl.startsWith("is") || nl.startsWith("has"))) ||
                            (nl.contains("pro") && nl.startsWith("is") &&
                                !nl.contains("proxy") && !nl.contains("process") &&
                                !nl.contains("profile") && !nl.contains("prompt") &&
                                !nl.contains("promo") && !nl.contains("provider"))
                        val isMaxGate = n == "isMax" || nl == "ismax" ||
                            (nl.contains("max") && nl.startsWith("is") &&
                                !nl.contains("maximum") && !nl.contains("matrix"))

                        when {
                            doPro && isProGate -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            doMax && isMaxGate -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
        // Soft-success
    }
}
