/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.sendconfirm

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlCallable
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origString
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val COMMAND_OBJECT = "Ljava/lang/Object;"
private const val COMMAND_STRING = "Ljava/lang/String;"
private const val COMMAND_TEXT = "Ljava/lang/CharSequence;"
private const val COMMAND_ENTER_VIEW = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
private const val COMMAND_FIELD_TEXT = "$COMMAND_ENTER_VIEW->getFieldText()$COMMAND_TEXT"
/** What Telegram takes an earlier command out of the message box with. Only the send of a command holds it. */
private const val COMMAND_PATTERN = "^/[a-zA-Z@\\d_]{1,255}(\\s|$)"
private val COMMAND_HOOK_TAKES = listOf(COMMAND_OBJECT, COMMAND_OBJECT, COMMAND_OBJECT, "I", "I")
internal val COMMAND_HOOK = "$SEND_CONFIRM->command(${COMMAND_HOOK_TAKES.joinToString("")})Z"
internal const val COMMAND_FIELD_HOOK = "$SEND_CONFIRM->fieldAfterCommand($COMMAND_TEXT)$COMMAND_TEXT"

/** The chat's two ways into the chat bar's send of a command: one tapped in a message, and one in a bot's description. */
private const val COMMAND_CALLERS = 2

/**
 * Ask before a tapped command (survey #52): [send], the chat bar's send of a command, with [at], where
 * a tap goes on once Telegram has settled that it goes out now, and [answer], a local free there.
 * [fields] are the reads of the message box right behind it in the chat, each with the index of its
 * result, and [hide] closes the reply above that box. Or [missing], why this build can't take it.
 */
internal class CommandSite(
    val send: MutableMethod?, val at: Int, val answer: Int, val fields: List<Pair<MutableMethod, Int>>, val hide: String?, val missing: String?,
) {
    /** The same edits on copies, so a smali problem refuses before the app is touched. */
    fun rehearse() = insert { MutableMethod(ImmutableMethod.of(it)) }

    fun apply() = insert { it }

    private fun insert(target: (MutableMethod) -> MutableMethod) {
        if (send == null) return
        // `this` and the four parameters sit together in the top five registers.
        val top = send.implementation!!.registerCount
        target(send).addInstructionsAtControlFlowLabel(at, """
            invoke-static/range {v${top - 5} .. v${top - 1}}, $COMMAND_HOOK
            move-result v$answer
            if-nez v$answer, :hush_send
            return-void
            :hush_send
            nop
        """)
        for ((caller, result) in fields) {
            val text = caller.controlBody()[result].namedRegisters().single()
            target(caller).addInstructions(result + 1, """
                invoke-static/range {v$text .. v$text}, $COMMAND_FIELD_HOOK
                move-result-object v$text
            """)
        }
    }

    /** Fills in the extension's two calls back into Telegram. With [install] false they're only built and checked. */
    fun writeStubs(context: BytecodePatchContext, install: Boolean) {
        if (send == null) return
        val (message, chat) = send.origParameterTypes[0] to hide!!.substringBefore("->")
        context.writeStub(SEND_CONFIRM, "resumeCommand", 5, """
            check-cast p0, $COMMAND_ENTER_VIEW
            check-cast p1, $message
            check-cast p2, $COMMAND_STRING
            const/4 v0, 0x0
            invoke-virtual {p0, p1, p2, v0, p3}, ${send.origString()}
            return-void
        """, install)
        context.writeStub(SEND_CONFIRM, "closeReply", 3, """
            check-cast p0, $COMMAND_ENTER_VIEW
            invoke-virtual {p0}, $COMMAND_FIELD_TEXT
            move-result-object v0
            if-nez v0, :hush_keep
            invoke-virtual {p0}, $COMMAND_ENTER_VIEW->getParentFragment()$chat
            move-result-object v0
            if-eqz v0, :hush_keep
            const/4 v1, 0x0
            invoke-virtual {v0, v1}, $hide
            :hush_keep
            return-void
        """, install)
    }
}

/**
 * Every tapped command goes through the chat bar's one method for it. That first turns away a hidden
 * bar and an empty command, then a long press, which only fills the message box, and then a slow mode
 * still counting down, whose notice it shows. The question goes in where the rest of it starts.
 */
