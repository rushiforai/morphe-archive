/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.blocked.MESSAGE_OBJECT
import app.morphe.patches.telegram.misc.blocked.TL_MESSAGE
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers

internal const val VIEW_JSON = "$EXTENSION_PACKAGE/misc/ViewJson;"
private const val VJ_OBJECT = "Ljava/lang/Object;"
private const val VJ_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
internal const val VJ_USER = "Lorg/telegram/tgnet/TLRPC\$User;"
internal const val VJ_USER_FULL = "Lorg/telegram/tgnet/TLRPC\$UserFull;"
internal const val VJ_CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
internal const val VJ_CHAT_FULL = "Lorg/telegram/tgnet/TLRPC\$ChatFull;"
internal const val VJ_GET_USER = "$VJ_CONTROLLER->getUser(Ljava/lang/Long;)$VJ_USER"
internal const val VJ_GET_USER_FULL = "$VJ_CONTROLLER->getUserFull(J)$VJ_USER_FULL"
internal const val VJ_GET_CHAT = "$VJ_CONTROLLER->getChat(Ljava/lang/Long;)$VJ_CHAT"
internal const val VJ_GET_CHAT_FULL = "$VJ_CONTROLLER->getChatFull(J)$VJ_CHAT_FULL"
internal const val VJ_OWNER = "$MESSAGE_OBJECT->messageOwner:$TL_MESSAGE"

/** View JSON (#144): the stubs that hand the extension a message's TL message and a profile's TL objects, or why this build has none. */
internal class ViewJsonPlan(val missing: String?) {
    fun apply(context: BytecodePatchContext) = context.writeViewJsonStubs()
}

/**
 * The menu item rides the message menu's own fill and choose hooks, and the profile row rides Show
 * user and chat IDs' profile menu hook, so all View JSON needs from Telegram are the objects it
 * already holds: a MessageObject's TL message, and MessagesController's stored user and chat and
 * the full details it has loaded. Everything else is read by reflection over the TL classes,
 * which Telegram's build keeps under their schema names.
 */
internal fun BytecodePatchContext.resolveViewJson(): ViewJsonPlan = try {
    requireStatusMethod("viewJson")
    controlHook(VIEW_JSON, "owner", listOf(VJ_OBJECT), VJ_OBJECT)
    for (stub in listOf("user", "userFull", "chat", "chatFull")) controlHook(VIEW_JSON, stub, listOf("I", "J"), VJ_OBJECT)
    controlMembers(MESSAGE_OBJECT, "messageOwner:$TL_MESSAGE")
    controlMembers(VJ_CONTROLLER, "static getInstance(I)$VJ_CONTROLLER", "getUser(Ljava/lang/Long;)$VJ_USER",
        "getUserFull(J)$VJ_USER_FULL", "getChat(Ljava/lang/Long;)$VJ_CHAT", "getChatFull(J)$VJ_CHAT_FULL")
    // Checked before anything changes, so a refusal leaves the app as it was.
    writeViewJsonStubs(install = false)
    ViewJsonPlan(null)
} catch (refused: PatchException) {
    ViewJsonPlan(refused.message ?: "the message's and profile's objects can't be read")
} catch (failed: RuntimeException) {
    ViewJsonPlan("the message's and profile's objects can't be read (${failed.javaClass.simpleName}: ${failed.message})")
}

private fun BytecodePatchContext.writeViewJsonStubs(install: Boolean = true) {
    writeStub(VIEW_JSON, "owner", 1, """
        check-cast p0, $MESSAGE_OBJECT
        iget-object v0, p0, $VJ_OWNER
        return-object v0
    """, install)
    // getUser and getChat take the id boxed; getUserFull and getChatFull take it as is.
    for ((stub, call, boxed) in listOf(Triple("user", VJ_GET_USER, true), Triple("userFull", VJ_GET_USER_FULL, false),
        Triple("chat", VJ_GET_CHAT, true), Triple("chatFull", VJ_GET_CHAT_FULL, false))) {
        writeStub(VIEW_JSON, stub, 5, """
            invoke-static {p0}, $VJ_CONTROLLER->getInstance(I)$VJ_CONTROLLER
            move-result-object v0
        """ + if (boxed) """
            invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
            move-result-object v1
            invoke-virtual {v0, v1}, $call
            move-result-object v0
            return-object v0
        """ else """
            invoke-virtual {v0, p1, p2}, $call
            move-result-object v0
            return-object v0
        """, install)
    }
}
