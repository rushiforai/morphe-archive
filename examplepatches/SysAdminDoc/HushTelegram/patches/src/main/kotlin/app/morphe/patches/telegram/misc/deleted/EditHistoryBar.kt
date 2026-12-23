/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.deleted

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.liveAcrossInjection
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.branchTarget
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.TelegramNames
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val EDIT_BAR = "$EXTENSION_PACKAGE/misc/EditBar;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"

/** The text of Telegram's comments bar under a post nobody commented on. */
internal const val NO_COMMENTS = "LeaveAComment"

/** Whether a message is a channel post with comments in the discussion group with that ID. */
internal const val LINKED = "$MESSAGE_OBJECT->isLinkedToChat(J)Z"

/** Where a tap on the comments bar starts: only the chat screen reads how far the comments were read. */
internal const val COMMENTS_READ = "Lorg/telegram/tgnet/TLRPC\$MessageReplies;->read_max_id:I"

private val LITERALS = setOf(Opcode.CONST, Opcode.CONST_HIGH16)
private val STATIC_CALLS = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

/** Where the bubble's layout asks whether the message has comments. */
internal class BarOffer(
    val insertAt: Int,
    /** The first instruction of the bar's own part, where a yes goes. */
    val bar: Int,
    val cell: Int,
    val discussion: Int,
    val linked: Int,
    /** Three registers in a row that nothing reads from here on. */
    val scratch: Int,
)

/** The number of comments a bar is about to show, in [comments] right in front of [insertAt]. */
internal class BarCount(val insertAt: Int, val cell: Int, val comments: Int, val scratch: Int)

/** The text of a bar without comments, in [text] right in front of [insertAt]. */
internal class BarLabel(val insertAt: Int, val text: Int)

/** One of Telegram's places that say what the bar says: the layout, the compact bubble and the screen reader's text. */
internal class BarText(val method: MutableMethod, val counts: List<BarCount>, val labels: List<BarLabel>)

internal class EditBarPlan(
    val layout: MutableMethod,
    val offer: BarOffer,
    val texts: List<BarText>,
    val pressed: MutableMethod,
    val bubble: String,
    /** The bubble's field holding whoever takes its taps, as smali. */
    val delegate: String,
    /** The chat screen's own taps class. */
    val chat: String,
) {
    /** Everything is put in copies first, so a refusal leaves the app untouched. */
    fun rehearse(context: BytecodePatchContext) {
        val copies = texts.associate { it.method to copy(it.method) }
        apply(copies, copies[layout] ?: copy(layout), copy(pressed))
        writeStub(context, install = false)
    }

    fun install(context: BytecodePatchContext) {
        apply(texts.associate { it.method to it.method }, layout, pressed)
        writeStub(context, install = true)
        // The extension's instance-of names this class, which Telegram only names inside its own package.
        val taps = context.tgMutableClassDefBy(chat)
        taps.accessFlags = taps.accessFlags or AccessFlags.PUBLIC.value
    }

    private fun copy(method: MutableMethod) = MutableMethod(ImmutableMethod.of(method))

    private fun apply(targets: Map<MutableMethod, MutableMethod>, layout: MutableMethod, pressed: MutableMethod) {
        // The layout has the offer and texts of its own, so each method takes its hooks last first.
        for (text in texts) {
            val target = targets.getValue(text.method)
            val hooks = text.counts.map { it.insertAt to { target.count(it) } } +
                text.labels.map { it.insertAt to { target.label(it) } } +
                (if (text.method === this.layout) listOf(offer.insertAt to { target.offer(offer) }) else emptyList())
            hooks.sortedByDescending { it.first }.forEach { it.second() }
        }
        if (texts.none { it.method === this.layout }) layout.offer(offer)
        val cell = pressed.parameterRegisterNumber(0)
        pressed.addInstructionsAtControlFlowLabel(
            0,
            """
                invoke-static/range {v$cell .. v$cell}, $EDIT_BAR->pressed($OBJECT)I
                move-result v0
                if-eqz v0, :hush_stock
                return-void
                :hush_stock
                nop
            """.trimIndent(),
        )
    }

    private fun MutableMethod.offer(offer: BarOffer) {
        val a = offer.scratch
        addInstructionsAtControlFlowLabel(
            offer.insertAt,
            """
                move-object/from16 v$a, v${offer.cell}
                move/from16 v${a + 1}, v${offer.discussion}
                move/from16 v${a + 2}, v${offer.linked}
                invoke-static/range {v$a .. v${a + 2}}, $EDIT_BAR->offered(${OBJECT}II)I
                move-result v$a
                if-nez v$a, :hush_bar
            """.trimIndent(),
            ExternalLabel("hush_bar", getInstruction(offer.bar)),
        )
    }

    private fun MutableMethod.count(count: BarCount) {
        val a = count.scratch
        addInstructionsAtControlFlowLabel(
            count.insertAt,
            """
                move-object/from16 v$a, v${count.cell}
                move/from16 v${a + 1}, v${count.comments}
                invoke-static/range {v$a .. v${a + 1}}, $EDIT_BAR->count(${OBJECT}I)I
                move-result v${count.comments}
            """.trimIndent(),
        )
    }

    private fun MutableMethod.label(label: BarLabel) = addInstructionsAtControlFlowLabel(
        label.insertAt,
        """
            invoke-static/range {v${label.text} .. v${label.text}}, $EDIT_BAR->label($STRING)$STRING
            move-result-object v${label.text}
        """.trimIndent(),
    )

    private fun writeStub(context: BytecodePatchContext, install: Boolean) = context.writeStub(EDIT_BAR, "chatOpens", 1, """
        check-cast p0, $bubble
        iget-object p0, p0, $delegate
        instance-of p0, p0, $chat
        return p0
    """, install)
}

