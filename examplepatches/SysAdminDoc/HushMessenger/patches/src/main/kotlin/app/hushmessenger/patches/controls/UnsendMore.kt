package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Unsend several messages (#207). Messenger unsends one message at a time, from the confirm dialog you get with Unsend.
 * That dialog has room for a third button its own params leave empty, so the patch gives it a label from the extension,
 * and the dialog's handler for that button asks the extension first. The extension lists your own messages from the
 * ones the open chat has loaded, encrypted chats included, and unsends the ones you pick one after another through
 * Messenger's own unsend, the same call the dialog's Unsend button makes. Each unsend's success and failure callbacks
 * tell the extension when it can send the next one. Which messages it lists follows Messenger's own can-unsend check,
 * through a stub that makes that check's message reads.
 */
internal const val UNSEND_MORE = "unsend_more"
internal const val UNSEND_MORE_HOST = "Lapp/hushmessenger/extension/UnsendMore;"
internal const val UNSEND_MORE_LABEL = "$UNSEND_MORE_HOST->label(Ljava/lang/Object;)Ljava/lang/String;"
internal const val UNSEND_MORE_PICKED = "$UNSEND_MORE_HOST->picked(Ljava/lang/Object;)Z"
internal const val UNSEND_MORE_FINISHED = "$UNSEND_MORE_HOST->finished(Ljava/lang/Object;I)V"
internal const val UNSEND_MORE_SEND = "$UNSEND_MORE_HOST->unsend(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val UNSEND_MORE_ID = "$UNSEND_MORE_HOST->messageId(Ljava/lang/Object;)Ljava/lang/String;"
internal const val UNSEND_MORE_TEXT = "$UNSEND_MORE_HOST->text(Ljava/lang/Object;)Ljava/lang/String;"
internal const val UNSEND_MORE_SENDER = "$UNSEND_MORE_HOST->sender(Ljava/lang/Object;)Ljava/lang/String;"
/** The extension stubs the patch fills in with this build's code. */
internal val UNSEND_MORE_STUBS = listOf(UNSEND_MORE_SEND, UNSEND_MORE_ID, UNSEND_MORE_TEXT, UNSEND_MORE_SENDER)

internal const val UNSEND_DIALOG = "Lcom/facebook/messaging/deletemessage/ui/UnsendMessageDialogFragment;"
internal const val CONFIRM_DIALOG = "Lcom/facebook/messaging/dialog/ConfirmActionDialogFragment;"
internal const val CONFIRM_PARAMS = "Lcom/facebook/messaging/dialog/ConfirmActionParams;"
/** The unsend callback's failure method logs this, and nothing else does. */
internal const val UNSEND_FAILURE = "UnsendMessageUIController::unsendMessage::onFailure"
internal const val UNSEND_CUTOVER = "isCutoverThread"
internal const val UNSEND_MESSAGE = "Lcom/facebook/messaging/model/messages/Message;"
/** Messenger's can-unsend check compares a message's unsend state with this, and its id's start with the other. */
internal const val UNSEND_ALLOWED = "can_unsend"
internal const val UNSEND_SERVER_ID = "mid."

private const val UNSEND_STRING = "Ljava/lang/String;"
private const val UNSEND_OBJECT = "Ljava/lang/Object;"
/** The most a sender id helper holds: a null check, the two reads, the return and its null return. */
private const val UNSEND_ID_HELPER_SIZE = 6
private const val UNSEND_CONTEXT = "Landroid/content/Context;"
private const val UNSEND_BUNDLE = "Landroid/os/Bundle;"
private const val UNSEND_FRAGMENT = "Landroidx/fragment/app/Fragment;"
private const val UNSEND_GET_BOOLEAN = "Landroid/os/BaseBundle;->getBoolean(Ljava/lang/String;Z)Z"
private const val UNSEND_LISTENER = "Landroid/content/DialogInterface\$OnClickListener;"
private const val UNSEND_TEXT = "Ljava/lang/CharSequence;"
/** The params' constructor: two button kinds, five strings, and the flag. The middle button's label is the fifth. */
private val CONFIRM_PARAMS_TAKES = listOf("?", "?", UNSEND_STRING, UNSEND_STRING, UNSEND_STRING, UNSEND_STRING, UNSEND_STRING, "Z")
private const val CONFIRM_MIDDLE_LABEL = 5

/** The pieces this build's unsend is made of. References are smali, ready to use. */
internal class UnsendMoreRecipe(
    /** The dialog's onCreate, the middle button's handler, and the unsend callback's success and failure methods. */
    val sites: List<Method>,
    val holder: String,
    val controller: String,
    val session: String,
    val flag: String,
    val arguments: String,
    val unsend: String,
    val messageId: String,
    /** The message's text, as the message log reads it: its SecretString field, then that one's String. */
    val textBody: String,
    val textSecret: String,
    /** What the can-unsend check reads off the message, in the order it reads them. */
    val sender: UnsendSenderRead,
)

/**
 * Messenger's can-unsend check, as far as it reads the message: a static (Message)Z that refuses it, the String that
 * must be null or [UNSEND_ALLOWED], the id that must start with [UNSEND_SERVER_ID], and the sender, which is the first
 * ParticipantInfo when it's set and the second otherwise, down to its user's id.
 */
internal class UnsendSenderRead(
    val refused: String,
    val allowed: String,
    val serverId: String,
    val preferred: String,
    val fallback: String,
    val userKey: String,
    val userId: String,
)

internal var unsendMoreRecipe: UnsendMoreRecipe? = null

internal val unsendFailures = MethodCheck(loadsString(UNSEND_FAILURE))
internal val unsendChecks = MethodCheck(loadsString(UNSEND_ALLOWED))

private fun Instruction.unsendRef() = (this as? ReferenceInstruction)?.reference
private fun Instruction.unsendField() = unsendRef() as? FieldReference
private fun Instruction.unsendCall() = unsendRef() as? MethodReference
private fun Instruction.unsendType() = (unsendRef() as? TypeReference)?.type
private fun Instruction.unsendString() = (unsendRef() as? StringReference)?.string
private fun Method.unsendCode() = implementation?.instructions?.toList().orEmpty()
private fun Method.unsendParams() = parameterTypes.map { it.toString() }
private fun MethodReference.unsendParams() = parameterTypes.map { it.toString() }
private fun Instruction.unsendArgs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}
private fun Instruction.unsendWrites(register: Int): Boolean {
    val written = (this as? OneRegisterInstruction)?.registerA ?: return false
    return opcode.setsRegister() && (written == register || (opcode.setsWideRegister() && written + 1 == register))
}
private fun List<Instruction>.unsendWriter(at: Int, register: Int): Int? = (at - 1 downTo 0).firstOrNull { this[it].unsendWrites(register) }
private fun Instruction.unsendLiteral(): Int? =
    if (opcode == Opcode.CONST_4 || opcode == Opcode.CONST_16 || opcode == Opcode.CONST) (this as NarrowLiteralInstruction).narrowLiteral else null
