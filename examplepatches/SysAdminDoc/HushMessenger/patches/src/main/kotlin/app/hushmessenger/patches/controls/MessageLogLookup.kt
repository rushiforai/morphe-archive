package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The message log's second way to an encrypted chat's photo or video (#239, #70). On most accounts an encrypted chat's
 * notification comes through Messenger's open sync, which builds the Message from the notification's words, ids and
 * sender alone, so nothing on it says where the media is. For the notification's picture Messenger then looks the
 * message's attachments up in its own store, and its unread attachment fetcher builds each row's in-app address in one
 * method. The hook hands the row and that address to the log, which keeps the file for the entry the row names.
 */
internal const val MESSAGE_LOG_LOOKUP = "message_log_lookup"

/** The fetcher's own log tag, which another method of its class loads. */
internal const val LOOKUP_FETCHER_TAG = "TamThreadUnreadAttachmentFetcher"
private const val LOOKUP_URI = "Landroid/net/Uri;"
internal const val ENCRYPTED_MEDIA_LOOKED_UP = "$SETTINGS->encryptedMediaLookedUp(Ljava/lang/Object;Ljava/lang/Object;)V"

/** Where the hook goes: [row] is the looked-up row's register, and [returns] each return-object's index and register. */
internal class MessageLogLookupSite(val row: Int, val returns: List<Pair<Int, Int>>)

/** The (session, kind, preview, file, pk) call that builds an in-app address, the one the translator's block makes too. */
private fun Instruction.lookupAddressCall(): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    val types = reference.parameterTypes.map(CharSequence::toString)
    return reference.returnType == LOOKUP_URI && types.size == 5 && types[0] == FB_USER_SESSION &&
        types[2] == "Ljava/lang/String;" && types[3] == "Ljava/lang/String;" && types[4] == "J"
}

/** Whether this writes [register], either half of a wide pair included. */
private fun Instruction.lookupWrites(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val written = (this as OneRegisterInstruction).registerA
    return written == register || opcode.setsWideRegister() && written + 1 == register
}

/**
 * The address method as every 588 build writes it: static, (FbUserSession, ThreadKey, row)Uri, with one call that builds
 * the in-app address. The row's register is never written, so it still holds the row at every return, and no return sits
 * in a try block, so the call in front of one can't land in a handler. The call names both registers in four bits.
 */
internal fun Method.messageLogLookupSite(): MessageLogLookupSite? {
    if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != LOOKUP_URI) return null
    val params = parameterTypes.map(CharSequence::toString)
    if (params.size != 3 || params[0] != FB_USER_SESSION || params[1] != THREAD_KEY_TYPE || !params[2].startsWith("L")) return null
    val body = implementation ?: return null
    val code = body.instructions.toList()
    if (code.count { it.lookupAddressCall() } != 1) return null
    val row = parameterRegister(2)
    if (row > 15 || code.any { it.lookupWrites(row) }) return null
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
    if (returns.isEmpty()) return null
    val addresses = IntArray(code.size + 1)
    for (i in code.indices) addresses[i + 1] = addresses[i] + code[i].codeUnits
    val guarded = body.tryBlocks.map { it.startCodeAddress until it.startCodeAddress + it.codeUnitCount }
    if (returns.any { at -> guarded.any { addresses[at] in it } }) return null
    val held = returns.map { it to (code[it] as OneRegisterInstruction).registerA }
    if (held.any { it.second > 15 }) return null
    return MessageLogLookupSite(row, held)
}

private fun ClassDef.loadsLookupFetcherTag() = methods.any { method ->
    method.implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == LOOKUP_FETCHER_TAG
    } == true
}

/** The fetcher's one address method, in the one class with a method that logs as the fetcher. */
internal fun findMessageLogLookup(classes: Iterable<ClassDef>): List<Method> {
    val found = classes.filter { it.loadsLookupFetcherTag() }.flatMap { type -> type.methods.filter { it.messageLogLookupSite() != null } }
    return listOfNotNull(found.singleOrNull())
}

/** A second pass over a method this already went into leaves it as it is. */
private fun MutableMethod.messageLogLookupRouted() = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == ENCRYPTED_MEDIA_LOOKED_UP
} == true

internal fun MutableMethod.validateMessageLogLookup() {
    if (!messageLogLookupRouted() && messageLogLookupSite() == null) {
        throw PatchException("Messenger controls: ${hookId()} isn't the unread attachment fetcher's address method")
    }
}

/**
 * Right before each return the extension gets the row and the address Messenger built from it, and the return goes on
 * as before with the same address. The branches that land on a return land on the call instead, so every way out
 * passes it.
 */
internal fun MutableMethod.injectMessageLogLookup() {
    validateMessageLogLookup()
    if (messageLogLookupRouted()) return
    val site = messageLogLookupSite()!!
    // The later returns first, so the earlier indexes still point where they did.
    site.returns.sortedByDescending { it.first }.forEach { (at, address) ->
        addInstructionsAtControlFlowLabel(at, "invoke-static {v${site.row}, v$address}, $ENCRYPTED_MEDIA_LOOKED_UP")
    }
}
