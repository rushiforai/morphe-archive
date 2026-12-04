package mightymich.morphe.patches.callfilter.app

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Call Filter premium unlock (1.50.2) + soft expired gates (#55).
 * Forces isSubscribed / premium helpers true and isExpired false.
 * Soft-success (no hard fail if sites missing).
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Forces Call Filter subscription gates so premium and cloud " +
        "blocklist features work. Soft-success.",
    default = true,
) {
    compatibleWith(CallFilterCompatibility.CALLFILTER)

    execute {
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        val returnFalse = """
            const/4 v0, 0x0
            return v0
        """

        var hits = 0
        val seen = mutableSetOf<String>()
        val markers = listOf(
            "isSubscribed", "isPremium", "subscriptionExpired", "isExpired",
            "PremiumUpsell", "UpdateManager", "cloud-list", "blocklist",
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
                    t.startsWith("Ljava") || t.startsWith("Lkotlin")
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
                        when {
                            nl.contains("expired") || nl.contains("isexpired") -> {
                                method.addInstructions(0, returnFalse)
                                hits++
                            }
                            nl.contains("subscribed") || nl.contains("premium") ||
                                nl.contains("ispurchased") || nl == "ispremium" -> {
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
