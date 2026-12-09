package semicoloncolonel.mobilestream.patches.tlife.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.tlife.shared.Constants

// T-Life 12.3.1 shows its AI assistant wherever a screen's state reports
// the chatbot as enabled. Every such getter now reports it as off. From
// 12.4.0 the app's classes are moved to the flat dat package. From 12.6.0
// the getters are renamed to short obfuscated names, but the state fields
// keep their names, so a getter is also found by the field it returns.

private val APP_PACKAGES = listOf("Lcom/telekom/", "Lcom/tmobile/", "Ldat/")

private val CHATBOT_GETTERS = setOf("getEnableChatBot", "isChatBotEnabled")
private val CHATBOT_FIELDS = setOf("enableChatBot", "isChatBotEnabled")

/** The method only returns its own class's chatbot flag field. */
private fun Method.returnsChatBotField(): Boolean {
    val instructions = implementation?.instructions?.toList() ?: return false
    if (instructions.size != 2) return false
    if (instructions[0].opcode !in setOf(Opcode.IGET_BOOLEAN, Opcode.IGET_OBJECT)) return false
    if (instructions[1].opcode !in setOf(Opcode.RETURN, Opcode.RETURN_OBJECT)) return false
    val field = (instructions[0] as ReferenceInstruction).reference as? FieldReference ?: return false
    return field.definingClass == definingClass && field.name in CHATBOT_FIELDS && field.type == returnType
}

@Suppress("unused")
val disableAiPatch = bytecodePatch(
    name = "Disable AI",
    description = "Turns off the T-Life AI assistant.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val count = forEachMatchingMethod(
            { classDef -> APP_PACKAGES.any { classDef.type.startsWith(it) } },
            { method ->
                method.parameterTypes.isEmpty() &&
                    !AccessFlags.ABSTRACT.isSet(method.accessFlags) &&
                    (method.returnType == "Z" || method.returnType == "Ljava/lang/Boolean;") &&
                    (method.implementation?.registerCount ?: 0) >= 1 &&
                    (method.name in CHATBOT_GETTERS || method.returnsChatBotField())
            },
        ) { method ->
            // 12.6.0 getters have a single register (this). Overwriting it in
            // v0 is fine, since the method returns at once.
            method.returnEarly(
                if (method.returnType == "Z") "const/4 v0, 0x0\nreturn v0"
                else "sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\nreturn-object v0",
            )
        }
        if (count == 0) throw PatchException("T-Life chatbot getters not found")
    }
}
