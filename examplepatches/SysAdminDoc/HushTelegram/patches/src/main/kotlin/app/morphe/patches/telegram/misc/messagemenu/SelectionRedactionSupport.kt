/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val SELECTION_REDACTION = "$EXTENSION_PACKAGE/misc/SelectionRedaction;"
internal const val REDACTION_PHOTO = "$SELECTION_REDACTION->photo(Ljava/lang/Object;Landroid/graphics/Canvas;)Z"
internal const val IMAGE_RECEIVER = "Lorg/telegram/messenger/ImageReceiver;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val TEXT = "Ljava/lang/CharSequence;"
private const val CANVAS = "Landroid/graphics/Canvas;"
private const val MESSAGE = "Lorg/telegram/messenger/MessageObject;"
private const val DIALOGS = "Lorg/telegram/messenger/DialogObject;"
private const val TL_MESSAGE = "Lorg/telegram/tgnet/TLRPC\$Message;"
private const val REPLY_HEADER = "Lorg/telegram/tgnet/TLRPC\$MessageReplyHeader;"
private const val USER = "Lorg/telegram/tgnet/TLRPC\$User;"
private const val CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private val BOX = listOf("imageX", "imageY", "imageW", "imageH")

/** The image's drawing, which every photo in a message row goes through. */
internal fun Method.isImageDraw() = origName == "draw" && origReturnType == "Z" &&
    origParameterTypes == listOf(CANVAS, "Lorg/telegram/messenger/ImageReceiver\$BackgroundThreadDrawHolder;")

/**
 * What hiding names in the Screenshot button's pictures reaches, or [missing], why this build's
 * can't: the message row [cell] and date row [service] classes, and the image drawing [draw].
 */
internal class SelectionRedactionSites(
    val missing: String?,
    private val cell: String = "",
    private val service: String = "",
    private val draw: MutableMethod? = null,
) {
    fun apply(context: BytecodePatchContext) {
        context.writeStubs()
        insertPhotoHook(draw!!)
    }

    /** Telegram draws an image itself unless the extension drew something in its place, which it only does into its own picture. */
    private fun insertPhotoHook(target: MutableMethod) {
        val self = target.implementation!!.registerCount - 3
        target.addInstructionsWithLabels(0, """
            invoke-static/range {v$self .. v${self + 1}}, $REDACTION_PHOTO
            move-result v0
            if-eqz v0, :hush_stock
            return v0
        """, ExternalLabel("hush_stock", target.getInstruction(0)))
    }

    private fun BytecodePatchContext.writeStubs() {
        writeStub(SELECTION_REDACTION, "name", 4, """
            invoke-static {p0, p1, p2}, $DIALOGS->getName(IJ)$STRING
            move-result-object v0
            return-object v0
        """)
        for ((name, getter) in listOf("own" to "isOutOwner", "storyReply" to "isReplyToStory", "webpage" to "isWebpage")) {
            writeStub(SELECTION_REDACTION, name, 2, "check-cast p0, $MESSAGE\ninvoke-virtual {p0}, $MESSAGE->$getter()Z\nmove-result v0\nreturn v0")
        }
        for ((name, field) in listOf("replied" to "replyMessageObject:$MESSAGE", "messageText" to "messageText:$TEXT", "caption" to "caption:$TEXT")) {
            writeStub(SELECTION_REDACTION, name, 2, "check-cast p0, $MESSAGE\niget-object v0, p0, $MESSAGE->$field\nreturn-object v0")
        }
        // Without a reply header the message has no one to name, and Telegram's own getter counts on there being one.
        writeStub(SELECTION_REDACTION, "replyName", 2, """
            check-cast p0, $MESSAGE
            iget-object v0, p0, $MESSAGE->messageOwner:$TL_MESSAGE
            if-eqz v0, :none
            iget-object v0, v0, $TL_MESSAGE->reply_to:$REPLY_HEADER
            if-eqz v0, :none
            invoke-virtual {p0}, $MESSAGE->getReplyQuoteNameWithIcon()$TEXT
            move-result-object v0
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """)
        writeStub(SELECTION_REDACTION, "signature", 2, """
            check-cast p0, $MESSAGE
            iget-object v0, p0, $MESSAGE->messageOwner:$TL_MESSAGE
            if-eqz v0, :none
            iget-object v0, v0, $TL_MESSAGE->post_author:$STRING
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """)
        writeStub(SELECTION_REDACTION, "dateRow", 2, """
            instance-of v0, p0, $service
            if-eqz v0, :none
            check-cast p0, $service
            invoke-virtual {p0}, $service->getMessageObject()$MESSAGE
            move-result-object v0
            if-eqz v0, :none
            iget-boolean v0, v0, $MESSAGE->isDateObject:Z
            return v0
            :none
            const/4 v0, 0x0
            return v0
        """)
        writeStub(SELECTION_REDACTION, "rowPhoto", 2, """
            check-cast p0, $cell
            invoke-virtual {p0}, $cell->getAvatarImage()$IMAGE_RECEIVER
            move-result-object v0
            return-object v0
        """)
        writeStub(SELECTION_REDACTION, "ofPerson", 2, """
            check-cast p0, $IMAGE_RECEIVER
            iget-object p0, p0, $IMAGE_RECEIVER->currentParentObject:$OBJECT
            instance-of v0, p0, $USER
            if-nez v0, :yes
            instance-of v0, p0, $CHAT
            :yes
            return v0
        """)
        writeStub(SELECTION_REDACTION, "box", 4, """
            check-cast p0, $IMAGE_RECEIVER
            iget-boolean v0, p0, $IMAGE_RECEIVER->isVisible:Z
            if-nez v0, :shown
            const/4 v0, 0x0
            return-object v0
            :shown
            const/4 v0, 0x4
            new-array v0, v0, [F
            ${BOX.withIndex().joinToString("\n") { (i, side) -> "iget v1, p0, $IMAGE_RECEIVER->$side:F\nconst/4 v2, 0x$i\naput v1, v0, v2" }}
            return-object v0
        """)
    }
}

