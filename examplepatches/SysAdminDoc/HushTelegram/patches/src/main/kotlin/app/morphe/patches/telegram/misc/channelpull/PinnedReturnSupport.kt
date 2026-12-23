/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.channelpull

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.patches.telegram.misc.messagemenu.chatMessageRow
import app.morphe.util.ControlFlow
import app.morphe.util.RegisterLiveness
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/*
 * Back to where you were after the pinned bar jumps a chat. Telegram keeps a return place of its
 * own: a tap on a reply's quote scrolls with the reply's ID as the place it came from, and the down
 * button goes back there. A tap on the pinned bar scrolls with no such place. Here the extension
 * fills it in, and the chat's own Back takes it once before it leaves the chat.
 */

private const val PINNED = "Back from a pinned message"
internal const val PINNED_RETURN = "$EXTENSION_PACKAGE/misc/PinnedReturn;"
internal const val PINNED_FROM = "$PINNED_RETURN->from(Ljava/lang/Object;I)I"
internal const val PINNED_BACK = "$PINNED_RETURN->back(Ljava/lang/Object;I)Z"
private const val PINNED_OBJECT = "Ljava/lang/Object;"
private const val PINNED_VIEW = "Landroid/view/View;"
private const val PINNED_MESSAGE = "Lorg/telegram/messenger/MessageObject;"
private const val PINNED_CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private const val PINNED_STACK = "Ljava/util/Stack;"

/** What the chat's short scroll to a message takes, in no particular order: R8 moves parameters about. */
private val SHORT_SCROLL = listOf("I", "I", "I", "I", "Z", "Z")

/** What the full one takes: the short one's, how far off the top to stop, a poll answer and what to run after. */
private val FULL_SCROLL = SHORT_SCROLL + listOf("Ljava/lang/Integer;", "Ljava/lang/Runnable;", "[B")

private val PARAMETER_MOVES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)

/**
 * The chat's two scrolls to a message, [full] and the [short] one that fills in the rest. [from] is
 * the short one's parameter for the message the reader comes from, [place] the field the full one
 * keeps it in for the down button, and [history] the stack Plus Messenger keeps those in as well.
 * [fullParameter] is the full one's parameter for each of the short one's.
 */
internal class PinnedScroll(
    val full: Method, val short: Method, val from: Int, val place: FieldReference, val history: FieldReference?,
    val fullParameter: Map<Int, Int>,
)

/** One of the pinned bar's scrolls in its click listener [method]: the call [at], its [chat], message [id] and [from] registers. */
internal class PinnedTap(val at: Int, val chat: Int, val id: Int, val from: Int)

/** The pinned bar's click listener, its [taps], and the short scroll's parameter [id] for the message to go to. */
internal class PinnedTaps(val method: MutableMethod, val taps: List<PinnedTap>, val id: Int)

/** Where the chat's onBackPressed has nothing of its own left to close, in front of [at], with this in [chat] and its argument in [invoked]. */
internal class PinnedBack(val method: MutableMethod, val at: Int, val chat: Int, val invoked: Int)

/** Puts the switch in, or warns and leaves the patch as it is where this build doesn't fit it. Answers whether it went in. */
internal fun BytecodePatchContext.applyPinnedReturn(chat: String, group: FieldReference): Boolean {
    try {
        val scroll = resolvePinnedScroll(chat)
        val taps = resolvePinnedTaps(chat, scroll)
        val back = resolvePinnedBack(chat)
        writePinnedStubs(chat, group, scroll, taps.id, install = false)
        insertPinnedTaps(MutableMethod(ImmutableMethod.of(taps.method)), taps)
        insertPinnedBack(MutableMethod(ImmutableMethod.of(back.method)), back)
        writePinnedStubs(chat, group, scroll, taps.id, install = true)
        insertPinnedTaps(taps.method, taps)
        insertPinnedBack(back.method, back)
        return true
    } catch (unfit: PatchException) {
        patchLog.warning("Disable pull to next channel: ${unfit.message}. The patch goes on without Back from a pinned message.")
        return false
    }
}

/**
 * The full scroll is the chat's one method taking what it takes, and the short one the chat's one
 * method that hands its own six parameters on to it. The place to come back to is the one int field
 * of the chat the full scroll fills from a parameter and other methods of the chat empty again,
 * which they do when the down button goes away.
 */
