package mightymich.morphe.patches.be.mm.mouse_jiggler

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Unlock Mouse Jiggler Premium (RevenueCat / Flutter).
 *
 * App: be.mm.mouse_jiggler (Flutter + RevenueCat).
 * Gates premium features (scheduled stop, battery stop, random delay without ad,
 * premium icon, etc.) via EntitlementInfo.isActive and related RC helpers.
 *
 * Soft-success: forces isActive-style booleans on RevenueCat entitlement classes.
 * Restore / paywall UI may still appear; core premium flags should read as active.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Mouse Jiggler Premium by forcing RevenueCat entitlement " +
        "isActive gates. Soft-success on 1.0.94+ Flutter builds.",
    default = true,
) {
    compatibleWith(MouseJigglerCompatibility.MOUSE_JIGGLER)

    execute {
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        var hits = 0
        val seen = mutableSetOf<String>()

        val markers = listOf(
            "EntitlementInfo",
            "EntitlementInfos",
            "Lcom/revenuecat/purchases/EntitlementInfo;",
            "Lcom/revenuecat/purchases/EntitlementInfos;",
            "isActive",
            "activeSubscriptions",
            "CustomerInfo",
            "Your active lifetime subscription",
            "requiredEntitlementIdentifier",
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
                        t.contains("be/mm/mouse") ||
                        t.contains("Entitlement")
                if (!interesting) {
                    if (t.startsWith("Landroid") || t.startsWith("Landroidx") ||
                        t.startsWith("Ljava") || t.startsWith("Lkotlin") ||
                        t.startsWith("Lcom/google")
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
                                nl.contains("isactive") && !nl.contains("network") -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            nl == "ispro" || nl == "ispremium" ||
                                nl == "haspremium" || nl == "hasentitlement" ||
                                nl == "issentitled" || nl == "issubscribed" ||
                                nl == "islifetime" ||
                                (nl.startsWith("is") && nl.contains("premium")) ||
                                (nl.startsWith("has") && nl.contains("premium")) -> {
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
