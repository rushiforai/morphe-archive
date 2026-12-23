/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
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
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

internal const val VOICE_TEXT = "$EXTENSION_PACKAGE/misc/VoiceText;"
internal const val VOICE_TEXT_BUBBLE = "$EXTENSION_PACKAGE/misc/VoiceTextBubble;"
internal const val VOICE_TEXT_MEASURED = "$VOICE_TEXT_BUBBLE->measured(Ljava/lang/Object;III)I"
internal const val VOICE_TEXT_DRAW = "$VOICE_TEXT_BUBBLE->draw(Ljava/lang/Object;Landroid/graphics/Canvas;)V"
internal const val RECOGNITION_SERVICE = "android.speech.RecognitionService"
private const val ANY = "Ljava/lang/Object;"
private const val CANVAS = "Landroid/graphics/Canvas;"
private const val VOICE = "Lorg/telegram/messenger/MessageObject;"
private const val SOUND = "Lorg/telegram/tgnet/TLRPC\$Document;"
private const val DRAWABLES = "Lorg/telegram/messenger/R\$drawable;"
private const val MAX = "Ljava/lang/Math;->max(II)I"
private const val SPEC_SIZE = "Landroid/view/View\$MeasureSpec;->getSize(I)I"

/** Android 11 and newer hide the phone's speech recognizers from an app that doesn't name the service it looks for. */
internal val speechVisibilityPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val root = document.documentElement
            val existing = document.getElementsByTagName("queries")
            if (existing.length > 1 || existing.length == 1 && existing.item(0).parentNode != root) {
                throw PatchException("Add Repeat to the message menu: ambiguous package-visibility declarations (before editing)")
            }
            val queries = existing.item(0) as? Element ?: document.createElement("queries").also(root::appendChild)
            val actions = queries.getElementsByTagName("action")
            if ((0 until actions.length).none { (actions.item(it) as Element).getAttribute("android:name") == RECOGNITION_SERVICE }) {
                queries.appendChild(document.createElement("intent").apply {
                    appendChild(document.createElement("action").apply { setAttribute("android:name", RECOGNITION_SERVICE) })
                })
            }
        }
    }
}

/** Read as text: the message row that shows the text and where its height is set, or why this build can't have it. */
internal class VoiceTextPlan(val missing: String?, val cell: String = "", private val height: RowHeight? = null) {
    fun apply(context: BytecodePatchContext) = with(context) {
        writeVoiceTextStubs(cell)
        val row = tgMutableClassDefBy(cell)
        row.methods.single { it.isRowMeasure() }.insertVoiceTextHeight(height!!)
        row.methods.single { it.isRowDraw() }.insertVoiceTextDraw()
    }
}

/** Where the message row works out its height, at [at], and the registers it has there. */
internal data class RowHeight(val at: Int, val row: Int, val natural: Int, val height: Int, val widthSpec: Int)

/**
 * The item rides the menu's own fill and choose hooks and reads the file Telegram downloaded through
 * the menu's file stubs. It needs Telegram's own answers to whether a message is a voice message or
 * a round video, whether it's a view-once one, which it leaves alone, and which file it holds, plus
 * the message row, which makes room under the bubble and draws the text there. Telegram's own
 * transcribe button, its Premium checks and its server's transcription aren't touched.
 */
