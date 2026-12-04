package mightymich.morphe.patches.com.duolingo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Soft-disable Duolingo Play Integrity / SecuritySignal login gates
 * (hxreborn disableLoginIntegrity approach, adapted for 6.106.7).
 *
 * Anchors: PlayIntegrityToken, SecuritySignal, PlayIntegritySignalGatherer.
 */
@Suppress("unused")
val disableLoginIntegrityPatch = bytecodePatch(
    name = "Disable login integrity",
    description = "Soft-bypasses Play Integrity / SecuritySignal checks that can " +
        "block patched logins. Soft-success.",
    default = true,
) {
    compatibleWith(DuolingoCompatibility.DUOLINGO)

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
        val returnNull = """
            const/4 v0, 0x0
            return-object v0
        """

        var hits = 0
        val seen = mutableSetOf<String>()
        val markers = listOf(
            "PlayIntegrityToken",
            "SecuritySignal",
            "PlayIntegritySignalGatherer",
            "SecuritySignalGathererStartupTask",
            "play_integrity",
            "integrity_detect",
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
                    t.startsWith("Lcom/google/android/play") ||
                    t.startsWith("Lcom/facebook")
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
                    if (method.parameterTypes.size > 2) continue
                    val nl = method.name.lowercase()
                    try {
                        when {
                            method.returnType == "Z" && (
                                nl.contains("integrity") || nl.contains("required") ||
                                    nl.contains("failed") || nl.contains("blocked")
                                ) -> {
                                if (nl.contains("ok") || nl.contains("pass") || nl.contains("valid") ||
                                    nl.contains("success")
                                ) {
                                    method.addInstructions(0, returnTrue)
                                } else {
                                    method.addInstructions(0, returnFalse)
                                }
                                hits++
                            }
                            method.returnType == "V" && (
                                nl.contains("gather") || nl.contains("request") ||
                                    nl.contains("check") || nl.contains("verify")
                                ) -> {
                                method.addInstructions(0, returnVoid)
                                hits++
                            }
                            method.returnType.startsWith("L") && (
                                nl.contains("token") || nl.contains("signal")
                                ) && method.parameterTypes.isEmpty() -> {
                                method.addInstructions(0, returnNull)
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
