package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * When an encrypted chat's photo or video comes in, Messenger queues a lookup of its attachment, the one whose answer
 * [MESSAGE_LOG_LOOKUP] hands to the log (#70, #239). That queue holds its tasks until Messenger is next in use, so a
 * photo unsent before then was gone by the time it was looked up, and the log kept only "Sent a photo". The hook hands
 * the extension each lookup task as it's queued, and the extension runs it right away when the log keeps media. The
 * queued copy still runs later as before, and the log drops the repeat.
 */
internal const val MESSAGE_LOG_PREFETCH = "message_log_prefetch"

/** The name Messenger's media prefetch queues its tasks under. */
internal const val MEDIA_PREFETCH_TASK = "ForegroundPrefetchMediaMessages"
private const val PREFETCH_TEXT = "Ljava/lang/String;"
private const val PREFETCH_RUNNABLE = "Ljava/lang/Runnable;"
internal const val ENCRYPTED_MEDIA_PREFETCH_QUEUED = "$SETTINGS->encryptedMediaPrefetchQueued(Ljava/lang/Object;)V"

/** Where the hook goes: right after the task's constructor at [built], with the task in [task]. */
internal class MessageLogPrefetchSite(val built: Int, val task: Int)

private fun ReferenceInstruction.loadsPrefetchText(text: String) = (reference as? StringReference)?.string == text

/**
 * The prefetcher's (message, attachment) method as every 588 build writes it: an instance method taking two strings,
 * queuing under [MEDIA_PREFETCH_TASK], that makes one task of a new class whose constructor takes the prefetcher and
 * both strings, then puts that task in a Runnable field. The task's register fits four bits.
 */
internal fun Method.messageLogPrefetchSite(): MessageLogPrefetchSite? {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "V") return null
    if (parameterTypes.map(CharSequence::toString) != listOf(PREFETCH_TEXT, PREFETCH_TEXT)) return null
    val code = implementation?.instructions?.toList() ?: return null
    if (code.none { (it as? ReferenceInstruction)?.loadsPrefetchText(MEDIA_PREFETCH_TASK) == true }) return null
    val built = code.indices.filter { at ->
        val call = code[at]
        val reference = (call as? ReferenceInstruction)?.reference as? MethodReference
        call.opcode == Opcode.INVOKE_DIRECT && reference != null && reference.name == "<init>" &&
            reference.parameterTypes.map(CharSequence::toString) == listOf(definingClass, PREFETCH_TEXT, PREFETCH_TEXT)
    }.singleOrNull() ?: return null
    val constructor = (code[built] as ReferenceInstruction).reference as MethodReference
    val task = (code[built] as FiveRegisterInstruction).registerC
    if (task > 15) return null
    val made = code.subList(0, built).indexOfLast { it.opcode.setsRegister() && (it as OneRegisterInstruction).registerA == task }
    if (made < 0 || code[made].opcode != Opcode.NEW_INSTANCE ||
        ((code[made] as ReferenceInstruction).reference as TypeReference).type != constructor.definingClass) return null
    val queued = code.drop(built + 1).any {
        it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == task &&
            ((it as ReferenceInstruction).reference as FieldReference).type == PREFETCH_RUNNABLE
    }
    return if (queued) MessageLogPrefetchSite(built, task) else null
}

/** The prefetcher's one (message, attachment) method, wherever it sits. */
internal fun findMessageLogPrefetch(classes: Iterable<ClassDef>): List<Method> {
    val found = classes.flatMap { type -> type.methods.filter { it.messageLogPrefetchSite() != null } }
    return listOfNotNull(found.singleOrNull())
}

/** A second pass over a method this already went into leaves it as it is. */
private fun MutableMethod.messageLogPrefetchRouted() = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == ENCRYPTED_MEDIA_PREFETCH_QUEUED
} == true

internal fun MutableMethod.validateMessageLogPrefetch() {
    if (!messageLogPrefetchRouted() && messageLogPrefetchSite() == null) {
        throw PatchException("Messenger controls: ${hookId()} isn't the media prefetcher's attachment lookup method")
    }
}

/** The extension gets the task right after it's built, before it's queued, and the queuing goes on as before. */
internal fun MutableMethod.injectMessageLogPrefetch() {
    validateMessageLogPrefetch()
    if (messageLogPrefetchRouted()) return
    val site = messageLogPrefetchSite()!!
    addInstructions(site.built + 1, "invoke-static {v${site.task}}, $ENCRYPTED_MEDIA_PREFETCH_QUEUED")
}
