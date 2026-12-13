package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import org.w3c.dom.Document
import org.w3c.dom.Element

/** #275: a text a Scheduled messages entry holds, sent to its chat the way the notification Reply action sends one. */
internal const val SCHEDULED_MESSAGES = "scheduled_messages"
/** Sends a text through the notification reply service's own reply. The extension's stub returns null. */
internal const val SCHEDULED_SEND_TEXT = "$SETTINGS->scheduledSendText(Landroid/content/Context;Landroid/content/Intent;Ljava/lang/String;)Ljava/lang/Object;"
/** Whether the send above was filled in. The extension's stub returns false. */
internal const val SCHEDULED_SENDS = "$SETTINGS->scheduledSends()Z"
/** The receiver the alarm wakes, in the extension. It also arms the next alarm again after a reboot or an update. */
internal const val SCHEDULED_RECEIVER = "app.hushmessenger.extension.ScheduledSendReceiver"
/** The string extra the reply reads the chat from, a thread key's text. The extension's intent carries it. */
internal const val SCHEDULED_THREAD_EXTRA = "thread_key_string"
private const val SCHEDULED_INTENT = "Landroid/content/Intent;"
private const val SCHEDULED_CONTEXT = "Landroid/content/Context;"
private const val SCHEDULED_STRING = "Ljava/lang/String;"

/**
 * How this build sends a text to a chat from outside the chat screen: [session] is the static account getter, and
 * [reply] the notification reply service's static reply on [replier], made from a context, which [triggerName] and
 * [flag] are passed to as the service passes them.
 */
internal data class ScheduledSendRecipe(
    val session: String,
    val replier: String,
    val reply: String,
    val triggerName: String,
    val flag: Int,
)

internal var scheduledSendRecipe: ScheduledSendRecipe? = null

private fun Instruction.scheduledRef() = (this as? ReferenceInstruction)?.reference
private fun Method.scheduledCode() = implementation?.instructions?.toList().orEmpty()
private fun Instruction.scheduledArgs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}
private val SCHEDULED_STATIC_CALLS = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
private val SCHEDULED_STRINGS = setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)

/**
 * Reads the recipe from the notification Reply action's service, or null when its reply moved. Every class and method
 * the generated code names is public, since it runs from the extension's package.
 */
internal fun resolveScheduledSendRecipe(
    classes: Iterable<ClassDef>,
    tables: Map<String, Map<Int, String>> = activeStringTables,
): ScheduledSendRecipe? = try {
    resolveScheduledSend(classes.associateBy { it.type }, tables)
} catch (_: PatchException) {
    // ReadFlow refuses a branch that lands between instructions.
    null
}

private val SCHEDULED_READER_CALLS = SCHEDULED_STATIC_CALLS + setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)

private fun resolveScheduledSend(byType: Map<String, ClassDef>, tables: Map<String, Map<Int, String>>): ScheduledSendRecipe? {
    fun method(id: String) = byType[id.substringBefore("->")]?.methods?.singleOrNull { it.hookId() == id }
    fun reachable(id: String, static: Boolean): Boolean {
        val owner = byType[id.substringBefore("->")] ?: return false
        val m = owner.methods.singleOrNull { it.hookId() == id } ?: return false
        // A constructor's class is made with new-instance, so it can't be abstract either.
        return AccessFlags.PUBLIC.isSet(owner.accessFlags) && AccessFlags.PUBLIC.isSet(m.accessFlags) &&
            AccessFlags.STATIC.isSet(m.accessFlags) == static && (static || !AccessFlags.ABSTRACT.isSet(owner.accessFlags))
    }

    // The service's one reply: a static call given the reply intent, the account, a helper, the text, the trigger name and a flag.
    val service = byType[AUTO_REPLY_SERVICE] ?: return null
    val replies = service.methods.toList().flatMap { m ->
        m.scheduledCode().withIndex().filter { (_, insn) ->
            val p = (insn.scheduledRef() as? MethodReference)?.parameterTypes?.map { it.toString() }
            insn.opcode in SCHEDULED_STATIC_CALLS && p != null && p.size == 6 && p[0] == SCHEDULED_INTENT && p[1] == FB_USER_SESSION &&
                p[2].startsWith("L") && p[3] == SCHEDULED_STRING && p[4] == SCHEDULED_STRING && p[5] == "Z"
        }.map { m to it.index }
    }
    val (serviceMethod, replyAt) = replies.singleOrNull() ?: return null
    val code = serviceMethod.scheduledCode()
    val flow = ReadFlow(serviceMethod)
    fun source(register: Int) = flow.definitionsAt(replyAt, register).singleOrNull()?.takeIf { it >= 0 }
    val args = code[replyAt].scheduledArgs()
    val sessionRead = source(args[1])?.takeIf { it > 0 } ?: return null
    val sessionCall = code[sessionRead - 1].scheduledRef() as? MethodReference
    if (code[sessionRead].opcode != Opcode.MOVE_RESULT_OBJECT || code[sessionRead - 1].opcode != Opcode.INVOKE_STATIC ||
        sessionCall == null || sessionCall.parameterTypes.isNotEmpty() || sessionCall.returnType != FB_USER_SESSION) return null
    val triggerName = source(args[4])?.let { i ->
        (code[i].scheduledRef() as? StringReference)?.takeIf { code[i].opcode in SCHEDULED_STRINGS }?.string
            // 590 looks the name up in a Redex string table and moves the answer in.
            ?: code.takeIf { code[i].opcode == Opcode.MOVE_RESULT_OBJECT }?.tableLookupAt(i - 1, tables)
    } ?: return null
    val flag = source(args[5])?.let { i ->
        (code[i] as? NarrowLiteralInstruction)?.takeIf { code[i].opcode == Opcode.CONST_4 }?.narrowLiteral
    }?.takeIf { it == 0 || it == 1 } ?: return null

    val replyRef = code[replyAt].scheduledRef() as MethodReference
    val reply = replyRef.toString()
    val replier = replyRef.parameterTypes[2].toString()
    val replyMethod = method(reply) ?: return null
    // The built stub keeps the reply's result with move-result-object, so it must return an object.
    if (!replyRef.returnType.startsWith("L")) return null
    // The reply reads the chat from the intent's thread key text, which is the extra the extension's intent carries.
    // 590's reader is an instance method of the object that sends.
    val readers = replyMethod.scheduledCode().mapNotNull { insn ->
        (insn.scheduledRef() as? MethodReference)?.takeIf {
            insn.opcode in SCHEDULED_READER_CALLS && it.parameterTypes.map(CharSequence::toString) == listOf(SCHEDULED_INTENT) &&
                it.returnType == THREAD_KEY_TYPE
        }?.toString()
    }.distinct()
    val reader = readers.singleOrNull()?.let(::method) ?: return null
    if (reader.scheduledCode().none { insn -> insn.opcode in SCHEDULED_STRINGS && (insn.scheduledRef() as? StringReference)?.string == SCHEDULED_THREAD_EXTRA })
        return null

    val made = "$replier-><init>($SCHEDULED_CONTEXT)V"
    if (!reachable(sessionCall.toString(), true) || !reachable(reply, true) || !reachable(made, false)) return null
    return ScheduledSendRecipe(sessionCall.toString(), replier, reply, triggerName, flag)
}

