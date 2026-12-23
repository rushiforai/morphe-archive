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
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.patches.telegram.misc.mymessages.requireServerCalls
import app.morphe.util.names.origString
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.superclassChain
import com.android.tools.smali.dexlib2.AccessFlags

internal const val ASSISTANT = "$EXTENSION_PACKAGE/misc/Assistant;"
private const val AS_OBJECT = "Ljava/lang/Object;"
private const val AS_TEXT = "Ljava/lang/CharSequence;"
private const val AS_BOX = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
private const val AS_DRAWABLES = "Lorg/telegram/messenger/R\$drawable;"
private const val AS_TLRPC = "Lorg/telegram/tgnet/TLRPC\$"
private const val AS_STRING = "Ljava/lang/String;"
private const val AS_LIST = "Ljava/util/ArrayList;"
private const val AS_LONG = "Ljava/lang/Long;"
private const val AS_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
internal const val AS_GET_TEXT = "$AS_BOX->getFieldText()$AS_TEXT"
internal const val AS_SET_TEXT = "$AS_BOX->setFieldText($AS_TEXT)V"
internal const val AS_ICON = "$AS_DRAWABLES->msg2_ask_question:I"

/** Ask assistant (#133): the stubs that read and fill the chat's message box, or why this build has none. */
internal class AssistantPlan(val missing: String?, private val box: String = "", private val chat: String = "") {
    fun apply(context: BytecodePatchContext) = context.writeAssistantStubs(chat, box)
}

/**
 * The item rides the message menu's fill and choose hooks and the selection bar's, and everything it
 * reads of a message comes through the menu's own stubs. What it needs of its own is the message box
 * of [chat], the menu's chat screen, so an answer can go in there as a draft.
 */
internal fun BytecodePatchContext.resolveAssistant(chat: String): AssistantPlan = try {
    requireStatusMethod("assistant")
    controlHook(ASSISTANT, "boxText", listOf(AS_OBJECT), AS_TEXT)
    controlHook(ASSISTANT, "fillBox", listOf(AS_OBJECT, AS_TEXT), "Z")
    controlHook(ASSISTANT, "icon", listOf(), "I")
    controlMembers(AS_BOX, "getFieldText()$AS_TEXT", "setFieldText($AS_TEXT)V")
    controlMembers(AS_DRAWABLES, "static msg2_ask_question:I")
    val box = messageBoxField(chat)
    // Checked before anything changes, so a refusal leaves the app as it was.
    writeAssistantStubs(chat, box, install = false)
    AssistantPlan(null, box, chat)
} catch (refused: PatchException) {
    AssistantPlan(refused.message ?: "the chat's message box can't be read")
} catch (failed: RuntimeException) {
    AssistantPlan("the chat's message box can't be read (${failed.javaClass.simpleName}: ${failed.message})")
}

/**
 * Ask assistant about a chat's unread part asks the server for its history and reads the answer and
 * the chat's own no-saving marks by name, so every one of them is checked here. Returns why this
 * build can't, or null when it can.
 */
internal fun BytecodePatchContext.resolveAssistantUnread(): String? = try {
    requireStatusMethod("assistantUnread")
    requireServerCalls()
    controlMembers("${AS_TLRPC}TL_messages_getHistory;", "<init>()V", "peer:${AS_TLRPC}InputPeer;", "offset_id:I", "min_id:I", "limit:I")
    controlMembers("${AS_TLRPC}messages_Messages;", "messages:$AS_LIST", "users:$AS_LIST", "chats:$AS_LIST")
    controlMembers("${AS_TLRPC}Message;", "id:I", "message:$AS_STRING", "out:Z", "post:Z", "noforwards:Z", "from_id:${AS_TLRPC}Peer;",
        "peer_id:${AS_TLRPC}Peer;", "action:${AS_TLRPC}MessageAction;", "media:${AS_TLRPC}MessageMedia;")
    controlMembers("${AS_TLRPC}MessageMedia;", "ttl_seconds:I")
    controlMembers("${AS_TLRPC}Dialog;", "unread_count:I", "read_inbox_max_id:I")
    controlMembers("${AS_TLRPC}Chat;", "id:J", "title:$AS_STRING", "forum:Z", "monoforum:Z", "noforwards:Z")
    controlMembers("${AS_TLRPC}User;", "id:J", "first_name:$AS_STRING", "last_name:$AS_STRING", "bot_forum_view:Z")
    controlMembers("${AS_TLRPC}UserFull;", "noforwards_my_enabled:Z", "noforwards_peer_enabled:Z")
    controlMembers("${AS_TLRPC}TL_users_getFullUser;", "<init>()V", "id:${AS_TLRPC}InputUser;")
    controlMembers("${AS_TLRPC}TL_users_userFull;", "full_user:${AS_TLRPC}UserFull;")
    controlMembers(AS_CONTROLLER, "getInputPeer(J)${AS_TLRPC}InputPeer;", "getInputUser(J)${AS_TLRPC}InputUser;",
        "getChat($AS_LONG)${AS_TLRPC}Chat;", "getUser($AS_LONG)${AS_TLRPC}User;", "getUserFull(J)${AS_TLRPC}UserFull;",
        "blockePeers:Lorg/telegram/messenger/support/LongSparseIntArray;")
    controlMembers("Lorg/telegram/messenger/support/LongSparseIntArray;", "indexOfKey(J)I")
    null
} catch (refused: PatchException) {
    refused.message ?: "a chat's unread messages can't be asked for"
} catch (failed: RuntimeException) {
    "a chat's unread messages can't be asked for (${failed.javaClass.simpleName}: ${failed.message})"
}

/** The [chat] screen's own message box. */
internal fun BytecodePatchContext.messageBoxField(chat: String): String {
    val screen = tgClassDefByOrNull(chat)
    controlShape(screen != null, "the chat screen is missing")
    // The screen builds its box as a subclass of its own, so the field is known by what its type extends.
    val box = screen!!.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && AS_BOX in superclassChain(it.type) }
        .controlSingle("the chat's message box").origString()
    requireReachable(box, static = false)
    return box
}

private fun BytecodePatchContext.writeAssistantStubs(chat: String, box: String, install: Boolean = true) {
    writeStub(ASSISTANT, "boxText", 2, """
        check-cast p0, $chat
        iget-object v0, p0, $box
        if-eqz v0, :hush_none
        invoke-virtual {v0}, $AS_GET_TEXT
        move-result-object v0
        return-object v0
        :hush_none
        const/4 v0, 0x0
        return-object v0
    """, install)
    writeStub(ASSISTANT, "fillBox", 3, """
        check-cast p0, $chat
        iget-object v0, p0, $box
        if-eqz v0, :hush_none
        invoke-virtual {v0, p1}, $AS_SET_TEXT
        const/4 v0, 0x1
        return v0
        :hush_none
        const/4 v0, 0x0
        return v0
    """, install)
    writeStub(ASSISTANT, "icon", 1, """
        sget v0, $AS_ICON
        return v0
    """, install)
}
