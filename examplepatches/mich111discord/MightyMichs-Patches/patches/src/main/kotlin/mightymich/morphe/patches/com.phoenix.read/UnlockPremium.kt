package mightymich.morphe.patches.com.phoenix.read

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Hongguo (红果短剧) unlock VIP / locked episodes (issue #78).
 *
 * Anchors: isVip, isVipUser, is_vip, isLocked, needUnlock, bookNeedUnlock.
 * Server-side episode DRM may still apply. Soft-success.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium / VIP",
    description = "Forces local VIP / unlock gates so locked short-drama episodes " +
        "are treated as unlocked. Server DRM may still block some streams. Soft-success.",
    default = true,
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
            "isVipUser",
            "isVip",
            "is_vip",
            "isLocked",
            "needUnlock",
            "bookNeedUnlock",
            "is_adFree_vip",
            "CachedVip",
            "getVipInfo",
            "ALREADY_VIP",
        )

        val forceTrue = setOf(
            "isVip",
            "isVipUser",
            "getIsVip",
            "isMember",
            "hasVip",
            "isPremium",
            "isSubscribed",
            "isUnlocked",
            "isAdFreeVipOrHigher",
        )
        val forceFalse = setOf(
            "isLocked",
            "needUnlock",
            "bookNeedUnlock",
            "isLock",
            "mustUnlock",
            "isLockedState",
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
                    t.startsWith("Lcom/google") || t.startsWith("Lcom/bytedance/caijing")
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

                    val n = method.name
                    val nl = n.lowercase()
                    try {
                        when {
                            n in forceTrue -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            n in forceFalse -> {
                                method.addInstructions(0, returnFalse)
                                hits++
                            }
                            nl == "isvip" || nl.contains("isvip") || nl.contains("vipuser") -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            nl.contains("needunlock") || nl.contains("islocked") ||
                                (nl.contains("lock") && nl.startsWith("is") && !nl.contains("clock")) -> {
                                method.addInstructions(0, returnFalse)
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