internal fun BytecodePatchContext.resolvePinnedScroll(chat: String): PinnedScroll {
    val owner = tgMutableClassDefBy(chat)
    fun takes(method: Method, wanted: List<String>) = method.origReturnType == "V" && AccessFlags.PUBLIC.isSet(method.accessFlags) &&
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.origParameterTypes.sorted() == wanted.sorted()
    val full = owner.methods.filter { takes(it, FULL_SCROLL) }.controlSingle("the chat's scroll to a message")
    val short = owner.methods.filter { takes(it, SHORT_SCROLL) && it.controlBody().count { line -> line.calls(full) } == 1 }
        .controlSingle("the chat's short scroll to a message")

    val shortFlow = ControlFlow.of(short)
    val passed = short.controlBody().indexOfFirst { it.calls(full) }
    val handed = short.controlBody()[passed].namedRegisters().drop(1)
    val fullParameter = handed.withIndex().mapNotNull { (at, register) -> short.parameterAt(shortFlow, passed, register)?.let { it to at } }.toMap()
    controlShape(fullParameter.keys == SHORT_SCROLL.indices.toSet(), "the chat's short scroll no longer hands its own parameters on")

    val body = full.controlBody()
    val flow = ControlFlow.of(full)
    val kept = body.indices.mapNotNull { at ->
        val field = body[at].takeIf { it.opcode == Opcode.IPUT }?.pinnedField()?.takeIf { it.definingClass == chat && it.type == "I" } ?: return@mapNotNull null
        full.parameterAt(flow, at, body[at].namedRegisters().first())?.let { field to it }
    }.distinct().filter { (field, _) -> owner.methods.count { it.empties(field) } >= 2 }
    val (place, fullFrom) = kept.controlSingle("the place the chat's scroll comes back to")
    requireReachable(place.toString(), false)
    val stacks = body.filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.pinnedField() }
        .filter { it.definingClass == chat && it.type == PINNED_STACK }.distinct()
    controlShape(stacks.size <= 1, "the chat's scroll keeps more than one stack of places")
    stacks.forEach { requireReachable(it.toString(), false) }
    return PinnedScroll(full, short, fullParameter.entries.single { it.value == fullFrom }.key, place, stacks.singleOrNull(), fullParameter)
}

/**
 * A tap on the pinned bar scrolls in one of two ways, one after the other in a click listener: in a
 * topic or thread with nothing pinned to its first message, whose ID it cuts from a long, and
 * otherwise to the pinned message, whose ID it reads from the chat. Both come from nowhere, a
 * constant 0. Another row's tap in the same listener has neither shape.
 */
internal fun BytecodePatchContext.resolvePinnedTaps(chat: String, scroll: PinnedScroll): PinnedTaps {
    val found = mutableListOf<Triple<Method, List<PinnedTap>, Int>>()
    forEachClassMentioning(Mention.type(chat) and Mention.member(scroll.short.name)) { owner ->
        if (owner.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        for (method in owner.methods) {
            if (method.origName != "onClick" || method.origParameterTypes != listOf(PINNED_VIEW)) continue
            val body = method.controlBody()
            val calls = body.indices.filter { body[it].calls(scroll.short) }
            if (calls.size < 2) continue
            val flow = ControlFlow.of(method)
            fun written(at: Int, parameter: Int) = flow.writesReaching(at, body[at].namedRegisters()[1 + parameter])
                .singleOrNull()?.takeIf { it >= 0 }?.let { body[it] }
            for ((first, pinned) in calls.zipWithNext()) {
                if (body[first].namedRegisters() != body[pinned].namedRegisters()) continue
                val id = SHORT_SCROLL.indices.filter { written(first, it)?.opcode == Opcode.LONG_TO_INT }.singleOrNull() ?: continue
                if (written(pinned, id)?.let { it.opcode == Opcode.IGET && it.pinnedField()?.definingClass == chat } != true) continue
                val taps = listOf(first, pinned).map { at ->
                    val registers = body[at].namedRegisters()
                    PinnedTap(at, registers[0], registers[1 + id], registers[1 + scroll.from])
                }
                if (taps.all { written(it.at, scroll.from)?.isInt(0) == true }) found += Triple(method, taps, id)
            }
        }
    }
    val (method, taps, id) = found.controlSingle("a tap on the pinned bar")
    val flow = ControlFlow.of(method)
    val liveness = RegisterLiveness.of(method)
    for (tap in taps) {
        controlShape(flow.normal.indices.filter { tap.at in flow.normal[it] } == listOf(tap.at - 1), "something jumps into the pinned bar's scroll")
        controlShape(tap.chat <= 15 && tap.id <= 15 && tap.from !in setOf(tap.chat, tap.id) && tap.from !in liveness.liveInto(tap.at + 1),
            "the pinned bar's scroll can't be passed to the extension as it is")
    }
    val host = tgMutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.returnType == method.returnType && it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }
    return PinnedTaps(host, taps, id)
}

