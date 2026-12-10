package mightymich.morphe.patches.com.whatsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Prefer HD / original media quality.
 * Anchors on 2.26.48.72: media_quality, DualUploadHDImageQuality,
 * DualUploadOriginalImageQuality, StatusMediaQualityDialogFragment.
 */
@Suppress("unused")
val hdMediaPatch = bytecodePatch(
    name = "HD media (Experimental)",
    description = "Forces local HD / original media quality gates. Server may still recompress. Soft-success.",
    default = false,
) {
    compatibleWith(WhatsAppCompatibility.WHATSAPP)

    val forceOriginal by booleanOption(
        key = "forceOriginalMedia",
        default = true,
        title = "Prefer original quality",
        description = "Force original/HD style flags when present.",
    )

    execute {
        if (forceOriginal != true) return@execute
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
            "media_quality",
            "DualUploadHDImageQuality",
            "DualUploadOriginalImageQuality",
            "StatusMediaQualityDialogFragment",
            "StatusImageQualityDialogFragment",
            "SearchableMediaQualitySection",
            "AuraMediaQualityOriginalOption",
            "ImageQuality",
            "VideoQuality",
            "shouldCompress",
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
                    if (method.parameterTypes.size > 1) continue
                    if (method.returnType != "Z") continue
                    val nl = method.name.lowercase()
                    try {
                        when {
                            nl.contains("shouldcompress") || nl.contains("mustcompress") ||
                                nl.contains("needscompress") ||
                                (nl.contains("compress") && nl.startsWith("is")) -> {
                                method.addInstructions(0, returnFalse)
                                hits++
                            }
                            nl.contains("ishd") || nl.contains("isoriginal") ||
                                nl.contains("preferhd") || nl.contains("usehd") ||
                                nl.contains("highquality") ||
                                (nl.contains("hd") && (nl.startsWith("is") || nl.startsWith("get"))) ||
                                (nl.contains("original") && nl.startsWith("is")) -> {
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
