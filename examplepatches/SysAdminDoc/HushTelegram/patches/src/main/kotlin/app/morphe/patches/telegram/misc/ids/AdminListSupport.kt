/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.ids

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags

internal const val ADMIN_LIST = "$EXTENSION_PACKAGE/misc/AdminList;"
private const val AL_OBJECT = "Ljava/lang/Object;"
private const val AL_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
private const val AL_USER = "Lorg/telegram/tgnet/TLRPC\$User;"
private const val AL_CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private const val AL_CHAT_FULL = "Lorg/telegram/tgnet/TLRPC\$ChatFull;"
internal const val AL_REQUEST = "Lorg/telegram/tgnet/TLRPC\$TL_channels_getParticipants;"
internal const val AL_FILTER = "Lorg/telegram/tgnet/TLRPC\$ChannelParticipantsFilter;"
internal const val AL_ADMINS = "Lorg/telegram/tgnet/TLRPC\$TL_channelParticipantsAdmins;"
internal const val AL_INPUT_CHANNEL = "Lorg/telegram/tgnet/TLRPC\$InputChannel;"
internal const val AL_CALLBACK = "Lorg/telegram/tgnet/RequestDelegate;"
internal const val AL_ERROR = "Lorg/telegram/tgnet/TLRPC\$TL_error;"
private const val AL_TL_OBJECT = "Lorg/telegram/tgnet/TLObject;"
private const val AL_CONNECTIONS = "Lorg/telegram/tgnet/ConnectionsManager;"
private const val AL_CALLBACK_RUN = "run($AL_TL_OBJECT$AL_ERROR)V"

/** The Telegram classes the administrators list's stubs name. Fixture tests load these alongside the profile. */
internal val ADMIN_LIST_TYPES = setOf(AL_REQUEST, AL_FILTER, AL_ADMINS, AL_INPUT_CHANNEL, AL_CALLBACK, AL_ERROR, AL_TL_OBJECT)

/** Administrators (#143): the stubs that read a chat and ask for its admins, or why this build has none. */
internal class AdminListPlan(val missing: String?) {
    fun apply(context: BytecodePatchContext) = context.writeAdminListStubs()
}

/**
 * The row rides Show user and chat IDs' profile menu hook, so all the list needs from Telegram
 * is what it already keeps (the stored chat and user and the loaded full chat) and one request:
 * channels.getParticipants with the admins filter, built and sent the way Delete account sends
 * its request, through ConnectionsManager with Telegram's request callback. The answer's admins,
 * titles and rights are read by reflection over the TL classes, which keep their schema names.
 */
internal fun BytecodePatchContext.resolveAdminList(): AdminListPlan = try {
    // Its status method is required with the others in resolveLocalIds: an extension without it refuses the whole patch.
    for (stub in listOf("chat", "chatFull", "user", "request")) controlHook(ADMIN_LIST, stub, listOf("I", "J"), AL_OBJECT)
    controlHook(ADMIN_LIST, "requestDelegate", emptyList(), "Ljava/lang/Class;")
    controlHook(ADMIN_LIST, "sendRequest", listOf("I", AL_OBJECT, AL_OBJECT), "Z")
    controlHook(ADMIN_LIST, "errorText", listOf(AL_OBJECT), "Ljava/lang/String;")
    controlMembers(AL_CONTROLLER, "static getInstance(I)$AL_CONTROLLER", "getUser(Ljava/lang/Long;)$AL_USER",
        "getChat(Ljava/lang/Long;)$AL_CHAT", "getChatFull(J)$AL_CHAT_FULL", "getInputChannel(J)$AL_INPUT_CHANNEL")
    controlMembers(AL_REQUEST, "<init>()V", "channel:$AL_INPUT_CHANNEL", "filter:$AL_FILTER", "offset:I", "limit:I")
    controlMembers(AL_ADMINS, "<init>()V")
    controlMembers(AL_ERROR, "text:Ljava/lang/String;")
    controlMembers(AL_CONNECTIONS, "static getInstance(I)$AL_CONNECTIONS", "sendRequest($AL_TL_OBJECT${AL_CALLBACK}I)I")
    // The extension answers with a Proxy that knows only the callback's one method.
    val callback = tgClassDefByOrNull(AL_CALLBACK)
    controlShape(callback != null && AccessFlags.PUBLIC.isSet(callback.accessFlags) &&
        AccessFlags.INTERFACE.isSet(callback.accessFlags) &&
        callback.methods.map { "${it.origName}${it.origDescriptor}" } == listOf(AL_CALLBACK_RUN),
        "Telegram's request callback changed")
    // Checked before anything changes, so a refusal leaves the app as it was.
    writeAdminListStubs(install = false)
    AdminListPlan(null)
} catch (refused: PatchException) {
    AdminListPlan(refused.message ?: "the chat's admins can't be asked for")
} catch (failed: RuntimeException) {
    AdminListPlan("the chat's admins can't be asked for (${failed.javaClass.simpleName}: ${failed.message})")
}

