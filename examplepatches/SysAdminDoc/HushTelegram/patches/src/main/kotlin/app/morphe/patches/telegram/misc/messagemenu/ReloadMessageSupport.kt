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
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags

internal const val MESSAGE_RELOAD = "$EXTENSION_PACKAGE/misc/MessageReload;"
private const val RL_OBJECT = "Ljava/lang/Object;"
private const val RL_LIST = "Ljava/util/ArrayList;"
private const val RL_TL_OBJECT = "Lorg/telegram/tgnet/TLObject;"
private const val RL_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
private const val RL_CONNECTIONS = "Lorg/telegram/tgnet/ConnectionsManager;"
private const val RL_DRAWABLES = "Lorg/telegram/messenger/R\$drawable;"
private const val RL_ERROR = "Lorg/telegram/tgnet/TLRPC\$TL_error;"
private const val RL_INPUT_CHANNEL = "Lorg/telegram/tgnet/TLRPC\$InputChannel;"
internal const val RL_CALLBACK = "Lorg/telegram/tgnet/RequestDelegate;"
internal const val RL_CHANNEL_REQUEST = "Lorg/telegram/tgnet/TLRPC\$TL_channels_getMessages;"
internal const val RL_REQUEST = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getMessages;"
internal const val RL_CHANNEL_EDIT = "Lorg/telegram/tgnet/tl/TL_update\$TL_updateEditChannelMessage;"
internal const val RL_EDIT = "Lorg/telegram/tgnet/tl/TL_update\$TL_updateEditMessage;"
internal const val RL_PROCESS = "$RL_CONTROLLER->processUpdateArray($RL_LIST$RL_LIST${RL_LIST}ZI)Z"
private const val RL_SEND = "sendRequest($RL_TL_OBJECT${RL_CALLBACK}I)I"

/** The Telegram classes Reload this message's stubs name. Fixture tests load these beside the message menu. */
internal val RELOAD_TYPES = setOf(RL_CONTROLLER, RL_CONNECTIONS, RL_TL_OBJECT, RL_ERROR, RL_INPUT_CHANNEL, RL_CALLBACK,
    RL_CHANNEL_REQUEST, RL_REQUEST, RL_CHANNEL_EDIT, RL_EDIT)

/** Reload this message: the stubs that ask for a message again and hand it over as an edit, or why this build has none. */
internal class ReloadMessagePlan(val missing: String?) {
    fun apply(context: BytecodePatchContext) = context.writeReloadMessageStubs()
}

/**
 * The menu item rides the message menu's own fill and choose hooks. It asks with the request
 * Telegram reloads messages with, channels.getMessages in a channel or supergroup and
 * messages.getMessages elsewhere. Telegram's own reload would store an empty message for one that's
 * gone, so the answer goes in as edit updates instead, through processUpdateArray on the thread
 * Telegram calls back on: the one its updates run on.
 */
internal fun BytecodePatchContext.resolveReloadMessage(): ReloadMessagePlan = try {
    requireStatusMethod("reloadMessage")
    controlHook(MESSAGE_RELOAD, "apart", listOf(RL_OBJECT), "Z")
    controlHook(MESSAGE_RELOAD, "channel", listOf(RL_OBJECT), "J")
    controlHook(MESSAGE_RELOAD, "request", listOf("I", "J", RL_LIST), RL_OBJECT)
    controlHook(MESSAGE_RELOAD, "requestDelegate", emptyList(), "Ljava/lang/Class;")
    controlHook(MESSAGE_RELOAD, "sendRequest", listOf("I", RL_OBJECT, RL_OBJECT), "Z")
    controlHook(MESSAGE_RELOAD, "edited", listOf("I", "Z", RL_LIST, RL_LIST, RL_LIST), "Z")
    controlHook(MESSAGE_RELOAD, "icon", emptyList(), "I")
    controlMembers(MESSAGE_OBJECT, "scheduled:Z", "isQuickReply()Z", "messageOwner:$TL_MESSAGE", "static getChannelId($TL_MESSAGE)J")
    controlMembers(TL_MESSAGE, "send_state:I", "ephemeralReceiverBotId:J")
    controlMembers(RL_CONTROLLER, "static getInstance(I)$RL_CONTROLLER", "getInputChannel(J)$RL_INPUT_CHANNEL", RL_PROCESS.substringAfter("->"))
    controlMembers(RL_CHANNEL_REQUEST, "<init>()V", "channel:$RL_INPUT_CHANNEL", "id:$RL_LIST")
    controlMembers(RL_REQUEST, "<init>()V", "id:$RL_LIST")
    for (edit in listOf(RL_CHANNEL_EDIT, RL_EDIT)) controlMembers(edit, "<init>()V", "message:$TL_MESSAGE")
    controlMembers(RL_CONNECTIONS, "static getInstance(I)$RL_CONNECTIONS", RL_SEND)
    controlMembers(RL_DRAWABLES, "static msg_retry:I")
    // The extension answers with a Proxy that knows only the callback's one method.
    val callback = tgClassDefByOrNull(RL_CALLBACK)
    controlShape(callback != null && AccessFlags.PUBLIC.isSet(callback.accessFlags) && AccessFlags.INTERFACE.isSet(callback.accessFlags) &&
        callback.methods.map { "${it.origName}${it.origDescriptor}" } == listOf("run($RL_TL_OBJECT$RL_ERROR)V"),
        "Telegram's request callback changed")
    // Checked before anything changes, so a refusal leaves the app as it was.
    writeReloadMessageStubs(install = false)
    ReloadMessagePlan(null)
} catch (refused: PatchException) {
    ReloadMessagePlan(refused.message ?: "a message can't be asked for again")
} catch (failed: RuntimeException) {
    ReloadMessagePlan("a message can't be asked for again (${failed.javaClass.simpleName}: ${failed.message})")
}

