package mightymich.morphe.patches.com.phoenix.read

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Soft ad-free gates for Hongguo (issue #78 secondary).
 * Anchors: ad_free, isAdFree, is_adFree_vip, adFreeDuration.
 */
@Suppress("unused")
val forceAdFreePatch = bytecodePatch(
    name = "Force ad-free (Experimental)",
    description = "Forces local ad-free / no-ad VIP flags. Some interstitial ads may " +
        "still load from server. Experimental.",
    default = false,
) {
    compatibleWith(HongguoCompatibility.HONGGUO)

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
            "ad_free",
            "isAdFree",
            "is_adFree_vip",
            "adFreeDuration",
            "adFreeShow",
            "adFreeEntryType",
            "PolarisReadFreeAdHelper",
            "series_force_ad",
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
                    if (method.returnType != "Z") continue
                    if (method.parameterTypes.size > 1) continue
                    val nl = method.name.lowercase()
                    try {
                        when {
                            nl.contains("adfree") || nl.contains("ad_free") ||
                                nl.contains("noad") || nl.contains("hasnoad") -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            nl.contains("forcead") || nl.contains("showad") ||
                                nl.contains("needad") -> {
                                method.addInstructions(0, returnFalse)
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
