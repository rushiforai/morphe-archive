package mightymich.morphe.patches.com.whatsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Freeze last-seen broadcasts.
 * Anchors on 2.26.48.72: last_seen, LastSeen, presence, QueryOnlineStatusLastSeenFromPDP.
 */
@Suppress("unused")
val freezeLastSeenPatch = bytecodePatch(
    name = "Freeze last seen (Experimental)",
    description = "Stops sending last-seen presence updates when possible. Soft-success on 2.26.48.x.",
    default = false,
) {
    compatibleWith(WhatsAppCompatibility.WHATSAPP)

    val freeze by booleanOption(
        key = "freezeLastSeen",
        default = true,
        title = "Freeze last seen",
        description = "Block outbound last-seen / available presence updates.",
    )

    execute {
        if (freeze != true) return@execute
        var hits = 0
        val seen = mutableSetOf<String>()
        val markers = listOf(
            "last_seen",
            "LastSeen",
            "LastSeenBlockListPickerActivity",
            "QueryOnlineStatusLastSeenFromPDP",
            "send-presence-subscription",
            "GroupPresenceHelper",
            "presence:",
            "set_presence",
            "send_available",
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
                    val nl = method.name.lowercase()
                    try {
                        if (method.returnType == "V" && method.parameterTypes.size <= 2) {
                            if (nl.contains("lastseen") || nl.contains("sendavailable") ||
                                nl.contains("setpresence") || nl.contains("sendpresence") ||
                                (nl.contains("available") && nl.contains("send"))
                            ) {
                                method.addInstructions(0, "return-void")
                                hits++
                            }
                        }
                        if (method.returnType == "Z" && method.parameterTypes.size <= 1) {
                            if (nl.contains("shouldreport") || nl.contains("shouldupdate") ||
                                nl.contains("sendlastseen") ||
                                (nl.contains("lastseen") &&
                                    (nl.startsWith("is") || nl.startsWith("should")))
                            ) {
                                method.addInstructions(
                                    0,
                                    """
                                        const/4 v0, 0x0
                                        return v0
                                    """,
                                )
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
