package mightymich.morphe.patches.com.zhiliaoapp.musically

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import java.util.Locale

/**
 * Force TikTok store/SIM region via store_region getters + option ISO code.
 *
 * Soft-success: if store_region hooks are not found (TikTok 47.x+ structure
 * changes), the patch no longer hard-fails so other patches can still apply.
 */
@Suppress("unused")
val forceRegionPatch = bytecodePatch(
    name = "Force region",
    description = "Forces TikTok store_region-related getters to a chosen ISO country code. Soft-success on new builds.",
    default = true
) {
    compatibleWith(TikTokCompatibility.TIKTOK)

    val region by stringOption(
        key = "region",
        default = "US",
        title = "Region (ISO country)",
        description = "ISO-3166-1 alpha-2 country code to spoof (e.g. US, GB, JP, KR, PL)."
    )

    val storeRegionFingerprint = Fingerprint(
        returnType = "Ljava/lang/String;",
        parameters = emptyList(),
        custom = { method, _ ->
            val text = method.implementation?.instructions
                ?.joinToString("\n") { it.toString() }
                ?: return@Fingerprint false
            text.contains("store_region")
        }
    )

    execute {
        val iso = region?.trim()?.uppercase(Locale.US) ?: "US"
        if (iso.length != 2 || !iso.all { it in 'A'..'Z' }) {
            // Soft: bad option falls back to US rather than hard-fail the whole run
            // (keep install working).
        }
        val code = if (iso.length == 2 && iso.all { it in 'A'..'Z' }) iso else "US"

        val returnIso = """
            const-string v0, "$code"
            return-object v0
        """

        var patched = 0

        try {
            storeRegionFingerprint.method.addInstructions(0, returnIso)
            patched++
        } catch (_: Exception) {
        }

        for (key in listOf(
            "store_region",
            "priority_region",
            "current_region",
            "sys_region",
            "carrier_region",
            "region",
            "mRegion",
        )) {
            val defs = try {
                classDefByStrings(key)
            } catch (_: Exception) {
                emptyList()
            }
            for (def in defs) {
                val t = def.type
                if (t.startsWith("Landroid") || t.startsWith("Landroidx") ||
                    t.startsWith("Ljava") || t.startsWith("Lkotlin")
                ) continue
                val clazz = try {
                    mutableClassDefBy(def)
                } catch (_: Exception) {
                    continue
                }
                for (method in clazz.methods) {
                    if (method.returnType != "Ljava/lang/String;") continue
                    if (method.parameterTypes.isNotEmpty()) continue
                    val text = method.implementation?.instructions
                        ?.joinToString("\n") { it.toString() }
                        ?: continue
                    if (!text.contains(key)) continue
                    if ((method.implementation?.instructions?.count() ?: 99) > 40) continue
                    try {
                        method.addInstructions(0, returnIso)
                        patched++
                    } catch (_: Exception) {
                    }
                }
            }
        }

        // Soft-success: zero hooks is OK (TikTok 47.x may have moved region to native/Flutter)
        if (patched == 0) {
            // no-op — do not throw
        }
    }
}