private fun Method.unsendLocals(): Int {
    val words = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2L else 1L }.toInt() + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return (implementation?.registerCount ?: 0) - words
}
private fun Method.isInstance() = !AccessFlags.STATIC.isSet(accessFlags) && !AccessFlags.ABSTRACT.isSet(accessFlags) && implementation != null

/** What the dialog's onCreate hands the params: the call's index and the register that carries the middle button's label. */
private class UnsendLabelSite(val at: Int, val label: Int)

/**
 * The dialog's onCreate makes its params in one range call, with the middle label in the call's sixth register. The call
 * isn't a jump target, so the label read put in front of it always runs, and the label fits an eight-bit move-result.
 */
private fun Method.unsendLabelSite(): UnsendLabelSite? {
    if (definingClass != UNSEND_DIALOG || name != "onCreate" || unsendParams() != listOf(UNSEND_BUNDLE) || returnType != "V" || !isInstance()) return null
    val code = unsendCode()
    val calls = code.indices.filter { code[it].unsendCall()?.let { c -> c.definingClass == CONFIRM_PARAMS && c.name == "<init>" } == true }
    val at = calls.singleOrNull() ?: return null
    val call = code[at]
    val takes = call.unsendCall()!!.unsendParams()
    if (call.opcode != Opcode.INVOKE_DIRECT_RANGE || takes.size != CONFIRM_PARAMS_TAKES.size ||
        takes.zip(CONFIRM_PARAMS_TAKES).any { (type, wanted) -> wanted != "?" && type != wanted }) return null
    val label = call.unsendArgs()[CONFIRM_MIDDLE_LABEL]
    if (label > 255 || at in jumpTargets()) return null
    return UnsendLabelSite(at, label)
}

