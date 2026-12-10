package mightymich.morphe.patches.com.whatsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Experimental: force local scheduled-message gates.
 * Anchors on 2.26.48.72: is_scheduled_messages, scheduled_message_entrypoint,
 * ScheduledMessageDateTimePicker, ScheduledMessageSendTooltipNux.
 */
@Suppress("unused")
val enableScheduledMessagesPatch = bytecodePatch(
    name = "Enable scheduled messages (Experimental)",
    description = "Forces local is_scheduled_messages / schedule entry gates. " +
        "Server may still block create/send. Soft-success on 2.26.48.x.",
    default = false,
) {
    compatibleWith(WhatsAppCompatibility.WHATSAPP)

    execute {
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        var hits = 0
        val seen = mutableSetOf<String>()
        val markers = listOf(
            "is_scheduled_messages",
            "scheduled_message_entrypoint",
            "scheduled_message_send_tooltip",
            "ScheduledMessagesActivity",
            "ScheduledMessageSendTooltipNux",
            "ScheduledMessageDateTimePicker",
            "ScheduledMessageTooltipManager",
            "newsletter_scheduled_message",
        )
        for (marker in markers) {
            val defs = try { classDefByStrings(marker) } catch (_: Exception) { emptyList() }
            for (def in defs) {
                if (!seen.add(def.type)) continue
                val t = def.type
                if (t.startsWith("Landroid") || t.startsWith("Landroidx") ||
                    t.startsWith("Ljava") || t.startsWith("Lkotlin")) continue
                if (AccessFlags.INTERFACE.isSet(def.accessFlags)) continue
                val clazz = try { mutableClassDefBy(def) } catch (_: Exception) { continue }
                for (method in clazz.methods) {
                    if (AccessFlags.ABSTRACT.isSet(method.accessFlags)) continue
                    if (method.returnType != "Z") continue
                    if (method.parameterTypes.size > 1) continue
                    val nl = method.name.lowercase()
                    try {
                        if (nl.contains("schedule") || nl.contains("canschedule") ||
                            (nl.startsWith("is") && nl.contains("enabled")) ||
                            nl.contains("entrypoint")) {
                            method.addInstructions(0, returnTrue)
                            hits++
                        }
                    } catch (_: Exception) {}
                }
            }
        }
    }
}
