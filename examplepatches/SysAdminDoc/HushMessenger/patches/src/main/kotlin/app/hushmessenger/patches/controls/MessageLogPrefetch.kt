package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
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
private const val PREFETCH_NUMBER = "Ljava/lang/Integer;"
private const val PREFETCH_RUNNABLE = "Ljava/lang/Runnable;"
internal const val ENCRYPTED_MEDIA_PREFETCH_QUEUED = "$SETTINGS->encryptedMediaPrefetchQueued(Ljava/lang/Object;)V"

/** Where the hook goes: right after the task's constructor at [built], with the task in [task]. */
internal class MessageLogPrefetchSite(val built: Int, val task: Int)

private fun ReferenceInstruction.loadsPrefetchText(text: String) = (reference as? StringReference)?.string == text

/**
 * The prefetcher's (number, message, attachment) method as 591 writes it: an instance method taking an Integer and two
 * strings, queuing under [MEDIA_PREFETCH_TASK], that makes one task of a new class whose constructor takes the prefetcher
 * and all three, then puts that task in a Runnable field. The task's register fits four bits.
 */
internal fun Method.messageLogPrefetchSite(): MessageLogPrefetchSite? {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "V") return null
    val taken = listOf(PREFETCH_NUMBER, PREFETCH_TEXT, PREFETCH_TEXT)
    if (parameterTypes.map(CharSequence::toString) != taken) return null
    val code = implementation?.instructions?.toList() ?: return null
    if (code.none { (it as? ReferenceInstruction)?.loadsPrefetchText(MEDIA_PREFETCH_TASK) == true }) return null
    val built = code.indices.filter { at ->
        val call = code[at]
        val reference = (call as? ReferenceInstruction)?.reference as? MethodReference
        call.opcode == Opcode.INVOKE_DIRECT && reference != null && reference.name == "<init>" &&
            reference.parameterTypes.map(CharSequence::toString) == listOf(definingClass) + taken
    }.singleOrNull() ?: return null
    val constructor = (code[built] as ReferenceInstruction).reference as MethodReference
    val task = (code[built] as FiveRegisterInstruction).registerC
    if (task > 15) return null
    val made = code.subList(0, built).indexOfLast { it.writesRegister(task) }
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

/**
 * #239: the extension's stub that asks the prefetcher for one encrypted message's attachments by the crypto layer's key
 * for it. Messenger asks the same way for a photo when the crypto layer tells it about one, which it never does for a
 * voice clip.
 */
internal const val ENCRYPTED_PREFETCH_ASK = "$SETTINGS->encryptedPrefetchAsk(Ljava/lang/Object;Ljava/lang/String;)Z"
/**
 * The number the crypto layer's own photo prefetch hands the prefetcher as where the ask came from. Messenger keeps its
 * numbers as Integer.valueOf boxes, so the extension's box of the same number is the same object.
 */
private const val ENCRYPTED_PREFETCH_SOURCE = 2

/** The stub as shipped: static, not private, answering false. */
internal fun MutableMethod.validateEncryptedPrefetchAskStub() {
    val code = implementation?.instructions?.toList().orEmpty()
    if (hookId() != ENCRYPTED_PREFETCH_ASK || !AccessFlags.STATIC.isSet(accessFlags) || AccessFlags.PRIVATE.isSet(accessFlags) ||
        code.map { it.opcode } != listOf(Opcode.CONST_4, Opcode.RETURN) || (code[0] as NarrowLiteralInstruction).narrowLiteral != 0 ||
        implementation!!.tryBlocks.isNotEmpty())
        throw PatchException("Messenger controls: the encrypted chat prefetch's extension stub changed")
}

/**
 * The stub's replacement, or null when [prefetch]'s class can't be made from the extension: Messenger's prefetcher made
 * for the account it's given, the way Messenger's own factory makes it, asked for every attachment of the message with
 * that key (a null attachment, the way Messenger's open-path notification asks). It answers true once it asked.
 */
internal fun encryptedPrefetchAskBuilder(stub: MutableMethod, prefetch: Method, prefetcher: ClassDef?): MutableMethod? {
    stub.validateEncryptedPrefetchAskStub()
    if (AccessFlags.STATIC.isSet(prefetch.accessFlags) || prefetch.returnType != "V" ||
        prefetch.parameterTypes.map(CharSequence::toString) != listOf(PREFETCH_NUMBER, PREFETCH_TEXT, PREFETCH_TEXT)) return null
    if (prefetcher == null || prefetcher.type != prefetch.definingClass || !AccessFlags.PUBLIC.isSet(prefetcher.accessFlags) ||
        AccessFlags.ABSTRACT.isSet(prefetcher.accessFlags) || AccessFlags.INTERFACE.isSet(prefetcher.accessFlags) ||
        !AccessFlags.PUBLIC.isSet(prefetch.accessFlags)) return null
    prefetcher.methods.singleOrNull {
        it.name == "<init>" && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.parameterTypes.map(CharSequence::toString) == listOf(FB_USER_SESSION)
    } ?: return null
    val type = prefetch.definingClass
    val built = stub.emptyCopy(5)
    // Three locals and two parameters: p0 is v3, p1 v4, all within the four-bit forms used here.
    built.addInstructionsWithLabels(0, """
        instance-of v0, p0, $FB_USER_SESSION
        if-eqz v0, :no_session
        check-cast p0, $FB_USER_SESSION
        new-instance v0, $type
        invoke-direct {v0, p0}, $type-><init>($FB_USER_SESSION)V
        const/4 v1, 0x$ENCRYPTED_PREFETCH_SOURCE
        invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v1
        const/4 v2, 0x0
        invoke-virtual {v0, v1, p1, v2}, ${prefetch.hookId()}
        const/4 v0, 0x1
        return v0
        :no_session
        const/4 v0, 0x0
        return v0
    """.trimIndent())
    return built
}

/** The extension gets the task right after it's built, before it's queued, and the queuing goes on as before. */
internal fun MutableMethod.injectMessageLogPrefetch() {
    validateMessageLogPrefetch()
    if (messageLogPrefetchRouted()) return
    val site = messageLogPrefetchSite()!!
    addInstructions(site.built + 1, "invoke-static {v${site.task}}, $ENCRYPTED_MEDIA_PREFETCH_QUEUED")
}