/**
 * The middle button's handler: an instance ()V of the confirm dialog that does nothing, as 591's arm64 builds leave it
 * for its subclasses to fill in. The armeabi-v7a builds fold those subclasses' own handlers into it instead, so it asks
 * which dialog it is first and has a local for the extension's answer.
 */
private fun Method.isUnsendPick() = definingClass == CONFIRM_DIALOG && name != "<init>" && returnType == "V" && parameterTypes.isEmpty() &&
    isInstance() && (isEmptyUnsendPick() || isMergedUnsendPick())

private fun Method.isEmptyUnsendPick() = unsendCode().singleOrNull()?.opcode == Opcode.RETURN_VOID

private fun Method.isMergedUnsendPick() = unsendCode().firstOrNull()?.let {
    it.opcode == Opcode.INSTANCE_OF && (it as TwoRegisterInstruction).registerB == parameterRegister(0)
} == true && unsendLocals() >= 1 && unsendCode().none { it.unsendType() == UNSEND_DIALOG }

/** The unsend callback's success method, with two locals for the callback and the answer. */
private fun Method.isUnsendSuccess() = name == "onSuccess" && returnType == "V" && parameterTypes.isEmpty() && isInstance() && unsendLocals() >= 2

/** The unsend callback's failure method, which logs the controller's failure, with two locals as well. */
private fun Method.isUnsendFailure() = returnType == "V" && unsendParams() == listOf(UNSEND_STRING, "Z") && isInstance() && unsendLocals() >= 2 &&
    unsendCode().any { it.unsendString() == UNSEND_FAILURE }

/**
 * Messenger's can-unsend check: static, (account, its own helper, message, thread)Z, loading [UNSEND_ALLOWED] and
 * [UNSEND_SERVER_ID]. What it reads off the message, or null when those reads don't come in the expected shape.
 */
private fun Method.unsendSenderRead(byType: Map<String, ClassDef>): UnsendSenderRead? {
    if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != "Z" || implementation == null) return null
    val takes = unsendParams()
    if (takes.size != 4 || takes[0] != FB_USER_SESSION || takes[2] != UNSEND_MESSAGE || takes[3] != THREAD_SUMMARY) return null
    val code = unsendCode()
    val message = parameterRegister(2)
    fun Instruction.readsMessage(type: String) = opcode == Opcode.IGET_OBJECT && (this as TwoRegisterInstruction).registerB == message &&
        unsendField()?.let { it.definingClass == UNSEND_MESSAGE && it.type == type } == true
    // The message's String read last before a constant: the one compared with it, or checked for starting with it.
    fun readBefore(constant: String): FieldReference? {
        val at = code.indices.singleOrNull { code[it].unsendString() == constant } ?: return null
        return (at - 1 downTo 0).firstOrNull { code[it].readsMessage(UNSEND_STRING) }?.let { code[it].unsendField() }
    }
    val refused = code.filter { it.opcode == Opcode.INVOKE_STATIC && it.unsendArgs() == listOf(message) }
        .mapNotNull { it.unsendCall() }.filter { it.returnType == "Z" && it.unsendParams() == listOf(UNSEND_MESSAGE) }
        .map { it.toString() }.distinct().singleOrNull() ?: return null
    val allowed = readBefore(UNSEND_ALLOWED) ?: return null
    val serverId = readBefore(UNSEND_SERVER_ID) ?: return null
    if (allowed == serverId) return null
    // The sender: the first ParticipantInfo, and the second one when that's null.
    val senders = code.indices.filter { code[it].readsMessage(PARTICIPANT_INFO) }
    if (senders.size != 2) return null
    val first = code[senders[0]]
    val skip = code.getOrNull(senders[0] + 1)
    if (skip?.opcode != Opcode.IF_NEZ || (skip as OneRegisterInstruction).registerA != (first as OneRegisterInstruction).registerA) return null
    val preferred = first.unsendField()!!
    val fallback = code[senders[1]].unsendField()!!
    if (preferred == fallback) return null
    val ownReads = code.filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.unsendField() }
    val reads = if (ownReads.any { it.definingClass == PARTICIPANT_INFO && it.type == USER_KEY }) ownReads else {
        // 497's builds read the sender's id in a static (ParticipantInfo)String helper called on the sender.
        val sender = (first as OneRegisterInstruction).registerA
        val helperId = code.filter { it.opcode == Opcode.INVOKE_STATIC && it.unsendArgs() == listOf(sender) }.mapNotNull { it.unsendCall() }
            .filter { it.returnType == UNSEND_STRING && it.unsendParams() == listOf(PARTICIPANT_INFO) }.map { it.toString() }.distinct().singleOrNull()
            ?: return null
        val helper = byType[helperId.substringBefore("->")]?.methods?.singleOrNull { it.hookId() == helperId } ?: return null
        val helperCode = helper.unsendCode()
        if (!AccessFlags.STATIC.isSet(helper.accessFlags) || helperCode.isEmpty() || helperCode.size > UNSEND_ID_HELPER_SIZE) return null
        ownReads + helperCode.filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.unsendField() }
    }
    val userKey = reads.filter { it.definingClass == PARTICIPANT_INFO && it.type == USER_KEY }.distinct().singleOrNull() ?: return null
    val userId = reads.filter { it.definingClass == USER_KEY && it.type == UNSEND_STRING }.distinct().singleOrNull() ?: return null
    return UnsendSenderRead(refused, allowed.toString(), serverId.toString(), preferred.toString(), fallback.toString(),
        userKey.toString(), userId.toString())
}