/**
 * The comments bar is laid out by the bubble itself, so a message with an edit history borrows it:
 * the layout's question whether the message has comments is asked of the extension too, each place
 * that says how many there are says what the extension answers, and a tap goes to the extension
 * first. A build where one of those can't be found keeps the history in the message menu.
 *
 * @return the plan, and null; or null and why there's none
 */
internal fun BytecodePatchContext.resolveEditBar(layout: Method): Pair<EditBarPlan?, String?> = try {
    Pair(editBar(layout), null)
} catch (missing: PatchException) {
    Pair(null, missing.message)
}

private fun BytecodePatchContext.editBar(found: Method): EditBarPlan {
    controlHook(EDIT_BAR, "offered", listOf(OBJECT, "I", "I"), "I")
    controlHook(EDIT_BAR, "count", listOf(OBJECT, "I"), "I")
    controlHook(EDIT_BAR, "label", listOf(STRING), STRING)
    controlHook(EDIT_BAR, "pressed", listOf(OBJECT), "I")
    val bubble = tgMutableClassDefBy(found.definingClass)
    controlShape(AccessFlags.PUBLIC.isSet(bubble.accessFlags), "the message bubble isn't public")
    val layout = bubble.methods.filter { it.name == found.name && it.returnType == found.returnType &&
        it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString) }.controlSingle("the bubble's layout")
    // Kept by name, and what the extension reads the message through.
    for ((name, type) in listOf("getMessageObject" to MESSAGE_OBJECT, "getCurrentMessagesGroup" to GROUPED_MESSAGES)) {
        controlShape(bubble.methods.any { it.name == name && it.parameterTypes.isEmpty() && it.origReturnType == type &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }, "the message bubble no longer has $name")
    }
    val replies = "${bubble.type}->getRepliesCount()I"
    val id = TelegramNames.of(this).resourceId("string", NO_COMMENTS)
    controlShape(id != null, "Telegram no longer names its empty comments bar")

    val texts = mutableListOf<BarText>()
    val speakers = mutableListOf<String>()
    forEachClassMentioning(Mention.reference(replies)) { cls ->
        if (cls.methods.any { it.says(id!!) && it.controlBody().any { at -> at.controlRef() == replies } }) speakers += cls.type
    }
    for (type in speakers) for (method in tgMutableClassDefBy(type).methods) {
        if (method.says(id!!) && method.controlBody().any { it.controlRef() == replies }) texts += barText(method, replies, id)
    }
    controlShape(texts.any { it.method === layout }, "the bubble's layout no longer says its comments bar is empty")
    controlShape(texts.any { it.method.definingClass != bubble.type }, "the screen reader's text for the comments bar is missing")

    val takers = mutableListOf<Pair<String, String>>()
    forEachClassMentioning(Mention.reference(COMMENTS_READ)) { cls ->
        cls.methods.filter { it.takesTap(bubble.type) }.forEach { takers += cls.type to it.name }
    }
    val (chat, name) = takers.controlSingle("the chat screen's tap on the comments bar")
    val taps = tgMutableClassDefBy(chat)
    val pressed = taps.methods.single { it.name == name && it.takesTap(bubble.type) }
    controlShape(pressed.localRegisterCount() > 0, "the chat screen's tap on the comments bar has no register to answer in")
    val delegate = bubble.fields.filter { it.type in taps.interfaces && !AccessFlags.STATIC.isSet(it.accessFlags) }
        .controlSingle("the bubble's field for who takes its taps")
    controlShape(AccessFlags.PUBLIC.isSet(delegate.accessFlags), "the bubble no longer shows who takes its taps")
    return EditBarPlan(layout, barOffer(layout, bubble.type, replies), texts, pressed, bubble.type,
        "${bubble.type}->${delegate.name}:${delegate.type}", chat)
}

