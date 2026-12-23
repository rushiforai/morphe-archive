/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.blocked

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.deleted.NOTIFICATION_CENTER
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.messagemenu.requireDeletedNotice
import app.morphe.patches.telegram.misc.messagemenu.writeDeletedNotice
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val LISTED_MESSAGES = "$EXTENSION_PACKAGE/misc/ListedMessages;"
internal const val BLOCKED_LIST_CHANGED = "$LISTED_MESSAGES->blockedListChanged()V"
internal const val BLOCKED_LOADED = "$NOTIFICATION_CENTER->blockedUsersDidLoad:I"
private const val NOTICE_VALUES = "[Ljava/lang/Object;"

/**
 * What an open group already lists goes when its sender is blocked or ignored. Ignoring someone
 * asks for that itself; for the blocked list the open chat's own notice for a change of it does.
 * A build this doesn't fit keeps the rest of the patch, and those messages stay until the chat is
 * opened again.
 */
internal fun BytecodePatchContext.applyListedMessages(chat: String) {
    try {
        controlHook(LISTED_MESSAGES, "blockedListChanged", listOf(), "V")
        controlHook(LISTED_MESSAGES, "apart", listOf("Ljava/lang/Object;"), "Z")
        controlHook(LISTED_MESSAGES, "vanish", listOf("Ljava/lang/Object;", "Ljava/util/ArrayList;"), "V")
        requireDeletedNotice()
        val (notices, changed) = resolveBlockedNotice(chat)
        // Built once without going in, so a refusal leaves everything as it was.
        writeListedMessageStubs(install = false)
        insertBlockedNotice(MutableMethod(ImmutableMethod.of(notices)), changed)
        writeListedMessageStubs(install = true)
        insertBlockedNotice(notices, changed)
    } catch (unfit: PatchException) {
        patchLog.warning("Hide blocked users in groups: ${unfit.message}. The patch goes on, and what a chat already lists stays until it's opened again.")
    }
}

private fun BytecodePatchContext.writeListedMessageStubs(install: Boolean) {
    writeMessageKeyStubs(install)
    writeDeletedNotice(LISTED_MESSAGES, install)
}

private fun insertBlockedNotice(target: MutableMethod, changed: Int) =
    target.addInstructions(changed, "invoke-static {}, $BLOCKED_LIST_CHANGED")

/**
 * Where the open chat in [chat] acts on the notice that the blocked list changed: its notice
 * handler and the index right after the test of the notice's number. The places that post the notice
 * can't be used, since R8 wrote its number into each of them.
 */
internal fun BytecodePatchContext.resolveBlockedNotice(chat: String): Pair<MutableMethod, Int> {
    val (method, read) = tgMutableClassDefBy(chat).methods.filter { NOTICE_VALUES in it.origParameterTypes }.flatMap { method ->
        val body = method.controlBody()
        body.indices.filter { body[it].opcode == Opcode.SGET && body[it].controlRef() == BLOCKED_LOADED }.map { method to it }
    }.controlSingle("the open chat's blocked list notice")
    val body = method.controlBody()
    val (number) = body[read].namedRegisters()
    val test = read + 1
    controlShape(body.getOrNull(test)?.opcode == Opcode.IF_NE && number in body[test].namedRegisters(), "the open chat no longer tests for the blocked list notice")
    val posted = body[test].namedRegisters().single { it != number }
    val id = method.parameterTypes.map(CharSequence::toString).indexOf("I")
    controlShape(id >= 0, "the open chat's notices no longer have a number")
    val passed = method.parameterRegisterNumber(id)
    val flow = ControlFlow.of(method)
    controlShape(posted == passed && flow.writesReaching(test, posted) == setOf(-1) || flow.writesReaching(test, posted).all { at ->
        at >= 0 && body[at].opcode in MOVES && body[at].namedRegisters() == listOf(posted, passed) && flow.writesReaching(at, passed) == setOf(-1)
    }, "the open chat tests something else against the blocked list notice")
    controlShape(flow.normal.indices.filter { test + 1 in flow.normal[it] } == listOf(test), "something jumps into the open chat's blocked list notice")
    return method to test + 1
}

private val MOVES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)
