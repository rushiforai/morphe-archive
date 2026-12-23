/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.mymessages

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload

internal const val DELETE_MINE = "$EXTENSION_PACKAGE/misc/DeleteMine;"
/** DeleteMine.ITEM: the extension's Delete my messages here number in the chat's menu at the top. */
internal const val DELETE_MINE_ITEM = -98
private const val HOST_OBJECT = "Ljava/lang/Object;"
private const val HOST_ACTIVITY = "Landroid/app/Activity;"
private const val HOST_LIST = "Ljava/util/ArrayList;"
private const val HOST_STRING = "Ljava/lang/String;"
private const val HOST_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
private const val HOST_CONFIG = "Lorg/telegram/messenger/UserConfig;"
private const val HOST_TLRPC = "Lorg/telegram/tgnet/TLRPC\$"
private const val HOST_TL_OBJECT = "Lorg/telegram/tgnet/TLObject;"
private const val HOST_CONNECTIONS = "Lorg/telegram/tgnet/ConnectionsManager;"

/** What a job of ours sends to Telegram's server and reads out of the answer, which the extension calls by name. */
internal fun BytecodePatchContext.requireServerCalls() {
    controlMembers(HOST_CONNECTIONS, "static getInstance(I)$HOST_CONNECTIONS",
        "sendRequest(${HOST_TL_OBJECT}Lorg/telegram/tgnet/RequestDelegate;I)I", "cancelRequest(IZ)V")
    controlMembers("${HOST_TLRPC}TL_error;", "code:I", "text:$HOST_STRING")
    controlMembers("${HOST_TLRPC}Peer;", "user_id:J", "chat_id:J", "channel_id:J")
    controlMembers("${HOST_TLRPC}InputPeer;", "user_id:J", "chat_id:J", "channel_id:J")
    controlMembers(HOST_CONTROLLER, "static getInstance(I)$HOST_CONTROLLER")
    controlMembers(HOST_CONFIG, "static getInstance(I)$HOST_CONFIG", "getClientUserId()J")
}

/**
 * Delete my messages here in the chat's menu at the top. It needs the search by sender, both
 * deletions, Telegram's own removal of messages from the phone and a supergroup's count of changes,
 * and each is checked here, so a build without one of them never gets the switch.
 */
internal fun BytecodePatchContext.resolveDeleteMine(site: MyMessagesSite): String {
    requireStatusMethod("deleteMine")
    controlHook(DELETE_MINE, "account", listOf(HOST_OBJECT), "I")
    controlHook(DELETE_MINE, "activity", listOf(HOST_OBJECT), HOST_ACTIVITY)
    val base = screenBase(site.chat)
    controlShape(base != null, "the chat screen's base class is missing")
    controlMembers(base!!, "getParentActivity()$HOST_ACTIVITY")
    val clicks = site.header.delegate.controlBody()
    controlShape(clicks.filterIsInstance<SwitchPayload>().none { p -> p.switchElements.any { it.key == DELETE_MINE_ITEM } } &&
        clicks.none { (it as? NarrowLiteralInstruction)?.narrowLiteral == DELETE_MINE_ITEM },
        "the header menu already uses Delete my messages here's number")

    requireServerCalls()
    controlMembers("${HOST_TLRPC}TL_messages_search;", "<init>()V", "flags:I", "peer:${HOST_TLRPC}InputPeer;", "from_id:${HOST_TLRPC}InputPeer;",
        "q:$HOST_STRING", "filter:${HOST_TLRPC}MessagesFilter;", "offset_id:I", "limit:I")
    controlMembers("${HOST_TLRPC}TL_inputPeerSelf;", "<init>()V")
    controlMembers("${HOST_TLRPC}TL_inputMessagesFilterEmpty;", "<init>()V")
    controlMembers("${HOST_TLRPC}messages_Messages;", "messages:$HOST_LIST", "count:I")
    controlMembers("${HOST_TLRPC}Message;", "id:I", "date:I", "from_id:${HOST_TLRPC}Peer;", "peer_id:${HOST_TLRPC}Peer;",
        "action:${HOST_TLRPC}MessageAction;")
    controlMembers("${HOST_TLRPC}TL_channels_deleteMessages;", "<init>()V", "channel:${HOST_TLRPC}InputChannel;", "id:$HOST_LIST")
    controlMembers("${HOST_TLRPC}TL_messages_deleteMessages;", "<init>()V", "revoke:Z", "id:$HOST_LIST")
    controlMembers("${HOST_TLRPC}TL_messages_affectedMessages;", "pts:I", "pts_count:I")
    controlMembers("${HOST_TLRPC}InputChannel;", "channel_id:J")
    controlMembers("${HOST_TLRPC}Chat;", "title:$HOST_STRING")
    controlMembers(HOST_CONTROLLER, "getChat(Ljava/lang/Long;)${HOST_TLRPC}Chat;", "getInputPeer(J)${HOST_TLRPC}InputPeer;",
        "getInputChannel(J)${HOST_TLRPC}InputChannel;", "processNewChannelDifferenceParams(IIJ)V",
        "deleteMessages($HOST_LIST$HOST_LIST${HOST_TLRPC}EncryptedChat;JZIZJ${HOST_TL_OBJECT}I)V")
    // Built once without going in, so a refusal leaves every stub as it was.
    writeDeleteMineStubs(site, base, install = false)
    return base
}

internal fun BytecodePatchContext.writeDeleteMineStubs(site: MyMessagesSite, base: String, install: Boolean) {
    writeStub(DELETE_MINE, "account", 2, """
        check-cast p0, ${site.chat}
        invoke-virtual {p0}, ${site.header.accountGetter}
        move-result v0
        return v0
    """, install)
    writeStub(DELETE_MINE, "activity", 2, """
        check-cast p0, ${site.chat}
        invoke-virtual {p0}, $base->getParentActivity()$HOST_ACTIVITY
        move-result-object v0
        return-object v0
    """, install)
}
