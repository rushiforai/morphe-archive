/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.spoilers

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val STACKED_MARKS = "$EXTENSION_PACKAGE/misc/StackedMarks;"
private const val CHARS = "Ljava/lang/CharSequence;"
internal const val CLEAN_HOOK = "$STACKED_MARKS->clean(Ljava/lang/Object;$CHARS)$CHARS"
private const val MESSAGE_TEXT = "$MESSAGE_OBJECT->messageText:$CHARS"
private const val CAPTION = "$MESSAGE_OBJECT->caption:$CHARS"
private const val OWNER = "$MESSAGE_OBJECT->messageOwner:Lorg/telegram/tgnet/TLRPC\$Message;"
private const val OUT = "Lorg/telegram/tgnet/TLRPC\$Message;->out:Z"
internal const val REPLACE_ALL = "Ljava/util/regex/Matcher;->replaceAll(Ljava/lang/String;)Ljava/lang/String;"

/** Emoji.replaceEmoji's parameters, which gets a caption's text first. */
private val ADDS_EMOJI = listOf(CHARS, "Landroid/graphics/Paint\$FontMetricsInt;", "Z", "[I", "I")

/** One piece of text in [method] that goes through the extension before instruction [at]: [text] of the message in [message]. */
internal class StackedMarksEdit(val method: MutableMethod, val at: Int, val message: Int, val text: Int) {
    fun insert(target: MutableMethod) = target.addInstructions(at, """
        invoke-static {v$message, v$text}, $CLEAN_HOOK
        move-result-object v$text
    """)
}

internal class StackedMarksSite(val edits: List<StackedMarksEdit>) {
    /** The same edits on copies, so a smali problem refuses before the app is touched. */
    fun rehearse() = inserted { MutableMethod(ImmutableMethod.of(it)) }

    fun apply(context: BytecodePatchContext) {
        // MessageObject.isOut, which reads this flag, may be inlined.
        context.writeStub(STACKED_MARKS, "mine", 1, """
            check-cast p0, $MESSAGE_OBJECT
            iget-object p0, p0, $OWNER
            if-eqz p0, :hush_no
            iget-boolean p0, p0, $OUT
            return p0
            :hush_no
            const/4 p0, 0x0
            return p0
        """)
        inserted { it }
    }

    /** From the last edit of a method back, so one never moves the next. */
    private fun inserted(target: (MutableMethod) -> MutableMethod) = edits.groupBy { it.method }.forEach { (method, sites) ->
        val into = target(method)
        sites.sortedByDescending { it.at }.forEach { it.insert(into) }
    }
}

/**
 * MessageObject takes a message's text from three places: updateMessageText, which swaps characters
 * that break the layout for an invisible one, applyNewText, which an edit or a translation goes
 * through, and generateCaption. The chat list, replies and notifications read what those three keep.
 */
internal fun BytecodePatchContext.resolveStackedMarks(): StackedMarksSite {
    requireStatusMethod("filterZalgo")
    controlHook(STACKED_MARKS, "clean", listOf("Ljava/lang/Object;", CHARS), CHARS)
    controlHook(STACKED_MARKS, "mine", listOf("Ljava/lang/Object;"), "Z")
    requireReachable(OWNER, false)
    requireReachable(OUT, false)
    val methods = tgMutableClassDefBy(MESSAGE_OBJECT).methods
    fun named(name: String, takes: (List<String>) -> Boolean) =
        methods.filter { it.origName == name && it.origReturnType == "V" && takes(it.origParameterTypes) }.controlSingle("MessageObject.$name")
    val edits = mutableListOf<StackedMarksEdit>()

    val updates = named("updateMessageText") { it.size == 4 }
    val body = updates.controlBody()
    val swaps = body.indices.filter { body[it].controlRef() == REPLACE_ALL }
    controlShape(swaps.size == 2, "a message's text is cleaned ${swaps.size} times")
    val flow = ControlFlow.of(updates)
    for (swap in swaps) {
        val keeps = body.getOrNull(swap + 2)
        controlShape(body[swap + 1].opcode == Opcode.MOVE_RESULT_OBJECT && keeps?.opcode == Opcode.IPUT_OBJECT && keeps.controlRef() == MESSAGE_TEXT &&
            keeps.namedRegisters()[0] == body[swap + 1].namedRegisters()[0], "a message's cleaned text goes somewhere else")
        controlShape(flow.comesOnlyFrom(swap + 2, swap + 1), "something jumps past a message's cleaned text")
        edits += StackedMarksEdit(updates, swap + 2, keeps!!.namedRegisters()[1], keeps.namedRegisters()[0])
    }

    val captions = named("generateCaption") { it.isEmpty() }
    val steps = captions.controlBody()
    val emoji = steps.indices.filter { i ->
        steps[i].opcode == Opcode.INVOKE_STATIC && steps[i].call()?.let { it.origParameterTypes == ADDS_EMOJI && it.origReturnType == CHARS } == true &&
            steps.getOrNull(i + 2)?.controlRef() == CAPTION
    }.controlSingle("a caption's emoji")
    val keeps = steps[emoji + 2]
    val text = steps[emoji].namedRegisters()[0]
    controlShape(steps[emoji + 1].opcode == Opcode.MOVE_RESULT_OBJECT && steps[emoji + 1].namedRegisters() == listOf(text) &&
        keeps.opcode == Opcode.IPUT_OBJECT && keeps.namedRegisters()[0] == text, "a caption's text is kept another way")
    controlShape(ControlFlow.of(captions).comesOnlyFrom(emoji, emoji - 1), "something jumps past a caption's text")
    edits += StackedMarksEdit(captions, emoji, keeps.namedRegisters()[1], text)

    val changes = named("applyNewText") { it == listOf(CHARS) }
    val first = changes.implementation!!.registerCount - 2
    controlShape(ControlFlow.of(changes).normal.none { 0 in it }, "something jumps back to the start of a message's new text")
    edits += StackedMarksEdit(changes, 0, first, first + 1)
    controlShape(edits.all { it.message <= 15 && it.text <= 15 }, "a message's text sits past the registers a call can name")
    return StackedMarksSite(edits)
}

private fun ControlFlow.comesOnlyFrom(at: Int, from: Int) = normal.indices.filter { at in normal[it] } == listOf(from)
