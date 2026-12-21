package mightymich.morphe.patches.com.captha.didymoi

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * HiTV — Viewing / download restrictions (issue #100).
 *
 * Observed client gates in libapp.so (2.1.1):
 *   - canDownload / canDownload: / np_canDownloadOnMobileNetwork
 *   - downloadNeedLogin / needLogin / NEEDLOGIN / NeedLogin
 *   - watchNeedLoginConfirmTip
 *   - passExpiredTips / playPassExpiredTips / Your pass has expired...
 *
 * Forces boolean download / unlock / login-required checks to the permissive
 * side where found in DEX. Server-side limits and Flutter UI may still apply.
 */
@Suppress("unused")
val removeRestrictionsPatch = bytecodePatch(
    name = "Remove Viewing/Download Restrictions",
    description = "Relaxes client-side download and viewing login/pass gates. " +
        "Soft-success; server limits may remain.",
    default = true,
) {
    compatibleWith(HiTVCompatibility.HITV)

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
            "canDownload",
            "downloadNeedLogin",
            "needLogin",
            "NEEDLOGIN",
            "NeedLogin",
            "watchNeedLoginConfirmTip",
            "passExpiredTips",
            "playPassExpiredTips",
            "np_canDownloadOnMobileNetwork",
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
                            nl.contains("candownload") || nl.contains("canwatch") ||
                                nl.contains("isunlocked") || nl.contains("allowdownload") -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            nl.contains("needlogin") || nl.contains("mustlogin") ||
                                nl.contains("requirelogin") || nl.contains("passexpired") ||
                                nl.contains("needvip") || nl.contains("needunlock") -> {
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
