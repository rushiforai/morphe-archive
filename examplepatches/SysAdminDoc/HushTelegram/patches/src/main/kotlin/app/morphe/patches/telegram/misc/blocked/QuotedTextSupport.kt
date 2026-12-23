/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.blocked

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.deleted.FORCE_UPDATE
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val QUOTED_TEXT = "$BLOCKED_SENDERS->quotedText(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;"
internal const val QUOTE_TEXT = "Lorg/telegram/tgnet/TLRPC\$MessageReplyHeader;->quote_text:Ljava/lang/String;"
private const val QUOTING = "$TL_MESSAGE->reply_to:Lorg/telegram/tgnet/TLRPC\$MessageReplyHeader;"
private const val OWNER = "$MESSAGE_OBJECT->messageOwner:$TL_MESSAGE"
private const val NO_TEXT = "Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z"

/** The method that lays a message's bubble out. The cell keeps this name in every build. */
internal const val LAYS_OUT = "setMessageObjectInternal"

/**
 * A reply can quote a chosen part of a message. That part travels with the reply, so its header
 * shows it without asking the reply header's check. A build this doesn't fit keeps the rest of
 * the patch, and such a reply still shows the part.
 */
internal fun BytecodePatchContext.applyQuotedText() {
    try {
        controlHook(BLOCKED_SENDERS, "quotedText", listOf("Ljava/lang/Object;", "Ljava/lang/String;"), "Ljava/lang/String;")
        controlHook(BLOCKED_SENDERS, "rebuild", listOf("Ljava/lang/Object;"), "V")
        controlMembers(MESSAGE_OBJECT, "forceUpdate:Z")
        val (layout, read, message) = resolveQuotedText()
        // Built once without going in, so a refusal leaves everything as it was.
        writeRebuildStub(install = false)
        insertQuotedText(MutableMethod(ImmutableMethod.of(layout)), read, message)
        writeRebuildStub(install = true)
        insertQuotedText(layout, read, message)
    } catch (unfit: PatchException) {
        patchLog.warning("Hide blocked users in groups: ${unfit.message}. The patch goes on, and a reply that quotes a part of a hidden person's message still shows that part.")
    }
}

private fun BytecodePatchContext.writeRebuildStub(install: Boolean) = writeStub(BLOCKED_SENDERS, "rebuild", 2, """
    check-cast p0, $MESSAGE_OBJECT
    const/4 v0, 0x1
    iput-boolean v0, p0, $FORCE_UPDATE
    return-void
""", install)

private fun insertQuotedText(target: MutableMethod, read: Int, message: Int) {
    val (text) = target.controlBody()[read].namedRegisters()
    target.addInstructions(read + 1, """
        invoke-static {v$message, v$text}, $QUOTED_TEXT
        move-result-object v$text
    """)
}

/**
 * Where a bubble's layout decides on a reply header: it goes from the message to what it answers to
 * the part it quotes, and asks whether there's any. Later reads of the part draw it, inside a header
 * this has allowed. Returns the layout, the index of that read and the register with the message.
 */
internal fun BytecodePatchContext.resolveQuotedText(): Triple<MutableMethod, Int, Int> {
    val cells = mutableListOf<String>()
    forEachClassMentioning(Mention.reference(QUOTE_TEXT) and Mention.member(LAYS_OUT)) { cls ->
        if (cls.methods.any { it.origName == LAYS_OUT && it.origParameterTypes == listOf(MESSAGE_OBJECT) }) cells += cls.type
    }
    val layout = tgMutableClassDefBy(cells.controlSingle("a message's bubble")).methods
        .filter { it.origName == LAYS_OUT && it.origParameterTypes == listOf(MESSAGE_OBJECT) }.controlSingle("the bubble's layout")
    val body = layout.controlBody()
    val read = body.indices.filter { at ->
        body[at].opcode == Opcode.IGET_OBJECT && body[at].controlRef() == QUOTE_TEXT &&
            body.getOrNull(at + 1)?.controlRef() == NO_TEXT && body[at + 1].namedRegisters() == body[at].namedRegisters().take(1)
    }.controlSingle("the reply header's test of a quoted part")

    val flow = ControlFlow.of(layout)
    /** The one read of [field] that fills the register [at] reads from. */
    fun cameFrom(at: Int, field: String): Int {
        val from = flow.writesReaching(at, body[at].namedRegisters()[1]).singleOrNull() ?: -1
        controlShape(from >= 0 && body[from].opcode == Opcode.IGET_OBJECT && body[from].controlRef() == field, "the quoted part no longer comes from the message being laid out")
        return from
    }
    val owner = cameFrom(cameFrom(read, QUOTING), OWNER)
    val message = body[owner].namedRegisters()[1]
    val (text) = body[read].namedRegisters()
    val passed = layout.parameterRegisterNumber(0)
    controlShape(flow.writesReaching(read, message).let { writes ->
        message == passed && writes == setOf(-1) || writes.all { at ->
            at >= 0 && body[at].opcode in OBJECT_MOVES && body[at].namedRegisters() == listOf(message, passed) && flow.writesReaching(at, passed) == setOf(-1)
        }
    }, "the bubble no longer holds its message where it reads the quoted part")
    controlShape(message != text && message <= 15 && text <= 15, "the quoted part can't be passed to the extension as it is")
    controlShape(flow.normal.indices.filter { read + 1 in flow.normal[it] } == listOf(read), "something jumps into the reply header's test of a quoted part")
    return Triple(layout, read, message)
}

private val OBJECT_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
