package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * A voice clip in an encrypted chat comes through the notification as words alone, and nothing on the way hands the log
 * its file (Messenger's media prefetch never runs for one), so the log kept only "Sent a voice message" (#239). The chat's
 * voice bubble is where the clip turns up: its model is built from the message's id, the time it was sent and the clip's
 * in-app address, each time the chat shows it. The hook hands the extension the finished model right before its
 * constructor returns, and the extension keeps the clip for the logged message it goes with. The bubble is built as before.
 */
internal const val MESSAGE_LOG_VOICE = "message_log_voice"

private const val VOICE_URI = "Landroid/net/Uri;"
internal const val ENCRYPTED_VOICE_BUBBLE = "$SETTINGS->encryptedVoiceBubble(Ljava/lang/Object;)V"

/** The register `this` is in: the last ones hold the parameters, two for a long or a double, `this` right before them. */
private fun Method.thisRegister(): Int? {
    val registers = implementation?.registerCount ?: return null
    val parameterRegisters = parameterTypes.size + parameterTypes.count { it.toString() == "J" || it.toString() == "D" }
    return (registers - parameterRegisters - 1).takeIf { it >= 0 }
}

/**
 * The bubble model's constructor as 588 and 590 write it (590's LX/6cS;): it stores the clip's address in its own class's Uri field
 * on `this`, never writes over `this`, and ends in one return-void nothing jumps onto. Answers that return's index.
 */
internal fun Method.messageLogVoiceSite(): Int? {
    if (name != "<init>" || AccessFlags.STATIC.isSet(accessFlags) || returnType != "V") return null
    val self = thisRegister() ?: return null
    val code = implementation?.instructions?.toList() ?: return null
    val storesClip = code.any {
        if (it.opcode != Opcode.IPUT_OBJECT || (it as TwoRegisterInstruction).registerB != self) return@any false
        val field = (it as ReferenceInstruction).reference as FieldReference
        field.definingClass == definingClass && field.type == VOICE_URI
    }
    if (!storesClip) return null
    val overwritesThis = code.any {
        it.opcode.setsRegister() && it is OneRegisterInstruction &&
            (it.registerA == self || (it.opcode.setsWideRegister() && it.registerA + 1 == self))
    }
    if (overwritesThis) return null
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }
    val at = returns.singleOrNull() ?: return null
    return if (at in jumpTargets()) null else at
}

/**
 * The voice bubble model's one constructor, when the model has one instance Uri field for the clip and a getId() on its
 * class chain for the message's id, which is what the extension reads off it. The model is the class the held message's
 * voice cast names, found the way the Save row finds it ([audioMessageType]), since 591 looks the cast's text up in a
 * string table.
 */
internal fun findMessageLogVoice(classes: Iterable<ClassDef>): List<Method> {
    val bubble = audioMessageType(classes) ?: return emptyList()
    val byType = classes.associateBy { it.type }
    val model = byType[bubble] ?: return emptyList()
    if (model.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == VOICE_URI } != 1) return emptyList()
    val chain = generateSequence(model) { byType[it.superclass] }.take(8).toList()
    val namesItsMessage = chain.any { type ->
        type.methods.any { it.name == "getId" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" && !AccessFlags.STATIC.isSet(it.accessFlags) }
    }
    if (!namesItsMessage) return emptyList()
    val constructor = model.methods.filter { it.name == "<init>" }.singleOrNull() ?: return emptyList()
    return if (constructor.messageLogVoiceSite() == null) emptyList() else listOf(constructor)
}

/** A second pass over a method this already went into leaves it as it is. */
private fun MutableMethod.messageLogVoiceRouted() = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == ENCRYPTED_VOICE_BUBBLE
} == true

internal fun MutableMethod.validateMessageLogVoice() {
    if (!messageLogVoiceRouted() && messageLogVoiceSite() == null) {
        throw PatchException("Messenger controls: ${hookId()} isn't the voice bubble model's constructor that stores its clip")
    }
}

/** The extension gets the finished model right before its constructor returns, and the bubble is built as before. */
internal fun MutableMethod.injectMessageLogVoice() {
    validateMessageLogVoice()
    if (messageLogVoiceRouted()) return
    val site = messageLogVoiceSite()!!
    addInstructions(site, "invoke-static/range {p0 .. p0}, $ENCRYPTED_VOICE_BUBBLE")
}
