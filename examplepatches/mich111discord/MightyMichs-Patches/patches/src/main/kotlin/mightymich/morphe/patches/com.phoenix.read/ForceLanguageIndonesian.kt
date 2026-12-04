package mightymich.morphe.patches.com.phoenix.read

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Experimental: nudge Hongguo app_language toward Indonesian (id_ID / in_ID).
 *
 * Full UI translation is not possible without string resources; this only forces
 * locale preference getters when the app already supports the locale. Issue #78.
 */
@Suppress("unused")
val forceLanguageIndonesianPatch = bytecodePatch(
    name = "Force Indonesian language (Experimental)",
    description = "Attempts to force app_language / locale preference to Indonesian " +
        "if the build exposes that gate. Does not translate Chinese strings. Experimental.",
    default = false,
) {
    compatibleWith(HongguoCompatibility.HONGGUO)

    execute {
        val returnIdId = """
            const-string v0, \"id_ID\"
            return-object v0
        """

        var hits = 0
        val seen = mutableSetOf<String>()
        val markers = listOf(
            "app_language",
            "language_code",
            "setLanguage",
            "setLanguageTypeStr",
            "UPDATE_APP_LANGUAGE_REGION",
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
                    if (method.parameterTypes.isNotEmpty()) continue
                    if (method.returnType != "Ljava/lang/String;") continue
                    val nl = method.name.lowercase()
                    try {
                        if (nl.contains("language") || nl.contains("locale") ||
                            nl.contains("langcode") || nl == "get"
                        ) {
                            method.addInstructions(0, returnIdId)
                            hits++
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }
}
