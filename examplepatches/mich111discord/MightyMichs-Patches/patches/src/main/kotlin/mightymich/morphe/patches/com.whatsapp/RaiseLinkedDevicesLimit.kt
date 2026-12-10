package mightymich.morphe.patches.com.whatsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Raise client-side linked companion device limit.
 * Anchors on 2.26.48.72: linkedDevicesLimit, maxLinkedDevicesAllowedCount,
 * mdLinkedDevicesMaxDevicesLimit, hasMaxDeviceLimitReached, at_device_limit.
 * Server may still enforce the official max.
 */
@Suppress("unused")
val raiseLinkedDevicesLimitPatch = bytecodePatch(
    name = "Raise linked devices limit (Experimental)",
    description = "Raises client-side linked PC/Web device limit (option Max linked devices, default 10). " +
        "Server may still cap companions. Soft-success on 2.26.48.x.",
    default = false,
) {
    compatibleWith(WhatsAppCompatibility.WHATSAPP)

    val maxLinkedDevices by stringOption(
        key = "maxLinkedDevices",
        default = "10",
        title = "Max linked devices",
        description = "Preferred client-side limit (5-20). Default 10. Official server limit may still apply.",
    )

    execute {
        val limitRaw = maxLinkedDevices?.trim().orEmpty().ifEmpty { "10" }
        val limit = limitRaw.toIntOrNull()?.coerceIn(5, 20) ?: 10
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
            "linkedDevicesLimit",
            "maxLinkedDevicesAllowedCount",
            "mdLinkedDevicesMaxDevicesLimit",
            "hasMaxDeviceLimitReached",
            "at_device_limit",
            "logLinkedDeviceLimitReachedError",
            "verifyLinkedDevicesLimitNotExceeded",
            "LinkedDevicesActivity",
            "CompanionRegistration",
            "CompanionDevice",
            "linked_devices",
            "mask_linked_devices",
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
                    if (method.parameterTypes.size > 1) continue
                    val nl = method.name.lowercase()
                    try {
                        if (method.returnType == "Z") {
                            when {
                                nl.contains("limitreached") || nl.contains("atdevicelimit") ||
                                    nl.contains("toomanydevice") ||
                                    (nl.contains("limit") && nl.startsWith("is") &&
                                        (nl.contains("device") || nl.contains("link") ||
                                            nl.contains("companion"))) -> {
                                    method.addInstructions(0, returnFalse)
                                    hits++
                                }
                                nl.contains("canlink") || nl.contains("allowlink") ||
                                    nl.contains("canadddevice") || nl.contains("canpair") -> {
                                    method.addInstructions(0, returnTrue)
                                    hits++
                                }
                            }
                        }
                        if (method.returnType == "I" && method.parameterTypes.isEmpty()) {
                            if (nl.contains("max") &&
                                (nl.contains("device") || nl.contains("link") ||
                                    nl.contains("companion") || nl.contains("limit"))
                            ) {
                                method.addInstructions(
                                    0,
                                    """
                                        const/16 v0, $limit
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