internal fun BytecodePatchContext.resolveVoiceText(chat: String): VoiceTextPlan = try {
    requireStatusMethod("readAsText")
    controlHook(VOICE_TEXT, "kind", listOf(ANY), "I")
    controlHook(VOICE_TEXT, "sound", listOf(ANY), "J")
    controlHook(VOICE_TEXT, "icon", listOf(), "I")
    controlHook(VOICE_TEXT_BUBBLE, "measured", listOf(ANY, "I", "I", "I"), "I")
    controlHook(VOICE_TEXT_BUBBLE, "draw", listOf(ANY, CANVAS), "V")
    controlHook(VOICE_TEXT_BUBBLE, "message", listOf(ANY), ANY)
    controlHook(VOICE_TEXT_BUBBLE, "left", listOf(ANY), "I")
    controlHook(VOICE_TEXT_BUBBLE, "right", listOf(ANY), "I")
    controlHook(VOICE_TEXT_BUBBLE, "outgoing", listOf(ANY), "Z")
    controlMembers(VOICE, "isVoiceOnce()Z", "isRoundOnce()Z", "isVoice()Z", "isRoundVideo()Z", "isOutOwner()Z", "getDocument()$SOUND")
    controlMembers(SOUND, "id:J")
    controlMembers(DRAWABLES, "static msg_text_outlined:I")
    val row = chatMessageRow(chat)
    controlMembers(row.type, "getMessageObject()$VOICE", "getBackgroundDrawableLeft()I", "getBackgroundDrawableRight()I")
    val measure = row.methods.filter { it.isRowMeasure() }.controlSingle("the message row's measuring")
    val draw = row.methods.filter { it.isRowDraw() }.controlSingle("the message row's drawing")
    val height = measure.rowHeight(row.type)
    // Both go in on copies first, so a refusal leaves the app untouched.
    MutableMethod(ImmutableMethod.of(measure)).insertVoiceTextHeight(height)
    MutableMethod(ImmutableMethod.of(draw)).insertVoiceTextDraw()
    writeVoiceTextStubs(row.type, install = false)
    VoiceTextPlan(null, row.type, height)
} catch (refused: PatchException) {
    VoiceTextPlan(refused.message ?: "a voice message can't be told apart")
} catch (failed: RuntimeException) {
    VoiceTextPlan("a voice message can't be told apart (${failed.javaClass.simpleName}: ${failed.message})")
}

private fun Method.isRowMeasure() = origName == "onMeasure" && origParameterTypes == listOf("I", "I") && origReturnType == "V" &&
    !AccessFlags.STATIC.isSet(accessFlags) && implementation != null

private fun Method.isRowDraw() = origName == "onDraw" && origParameterTypes == listOf(CANVAS) && origReturnType == "V" &&
    !AccessFlags.STATIC.isSet(accessFlags) && implementation != null

/**
 * The end of the row's onMeasure: the empty space it keeps under a short last message is its height
 * less the message's own, never under zero, saved in the row for its layout, and then the row takes
 * the width it was offered and that height. Whatever the extension adds before the subtraction is
 * more of that same empty space, so the bubble and all that hangs off it stay where they were.
 */
private fun Method.rowHeight(cell: String): RowHeight {
    val body = controlBody()
    val at = (0..body.size - 7).filter { i ->
        body[i].opcode == Opcode.SUB_INT && body[i + 1].opcode == Opcode.INVOKE_STATIC && body[i + 1].controlRef() == MAX &&
            body[i].namedRegisters()[0] in body[i + 1].namedRegisters() && body[i + 2].opcode == Opcode.MOVE_RESULT &&
            body[i + 3].opcode == Opcode.IPUT && body[i + 3].controlField()?.let { it.definingClass == cell && it.type == "I" } == true &&
            body[i + 3].namedRegisters()[0] == body[i + 2].namedRegisters()[0] &&
            body[i + 4].opcode == Opcode.INVOKE_STATIC && body[i + 4].controlRef() == SPEC_SIZE && body[i + 5].opcode == Opcode.MOVE_RESULT &&
            body[i + 6].opcode == Opcode.INVOKE_VIRTUAL && body[i + 6].controlRef()?.endsWith("->setMeasuredDimension(II)V") == true
    }.controlSingle("the message row's height")
    val (space, height, natural) = body[at].namedRegisters()
    val row = body[at + 3].namedRegisters()[1]
    val widthSpec = body[at + 4].namedRegisters().single()
    val taken = body[at + 6].namedRegisters()
    controlShape(taken == listOf(row, body[at + 5].namedRegisters()[0], height), "the message row no longer takes the height it worked out")
    // Nothing between the hook and those reads may write what the hook reads or answers.
    val written = setOf(space, body[at + 2].namedRegisters()[0])
    controlShape(row !in written && widthSpec !in written && height !in written && body[at + 5].namedRegisters()[0] !in setOf(row, height),
        "the message row reuses its registers before it takes its height")
    controlShape(listOf(row, natural, height, widthSpec).all { it <= 15 } && setOf(row, natural, height, widthSpec).size == 4,
        "the message row's height is out of the hook's reach")
    return RowHeight(at, row, natural, height, widthSpec)
}

