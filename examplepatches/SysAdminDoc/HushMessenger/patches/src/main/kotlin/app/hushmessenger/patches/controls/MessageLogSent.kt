package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Log messages you send (#441). Every message the chat box sends, text, photo, sticker, voice message and the rest, goes
 * through Messenger's MailboxSendBinder: it asks each SDK binder whether it takes the message, logs "Selected binder: "
 * with the one that does, and calls that binder's send with the account, the chat's ThreadKey, the entry point, the
 * message, two Strings and whether it's a retry. [MESSAGE_LOG_SENT] hands that call's own arguments, the binder first,
 * to the extension right before the call, so the message log can add the message as yours.
 */
internal const val MESSAGE_LOG_SENT = "message_log_sent"
internal const val MESSAGE_LOG_SENT_CALL = "Lapp/hushmessenger/extension/MessageLogSent;->sending(Ljava/lang/Object;" +
    "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;I)V"
internal const val SEND_DISPATCH_TAG = "Selected binder: "

internal val sendDispatchers = MethodCheck(loadsString(SEND_DISPATCH_TAG))

/** The binder's send, by index, and the first of the eight registers its range call passes. */
internal class BinderSendSite(val at: Int, val first: Int)

private fun Instruction.dispatchRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** A binder's send: an interface method taking the account, a ThreadKey, two objects, two Strings and a boolean. */
private fun MethodReference.isBinderSend(): Boolean {
    val types = parameterTypes.map { it.toString() }
    return returnType == "V" && types.size == 7 && types[0] == FB_USER_SESSION && types[1] == THREAD_KEY_TYPE &&
        types[2].startsWith("L") && types[3].startsWith("L") && types[4] == "Ljava/lang/String;" && types[5] == "Ljava/lang/String;" &&
        types[6] == "Z"
}

/**
 * The dispatcher's one interface range call to a binder's send, with the register its eight arguments start at. Null for
 * any other method, for a second such call, and when a branch lands on the call, since the hook goes right before it.
 */
internal fun Method.binderSendSite(): BinderSendSite? {
    val code = implementation?.instructions?.toList() ?: return null
    val at = code.indices.singleOrNull { i -> code[i].dispatchRef()?.isBinderSend() == true } ?: return null
    val call = code[at]
    if (call.opcode != Opcode.INVOKE_INTERFACE_RANGE || (call as RegisterRangeInstruction).registerCount != 8) return null
    if (at in jumpTargets()) return null
    return BinderSendSite(at, call.startRegister)
}

/** The dispatcher, taken only while exactly one method that logs the binder it picked has the binder's send. */
internal fun findMessageLogSent(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(sendDispatchers.methods(classes).filter { it.binderSendSite() != null }.singleOrNull())

internal fun Method.validateMessageLogSent(): BinderSendSite =
    binderSendSite() ?: throw PatchException("Messenger controls: the message send's binder call changed in ${hookId()}")

/**
 * The call's own eight registers go to the extension right before it, as one range, so nothing is copied or kept. The
 * retry flag arrives as an int. A second run adds nothing.
 */
internal fun MutableMethod.injectMessageLogSent() {
    val site = validateMessageLogSent()
    if (implementation!!.instructions.any { it.dispatchRef()?.toString() == MESSAGE_LOG_SENT_CALL }) return
    addInstructions(site.at, "invoke-static/range {v${site.first} .. v${site.first + 7}}, $MESSAGE_LOG_SENT_CALL")
}
