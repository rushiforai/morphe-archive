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
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Forward several messages (#398). Both of the chat's forward handlers (holding a message and tapping Forward lands in
 * one of them) end in one static opener (LX/R6r;->A00 on 591's 348119580) that takes the screen, the account, the
 * chat, the chat's forward adapter and the ForwardMessageEvent, and launches Messenger's own forward screen for the
 * event's message. A hook at the opener's start asks the extension first: with the switch on, the extension lists the
 * messages the chat has loaded, the held one ticked, and opens the forward screen once for each one picked, through
 * stubs the patch fills in here. The person still taps Send in each screen, so nothing goes out on its own.
 *
 *     invoke-static/range {p0 .. p4}, ForwardSeveral.forward(Object x5)I   <- added
 *     move-result v0                                                       <- added
 *     if-eqz v0, :stock                                                    <- added
 *     return-void                                                          <- added
 *     :stock
 *     (the opener's own first instruction)
 *
 * The stubs: open(...) calls the opener itself (the extension tells its own call apart), event(held, message) makes the
 * event the held one would be for another message, message(event) reads the event's message, messageId(message) its
 * id, isMessage(value) whether something is one of the chat's messages, and sentAt(message) when it was sent, from the
 * field the messages' base class names "timeSent" in its toString.
 */
internal const val FORWARD_SEVERAL = "forward_several"
internal const val FORWARD_SEVERAL_HOST = "Lapp/hushmessenger/extension/ForwardSeveral;"
private const val FORWARD_OBJECTS = "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;"
internal const val FORWARD_SEVERAL_HOOK = "$FORWARD_SEVERAL_HOST->forward($FORWARD_OBJECTS)I"
internal const val FORWARD_SEVERAL_OPEN = "$FORWARD_SEVERAL_HOST->open($FORWARD_OBJECTS)V"
internal const val FORWARD_SEVERAL_EVENT = "$FORWARD_SEVERAL_HOST->event(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
internal const val FORWARD_SEVERAL_MESSAGE = "$FORWARD_SEVERAL_HOST->message(Ljava/lang/Object;)Ljava/lang/Object;"
internal const val FORWARD_SEVERAL_ID = "$FORWARD_SEVERAL_HOST->messageId(Ljava/lang/Object;)Ljava/lang/String;"
internal const val FORWARD_SEVERAL_IS_MESSAGE = "$FORWARD_SEVERAL_HOST->isMessage(Ljava/lang/Object;)Z"
internal const val FORWARD_SEVERAL_SENT_AT = "$FORWARD_SEVERAL_HOST->sentAt(Ljava/lang/Object;)J"
/** The extension stubs the patch fills in with this build's code. */
internal val FORWARD_SEVERAL_STUBS = listOf(FORWARD_SEVERAL_OPEN, FORWARD_SEVERAL_EVENT, FORWARD_SEVERAL_MESSAGE, FORWARD_SEVERAL_ID,
    FORWARD_SEVERAL_IS_MESSAGE, FORWARD_SEVERAL_SENT_AT)

internal const val FORWARD_EVENT = "Lcom/facebook/xapp/messaging/feature/forwardmessage/event/ForwardMessageEvent;"
internal const val FORWARD_TRIGGER = "Lcom/facebook/messaging/send/trigger/NavigationTrigger;"
/** What the opener takes before the chat's forward adapter and the event. */
internal val FORWARD_OPENER_TAKES = listOf("Landroid/content/Context;", "Lcom/facebook/auth/usersession/FbUserSession;",
    "Lcom/facebook/messaging/model/threadkey/ThreadKey;")
/** The messages' base class writes this before its sent time in toString, and nothing else in the app does. */
internal const val FORWARD_TIME_SENT = ", timeSent="
private const val FORWARD_STRING = "Ljava/lang/String;"

/** The pieces this build's forward is made of. References are smali, ready to use. */
internal class ForwardSeveralRecipe(
    val opener: Method,
    val trigger: String,
    val message: String,
    val factory: String,
    val messageType: String,
    val messageId: String,
    val base: String,
    val timeSent: String,
)

internal var forwardSeveralRecipe: ForwardSeveralRecipe? = null

private fun Method.forwardParams() = parameterTypes.map { it.toString() }
private fun Method.forwardCode(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()
private fun Method.forwardRef() = "$definingClass->$name(${forwardParams().joinToString("")})$returnType"

/**
 * The opener's shape: static, (Context, FbUserSession, ThreadKey, adapter, ForwardMessageEvent)V, with a local of its own
 * for the extension's answer and parameters a range call can name.
 */
internal fun Method.isForwardOpener(): Boolean {
    val takes = forwardParams()
    val registers = implementation?.registerCount ?: return false
    return AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" && takes.size == 5 && takes.take(3) == FORWARD_OPENER_TAKES &&
        takes[3].startsWith("L") && takes[4] == FORWARD_EVENT && registers > takes.size
}

internal val forwardOpeners = methodCheck { _, method -> method.isForwardOpener() }

/** The field a toString writes after ", timeSent=": the long the next append(J) takes, read off the class itself. */
private fun ClassDef.timeSentField(): String? {
    val code = methods.singleOrNull { it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == FORWARD_STRING }?.forwardCode() ?: return null
    val label = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == FORWARD_TIME_SENT }
    if (label < 0) return null
    val append = (label + 1 until code.size).firstOrNull { i ->
        val call = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
        call?.name == "append" && call.parameterTypes.map { it.toString() } == listOf("J")
    } ?: return null
    val time = (code[append] as FiveRegisterInstruction).registerD
    val read = (append - 1 downTo 0).map { code[it] }.firstOrNull { it.opcode == Opcode.IGET_WIDE && (it as TwoRegisterInstruction).registerA == time }
    val field = (read as? ReferenceInstruction)?.reference as? FieldReference ?: return null
    return if (field.definingClass == type && field.type == "J") "${field.definingClass}->${field.name}:J" else null
}

/** This build's forward, when the opener, the event, its message interface and the messages' sent time each come once. */
internal fun resolveForwardSeveral(classes: Iterable<ClassDef>): ForwardSeveralRecipe? {
    val byType = classes.classesByType()
    val event = byType[FORWARD_EVENT] ?: return null
    val fields = event.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    val trigger = fields.singleOrNull { it.type == FORWARD_TRIGGER } ?: return null
    val message = fields.singleOrNull { it.type != FORWARD_TRIGGER } ?: return null
    if (fields.size != 2) return null
    val messageType = byType[message.type]?.takeIf { AccessFlags.INTERFACE.isSet(it.accessFlags) } ?: return null
    messageType.methods.singleOrNull { it.name == "getId" && it.parameterTypes.isEmpty() && it.returnType == FORWARD_STRING } ?: return null
    val factory = event.methods.singleOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == FORWARD_EVENT && it.forwardParams() == listOf(FORWARD_TRIGGER, message.type)
    } ?: return null
    val opener = forwardOpeners.methods(classes).singleOrNull() ?: return null
    val sent = classes.filter { message.type in it.interfaces.map { type -> type.toString() } }
        .mapNotNull { cls -> cls.timeSentField()?.let { cls.type to it } }.singleOrNull() ?: return null
    return ForwardSeveralRecipe(opener, "$FORWARD_EVENT->${trigger.name}:$FORWARD_TRIGGER", "$FORWARD_EVENT->${message.name}:${message.type}",
        factory.forwardRef(), message.type, "${message.type}->getId()$FORWARD_STRING", sent.first, sent.second)
}

internal fun findForwardSeveral(classes: Iterable<ClassDef>): List<Method> {
    forwardSeveralRecipe = resolveForwardSeveral(classes)
    return listOfNotNull(forwardSeveralRecipe?.opener)
}

private fun Method.hasForwardSeveralHook() = forwardCode().any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == FORWARD_SEVERAL_HOOK }

