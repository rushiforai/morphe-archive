/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.mymessages

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val FIRST_MESSAGE = "$EXTENSION_PACKAGE/misc/FirstMessage;"
/** FirstMessage.ITEM: the extension's Jump to first message number in a chat's menu at the top. */
internal const val FIRST_MESSAGE_ITEM = -94
private const val FIRST_OBJECT = "Ljava/lang/Object;"
private const val FIRST_DIALOG = "Landroid/app/Dialog;"
private const val FIRST_CONTEXT = "Landroid/content/Context;"
private const val FIRST_LIST = "Ljava/util/ArrayList;"
private const val FIRST_TL_OBJECT = "Lorg/telegram/tgnet/TLObject;"
private const val FIRST_ERROR = "Lorg/telegram/tgnet/TLRPC\$TL_error;"
private const val FIRST_PEER = "Lorg/telegram/tgnet/TLRPC\$InputPeer;"
private const val FIRST_MESSAGE_DATE = "Lorg/telegram/tgnet/TLRPC\$Message;->date:I"
private const val FIRST_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
private const val FIRST_CONNECTIONS = "Lorg/telegram/tgnet/ConnectionsManager;"
internal const val FIRST_HISTORY = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getHistory;"
internal const val FIRST_CALLBACK = "Lorg/telegram/tgnet/RequestDelegate;"
private const val FIRST_SEND = "sendRequest($FIRST_TL_OBJECT${FIRST_CALLBACK}I)I"
internal const val FIRST_GET_PEER = "$FIRST_CONTROLLER->getInputPeer(J)$FIRST_PEER"

/** The Telegram classes Jump to first message's stubs name. Fixture tests load these beside My messages' hosts. */
internal val FIRST_MESSAGE_TYPES = setOf(FIRST_CONTROLLER, FIRST_CONNECTIONS, FIRST_TL_OBJECT, FIRST_ERROR, FIRST_PEER, FIRST_HISTORY, FIRST_CALLBACK)

/**
 * The chat's own jump to a date, and what it does its two halves with: the loaded [messages], the
 * [older] half's dialog ID, the [scroll] to a message with what goes in each of its parameters, and
 * the [spinner] it shows, made from what goes in each of its constructor's parameters.
 */
internal class FirstMessageSite(
    val jump: String, val messages: String, val older: String, val activity: String,
    val scroll: MethodReference, val scrollArguments: List<ScrollArgument>,
    val spinner: String, val spinnerParameters: List<String>, val resources: String, val showDelayed: String,
)

/** What the chat's scroll to a message gets in one parameter: the message, which half it's in, or a 0 or 1 Telegram always passes there. */
internal enum class ScrollArgument { MESSAGE, HALF, ZERO, ONE }

/**
 * The jump to a date is the chat's one public method that takes a number, reads the messages' dates,
 * and either scrolls to a message or loads around the date. R8 orders the scroll's parameters its own
 * way in each build, so what goes where is read off the jump's own call.
 */
