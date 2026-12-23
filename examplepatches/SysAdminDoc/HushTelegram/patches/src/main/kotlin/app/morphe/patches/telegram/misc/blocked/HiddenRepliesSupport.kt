/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.blocked

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers

private const val REPLIES_OBJECT = "Ljava/lang/Object;"
private const val REPLY_HEADER = "Lorg/telegram/tgnet/TLRPC\$MessageReplyHeader;"
private const val MESSAGE_ACTION = "Lorg/telegram/tgnet/TLRPC\$MessageAction;"
private const val OTHER_CHAT = "reply_to_peer_id:Lorg/telegram/tgnet/TLRPC\$Peer;"

/**
 * What a message has to say for Hide replies to them too: whether it's the reader's own, whether
 * it's something a person wrote and not a service line, and the ID it answers. The open chat's
 * type test and the notification skip already ask about every message, so this adds no hook.
 *
 * A topic's messages all answer the service line that opened it, which is why a service line never
 * counts. The ID is only for a message whose answered one hasn't been filled in yet, and an answer
 * to another chat's message has that chat's ID, so it reads as 0.
 */
internal fun BytecodePatchContext.resolveHiddenReplies() {
    requireStatusMethod("hiddenReplies")
    for (name in listOf("own", "wrote")) controlHook(BLOCKED_SENDERS, name, listOf(REPLIES_OBJECT), "Z")
    controlHook(BLOCKED_SENDERS, "answeredId", listOf(REPLIES_OBJECT), "I")
    controlMembers(MESSAGE_OBJECT, "isOut()Z", "getReplyMsgId()I", "messageOwner:$TL_MESSAGE")
    controlMembers(TL_MESSAGE, "action:$MESSAGE_ACTION", "reply_to:$REPLY_HEADER")
    controlMembers(REPLY_HEADER, OTHER_CHAT)
    controlMembers(MESSAGE_OBJECT, "currentAccount:I", "getId()I")
    // Built once without going in, so a refusal leaves every stub as it was.
    writeHiddenReplyStubs(install = false)
}

internal fun BytecodePatchContext.writeHiddenReplyStubs(install: Boolean) {
    writeMessageKeyStubs(install)
    writeStub(BLOCKED_SENDERS, "own", 2, """
        check-cast p0, $MESSAGE_OBJECT
        invoke-virtual {p0}, $MESSAGE_OBJECT->isOut()Z
        move-result v0
        return v0
    """, install)
    writeStub(BLOCKED_SENDERS, "wrote", 2, """
        check-cast p0, $MESSAGE_OBJECT
        iget-object v0, p0, $MESSAGE_OBJECT->messageOwner:$TL_MESSAGE
        if-eqz v0, :hush_no
        iget-object v0, v0, $TL_MESSAGE->action:$MESSAGE_ACTION
        if-nez v0, :hush_no
        const/4 v0, 0x1
        return v0
        :hush_no
        const/4 v0, 0x0
        return v0
    """, install)
    writeStub(BLOCKED_SENDERS, "answeredId", 2, """
        check-cast p0, $MESSAGE_OBJECT
        iget-object v0, p0, $MESSAGE_OBJECT->messageOwner:$TL_MESSAGE
        if-eqz v0, :hush_none
        iget-object v0, v0, $TL_MESSAGE->reply_to:$REPLY_HEADER
        if-eqz v0, :hush_none
        iget-object v0, v0, $REPLY_HEADER->$OTHER_CHAT
        if-nez v0, :hush_none
        invoke-virtual {p0}, $MESSAGE_OBJECT->getReplyMsgId()I
        move-result v0
        return v0
        :hush_none
        const/4 v0, 0x0
        return v0
    """, install)
}