internal fun MutableMethod.validateForwardSeveral() {
    if (hasForwardSeveralHook()) return
    if (!isForwardOpener() || 0 in jumpTargets()) throw PatchException("Messenger controls: ${hookId()} isn't the forward screen's opener")
}

/** The extension answers first: non-zero means it took the forward over, zero lets the opener go on as it would have. */
internal fun MutableMethod.injectForwardSeveral() {
    validateForwardSeveral()
    if (hasForwardSeveralHook()) return
    addInstructionsWithLabels(0, """
        invoke-static/range {p0 .. p4}, $FORWARD_SEVERAL_HOOK
        move-result v0
        if-eqz v0, :stock_forward
        return-void
    """.trimIndent(), ExternalLabel("stock_forward", getInstruction(0)))
}

/** The extension's stubs as shipped: static, not private, returning at once with nothing, null, false or zero. */
internal fun MutableMethod.validateForwardSeveralStub(id: String) {
    val code = forwardCode()
    val opcodes = code.map { it.opcode }
    val asShipped = when (id) {
        FORWARD_SEVERAL_OPEN -> opcodes == listOf(Opcode.RETURN_VOID)
        FORWARD_SEVERAL_EVENT, FORWARD_SEVERAL_MESSAGE, FORWARD_SEVERAL_ID ->
            opcodes == listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT) && (code[0] as NarrowLiteralInstruction).narrowLiteral == 0
        FORWARD_SEVERAL_IS_MESSAGE -> opcodes == listOf(Opcode.CONST_4, Opcode.RETURN) && (code[0] as NarrowLiteralInstruction).narrowLiteral == 0
        FORWARD_SEVERAL_SENT_AT -> opcodes == listOf(Opcode.CONST_WIDE_16, Opcode.RETURN_WIDE) && (code[0] as WideLiteralInstruction).wideLiteral == 0L
        else -> false
    }
    if (hookId() != id || !asShipped || !AccessFlags.STATIC.isSet(accessFlags) || AccessFlags.PRIVATE.isSet(accessFlags) ||
        implementation!!.tryBlocks.isNotEmpty())
        throw PatchException("Messenger controls: the Forward several messages extension stub changed")
}