internal fun BytecodePatchContext.resolveFirstMessage(site: MyMessagesSite): FirstMessageSite {
    requireStatusMethod("firstMessage")
    for (name in listOf("open", "loaded")) controlHook(FIRST_MESSAGE, name, listOf(FIRST_OBJECT), "Z")
    controlHook(FIRST_MESSAGE, "olderHalf", listOf(FIRST_OBJECT), "J")
    controlHook(FIRST_MESSAGE, "account", listOf(FIRST_OBJECT), "I")
    for (name in listOf("jump", "show")) controlHook(FIRST_MESSAGE, name, listOf(FIRST_OBJECT, "I"), "V")
    controlHook(FIRST_MESSAGE, "request", listOf("I", "J", "I"), FIRST_OBJECT)
    controlHook(FIRST_MESSAGE, "requestDelegate", emptyList(), "Ljava/lang/Class;")
    controlHook(FIRST_MESSAGE, "sendRequest", listOf("I", FIRST_OBJECT, FIRST_OBJECT), "Z")
    controlHook(FIRST_MESSAGE, "spinner", listOf(FIRST_OBJECT), FIRST_DIALOG)

    val clicks = site.header.delegate.controlBody()
    controlShape(clicks.filterIsInstance<SwitchPayload>().none { p -> p.switchElements.any { it.key == FIRST_MESSAGE_ITEM } } &&
        clicks.none { (it as? NarrowLiteralInstruction)?.narrowLiteral == FIRST_MESSAGE_ITEM },
        "the header menu already uses Jump to first message's number")

    val jump = tgMutableClassDefBy(site.chat).methods.filter { it.jumpsToDate(site.chat) }.controlSingle("the chat's jump to a date")
    val body = jump.controlBody()

    val emptyCheck = body.indexOfFirst { it.controlRef() == "$FIRST_LIST->isEmpty()Z" }
    val messages = body.take(maxOf(emptyCheck, 0)).lastOrNull { it.opcode == Opcode.IGET_OBJECT }?.controlField()
        ?.takeIf { it.definingClass == site.chat && it.type == FIRST_LIST }
    controlShape(messages != null, "the chat's jump to a date no longer starts with the loaded messages")

    // The message it scrolls to is in the older half when its dialog is that half's.
    val compare = body.indices.filter { body[it].opcode == Opcode.CMP_LONG }.controlSingle("the older half of a chat in its jump to a date")
    val older = body[compare - 1].takeIf { it.opcode == Opcode.IGET_WIDE && body[compare].namedRegisters().drop(1).contains(it.namedRegisters().first()) }
        ?.controlField()?.takeIf { it.definingClass == site.chat }
    controlShape(older != null, "the chat's jump to a date no longer tells its older half apart")
    val scrolled = body.indices.filter { it > compare && body[it].scrollsIn(site.chat) }.controlSingle("the chat's scroll to a message")
    val arguments = body[scrolled].namedRegisters().drop(1).map { register -> body.argumentAt(scrolled, register) }
    controlShape(arguments.count { it == ScrollArgument.MESSAGE } == 1 && arguments.count { it == ScrollArgument.HALF } == 1 &&
        arguments.count { it == ScrollArgument.ONE } == 1, "the chat's scroll to a message takes something else")

    // The spinner: a dialog made from its kind, the chat's colors and the activity, and shown late.
    val made = body.indices.filter { body[it].opcode == Opcode.NEW_INSTANCE }.controlSingle("the spinner of a jump to a date")
    val spinner = body[made].controlRef()!!
    controlShape(tgClassDefByOrNull(spinner)?.superclass == FIRST_DIALOG, "the spinner of a jump to a date isn't a dialog")
    val built = body.indices.filter { it > made && body[it].call()?.let { call -> call.name == "<init>" && call.definingClass == spinner } == true }
        .controlSingle("the spinner's constructor")
    val parameters = body[built].call()!!.parameterTypes.map(CharSequence::toString)
    controlShape(parameters.size == 3 && "I" in parameters && FIRST_CONTEXT in parameters, "the spinner is made from something else")
    val inside = body.subList(made, built)
    controlShape(inside.any { it.literal() == SPINNER }, "the spinner is another kind of dialog")
    val resources = inside.mapNotNull { it.takeIf { each -> each.opcode == Opcode.IGET_OBJECT }?.controlField() }.controlSingle("the spinner's colors")
    val activity = inside.mapNotNull { it.call() }.filter { it.returnType == "Landroid/app/Activity;" && it.parameterTypes.isEmpty() }
        .controlSingle("the spinner's activity")
    val showDelayed = body.drop(built).mapNotNull { it.call() }
        .filter { it.definingClass == spinner && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("J") }
        .controlSingle("the spinner's late start")

    val found = FirstMessageSite("${jump.definingClass}->${jump.name}(I)V", messages.toString(), older.toString(), activity.toString(),
        body[scrolled].call()!!, arguments, spinner, parameters, resources.toString(), showDelayed.toString())
    for (reference in listOf(found.jump, found.messages, found.older, found.activity, found.scroll.toString(), body[built].call().toString(), found.resources, found.showDelayed)) {
        requireReachable(reference, false)
    }

    controlMembers(FIRST_CONTROLLER, "static getInstance(I)$FIRST_CONTROLLER", FIRST_GET_PEER.substringAfter("->"))
    controlMembers(FIRST_HISTORY, "<init>()V", "peer:$FIRST_PEER", "offset_date:I", "add_offset:I", "limit:I")
    controlMembers(FIRST_CONNECTIONS, "static getInstance(I)$FIRST_CONNECTIONS", FIRST_SEND)
    // The extension answers with a Proxy that knows only the callback's one method.
    val callback = tgClassDefByOrNull(FIRST_CALLBACK)
    controlShape(callback != null && AccessFlags.PUBLIC.isSet(callback.accessFlags) && AccessFlags.INTERFACE.isSet(callback.accessFlags) &&
        callback.methods.map { "${it.origName}${it.origDescriptor}" } == listOf("run($FIRST_TL_OBJECT$FIRST_ERROR)V"),
        "Telegram's request callback changed")
    return found
}

/** The progress dialog's kind that's only a spinner. */
private const val SPINNER = 3

internal fun Method.jumpsToDate(chat: String): Boolean {
    if (AccessFlags.STATIC.isSet(accessFlags) || !AccessFlags.PUBLIC.isSet(accessFlags) || origReturnType != "V" || origParameterTypes != listOf("I")) return false
    val body = controlBody()
    return body.any { it.controlRef() == FIRST_MESSAGE_DATE } && body.any { it.scrollsIn(chat) } &&
        body.any { each -> each.call()?.let { it.origReturnType == "V" && it.parameterTypes.size > 12 } == true }
}

/** A call of the chat's own scroll to a message: the message, the one it came from, the half and the pinned place, and two yes or no. */
private fun Instruction.scrollsIn(chat: String) = call()?.let {
    it.definingClass == chat && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString).sorted() == listOf("I", "I", "I", "I", "Z", "Z")
} == true

private fun Instruction.literal() = (this as? NarrowLiteralInstruction)?.narrowLiteral