private fun Instruction.loads(id: Int) = opcode in LITERALS && (this as NarrowLiteralInstruction).narrowLiteral == id

private fun Method.says(id: Int) = controlBody().any { it.loads(id) }

private fun Method.takesTap(bubble: String) = parameterTypes.map(CharSequence::toString) == listOf(bubble) && returnType == "V" &&
    !AccessFlags.STATIC.isSet(accessFlags) && controlBody().any { it.controlRef() == COMMENTS_READ }

/** The first of [count] registers in a row, v255 or below, that code in front of [at] may write, none of them in [taken]. */
private fun Method.scratchAt(at: Int, count: Int, taken: Set<Int>, targets: List<Int> = emptyList()): Int {
    val live = liveAcrossInjection(at, targets) + taken
    return (0..minOf(localRegisterCount(), 256) - count).firstOrNull { first -> (first until first + count).none { it in live } }
        ?: throw PatchException("$definingClass->$name has no $count registers in a row free at instruction $at")
}

private fun ControlFlow.landsOnlyFrom(at: Int, from: Int) = normal.indices.none { it != from && at in normal[it] }

/**
 * `if (hasDiscussion && linked || ...)`: two branches in a row, the first past the second when the
 * channel has no comments and the second into the bar's part, which asks for the number of comments.
 */
private fun barOffer(layout: MutableMethod, bubble: String, replies: String): BarOffer {
    val body = layout.controlBody()
    val flow = ControlFlow.of(layout)
    val refuse: (String) -> Nothing = { throw PatchException("the bubble's layout: $it") }
    val found = (1 until body.size - 2).mapNotNull { at ->
        if (body[at].opcode != Opcode.IF_EQZ || body[at + 1].opcode != Opcode.IF_NEZ || body.branchTarget(at, refuse) != at + 2) return@mapNotNull null
        val discussion = body[at].namedRegisters().single()
        val linked = body[at + 1].namedRegisters().single()
        val reads = flow.writesReaching(at, discussion).singleOrNull()?.takeIf { it >= 0 } ?: return@mapNotNull null
        val field = body[reads].controlField()
        if (body[reads].opcode != Opcode.IGET_BOOLEAN || field?.definingClass != bubble || at - reads > 8) return@mapNotNull null
        val answers = flow.writesReaching(at, linked)
        if (answers.isEmpty() || !answers.all { it > 0 && body[it].opcode == Opcode.MOVE_RESULT && body[it - 1].controlRef() == LINKED }) {
            return@mapNotNull null
        }
        val bar = body.branchTarget(at + 1, refuse)
        if (bar <= at || (bar until minOf(bar + 40, body.size)).none { body[it].controlRef() == replies }) return@mapNotNull null
        val cell = body[reads].namedRegisters()[1]
        controlShape(flow.landsOnlyFrom(at, at - 1) && flow.landsOnlyFrom(at + 1, at), "something jumps past the comments bar's question")
        BarOffer(at, bar, cell, discussion, linked, layout.scratchAt(at, 3, setOf(cell, discussion, linked), listOf(bar)))
    }
    return found.controlSingle("the bubble's question whether it has a comments bar")
}

/** Each `LeaveAComment` of [method], with the number of comments asked for last before it and the text it becomes. */
private fun barText(method: MutableMethod, replies: String, id: Int): BarText {
    val body = method.controlBody()
    val flow = ControlFlow.of(method)
    val empty = body.indices.filter { body[it].loads(id) }
    val counts = empty.map { at ->
        val call = (at downTo 0).firstOrNull { body[it].controlRef() == replies }
        controlShape(call != null && body[call + 1].opcode == Opcode.MOVE_RESULT, "${method.name} no longer counts the comments before its text")
        call!!
    }.distinct().map { call ->
        val cell = body[call].namedRegisters().first()
        val comments = body[call + 1].namedRegisters().single()
        val at = call + 2
        controlShape(cell != comments && flow.landsOnlyFrom(at, call + 1), "${method.name} counts the comments in an unexpected way")
        BarCount(at, cell, comments, method.scratchAt(at, 2, setOf(cell, comments)))
    }
    val labels = empty.map { at ->
        val register = body[at].namedRegisters().first()
        val get = body.indices.filter { get ->
            body[get].opcode in STATIC_CALLS && body[get].call().let { it != null && it.returnType == STRING && it.parameterTypes.firstOrNull()?.toString() == "I" } &&
                body[get].namedRegisters().first() == register && at in flow.writesReaching(get, register)
        }.controlSingle("${method.name}'s text for no comments")
        controlShape(body[get + 1].opcode == Opcode.MOVE_RESULT_OBJECT, "${method.name} drops its text for no comments")
        get + 2 to body[get + 1].namedRegisters().single()
    }.distinct().map { (at, text) -> BarLabel(at, text) }
    return BarText(method, counts, labels)
}