/**
 * The chat's onBackPressed closes one open thing after another and ends on a yes, leave the chat.
 * Just before that yes it stops a round video being recorded, but only when Back really was pressed,
 * so that test of its own argument is where nothing else wants the press.
 */
internal fun BytecodePatchContext.resolvePinnedBack(chat: String): PinnedBack {
    val method = tgMutableClassDefBy(chat).methods.filter {
        it.origName == "onBackPressed" && it.origParameterTypes == listOf("Z") && it.origReturnType == "Z" && !AccessFlags.STATIC.isSet(it.accessFlags)
    }.controlSingle("the chat's Back")
    val body = method.controlBody()
    val flow = ControlFlow.of(method)
    val end = body.lastIndex
    controlShape(body[end].opcode == Opcode.RETURN && flow.writesReaching(end, body[end].namedRegisters().first()).let { from ->
        from.isNotEmpty() && from.all { it >= 0 && body[it].isInt(1) }
    }, "the chat's Back no longer ends on leaving the chat")
    val self = method.localRegisterCount()
    val invoked = self + 1
    val at = body.indices.lastOrNull { body[it].opcode == Opcode.IF_EQZ && body[it].namedRegisters() == listOf(invoked) && end in flow.normal[it] }
    controlShape(at != null && at < end, "the chat's Back no longer tests whether it was pressed before it leaves")
    controlShape(invoked <= 15 && flow.writesReaching(at!!, self) == setOf(-1) && flow.writesReaching(at, invoked) == setOf(-1),
        "the chat's Back writes over its own chat before it leaves")
    return PinnedBack(method, at!!, self, invoked)
}

/** In front of each scroll the extension says which message the reader comes from. */
internal fun insertPinnedTaps(target: MutableMethod, taps: PinnedTaps) {
    for (tap in taps.taps.sortedByDescending { it.at }) {
        target.addInstructionsAtControlFlowLabel(tap.at, """
            invoke-static {v${tap.chat}, v${tap.id}}, $PINNED_FROM
            move-result v${tap.from}
        """.trimIndent())
    }
}

/** Where the chat would leave, the extension may take the press and answer no. */
internal fun insertPinnedBack(target: MutableMethod, back: PinnedBack) {
    val answer = target.freeLocalsAt(PINNED, back.at, 1, highest = 15).single()
    target.addInstructionsAtControlFlowLabel(back.at, """
        invoke-static {v${back.chat}, v${back.invoked}}, $PINNED_BACK
        move-result v$answer
        if-eqz v$answer, :hush_leave
        const/4 v$answer, 0x0
        return v$answer
        :hush_leave
        nop
    """.trimIndent())
}

