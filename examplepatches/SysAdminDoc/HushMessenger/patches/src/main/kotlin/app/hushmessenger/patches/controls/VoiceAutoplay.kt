package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * #309: Play the next voice message. Messenger's voice message player tells the bubble that's playing about each change
 * through a listener interface, and when a clip plays to its end it sends three calls in a row, and only there:
 *
 *     const/high16 v0, 0x42c80000                                   (100f, the progress bar full)
 *     invoke-interface {v3, v1, v2, v0}, LX/Dr5;->FnV(JF)V
 *     ...
 *     invoke-interface {v2, v0, v1}, LX/Dr5;->FS3(J)V               (back to the start)
 *     ...
 *     invoke-interface {v0}, LX/Dr5;->FTK()V                        (finished)
 *
 * The chat's voice bubbles hear them through one listener class, LX/cNZ on 591, which holds the bubble (the plain bubble
 * or the one with a waveform, both views) in its one Object field and casts it to a view in each call. The hook hands
 * that listener to the extension as the finished call starts, and with the switch on the extension taps the next voice
 * bubble further down the chat the way a finger would. Nothing else changes: a pause never reaches this call.
 */
internal const val VOICE_AUTOPLAY = "voice_autoplay"

internal const val VOICE_FINISHED_HELPER = "Lapp/hushmessenger/extension/VoiceAutoplay;->finished(Ljava/lang/Object;)V"
private const val FULL_PROGRESS = 0x42c80000 // 100f
private const val VOICE_WINDOW = 6
private val VOICE_VIEWS = setOf("Landroid/view/View;", "Landroid/view/ViewGroup;")

private fun Instruction.voiceCall(): MethodReference? =
    ((this as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { opcode == Opcode.INVOKE_INTERFACE }

private fun MethodReference.takes(vararg types: String) =
    returnType == "V" && parameterTypes.map { it.toString() } == types.toList()

/** The listener call that says a clip played to its end, when this method sends the three in a row, or null. */
internal fun Method.voiceEndCall(): MethodReference? {
    val code = implementation?.instructions?.toList() ?: return null
    for (at in 0 until code.size - 1) {
        val full = code[at]
        if (full.opcode != Opcode.CONST_HIGH16 || (full as NarrowLiteralInstruction).narrowLiteral != FULL_PROGRESS) continue
        val progress = code[at + 1].voiceCall() ?: continue
        if (!progress.takes("J", "F") || (code[at + 1] as FiveRegisterInstruction).registerF != (full as OneRegisterInstruction).registerA) continue
        val start = (at + 2 until minOf(code.size, at + 2 + VOICE_WINDOW)).firstOrNull { i ->
            code[i].voiceCall()?.let { it.definingClass == progress.definingClass && it.takes("J") } == true
        } ?: continue
        val end = (start + 1 until minOf(code.size, start + 1 + VOICE_WINDOW)).firstOrNull { i ->
            code[i].voiceCall()?.let { it.definingClass == progress.definingClass && it.takes() } == true
        } ?: continue
        return code[end].voiceCall()
    }
    return null
}

/** The methods that tell a voice clip's listener it finished, before the listener's own class is looked for. */
internal val voiceEndSenders = methodCheck { _, method -> method.voiceEndCall() != null }

private fun String.isVoiceView(byType: Map<String, ClassDef>): Boolean {
    var type: String? = this
    repeat(12) {
        if (type == null) return false
        if (type in VOICE_VIEWS) return true
        type = byType[type]?.superclass
    }
    return false
}

/** A listener holding its view in its one Object field and casting it to a view in [method]. */
private fun ClassDef.holdsVoiceBubble(method: Method, byType: Map<String, ClassDef>): Boolean {
    val held = fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/Object;" }
    if (held.size != 1) return false
    return method.implementation!!.instructions.any {
        it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type.isVoiceView(byType)
    }
}

/**
 * The chat bubbles' listener method that hears a clip finish, LX/cNZ;->FTK()V on 591. Exactly one listener call ends a
 * clip on each supported build, and exactly one class answering it holds a view: the voice recorder's listener, the
 * other one, holds a dialog and a recorder.
 */
internal fun findVoiceAutoplay(classes: Iterable<ClassDef>): List<Method> {
    val ends = voiceEndSenders.methods(classes).mapNotNull { it.voiceEndCall() }.map { it.definingClass to it.name }.toSet()
    val (listener, name) = ends.singleOrNull() ?: return emptyList()
    val byType = classes.classesByType()
    val found = classes.filter { listener in it.interfaces }.mapNotNull { cls ->
        cls.methods.singleOrNull {
            it.name == name && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }?.takeIf { cls.holdsVoiceBubble(it, byType) }
    }
    return if (found.size == 1) found else emptyList()
}

/** The listener's finished call, with nothing branching back to its first instruction. */
internal fun MutableMethod.validateVoiceAutoplay() {
    if (AccessFlags.STATIC.isSet(accessFlags) || parameterTypes.isNotEmpty() || returnType != "V" || implementation == null) {
        throw PatchException("Messenger controls: the voice message listener's ${hookId()} changed its shape")
    }
    if (0 in jumpTargets()) {
        throw PatchException("Messenger controls: a branch lands on the start of the voice message listener's ${hookId()}")
    }
}

/** Hands the listener to the extension as its finished call starts; off, the extension returns at once. */
internal fun MutableMethod.injectVoiceAutoplay() {
    validateVoiceAutoplay()
    val self = implementation!!.registerCount - 1
    addInstructions(0, "invoke-static/range {v$self .. v$self}, $VOICE_FINISHED_HELPER")
}
