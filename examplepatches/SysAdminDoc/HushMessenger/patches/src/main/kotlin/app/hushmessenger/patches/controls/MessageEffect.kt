package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Send every message with an effect (#438). 591's chat box sends typed text through its SDK text binder, which builds
 * Mailbox's SendTextMessageOptionalParams, writes the effect Messenger's own effect row picked into its powerUpStyle
 * (null when none was), and hands the params to the Mailbox send. [MESSAGE_EFFECT] hands the params to the extension
 * right before that send, so it can fill in the effect picked in HushMessenger's settings where Messenger has none.
 * The binder logs under its own name on every build, and its send is the one call in it that takes the params.
 */
internal const val MESSAGE_EFFECT = "message_effect"
internal const val MESSAGE_EFFECT_CALL = "Lapp/hushmessenger/extension/MessageEffect;->dress(Ljava/lang/Object;)V"
internal const val TEXT_SEND_BINDER = "SdkTextMessageSendBinder"
internal const val TEXT_SEND_PARAMS = "Lcom/facebook/sdk/mca/MailboxSDK\$SendTextMessageOptionalParams;"

internal val textSendBinders = MethodCheck(loadsString(TEXT_SEND_BINDER))

/** The send that takes the params, by index, and the register they're in there. */
internal class TextSendSite(val at: Int, val params: Int)

private fun Instruction.sendRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

/**
 * The binder's send: the one call in a method that builds the params and takes them, with the register they're passed
 * in. Null for any other method, and when a branch lands on the send, since the extension's call goes right before it
 * and a jump there would pass it by.
 */
internal fun Method.textSendSite(): TextSendSite? {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "V") return null
    val code = implementation?.instructions?.toList() ?: return null
    if (code.none { it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() == TEXT_SEND_PARAMS }) return null
    val at = code.indices.singleOrNull { i -> code[i].sendRef()?.parameterTypes?.any { it.toString() == TEXT_SEND_PARAMS } == true } ?: return null
    val send = code[at].sendRef()!!
    val types = send.parameterTypes.map { it.toString() }
    val position = types.indexOf(TEXT_SEND_PARAMS)
    // The receiver comes first unless it's a static call, and a long or a double before the params takes two registers.
    val receiver = if (code[at].opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)) 0 else 1
    val offset = receiver + types.take(position).sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt()
    val params = code[at].invokeArgs().getOrNull(offset) ?: return null
    if (at in jumpTargets()) return null
    return TextSendSite(at, params)
}

/** The SDK text binder's send method, taken only while exactly one method that names the binder has the send. */
internal fun findMessageEffect(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(textSendBinders.methods(classes).filter { it.textSendSite() != null }.singleOrNull())

internal fun Method.validateMessageEffect(): TextSendSite =
    textSendSite() ?: throw PatchException("Messenger controls: the text send's params changed in ${hookId()}")

/** The params go to the extension right before the send. A second control or a second run adds nothing. */
internal fun MutableMethod.injectMessageEffect() {
    val site = validateMessageEffect()
    if (implementation!!.instructions.any { it.sendRef()?.toString() == MESSAGE_EFFECT_CALL }) return
    addInstructions(site.at, "invoke-static/range {v${site.params} .. v${site.params}}, $MESSAGE_EFFECT_CALL")
}