/** The chat's view, its rows' messages, its group, and its own scroll and place to come back to. */
private fun BytecodePatchContext.writePinnedStubs(chat: String, group: FieldReference, scroll: PinnedScroll, id: Int, install: Boolean) {
    requireStatusMethod("pinnedReturn")
    controlHook(PINNED_RETURN, "from", listOf(PINNED_OBJECT, "I"), "I")
    controlHook(PINNED_RETURN, "back", listOf(PINNED_OBJECT, "I"), "Z")
    controlHook(PINNED_RETURN, "fragmentView", listOf(PINNED_OBJECT), PINNED_VIEW)
    for (name in listOf("rowMessage", "places")) controlHook(PINNED_RETURN, name, listOf(PINNED_OBJECT), PINNED_OBJECT)
    for (name in listOf("group", "dialog")) controlHook(PINNED_RETURN, name, listOf(PINNED_OBJECT), "J")
    for (name in listOf("place", "messageId")) controlHook(PINNED_RETURN, name, listOf(PINNED_OBJECT), "I")
    controlHook(PINNED_RETURN, "scroll", listOf(PINNED_OBJECT, "I"), "V")
    controlMembers(PINNED_MESSAGE, "getId()I", "getDialogId()J")
    controlMembers(PINNED_CHAT, "id:J")
    controlShape(group.definingClass == chat && group.origType == PINNED_CHAT, "the open chat no longer keeps its group")
    requireReachable(group.toString(), false)

    val view = chatView(chat)
    val row = chatMessageRow(chat)
    val message = row.methods.single { it.origName == "getMessageObject" && it.parameterTypes.isEmpty() && it.origReturnType == PINNED_MESSAGE }.toString()
    requireReachable(message, false)

    fun stub(name: String, registers: Int, smali: String) = writeStub(PINNED_RETURN, name, registers, smali, install)
    stub("fragmentView", 2, "check-cast p0, $chat\ninvoke-virtual {p0}, $view\nmove-result-object v0\nreturn-object v0")
    stub("rowMessage", 2, """
        instance-of v0, p0, ${row.type}
        if-eqz v0, :none
        check-cast p0, ${row.type}
        invoke-virtual {p0}, $message
        move-result-object v0
        return-object v0
        :none
        const/4 v0, 0x0
        return-object v0
    """)
    stub("messageId", 2, "check-cast p0, $PINNED_MESSAGE\ninvoke-virtual {p0}, $PINNED_MESSAGE->getId()I\nmove-result v0\nreturn v0")
    stub("dialog", 3, "check-cast p0, $PINNED_MESSAGE\ninvoke-virtual {p0}, $PINNED_MESSAGE->getDialogId()J\nmove-result-wide v0\nreturn-wide v0")
    stub("group", 4, """
        check-cast p0, $chat
        iget-object v0, p0, $group
        if-eqz v0, :none
        iget-wide v0, v0, $PINNED_CHAT->id:J
        neg-long v0, v0
        return-wide v0
        :none
        const-wide/16 v0, 0x0
        return-wide v0
    """)
    stub("place", 2, "check-cast p0, $chat\niget v0, p0, ${scroll.place}\nreturn v0")
    scroll.history?.let { stub("places", 2, "check-cast p0, $chat\niget-object v0, p0, $it\nreturn-object v0") }

    // What the bar's own scroll to a topic's first message asks for: mark it, wherever it sits, from nowhere.
    val target = scroll.fullParameter.getValue(id)
    val types = scroll.full.parameterTypes.map(CharSequence::toString)
    val fill = types.withIndex().joinToString("\n") { (at, type) ->
        if (at == target) "move v${at + 1}, p1" else "const/4 v${at + 1}, ${if (type == "Z") "0x1" else "0x0"}"
    }
    stub("scroll", types.size + 3, "check-cast p0, $chat\nmove-object v0, p0\n$fill\ninvoke-virtual/range {v0 .. v${types.size}}, ${scroll.full}\nreturn-void")
}

/** The chat screen's public view getter, from whichever class above it declares it. */
private fun BytecodePatchContext.chatView(chat: String): String {
    var owner: ClassDef? = tgMutableClassDefBy(chat)
    while (owner != null) {
        val getter = owner.methods.firstOrNull { it.origName == "getFragmentView" && it.parameterTypes.isEmpty() && it.origReturnType == PINNED_VIEW &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }
        if (getter != null) return getter.toString().also { requireReachable(it, false) }
        owner = owner.superclass?.let { tgClassDefByOrNull(it) }
    }
    controlShape(false, "the chat screen's view getter is gone")
    error("unreachable")
}

/** Which of the method's declared parameters [register] still holds at [at], through plain moves, or null. All of them take one register here. */
private fun Method.parameterAt(flow: ControlFlow, at: Int, register: Int): Int? {
    val first = localRegisterCount() + 1
    var use = at
    var held = register
    repeat(4) {
        val write = flow.writesReaching(use, held).singleOrNull() ?: return null
        if (write == -1) return (held - first).takeIf { it in parameterTypes.indices }
        val move = flow.instructions[write]
        if (move.opcode !in PARAMETER_MOVES && move.opcode != Opcode.MOVE_OBJECT && move.opcode != Opcode.MOVE_OBJECT_FROM16) return null
        held = move.namedRegisters()[1]
        use = write
    }
    return null
}

/** Whether the method puts a constant 0 in [field]. */
private fun Method.empties(field: FieldReference): Boolean {
    val body = controlBody()
    val writes = body.indices.filter { body[it].opcode == Opcode.IPUT && body[it].pinnedField() == field }
    if (writes.isEmpty()) return false
    val flow = ControlFlow.of(this)
    return writes.any { at -> flow.writesReaching(at, body[at].namedRegisters().first()).let { from -> from.isNotEmpty() && from.all { it >= 0 && body[it].isInt(0) } } }
}

private fun Instruction.isInt(value: Int) = opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) &&
    (this as NarrowLiteralInstruction).narrowLiteral == value

private fun Instruction.pinnedField(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.calls(method: Method): Boolean = call()?.let { called: MethodReference ->
    called.definingClass == method.definingClass && called.name == method.name && called.returnType == method.returnType &&
        called.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
} == true
