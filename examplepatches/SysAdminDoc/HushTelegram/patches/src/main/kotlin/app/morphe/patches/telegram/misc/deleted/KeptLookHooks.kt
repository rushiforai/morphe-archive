/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.deleted

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireParameterIntact
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.requireThisIntact
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.time.EDITED_MESSAGE
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val KEPT_LOOK = "$EXTENSION_PACKAGE/misc/KeptLook;"
internal const val EDITED_MARK = "$KEPT_LOOK->editedMark(Ljava/lang/String;)Ljava/lang/String;"
internal const val SHOWING = "$KEPT_LOOK->showing(Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val FADED = "$KEPT_LOOK->faded(Ljava/lang/Object;F)F"
private const val PATCH = "Keep deleted messages"
private const val STRING = "Ljava/lang/String;"
private const val LOCALE_CONTROLLER = "Lorg/telegram/messenger/LocaleController;"
private const val PEER = "Lorg/telegram/tgnet/TLRPC\$Peer;"
private const val USER = "Lorg/telegram/tgnet/TLRPC\$User;"

/** Whose members [requireSenders] looks for, next to what Keep deleted messages reads itself. */
internal val KEPT_LOOK_TYPES = setOf(PEER, USER)
private val STATIC_CALLS = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

/**
 * The options that change how kept messages look and which ones are kept. Each stands on its own: a
 * build where one of them can't go in does without it, and the page leaves its row out. Answers the
 * flags of the ones that went in.
 *
 * @param layout the bubble's layout
 * @param format where the bubble's time text is put together
 */
internal fun BytecodePatchContext.applyKeptLook(layout: Method, format: MutableMethod): Set<String> = listOf(
    option("editedMark", "your own word for edited") { applyEditedMark(format) },
    option("fadeKept", "Fade deleted messages") { applyFade(layout) },
    option("keepDeletedSkipBots", "Leave out messages from bots") { requireSenders() },
).filterNotNull().toSet()

private fun BytecodePatchContext.option(status: String, name: String, apply: () -> Unit): String? {
    requireStatusMethod(status)
    try {
        apply()
    } catch (missing: PatchException) {
        patchLog.warning("$PATCH: ${missing.message}. The patch goes on without $name.")
        return null
    }
    return status
}

/** The answer of the call that reads Telegram's word goes to the extension, and its answer takes the word's place. */
private fun BytecodePatchContext.applyEditedMark(format: MutableMethod) {
    controlHook(KEPT_LOOK, "editedMark", listOf(STRING), STRING)
    val body = format.controlBody()
    val load = body.indices.filter { body[it].controlRef() == EDITED_MESSAGE }.controlSingle("the time text's word for an edited message")
    val word = body[load].namedRegisters().first()
    val call = (load + 1..minOf(load + 2, body.lastIndex)).filter { at ->
        body[at].opcode in STATIC_CALLS && word in body[at].namedRegisters() &&
            body[at].controlRef()?.let { it.startsWith("$LOCALE_CONTROLLER->") && it.endsWith(")$STRING") } == true
    }.controlSingle("the call that reads the word for an edited message")
    controlShape(body.getOrNull(call + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT, "the word for an edited message isn't read where it's asked for")
    val flow = ControlFlow.of(format).normal
    controlShape(flow.indices.none { it != call + 1 && call + 2 in flow[it] }, "something jumps past the word for an edited message")
    val answer = body[call + 1].namedRegisters().single()
    format.addInstructions(call + 2, """
        invoke-static/range {v$answer .. v$answer}, $EDITED_MARK
        move-result-object v$answer
    """)
}

/**
 * The layout tells the extension which message the bubble now shows, once it's done: a fresh bubble
 * has no message of its own before that, and its `setAlpha` reads it. Whatever strength Telegram
 * then asks for goes through the extension first.
 */
private fun BytecodePatchContext.applyFade(found: Method) {
    controlHook(KEPT_LOOK, "showing", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "V")
    controlHook(KEPT_LOOK, "faded", listOf("Ljava/lang/Object;", "F"), "F")
    val bubble = tgMutableClassDefBy(found.definingClass)
    val layout = bubble.methods.filter { it.name == found.name && it.returnType == found.returnType &&
        it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString) }.controlSingle("the bubble's layout")
    val strength = bubble.methods.filter { it.name == "setAlpha" && it.returnType == "V" && !AccessFlags.STATIC.isSet(it.accessFlags) &&
        it.parameterTypes.map(CharSequence::toString) == listOf("F") }.controlSingle("the bubble's own setAlpha")
    controlShape(ControlFlow.of(strength).normal.none { 0 in it }, "something jumps back to the start of the bubble's setAlpha")

    val returns = layout.controlBody().indices.filter { layout.controlBody()[it].opcode == Opcode.RETURN_VOID }
    controlShape(returns.isNotEmpty(), "the bubble's layout never returns")
    layout.requireThisIntact(PATCH, returns)
    layout.requireParameterIntact(PATCH, 0, returns)
    // On copies first, so a refusal leaves both methods as they were.
    for ((end, start) in listOf(MutableMethod(ImmutableMethod.of(layout)) to MutableMethod(ImmutableMethod.of(strength)), layout to strength)) {
        for (at in returns.sortedDescending()) end.addInstructionsAtControlFlowLabel(at, "invoke-static/range {p0 .. p1}, $SHOWING")
        start.addInstructions(0, """
            invoke-static/range {p0 .. p1}, $FADED
            move-result p1
        """)
    }
}

/** What the extension reads to tell a bot's message from a person's. */
private fun BytecodePatchContext.requireSenders() {
    controlMembers("Lorg/telegram/tgnet/TLRPC\$Message;", "from_id:$PEER")
    controlMembers(PEER, "user_id:J")
    controlMembers(USER, "bot:Z")
    controlMembers(MESSAGES_CONTROLLER, "getUser(Ljava/lang/Long;)$USER")
    controlMembers("Lorg/telegram/messenger/MessagesStorage;", "getUser(J)$USER")
}