/** What the call at [at] passes in [register], from what last wrote it: a number, the message's own, or the half two ways lead to. */
private fun List<Instruction>.argumentAt(at: Int, register: Int): ScrollArgument {
    val write = (at - 1 downTo 0).firstOrNull { i -> this[i].opcode.setsRegister() && (this[i] as? OneRegisterInstruction)?.registerA == register }
        ?.let { this[it] }
    return when {
        write?.opcode == Opcode.MOVE_RESULT -> ScrollArgument.MESSAGE
        write?.opcode == Opcode.MOVE -> ScrollArgument.HALF
        write?.literal() == 0 -> ScrollArgument.ZERO
        write?.literal() == 1 -> ScrollArgument.ONE
        else -> throw PatchException("the chat's scroll to a message takes something else")
    }
}

/** The stubs' bodies, from the members [found] names. */
internal fun BytecodePatchContext.writeFirstMessageStubs(site: MyMessagesSite, found: FirstMessageSite, install: Boolean = true) {
    fun stub(name: String, registers: Int, smali: String) = writeStub(FIRST_MESSAGE, name, registers, smali, install)
    stub("open", 2, """
        check-cast p0, ${site.chat}
        invoke-virtual {p0}, ${found.activity}
        move-result-object v0
        if-eqz v0, :hush_closed
        const/4 v0, 0x1
        return v0
        :hush_closed
        const/4 v0, 0x0
        return v0
    """)
    stub("loaded", 2, """
        check-cast p0, ${site.chat}
        iget-object v0, p0, ${found.messages}
        invoke-virtual {v0}, $FIRST_LIST->isEmpty()Z
        move-result v0
        xor-int/lit8 v0, v0, 0x1
        return v0
    """)
    stub("olderHalf", 3, """
        check-cast p0, ${site.chat}
        iget-wide v0, p0, ${found.older}
        return-wide v0
    """)
    stub("account", 2, """
        check-cast p0, ${site.chat}
        invoke-virtual {p0}, ${site.header.accountGetter}
        move-result v0
        return v0
    """)
    stub("jump", 2, """
        check-cast p0, ${site.chat}
        invoke-virtual {p0, p1}, ${found.jump}
        return-void
    """)
    // As the jump itself scrolls to a message of the older half.
    val passed = found.scrollArguments.mapIndexed { at, argument ->
        when (argument) {
            ScrollArgument.MESSAGE -> "move v${at + 1}, p1"
            ScrollArgument.ZERO -> "const/4 v${at + 1}, 0x0"
            ScrollArgument.HALF, ScrollArgument.ONE -> "const/4 v${at + 1}, 0x1"
        }
    }.joinToString("\n")
    stub("show", 9, """
        check-cast p0, ${site.chat}
        move-object v0, p0
        $passed
        invoke-virtual/range {v0 .. v6}, ${found.scroll}
        return-void
    """)
    // What Telegram's jump to a date asks for: ten from five below the date's place, which is the five oldest when nothing's before it.
    stub("request", 6, """
        invoke-static {p0}, $FIRST_CONTROLLER->getInstance(I)$FIRST_CONTROLLER
        move-result-object v0
        invoke-virtual {v0, p1, p2}, $FIRST_GET_PEER
        move-result-object v0
        new-instance v1, $FIRST_HISTORY
        invoke-direct {v1}, $FIRST_HISTORY-><init>()V
        iput-object v0, v1, $FIRST_HISTORY->peer:$FIRST_PEER
        iput p3, v1, $FIRST_HISTORY->offset_date:I
        const/4 v0, -0x5
        iput v0, v1, $FIRST_HISTORY->add_offset:I
        const/16 v0, 0xa
        iput v0, v1, $FIRST_HISTORY->limit:I
        return-object v1
    """)
    stub("requestDelegate", 1, "const-class v0, $FIRST_CALLBACK\nreturn-object v0")
    stub("sendRequest", 5, """
        invoke-static {p0}, $FIRST_CONNECTIONS->getInstance(I)$FIRST_CONNECTIONS
        move-result-object v0
        check-cast p1, $FIRST_TL_OBJECT
        check-cast p2, $FIRST_CALLBACK
        const/4 v1, 0x0
        invoke-virtual {v0, p1, p2, v1}, $FIRST_CONNECTIONS->$FIRST_SEND
        const/4 v0, 0x1
        return v0
    """)
    val made = found.spinnerParameters.joinToString(", ") { if (it == "I") "v1" else if (it == FIRST_CONTEXT) "v2" else "v3" }
    stub("spinner", 5, """
        check-cast p0, ${site.chat}
        invoke-virtual {p0}, ${found.activity}
        move-result-object v2
        if-nez v2, :hush_open
        const/4 v0, 0x0
        return-object v0
        :hush_open
        const/4 v1, 0x3
        iget-object v3, p0, ${found.resources}
        new-instance v0, ${found.spinner}
        invoke-direct {v0, $made}, ${found.spinner}-><init>(${found.spinnerParameters.joinToString("")})V
        const-wide/16 v1, 0x3e8
        invoke-virtual {v0, v1, v2}, ${found.showDelayed}
        return-object v0
    """)
}