/** One of the extension's scheduled send stubs as shipped: static, not private, and returning null or false. */
internal fun MutableMethod.validateScheduledSendStub(id: String) {
    val code = scheduledCode()
    val returns = if (id == SCHEDULED_SENDS) Opcode.RETURN else Opcode.RETURN_OBJECT
    if (hookId() != id || !AccessFlags.STATIC.isSet(accessFlags) || AccessFlags.PRIVATE.isSet(accessFlags) ||
        code.map { it.opcode } != listOf(Opcode.CONST_4, returns) || (code[0] as? NarrowLiteralInstruction)?.narrowLiteral != 0 ||
        implementation!!.tryBlocks.isNotEmpty())
        throw PatchException("Messenger controls: the scheduled send's extension stub changed")
}

private fun MutableMethod.scheduledCopy(registers: Int) = MutableMethod(ImmutableMethod(definingClass, name, parameters, returnType, accessFlags,
    annotations, hiddenApiRestrictions, ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList())))

/**
 * The scheduledSendText(context, intent, text) stub's replacement: the notification reply service's own reply, given the
 * extension's intent, the account, a new helper made from the context, the text, the service's trigger name and its flag.
 * Returns Messenger's send future, or null when there's no account.
 */
internal fun scheduledSendBuilder(stub: MutableMethod, recipe: ScheduledSendRecipe): MutableMethod {
    stub.validateScheduledSendStub(SCHEDULED_SEND_TEXT)
    // Six locals for the reply's range call, then the three parameters.
    val built = stub.scheduledCopy(9)
    built.addInstructionsWithLabels(0, """
        move-object v0, p1
        invoke-static {}, ${recipe.session}
        move-result-object v1
        if-eqz v1, :none
        new-instance v2, ${recipe.replier}
        move-object v3, p0
        invoke-direct {v2, v3}, ${recipe.replier}-><init>($SCHEDULED_CONTEXT)V
        move-object v3, p2
        const-string v4, "${recipe.triggerName}"
        const/4 v5, 0x${recipe.flag}
        invoke-static/range {v0 .. v5}, ${recipe.reply}
        move-result-object v0
        return-object v0
        :none
        const/4 v0, 0x0
        return-object v0
    """.trimIndent())
    return built
}

/** The scheduledSends() stub's replacement, which tells the settings this build can send a scheduled message. */
internal fun scheduledSendsFlag(stub: MutableMethod): MutableMethod {
    stub.validateScheduledSendStub(SCHEDULED_SENDS)
    val built = stub.scheduledCopy(1)
    built.addInstructionsWithLabels(0, """
        const/4 v0, 0x1
        return v0
    """.trimIndent())
    return built
}

/**
 * Declares the receiver the alarm for the next scheduled message wakes. It isn't exported: only Android's alarm, boot
 * and update broadcasts reach it.
 */
internal fun Document.addScheduledSends() {
    val application = getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Messenger controls: expected one application")
    val receiver = createElement("receiver")
    receiver.setAttribute("android:name", SCHEDULED_RECEIVER)
    receiver.setAttribute("android:exported", "false")
    val filter = createElement("intent-filter")
    for (action in listOf("android.intent.action.BOOT_COMPLETED", "android.intent.action.MY_PACKAGE_REPLACED")) {
        filter.appendChild(createElement("action").also { it.setAttribute("android:name", action) })
    }
    receiver.appendChild(filter)
    application.appendChild(receiver)
}