/**
 * This build's recipe, or null when any piece doesn't read as expected. The middle button is traced from the params'
 * fifth string, through the dialog builder's button call and its listener's case, to the confirm dialog method that case
 * calls. The unsend dialog mustn't have its own copy of that method, so the hook only runs for its middle button. The
 * unsend comes from the dialog's confirm method, the text from the message log's [log], and which messages can go from
 * Messenger's can-unsend check. Every field, class and method the stubs name must be public.
 */
internal fun resolveUnsendMore(classes: Iterable<ClassDef>, log: MessageLogContract? = resolveMessageLogContract(classes)): UnsendMoreRecipe? {
    val byType = classes.classesByType()
    val dialog = byType[UNSEND_DIALOG]?.takeIf { it.superclass == CONFIRM_DIALOG } ?: return null
    val confirm = byType[CONFIRM_DIALOG] ?: return null
    val params = byType[CONFIRM_PARAMS] ?: return null

    // The params' constructor keeps its fifth string in the middle label's field.
    val made = params.methods.filter { it.name == "<init>" && it.parameterTypes.size == CONFIRM_PARAMS_TAKES.size }.singleOrNull() ?: return null
    if (made.unsendParams().zip(CONFIRM_PARAMS_TAKES).any { (type, wanted) -> wanted != "?" && type != wanted }) return null
    val labelRegister = made.parameterRegister(CONFIRM_MIDDLE_LABEL)
    val labelField = made.unsendCode().filter {
        it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == labelRegister && it.unsendField()?.definingClass == CONFIRM_PARAMS
    }.singleOrNull()?.unsendField() ?: return null

    // The dialog builder hands that label to a button call with a listener made for one case.
    val builder = confirm.methods.filter { it.returnType == "Landroid/app/Dialog;" && it.unsendParams() == listOf(UNSEND_BUNDLE) && it.isInstance() }
        .singleOrNull() ?: return null
    val code = builder.unsendCode()
    val read = code.indices.singleOrNull { code[it].opcode == Opcode.IGET_OBJECT && code[it].unsendField() == labelField } ?: return null
    val shownLabel = (code[read] as OneRegisterInstruction).registerA
    val button = code.indices.singleOrNull { i ->
        i > read && code[i].unsendCall()?.let { it.returnType == "V" && it.unsendParams() == listOf(UNSEND_LISTENER, UNSEND_TEXT) } == true &&
            code[i].unsendArgs().getOrNull(2) == shownLabel && code.unsendWriter(i, shownLabel) == read
    } ?: return null
    val (listenerType, case) = code.unsendListenerCase(button, code[button].unsendArgs()[1], byType) ?: return null
    val handlerName = byType[listenerType]?.methods?.singleOrNull { it.name == "onClick" && it.unsendParams() == listOf("Landroid/content/DialogInterface;", "I") }
        ?.unsendCaseCall(case) ?: return null
    val pick = confirm.methods.singleOrNull { it.name == handlerName && it.parameterTypes.isEmpty() && it.returnType == "V" } ?: return null
    if (!pick.isUnsendPick() || dialog.methods.any { it.name == handlerName && it.parameterTypes.isEmpty() }) return null

    val label = dialog.methods.singleOrNull { it.unsendLabelSite() != null } ?: return null

    // The dialog's confirm: Messenger's unsend with the context, account, message and two flags it reads off the dialog.
    val confirms = dialog.methods.mapNotNull { method ->
        val body = method.unsendCode()
        body.indices.singleOrNull { body[it].isUnsendCall() }?.let { method to it }
    }
    val (confirmMethod, unsendAt) = confirms.singleOrNull() ?: return null
    val confirmCode = confirmMethod.unsendCode()
    val unsend = confirmCode[unsendAt].unsendCall()!!
    val unsendArgs = confirmCode[unsendAt].unsendArgs()
    val controller = unsend.definingClass
    val controllerRead = confirmCode.unsendWriter(unsendAt, unsendArgs[0])?.let(confirmCode::get) ?: return null
    val controllerField = controllerRead.takeIf { it.opcode == Opcode.IGET_OBJECT }?.unsendField()?.takeIf { it.type == controller } ?: return null
    val holderField = confirmCode.mapNotNull { it.takeIf { i -> i.opcode == Opcode.IGET_OBJECT }?.unsendField() }
        .filter { it.definingClass == UNSEND_DIALOG && it.type == controllerField.definingClass }.distinct().singleOrNull() ?: return null
    val sessionField = confirmCode.mapNotNull { it.takeIf { i -> i.opcode == Opcode.IGET_OBJECT }?.unsendField() }
        .filter { it.definingClass == UNSEND_DIALOG && it.type == FB_USER_SESSION }.distinct().singleOrNull() ?: return null
    val flagField = confirmCode.unsendWriter(unsendAt, unsendArgs[5])?.let(confirmCode::get)
        ?.takeIf { it.opcode == Opcode.IGET_BOOLEAN }?.unsendField()?.takeIf { it.definingClass == UNSEND_DIALOG } ?: return null
    val argumentsField = confirmCode.mapNotNull { it.takeIf { i -> i.opcode == Opcode.IGET_OBJECT }?.unsendField() }
        .filter { it.type == UNSEND_BUNDLE }.distinct().singleOrNull()?.takeIf { it.definingClass == UNSEND_FRAGMENT } ?: return null
    // 590 looks the key up in a string table, so the literal or the lookup counts.
    if (confirmCode.indexOfAnchor(UNSEND_CUTOVER) < 0 || confirmCode.none { it.unsendCall()?.toString() == UNSEND_GET_BOOLEAN }) return null

    // The unsend reads the message's id first, off the message it's handed.
    val unsendMethod = byType[controller]?.methods?.singleOrNull { it.hookId() == unsend.toString() } ?: return null
    val messageRegister = unsendMethod.parameterRegister(3)
    val idField = unsendMethod.unsendCode().firstOrNull {
        it.opcode == Opcode.IGET_OBJECT && (it as TwoRegisterInstruction).registerB == messageRegister && it.unsendField()?.definingClass == UNSEND_MESSAGE
    }?.unsendField()?.takeIf { it.type == UNSEND_STRING } ?: return null

    // The callback the unsend hands its answer to: the class whose failure method logs the controller's failure.
    val failure = unsendFailures.methods(classes).filter { it.isUnsendFailure() }.singleOrNull() ?: return null
    val callback = byType[failure.definingClass] ?: return null
    val success = callback.methods.singleOrNull { it.isUnsendSuccess() } ?: return null
    if (unsendMethod.unsendCode().none { it.opcode == Opcode.NEW_INSTANCE && it.unsendType() == callback.type }) return null

    val text = log ?: return null
    val sender = unsendChecks.methods(classes).filter { it.unsendSenderRead(byType) != null }.singleOrNull()?.unsendSenderRead(byType) ?: return null

    // Everything the stubs name, reachable from the extension.
    fun public(flags: Int) = AccessFlags.PUBLIC.isSet(flags)
    fun openClass(type: String) = byType[type]?.let { public(it.accessFlags) } == true
    fun openField(id: String): Boolean {
        val owner = id.substringBefore("->")
        val name = id.substringAfter("->").substringBefore(":")
        val type = id.substringAfter("->").substringAfter(":")
        return openClass(owner) && byType.getValue(owner).fields
            .any { it.name == name && it.type == type && public(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }
    }
    fun openStatic(id: String) = openClass(id.substringBefore("->")) && byType.getValue(id.substringBefore("->")).methods
        .any { it.hookId() == id && public(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) }
    if (!openClass(UNSEND_DIALOG) || !openClass(UNSEND_MESSAGE) || !openClass(controller) || !public(unsendMethod.accessFlags)) return null
    val fields = listOf(holderField, controllerField, sessionField, flagField, argumentsField, idField).map { it.toString() } +
        listOf(text.bodyField, text.secretField, sender.allowed, sender.serverId, sender.preferred, sender.fallback, sender.userKey, sender.userId)
    if (fields.any { !openField(it) } || !openStatic(sender.refused)) return null

    return UnsendMoreRecipe(listOf(label, pick, success, failure), holderField.toString(), controllerField.toString(), sessionField.toString(),
        flagField.toString(), argumentsField.toString(), unsend.toString(), idField.toString(), text.bodyField, text.secretField, sender)
}

/** Messenger's single unsend: an instance call taking the context, account, message and two flags. */
private fun Instruction.isUnsendCall() = opcode == Opcode.INVOKE_VIRTUAL_RANGE && unsendCall()?.let {
    it.returnType == "V" && it.unsendParams() == listOf(UNSEND_CONTEXT, FB_USER_SESSION, UNSEND_MESSAGE, "Z", "Z")
} == true

/**
 * The listener type and case a button call's [listener] register holds. 503's builds make it in place with new-instance
 * and its (Object, I) constructor. 497's call the listener's own static (Object, I) factory, which does only that.
 */
private fun List<Instruction>.unsendListenerCase(button: Int, listener: Int, byType: Map<String, ClassDef>): Pair<String, Int>? {
    val madeAt = unsendWriter(button, listener) ?: return null
    val made = this[madeAt]
    if (made.opcode == Opcode.NEW_INSTANCE) {
        val type = made.unsendType() ?: return null
        val init = (madeAt + 1 until button).singleOrNull {
            this[it].opcode == Opcode.INVOKE_DIRECT && this[it].unsendCall()?.toString() == "$type-><init>(Ljava/lang/Object;I)V" && this[it].unsendArgs()[0] == listener
        } ?: return null
        val case = unsendWriter(init, this[init].unsendArgs()[2])?.let { this[it].unsendLiteral() } ?: return null
        return type to case
    }
    if (made.opcode != Opcode.MOVE_RESULT_OBJECT || madeAt == 0) return null
    val factoryCall = this[madeAt - 1]
    val call = factoryCall.unsendCall() ?: return null
    if (factoryCall.opcode != Opcode.INVOKE_STATIC || call.definingClass != call.returnType || call.unsendParams() != listOf(UNSEND_OBJECT, "I")) return null
    val factory = byType[call.definingClass]?.methods?.singleOrNull { it.hookId() == call.toString() } ?: return null
    if (!factory.isUnsendListenerFactory()) return null
    val case = unsendWriter(madeAt - 1, factoryCall.unsendArgs()[1])?.let { this[it].unsendLiteral() } ?: return null
    return call.definingClass to case
}

/** A static (Object, I) factory whose whole body makes its own class with both arguments and returns it. */
private fun Method.isUnsendListenerFactory(): Boolean {
    if (!AccessFlags.STATIC.isSet(accessFlags)) return false
    val code = unsendCode()
    if (code.size != 3 || code[0].opcode != Opcode.NEW_INSTANCE || code[0].unsendType() != definingClass) return false
    val made = (code[0] as OneRegisterInstruction).registerA
    val first = parameterRegister(0)
    return code[1].opcode == Opcode.INVOKE_DIRECT && code[1].unsendCall()?.toString() == "$definingClass-><init>(Ljava/lang/Object;I)V" &&
        code[1].unsendArgs() == listOf(made, first, first + 1) &&
        code[2].opcode == Opcode.RETURN_OBJECT && (code[2] as OneRegisterInstruction).registerA == made
}

/**
 * The confirm dialog method a listener's onClick calls for [case]: the switch on the listener's own case field sends it
 * to a block that casts the listener's dialog and calls one of its ()V methods before anything else.
 */
private fun Method.unsendCaseCall(case: Int): String? {
    val code = unsendCode()
    val addresses = IntArray(code.size + 1)
    for (i in code.indices) addresses[i + 1] = addresses[i] + code[i].codeUnits
    val indexAt = code.indices.associateBy { addresses[it] }
    val switch = code.indices.singleOrNull { code[it].opcode == Opcode.PACKED_SWITCH || code[it].opcode == Opcode.SPARSE_SWITCH } ?: return null
    val caseRead = code.unsendWriter(switch, (code[switch] as OneRegisterInstruction).registerA)?.let(code::get) ?: return null
    if (caseRead.opcode != Opcode.IGET || caseRead.unsendField()?.definingClass != definingClass) return null
    val payload = indexAt[addresses[switch] + (code[switch] as OffsetInstruction).codeOffset]?.let(code::get) as? SwitchPayload ?: return null
    val start = payload.switchElements.firstOrNull { it.key == case }?.let { indexAt[addresses[switch] + it.offset] } ?: return null
    for (i in start until minOf(code.size, start + 4)) {
        if (code[i].opcode == Opcode.CHECK_CAST && code[i].unsendType() == CONFIRM_DIALOG) {
            val call = code.getOrNull(i + 1)?.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.unsendCall() ?: return null
            if (call.definingClass != CONFIRM_DIALOG || call.parameterTypes.isNotEmpty() || call.returnType != "V") return null
            return call.name
        }
        if (code[i].opcode.canContinue().not() || code[i] is OffsetInstruction) return null
    }
    return null
}

/** The dialog's onCreate, its middle button's handler, and the unsend callback's success and failure methods. */
internal fun findUnsendMore(classes: Iterable<ClassDef>, log: MessageLogContract? = resolveMessageLogContract(classes)): List<Method> {
    unsendMoreRecipe = resolveUnsendMore(classes, log)
    return unsendMoreRecipe?.sites ?: emptyList()
}

/** Whether an earlier pass already hooked this method. */
private fun Method.hasUnsendMoreHook() = unsendCode().any { it.unsendCall()?.toString().let { call ->
    call == UNSEND_MORE_LABEL || call == UNSEND_MORE_PICKED || call == UNSEND_MORE_FINISHED
} }

internal fun MutableMethod.validateUnsendMore() {
    if (hasUnsendMoreHook()) return
    if (unsendLabelSite() == null && !isUnsendPick() && !isUnsendSuccess() && !isUnsendFailure())
        throw PatchException("Messenger controls: ${hookId()} isn't the unsend dialog, its middle button or the unsend's answer")
}

/**
 * The dialog's params get the extension's label for the middle button (null leaves it off), the middle button tells
 * the extension it was tapped, and the unsend's success and failure each tell it how the unsend went. A second pass changes nothing.
 */
internal fun MutableMethod.injectUnsendMore() {
    validateUnsendMore()
    if (hasUnsendMoreHook()) return
    val label = unsendLabelSite()
    when {
        label != null -> addInstructions(label.at, """
            invoke-static/range {p0 .. p0}, $UNSEND_MORE_LABEL
            move-result-object v${label.label}
        """.trimIndent())
        // The empty handler only returns, so there's nothing to skip and no local to hold the extension's answer.
        isUnsendPick() -> if (isEmptyUnsendPick()) addInstructions(0, "invoke-static/range {p0 .. p0}, $UNSEND_MORE_PICKED")
        else addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p0}, $UNSEND_MORE_PICKED
            move-result v0
            if-eqz v0, :stock_pick
            return-void
        """.trimIndent(), ExternalLabel("stock_pick", getInstruction(0)))
        else -> addInstructions(0, """
            move-object/from16 v0, p0
            const/4 v1, ${if (isUnsendSuccess()) "0x1" else "0x0"}
            invoke-static {v0, v1}, $UNSEND_MORE_FINISHED
        """.trimIndent())
    }
}

/** The extension's stubs as shipped: static and not private, [UNSEND_MORE_SEND] returning at once, the readers returning null. */
internal fun MutableMethod.validateUnsendMoreStub(id: String) {
    val code = unsendCode()
    val asShipped = when (id) {
        UNSEND_MORE_SEND -> code.map { it.opcode } == listOf(Opcode.RETURN_VOID)
        UNSEND_MORE_ID, UNSEND_MORE_TEXT, UNSEND_MORE_SENDER ->
            code.map { it.opcode } == listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT) && (code[0] as NarrowLiteralInstruction).narrowLiteral == 0
        else -> false
    }
    if (hookId() != id || !asShipped || !AccessFlags.STATIC.isSet(accessFlags) || AccessFlags.PRIVATE.isSet(accessFlags) ||
        implementation!!.tryBlocks.isNotEmpty())
        throw PatchException("Messenger controls: the Unsend several messages extension stub changed")
}

/**
 * The stubs' replacements. unsend(dialog, context, message) makes the call the dialog's confirm makes, with the account,
 * controller and flags read off the dialog, and the context and message it's given. messageId(message) reads the id the
 * unsend sends, text(message) the text the message log reads, and sender(message) the sender's user id when the
 * can-unsend check's message reads let it through, or null when they don't.
 */
internal fun unsendMoreBuilders(recipe: UnsendMoreRecipe, stub: (String) -> MutableMethod?): List<Pair<MutableMethod, MutableMethod>> {
    fun shipped(id: String) = (stub(id) ?: throw PatchException("Messenger controls: the Unsend several messages extension stub is missing"))
        .also { it.validateUnsendMoreStub(id) }
    val send = shipped(UNSEND_MORE_SEND)
    val id = shipped(UNSEND_MORE_ID)
    val text = shipped(UNSEND_MORE_TEXT)
    val sender = shipped(UNSEND_MORE_SENDER)
    // Eleven locals and three parameters: p0 is v11, p1 v12 and p2 v13, all within the four-bit forms used here.
    val sent = send.emptyCopy(14)
    sent.addInstructionsWithLabels(0, """
        check-cast p0, $UNSEND_DIALOG
        iget-object v0, p0, ${recipe.holder}
        iget-object v0, v0, ${recipe.controller}
        iget-object v1, p0, ${recipe.session}
        iget-object v2, p0, ${recipe.arguments}
        const/4 v3, 0x0
        if-eqz v2, :read_flag
        const-string v4, "$UNSEND_CUTOVER"
        invoke-virtual {v2, v4, v3}, $UNSEND_GET_BOOLEAN
        move-result v3
        :read_flag
        iget-boolean v4, p0, ${recipe.flag}
        check-cast p1, $UNSEND_CONTEXT
        check-cast p2, $UNSEND_MESSAGE
        move-object v5, v0
        move-object v6, p1
        move-object v7, v1
        move-object v8, p2
        move v9, v3
        move v10, v4
        invoke-virtual/range {v5 .. v10}, ${recipe.unsend}
        return-void
    """.trimIndent())
    val read = id.emptyCopy(2)
    read.addInstructions(0, """
        check-cast p0, $UNSEND_MESSAGE
        iget-object v0, p0, ${recipe.messageId}
        return-object v0
    """.trimIndent())
    // The answer register only ever holds null or the String, so every path into the return agrees on its type.
    val said = text.emptyCopy(3)
    said.addInstructionsWithLabels(0, """
        check-cast p0, $UNSEND_MESSAGE
        iget-object v0, p0, ${recipe.textBody}
        const/4 v1, 0x0
        if-eqz v0, :no_text
        iget-object v1, v0, ${recipe.textSecret}
        :no_text
        return-object v1
    """.trimIndent())
    val check = recipe.sender
    val from = sender.emptyCopy(4)
    from.addInstructionsWithLabels(0, """
        check-cast p0, $UNSEND_MESSAGE
        const/4 v0, 0x0
        invoke-static {p0}, ${check.refused}
        move-result v1
        if-nez v1, :not_mine
        iget-object v1, p0, ${check.allowed}
        if-eqz v1, :read_id
        const-string v2, "$UNSEND_ALLOWED"
        invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v2
        if-eqz v2, :not_mine
        :read_id
        iget-object v1, p0, ${check.serverId}
        if-eqz v1, :not_mine
        const-string v2, "$UNSEND_SERVER_ID"
        invoke-virtual {v1, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result v2
        if-eqz v2, :not_mine
        iget-object v1, p0, ${check.preferred}
        if-nez v1, :read_user
        iget-object v1, p0, ${check.fallback}
        :read_user
        if-eqz v1, :not_mine
        iget-object v1, v1, ${check.userKey}
        if-eqz v1, :not_mine
        iget-object v0, v1, ${check.userId}
        :not_mine
        return-object v0
    """.trimIndent())
    return listOf(send to sent, id to read, text to said, sender to from)
}