internal fun BytecodePatchContext.resolveCommand(): CommandSite {
    // The extension's side first: a build without it is broken, not a Telegram that changed.
    requireStatusMethod("askBeforeCommand")
    controlHook(SEND_CONFIRM, "command", COMMAND_HOOK_TAKES, "Z")
    controlHook(SEND_CONFIRM, "fieldAfterCommand", listOf(COMMAND_TEXT), COMMAND_TEXT)
    controlHook(SEND_CONFIRM, "resumeCommand", listOf(COMMAND_OBJECT, COMMAND_OBJECT, COMMAND_OBJECT, "Z"), "V")
    controlHook(SEND_CONFIRM, "closeReply", listOf(COMMAND_OBJECT), "V")
    return try {
        val bar = tgMutableClassDefByOrNull(COMMAND_ENTER_VIEW) ?: throw PatchException("the chat bar is missing")
        val send = bar.methods.filter { method -> method.controlBody().any { it.controlString() == COMMAND_PATTERN } }
            .commandSingle("the chat bar's send of a command")
        commandShape(send.controlCallable(false) && send.origReturnType == "V" && send.origParameterTypes.size == 4 &&
            send.origParameterTypes[0].startsWith("L") && send.origParameterTypes.drop(1) == listOf(COMMAND_STRING, "Z", "Z"),
            "the chat bar's send of a command takes something else")
        val at = send.settledAt()
        val answer = send.freeLocalsAt("the question about a command", at, 1, highest = 255).single()
        requireCommandReachable(COMMAND_FIELD_TEXT)
        val callers = chatCallers(send)
        commandShape(callers.size == COMMAND_CALLERS, "the chat sends a tapped command from ${callers.size} places, not $COMMAND_CALLERS")
        val hide = callers.map { it.second }.distinct().commandSingle("the chat's close of a reply after a command")
        requireCommandReachable(hide)
        requireCommandReachable("$COMMAND_ENTER_VIEW->getParentFragment()${hide.substringBefore("->")}")
        CommandSite(send, at, answer, callers.map { it.first }, hide, null)
    } catch (unfit: PatchException) {
        CommandSite(null, -1, -1, emptyList(), null, unfit.message)
    }
}

/**
 * Where a tap goes on past the slow mode: `if (longPress) {...} if (slowModeTimer > 0 && !isInScheduleMode()) {notice; return}`
 * leaves both tests for the same place, which nothing else in the method looks like.
 */
private fun Method.settledAt(): Int {
    val body = controlBody()
    val flow = ControlFlow.of(this)
    val top = implementation!!.registerCount
    fun jump(at: Int) = flow.normal[at].singleOrNull { it != at + 1 }
    val joins = body.indices.mapNotNull { at ->
        if (body[at].opcode != Opcode.IF_EQZ || body[at].namedRegisters().single() != top - 2) return@mapNotNull null
        val timer = jump(at) ?: return@mapNotNull null
        val next = body.drop(timer).take(5)
        if (next.map { it.opcode } != listOf(Opcode.IGET, Opcode.IF_LEZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_NEZ)) return@mapNotNull null
        val scheduled = next[2].call()
        val sends = jump(timer + 1)
        sends?.takeIf {
            next[0].controlField()?.origDefiningClass == COMMAND_ENTER_VIEW && next[1].namedRegisters().single() == next[0].namedRegisters().first() &&
                scheduled?.origDefiningClass == COMMAND_ENTER_VIEW && scheduled.origReturnType == "Z" && scheduled.parameterTypes.isEmpty() &&
                next[4].namedRegisters() == next[3].namedRegisters() && it == jump(timer + 4)
        }
    }
    val at = joins.commandSingle("the place a tapped command goes out")
    commandShape((top - 5 until top).all { flow.writesReaching(at, it) == setOf(-1) }, "the chat bar changes a command's parameters before it goes out")
    return at
}

/**
 * The chat's calls of [send] that read the message box right after and close the reply when it's
 * empty: each with the read's method and the index of its result, and the call that closes the reply.
 */
private fun BytecodePatchContext.chatCallers(send: MutableMethod): List<Pair<Pair<MutableMethod, Int>, String>> {
    val wanted = send.origString()
    val found = mutableListOf<Pair<Pair<MutableMethod, Int>, String>>()
    forEachClassMentioning(Mention.reference(wanted) and Mention.reference(COMMAND_FIELD_TEXT)) { cls ->
        for (method in cls.methods) {
            val body = method.controlBody()
            for (at in body.indices) {
                if (body[at].call()?.origString() != wanted) continue
                val read = (at + 1..minOf(at + CLOSES_WITHIN, body.lastIndex)).firstOrNull { body[it].call()?.origString() == COMMAND_FIELD_TEXT } ?: continue
                val result = body.getOrNull(read + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }?.namedRegisters() ?: continue
                if (body.getOrNull(read + 2)?.takeIf { it.opcode == Opcode.IF_NEZ }?.namedRegisters() != result) continue
                val close = body.getOrNull(read + 3)?.call()?.takeIf { it.origReturnType == "V" && it.origParameterTypes == listOf("Z") } ?: continue
                val mutable = tgMutableClassDefBy(cls.type).methods.single {
                    it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                }
                found += mutable to read + 1 to close.origString()
            }
        }
    }
    return found
}

/** How far after its send of a command the chat reads the message box. */
private const val CLOSES_WITHIN = 4

private fun BytecodePatchContext.requireCommandReachable(reference: String) = try {
    requireReachable(reference, false)
} catch (unreachable: PatchException) {
    throw PatchException("${reference.substringAfterLast('/')} can't be called from the extension")
}

private fun <T> List<T>.commandSingle(what: String): T {
    commandShape(size == 1, "$what is missing or ambiguous ($size)")
    return single()
}

/** Throws [why] as it stands, which the patch's warning quotes. */
private fun commandShape(ok: Boolean, why: String) {
    if (!ok) throw PatchException(why)
}