private fun BytecodePatchContext.writeAdminListStubs(install: Boolean = true) {
    // getUser and getChat take the id boxed; getChatFull takes it as is.
    for ((stub, call, boxed) in listOf(Triple("chat", "getChat(Ljava/lang/Long;)$AL_CHAT", true),
        Triple("user", "getUser(Ljava/lang/Long;)$AL_USER", true), Triple("chatFull", "getChatFull(J)$AL_CHAT_FULL", false))) {
        writeStub(ADMIN_LIST, stub, 5, """
            invoke-static {p0}, $AL_CONTROLLER->getInstance(I)$AL_CONTROLLER
            move-result-object v0
        """ + if (boxed) """
            invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
            move-result-object v1
            invoke-virtual {v0, v1}, $AL_CONTROLLER->$call
            move-result-object v0
            return-object v0
        """ else """
            invoke-virtual {v0, p1, p2}, $AL_CONTROLLER->$call
            move-result-object v0
            return-object v0
        """, install)
    }
    // The admins filter, from the first admin, as many as one answer holds.
    writeStub(ADMIN_LIST, "request", 6, """
        invoke-static {p0}, $AL_CONTROLLER->getInstance(I)$AL_CONTROLLER
        move-result-object v0
        invoke-virtual {v0, p1, p2}, $AL_CONTROLLER->getInputChannel(J)$AL_INPUT_CHANNEL
        move-result-object v0
        new-instance v1, $AL_REQUEST
        invoke-direct {v1}, $AL_REQUEST-><init>()V
        iput-object v0, v1, $AL_REQUEST->channel:$AL_INPUT_CHANNEL
        new-instance v2, $AL_ADMINS
        invoke-direct {v2}, $AL_ADMINS-><init>()V
        iput-object v2, v1, $AL_REQUEST->filter:$AL_FILTER
        const/4 v2, 0x0
        iput v2, v1, $AL_REQUEST->offset:I
        const/16 v2, 0xc8
        iput v2, v1, $AL_REQUEST->limit:I
        return-object v1
    """, install)
    writeStub(ADMIN_LIST, "requestDelegate", 1, """
        const-class v0, $AL_CALLBACK
        return-object v0
    """, install)
    writeStub(ADMIN_LIST, "sendRequest", 5, """
        invoke-static {p0}, $AL_CONNECTIONS->getInstance(I)$AL_CONNECTIONS
        move-result-object v0
        check-cast p1, $AL_TL_OBJECT
        check-cast p2, $AL_CALLBACK
        const/4 v1, 0x0
        invoke-virtual {v0, p1, p2, v1}, $AL_CONNECTIONS->sendRequest($AL_TL_OBJECT${AL_CALLBACK}I)I
        const/4 v0, 0x1
        return v0
    """, install)
    writeStub(ADMIN_LIST, "errorText", 1, """
        check-cast p0, $AL_ERROR
        iget-object p0, p0, $AL_ERROR->text:Ljava/lang/String;
        return-object p0
    """, install)
}