/**
 * The date row is the one class the chat checks its rows against that has a message and a photo
 * but no album, and the image drawing is ImageReceiver's own, which its plain draw hands over to.
 */
internal fun BytecodePatchContext.resolveSelectionRedaction(chat: String, cell: String): SelectionRedactionSites = try {
    selectionRedaction(chat, cell)
} catch (refused: PatchException) {
    SelectionRedactionSites(refused.message ?: "names in message rows can't be read")
} catch (failed: RuntimeException) {
    SelectionRedactionSites("names in message rows can't be read (${failed.javaClass.simpleName}: ${failed.message})")
}

private fun BytecodePatchContext.selectionRedaction(chat: String, cell: String): SelectionRedactionSites {
    requireStatusMethod("selectionRedaction")
    controlHook(SELECTION_REDACTION, "photo", listOf(OBJECT, CANVAS), "Z")
    controlHook(SELECTION_REDACTION, "name", listOf("I", "J"), STRING)
    for (stub in listOf("own", "storyReply", "webpage", "dateRow", "ofPerson")) controlHook(SELECTION_REDACTION, stub, listOf(OBJECT), "Z")
    for (stub in listOf("replied", "rowPhoto")) controlHook(SELECTION_REDACTION, stub, listOf(OBJECT), OBJECT)
    for (stub in listOf("messageText", "caption", "replyName")) controlHook(SELECTION_REDACTION, stub, listOf(OBJECT), TEXT)
    controlHook(SELECTION_REDACTION, "signature", listOf(OBJECT), STRING)
    controlHook(SELECTION_REDACTION, "box", listOf(OBJECT), "[F")

    controlMembers(DIALOGS, "static getName(IJ)$STRING")
    controlMembers(MESSAGE, "isOutOwner()Z", "isReplyToStory()Z", "isWebpage()Z", "getReplyQuoteNameWithIcon()$TEXT", "replyMessageObject:$MESSAGE",
        "messageText:$TEXT", "caption:$TEXT", "messageOwner:$TL_MESSAGE", "isDateObject:Z")
    controlMembers(TL_MESSAGE, "reply_to:$REPLY_HEADER", "post_author:$STRING")
    controlMembers(IMAGE_RECEIVER, "currentParentObject:$OBJECT", "isVisible:Z", *BOX.map { "$it:F" }.toTypedArray())
    for (type in listOf(USER, CHAT)) controlMembers(type)

    fun ClassDef.has(getter: String, result: String) = methods.any { it.origName == getter && it.parameterTypes.isEmpty() && it.origReturnType == result &&
        AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val checked = tgMutableClassDefBy(chat).methods.flatMap { it.controlBody() }.filter { it.opcode == Opcode.INSTANCE_OF }.mapNotNull { it.controlRef() }.distinct()
    val service = checked.filter { type ->
        val row = tgClassDefByOrNull(type) ?: return@filter false
        row.has("getMessageObject", MESSAGE) && row.has("getAvatarImage", IMAGE_RECEIVER) && row.methods.none { it.origName == "getCurrentMessagesGroup" }
    }.controlSingle("the chat's date row")
    requireReachable("$service->getMessageObject()$MESSAGE", false)
    requireReachable("$cell->getAvatarImage()$IMAGE_RECEIVER", false)

    val images = tgMutableClassDefBy(IMAGE_RECEIVER)
    val draw = images.methods.filter { it.isImageDraw() }.controlSingle("Telegram's image drawing")
    controlShape(!AccessFlags.STATIC.isSet(draw.accessFlags) && draw.localRegisterCount() >= 1, "Telegram's image drawing has no room for the photo check")
    controlShape(ControlFlow.of(draw).normal.none { 0 in it }, "Telegram's image drawing starts in a loop")
    val plain = images.methods.filter { it.origName == "draw" && it.origParameterTypes == listOf(CANVAS) }.controlSingle("Telegram's plain image drawing")
    controlShape(plain.controlBody().any { it.controlRef() == "$IMAGE_RECEIVER->draw(${draw.origParameterTypes.joinToString("")})Z" },
        "Telegram's plain image drawing doesn't go through the full one")
    return SelectionRedactionSites(null, cell, service, draw)
}
