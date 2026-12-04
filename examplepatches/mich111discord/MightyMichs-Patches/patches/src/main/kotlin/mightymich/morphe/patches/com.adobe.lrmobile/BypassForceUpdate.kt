package mightymich.morphe.patches.com.adobe.lrmobile

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/** Soft-bypass Lightroom force-update / outdated gates (issue #70). */
@Suppress("unused")
val bypassForceUpdatePatch = bytecodePatch(
    name = "Bypass force update (Lightroom)",
    description = "Skips client force-update / outdated checks that block export. Soft-success.",
    default = true,
) {
    compatibleWith(LightroomCompatibility.LIGHTROOM)

    execute {
        val returnFalse = """
            const/4 v0, 0x0
            return v0
        """
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        val returnVoid = """
            return-void
        """

        var hits = 0
        val seen = mutableSetOf<String>()
        val markers = listOf(
            "force_update", "lrm.PV.outdated", "outdated", "UPDATE_REQUIRED",
            "must_update", "update_required", "isUpdateRequired", "isOutdated",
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

                    val n = method.name
                    val nl = n.lowercase()
                    try {
                        when {
                            method.returnType == "Z" && (
                                nl.contains("outdated") || nl.contains("forceupdate") ||
                                    nl.contains("force_update") || nl.contains("updaterequired") ||
                                    nl.contains("mustupdate") ||
                                    (nl.contains("update") && (nl.startsWith("is") || nl.startsWith("should") || nl.startsWith("must")))
                                ) -> {
                                method.addInstructions(0, returnFalse)
                                hits++
                            }
                            method.returnType == "Z" && (
                                nl.contains("supported") || nl.contains("compatible")
                                ) && nl.startsWith("is") -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            method.returnType == "V" && nl.contains("show") && (
                                nl.contains("update") || nl.contains("outdated")
                                ) -> {
                                method.addInstructions(0, returnVoid)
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
