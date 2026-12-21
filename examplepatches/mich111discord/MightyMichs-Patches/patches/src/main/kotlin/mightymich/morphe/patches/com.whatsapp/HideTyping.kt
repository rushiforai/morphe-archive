package mightymich.morphe.patches.com.whatsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Typing indicator control (issue #107).
 *
 * Patch is included by default so prebuilt APKs ship the hooks, but **stock
 * behavior is preserved until the user opts in**:
 *  - SharedPreferences [ModPrefs.PREFS_NAME] / [ModPrefs.HIDE_TYPING]
 *  - Default value = false → composing/typing is still sent (unmodified)
 *  - true → outbound composing / typing presence is no-op'd
 *
 * In-app toggle: Settings → MightyMich → "Typing indicator"
 * (strings already in AddModsSettingsEntry resources; wire UI when the
 * settings-list fingerprint is stable).
 *
 * Soft-success. Anchors on 2.26.48.x: composing, ChatState, send_composing.
 */
@Suppress("unused")
val hideTypingPatch = bytecodePatch(
    name = "Typing indicator",
    description = "Adds an optional typing-indicator control. Stock behavior by " +
        "default; enable in MightyMich settings to hide when you type. Soft-success.",
    default = true,
) {
    compatibleWith(WhatsAppCompatibility.WHATSAPP)

    execute {
        // Runtime gate: if hide_typing pref is false (default), fall through.
        // Uses ActivityThread.currentApplication() for a Context without needing
        // a method parameter. v0–v2 are locals at method entry (we only prepend).
        val gatedReturnVoid = """
            invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
            move-result-object v0
            if-nez v0, :mm_hide_typing_stock
            const-string v1, "${ModPrefs.PREFS_NAME}"
            const/4 v2, 0x0
            invoke-virtual {v0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
            move-result-object v0
            const-string v1, "${ModPrefs.HIDE_TYPING}"
            const/4 v2, 0x0
            invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
            move-result v0
            if-eqz v0, :mm_hide_typing_stock
            return-void
            :mm_hide_typing_stock
        """

        var hits = 0
        val seen = mutableSetOf<String>()
        val markers = listOf(
            "composing",
            "send_composing",
            "ChatState",
            "record_typing",
            "typing",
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
                    if (AccessFlags.NATIVE.isSet(method.accessFlags)) continue
                    if (method.returnType != "V") continue
                    if (method.parameterTypes.size > 2) continue
                    val impl = method.implementation ?: continue
                    if (impl.registerCount < 3) continue
                    if (impl.instructions.count() > 80) continue

                    val nl = method.name.lowercase()
                    try {
                        if (nl.contains("compos") || nl.contains("typing") ||
                            nl.contains("chatstate") || nl.contains("sendpresence") ||
                            (nl.contains("send") && nl.contains("composing"))
                        ) {
                            method.addInstructions(0, gatedReturnVoid)
                            hits++
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }
}