/** The extension answers the row's height from here on; both of the message's height sums land on it. */
private fun MutableMethod.insertVoiceTextHeight(site: RowHeight) = addInstructionsAtControlFlowLabel(site.at, """
    invoke-static {v${site.row}, v${site.natural}, v${site.height}, v${site.widthSpec}}, $VOICE_TEXT_MEASURED
    move-result v${site.height}
""")

/** The text is drawn first, in the room under the bubble, where nothing of Telegram's reaches. */
private fun MutableMethod.insertVoiceTextDraw() {
    val self = implementation!!.registerCount - 2
    addInstructions(0, "invoke-static/range {v$self .. v${self + 1}}, $VOICE_TEXT_DRAW")
}

private fun BytecodePatchContext.writeVoiceTextStubs(cell: String, install: Boolean = true) {
    // 1 for a voice message, 2 for a round video, 0 for anything else and for a view-once one.
    writeStub(VOICE_TEXT, "kind", 2, """
        check-cast p0, $VOICE
        invoke-virtual {p0}, $VOICE->isVoiceOnce()Z
        move-result v0
        if-nez v0, :hush_none
        invoke-virtual {p0}, $VOICE->isRoundOnce()Z
        move-result v0
        if-nez v0, :hush_none
        invoke-virtual {p0}, $VOICE->isVoice()Z
        move-result v0
        if-nez v0, :hush_voice
        invoke-virtual {p0}, $VOICE->isRoundVideo()Z
        move-result v0
        if-eqz v0, :hush_none
        const/4 v0, 0x2
        return v0
        :hush_voice
        const/4 v0, 0x1
        return v0
        :hush_none
        const/4 v0, 0x0
        return v0
    """, install)
    writeStub(VOICE_TEXT, "sound", 3, """
        check-cast p0, $VOICE
        invoke-virtual {p0}, $VOICE->getDocument()$SOUND
        move-result-object p0
        if-eqz p0, :hush_none
        iget-wide v0, p0, $SOUND->id:J
        return-wide v0
        :hush_none
        const-wide/16 v0, 0x0
        return-wide v0
    """, install)
    writeStub(VOICE_TEXT, "icon", 1, "sget v0, $DRAWABLES->msg_text_outlined:I\nreturn v0", install)
    writeStub(VOICE_TEXT_BUBBLE, "message", 2, """
        instance-of v0, p0, $cell
        if-eqz v0, :hush_none
        check-cast p0, $cell
        invoke-virtual {p0}, $cell->getMessageObject()$VOICE
        move-result-object v0
        return-object v0
        :hush_none
        const/4 v0, 0x0
        return-object v0
    """, install)
    for ((name, getter) in listOf("left" to "getBackgroundDrawableLeft", "right" to "getBackgroundDrawableRight")) {
        writeStub(VOICE_TEXT_BUBBLE, name, 1, """
            check-cast p0, $cell
            invoke-virtual {p0}, $cell->$getter()I
            move-result p0
            return p0
        """, install)
    }
    writeStub(VOICE_TEXT_BUBBLE, "outgoing", 1, """
        check-cast p0, $VOICE
        invoke-virtual {p0}, $VOICE->isOutOwner()Z
        move-result p0
        return p0
    """, install)
}
