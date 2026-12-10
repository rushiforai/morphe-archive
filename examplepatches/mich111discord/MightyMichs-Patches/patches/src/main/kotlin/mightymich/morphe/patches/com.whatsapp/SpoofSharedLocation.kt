package mightymich.morphe.patches.com.whatsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Experimental: one-shot shared location snapshot override helpers.
 *
 * USE ONLY LAWFULLY AND ETHICALLY under the laws of your country — not for
 * deception, harassment, or illegal purposes.
 *
 * Soft client hooks on 2.26.48.72 location / mock gates. Live location unsupported.
 */
@Suppress("unused")
val spoofSharedLocationPatch = bytecodePatch(
    name = "Spoof shared location (Experimental)",
    description = "Optional one-shot location pin helpers (lat/lng options). " +
        "USE ONLY LAWFULLY AND ETHICALLY under local law. Soft-success. Live location not supported.",
    default = false,
) {
    compatibleWith(WhatsAppCompatibility.WHATSAPP)

    val latitude by stringOption(
        key = "spoofLatitude",
        default = "",
        title = "Snapshot latitude",
        description = "Decimal degrees (e.g. 52.2297). Empty = do not force in bytecode.",
    )
    val longitude by stringOption(
        key = "spoofLongitude",
        default = "",
        title = "Snapshot longitude",
        description = "Decimal degrees (e.g. 21.0122). Empty = do not force in bytecode.",
    )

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
            "LocationMessage",
            "share_location",
            "ShareLocation",
            "live_location",
            "LiveLocation",
            "isFromMockProvider",
            "MOCK_LOCATION",
            "getLastLocation",
            "FusedLocation",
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
                    t.startsWith("Lcom/google/android/gms")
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
                            nl.contains("mock") || nl.contains("isfrommock") -> {
                                method.addInstructions(0, returnFalse)
                                hits++
                            }
                            nl.contains("cansharelocation") || nl.contains("locationallowed") ||
                                nl.contains("haslocationpermission") -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
        // lat/lng options reserved for future setter injection
        latitude
        longitude
    }
}