/** The stubs' replacements, from this build's opener, event and messages. */
internal fun forwardSeveralBuilders(recipe: ForwardSeveralRecipe, stub: (String) -> MutableMethod?): List<Pair<MutableMethod, MutableMethod>> {
    fun shipped(id: String) = (stub(id) ?: throw PatchException("Messenger controls: the Forward several messages extension stub is missing"))
        .also { it.validateForwardSeveralStub(id) }
    val takes = recipe.opener.forwardParams()
    val open = shipped(FORWARD_SEVERAL_OPEN)
    // No locals: the five parameters are v0 to v4.
    val opened = open.emptyCopy(5)
    opened.addInstructions(0, """
        check-cast p0, ${takes[0]}
        check-cast p1, ${takes[1]}
        check-cast p2, ${takes[2]}
        check-cast p3, ${takes[3]}
        check-cast p4, ${takes[4]}
        invoke-static/range {p0 .. p4}, ${recipe.opener.forwardRef()}
        return-void
    """.trimIndent())
    val event = shipped(FORWARD_SEVERAL_EVENT)
    val made = event.emptyCopy(3)
    made.addInstructions(0, """
        check-cast p0, $FORWARD_EVENT
        iget-object v0, p0, ${recipe.trigger}
        check-cast p1, ${recipe.messageType}
        invoke-static {v0, p1}, ${recipe.factory}
        move-result-object v0
        return-object v0
    """.trimIndent())
    val message = shipped(FORWARD_SEVERAL_MESSAGE)
    val read = message.emptyCopy(2)
    read.addInstructions(0, """
        check-cast p0, $FORWARD_EVENT
        iget-object v0, p0, ${recipe.message}
        return-object v0
    """.trimIndent())
    val id = shipped(FORWARD_SEVERAL_ID)
    val named = id.emptyCopy(2)
    named.addInstructions(0, """
        check-cast p0, ${recipe.messageType}
        invoke-interface {p0}, ${recipe.messageId}
        move-result-object v0
        return-object v0
    """.trimIndent())
    val isMessage = shipped(FORWARD_SEVERAL_IS_MESSAGE)
    val kind = isMessage.emptyCopy(2)
    kind.addInstructions(0, """
        instance-of v0, p0, ${recipe.messageType}
        return v0
    """.trimIndent())
    val sentAt = shipped(FORWARD_SEVERAL_SENT_AT)
    // A message that isn't one of the base class's has no sent time, and answers zero.
    val sent = sentAt.emptyCopy(3)
    sent.addInstructionsWithLabels(0, """
        instance-of v0, p0, ${recipe.base}
        if-eqz v0, :no_time
        check-cast p0, ${recipe.base}
        iget-wide v0, p0, ${recipe.timeSent}
        return-wide v0
        :no_time
        const-wide/16 v0, 0x0
        return-wide v0
    """.trimIndent())
    return listOf(open to opened, event to made, message to read, id to named, isMessage to kind, sentAt to sent)
}
