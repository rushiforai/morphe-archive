/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.util.names.tgClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

internal const val MESSAGE_COMBINE = "$EXTENSION_PACKAGE/misc/MessageCombine;"
private const val OBJECT = "Ljava/lang/Object;"
private const val TEXT = "Ljava/lang/CharSequence;"
private const val LIST = "Ljava/util/ArrayList;"
private const val FONT_SIZE = "Landroid/graphics/Paint\$FontMetricsInt;"
private const val BOX = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
private const val EDITOR = "Lorg/telegram/ui/Components/EditTextBoldCursor;"
private const val MESSAGE = "Lorg/telegram/messenger/MessageObject;"
private const val TL_MESSAGE = "Lorg/telegram/tgnet/TLRPC\$Message;"
private const val DRAWABLES = "Lorg/telegram/messenger/R\$drawable;"
internal const val COMBINE_EDITOR = "$BOX->getEditField()$EDITOR"
internal const val COMBINE_ENTITIES = "$TL_MESSAGE->entities:$LIST"
private const val ICON = "$DRAWABLES->msg_message:I"

/** Combine into my message box: the stubs that read a message's formatting and make it the box's, or why this build has none. */
internal class MessageCombinePlan(val missing: String?, val styles: String = "", private val write: BytecodePatchContext.() -> Unit = {}) {
    fun apply(context: BytecodePatchContext) = context.write()
}

/**
 * The button rides the selection bar's hooks and Ask assistant's box stubs. What it needs of its own
 * is the method that turns a message's entities into the message box's formatting, the one Telegram
 * opens a message for editing with: the message bar's only static method that takes a font size, the
 * text and the entities and returns text.
 */
internal fun BytecodePatchContext.resolveMessageCombine(chat: String): MessageCombinePlan = try {
    requireStatusMethod("messageCombine")
    controlHook(MESSAGE_COMBINE, "entities", listOf(OBJECT), LIST)
    controlHook(MESSAGE_COMBINE, "styled", listOf(OBJECT, TEXT, LIST), TEXT)
    controlHook(MESSAGE_COMBINE, "icon", listOf(), "I")
    controlMembers(MESSAGE, "messageOwner:$TL_MESSAGE")
    controlMembers(TL_MESSAGE, "entities:$LIST")
    controlMembers(BOX, "getEditField()$EDITOR")
    controlMembers(DRAWABLES, "static msg_message:I")
    val field = messageBoxField(chat)
    val styles = messageBoxStyles()
    fun BytecodePatchContext.stubs(install: Boolean) {
        writeStub(MESSAGE_COMBINE, "entities", 2, """
            check-cast p0, $MESSAGE
            iget-object v0, p0, $MESSAGE->messageOwner:$TL_MESSAGE
            if-eqz v0, :hush_none
            iget-object v0, v0, $COMBINE_ENTITIES
            return-object v0
            :hush_none
            const/4 v0, 0x0
            return-object v0
        """, install)
        writeStub(MESSAGE_COMBINE, "styled", 4, """
            check-cast p0, $chat
            iget-object v0, p0, $field
            if-eqz v0, :hush_none
            invoke-virtual {v0}, $COMBINE_EDITOR
            move-result-object v0
            if-eqz v0, :hush_none
            ${styles.call("v0", "p1", "p2")}
            move-result-object v0
            return-object v0
            :hush_none
            const/4 v0, 0x0
            return-object v0
        """, install)
        writeStub(MESSAGE_COMBINE, "icon", 1, """
            sget v0, $ICON
            return v0
        """, install)
    }
    // Checked before anything changes, so a refusal leaves the app as it was.
    stubs(install = false)
    MessageCombinePlan(null, styles.signature) { stubs(install = true) }
} catch (refused: PatchException) {
    MessageCombinePlan(refused.message ?: "the message box's formatting can't be made")
} catch (failed: RuntimeException) {
    MessageCombinePlan("the message box's formatting can't be made (${failed.javaClass.simpleName}: ${failed.message})")
}

/** Telegram's own entities to message box formatting, whatever order the build takes its three arguments in. */
internal class MessageBoxStyles(private val method: Method) {
    val signature = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})$TEXT"

    /** The call for the box in [editor], which is left holding its font size, [text] and [entities]. */
    fun call(editor: String, text: String, entities: String): String {
        val registers = method.parameterTypes.map { when (it.toString()) { FONT_SIZE -> editor; LIST -> entities; else -> text } }
        return """
            invoke-virtual {$editor}, Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;
            move-result-object $editor
            invoke-virtual {$editor}, Landroid/graphics/Paint;->getFontMetricsInt()$FONT_SIZE
            move-result-object $editor
            invoke-static {${registers.joinToString()}}, $signature
        """.trimIndent()
    }
}

internal fun BytecodePatchContext.messageBoxStyles(): MessageBoxStyles {
    val bar = tgClassDefByOrNull(BOX)
    controlShape(bar != null, "the message bar is missing")
    return MessageBoxStyles(bar!!.methods.filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && AccessFlags.PUBLIC.isSet(method.accessFlags) && method.returnType == TEXT &&
            method.parameterTypes.map { it.toString() }.sorted() == listOf(FONT_SIZE, TEXT, LIST).sorted()
    }.controlSingle("the message box's formatting"))
}