private fun BytecodePatchContext.writeReloadMessageStubs(install: Boolean = true) {
    fun stub(name: String, registers: Int, smali: String) = writeStub(MESSAGE_RELOAD, name, registers, smali, install)
    // Scheduled messages and quick replies have numbers of their own, one only a bot shows you isn't
    // on the server at all, and one being sent or edited has a send state other than 0.
    stub("apart", 5, """
        check-cast p0, $MESSAGE_OBJECT
        iget-boolean v0, p0, $MESSAGE_OBJECT->scheduled:Z
        if-nez v0, :hush_apart
        invoke-virtual {p0}, $MESSAGE_OBJECT->isQuickReply()Z
        move-result v0
        if-nez v0, :hush_apart
        iget-object p0, p0, $MESSAGE_OBJECT->messageOwner:$TL_MESSAGE
        iget v0, p0, $TL_MESSAGE->send_state:I
        if-nez v0, :hush_apart
        iget-wide v0, p0, $TL_MESSAGE->ephemeralReceiverBotId:J
        const-wide/16 v2, 0x0
        cmp-long v0, v0, v2
        if-nez v0, :hush_apart
        const/4 v0, 0x0
        return v0
        :hush_apart
        const/4 v0, 0x1
        return v0
    """)
    stub("channel", 3, """
        check-cast p0, $MESSAGE_OBJECT
        iget-object p0, p0, $MESSAGE_OBJECT->messageOwner:$TL_MESSAGE
        invoke-static {p0}, $MESSAGE_OBJECT->getChannelId($TL_MESSAGE)J
        move-result-wide v0
        return-wide v0
    """)
    stub("request", 6, """
        const-wide/16 v0, 0x0
        cmp-long v0, p1, v0
        if-eqz v0, :hush_chat
        invoke-static {p0}, $RL_CONTROLLER->getInstance(I)$RL_CONTROLLER
        move-result-object v0
        invoke-virtual {v0, p1, p2}, $RL_CONTROLLER->getInputChannel(J)$RL_INPUT_CHANNEL
        move-result-object v0
        new-instance v1, $RL_CHANNEL_REQUEST
        invoke-direct {v1}, $RL_CHANNEL_REQUEST-><init>()V
        iput-object v0, v1, $RL_CHANNEL_REQUEST->channel:$RL_INPUT_CHANNEL
        iput-object p3, v1, $RL_CHANNEL_REQUEST->id:$RL_LIST
        return-object v1
        :hush_chat
        new-instance v1, $RL_REQUEST
        invoke-direct {v1}, $RL_REQUEST-><init>()V
        iput-object p3, v1, $RL_REQUEST->id:$RL_LIST
        return-object v1
    """)
    stub("requestDelegate", 1, "const-class v0, $RL_CALLBACK\nreturn-object v0")
    stub("sendRequest", 5, """
        invoke-static {p0}, $RL_CONNECTIONS->getInstance(I)$RL_CONNECTIONS
        move-result-object v0
        check-cast p1, $RL_TL_OBJECT
        check-cast p2, $RL_CALLBACK
        const/4 v1, 0x0
        invoke-virtual {v0, p1, p2, v1}, $RL_CONNECTIONS->$RL_SEND
        const/4 v0, 0x1
        return v0
    """)
    // One edit update a message, the kind its chat has, then all of them the way Telegram handles a batch.
    stub("edited", 12, """
        new-instance v0, $RL_LIST
        invoke-direct {v0}, $RL_LIST-><init>()V
        invoke-virtual {p2}, $RL_LIST->size()I
        move-result v1
        const/4 v2, 0x0
        :hush_next
        if-ge v2, v1, :hush_all
        invoke-virtual {p2, v2}, $RL_LIST->get(I)Ljava/lang/Object;
        move-result-object v3
        check-cast v3, $TL_MESSAGE
        if-eqz p1, :hush_chat
        new-instance v4, $RL_CHANNEL_EDIT
        invoke-direct {v4}, $RL_CHANNEL_EDIT-><init>()V
        iput-object v3, v4, $RL_CHANNEL_EDIT->message:$TL_MESSAGE
        goto :hush_add
        :hush_chat
        new-instance v4, $RL_EDIT
        invoke-direct {v4}, $RL_EDIT-><init>()V
        iput-object v3, v4, $RL_EDIT->message:$TL_MESSAGE
        :hush_add
        invoke-virtual {v0, v4}, $RL_LIST->add(Ljava/lang/Object;)Z
        add-int/lit8 v2, v2, 0x1
        goto :hush_next
        :hush_all
        invoke-static {p0}, $RL_CONTROLLER->getInstance(I)$RL_CONTROLLER
        move-result-object v1
        move-object v2, v0
        move-object v3, p3
        move-object v4, p4
        const/4 v5, 0x0
        const/4 v6, 0x0
        invoke-virtual/range {v1 .. v6}, $RL_PROCESS
        move-result v0
        return v0
    """)
    stub("icon", 1, "sget v0, $RL_DRAWABLES->msg_retry:I\nreturn v0")
}
