package mightymich.morphe.patches.com.bigwinepot.nwdn.international

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Remini (com.bigwinepot.nwdn.international) — Unlock Premium (soft-success).
 *
 * Issue #86: old patch hard-failed when CHECK_CAST for Boolean near isFreeUser
 * disappeared. New strategy:
 *  1) Legacy CHECK_CAST → Boolean.TRUE when still present
 *  2) Force boolean isFreeUser / isPremium / isPro / isVip getters
 *  3) Soft-success if nothing matches (experimental)
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium (Experimental)",
    description = "Unlocks Remini premium gates client-side when found. Soft-success; " +
        "server quotas may still apply. May be unstable on some builds.",
    default = false,
) {
    compatibleWith(ReminiCompatibility.REMINI)

    execute {
        var hits = 0
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        val returnFalse = """
            const/4 v0, 0x0
            return v0
        """

        // 1) Legacy isFreeUser CHECK_CAST → Boolean.TRUE
        try {
            val fp = Fingerprint(filters = listOf(string("isFreeUser")))
            val method = fp.method
            val instructions = method.implementation?.instructions?.toList()
            if (instructions != null) {
                for (i in instructions.indices) {
                    val instruction = instructions[i]
                    if (instruction is ReferenceInstruction) {
                        val ref = instruction.reference
                        if (ref is TypeReference && ref.type == "Ljava/lang/Boolean;" &&
                            instruction.opcode.name == "CHECK_CAST"
                        ) {
                            val register = (instruction as OneRegisterInstruction).registerA
                            method.replaceInstruction(
                                i,
                                "sget-object v$register, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;",
                            )
                            hits++
                            break
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }

        // 2) Boolean premium / free-user getters
        val seen = mutableSetOf<String>()
        val markers = listOf(
            "isFreeUser",
            "isPremium",
            "isPro",
            "isVip",
            "hasPremium",
            "isSubscribed",
            "premiumUser",
            "freeUser",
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
                    if (method.returnType != "Z") continue
                    if (method.parameterTypes.size > 1) continue
                    val nl = method.name.lowercase()
                    try {
                        when {
                            nl.contains("isfree") || nl.contains("isfreeuser") -> {
                                method.addInstructions(0, returnFalse)
                                hits++
                            }
                            nl == "ispremium" || nl == "ispro" || nl == "isvip" ||
                                nl.contains("ispremium") || nl.contains("haspremium") ||
                                nl.contains("issubscribed") || nl.contains("isprouser") -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }

        // Soft-success: do not throw when zero hits
    }
}
