/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.notifications

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.requireThisIntact
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.messagemenu.messageMenuBuilders
import app.morphe.patches.telegram.misc.translate.ChatHeader
import app.morphe.patches.telegram.misc.translate.resolveChatHeader
import app.morphe.util.ControlFlow
import app.morphe.util.names.addInstructions
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val READ_NOTICES = "$EXTENSION_PACKAGE/misc/ReadNotices;"
internal const val READ_NOTICES_MENU = "$EXTENSION_PACKAGE/misc/ReadNoticesMenu;"
internal const val READ_NOTICES_UPDATES = "$READ_NOTICES->updates(Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val READ_NOTICES_HEADER = "$READ_NOTICES_MENU->headerMenu(Ljava/lang/Object;)V"
internal const val READ_NOTICES_CLICK = "$READ_NOTICES_MENU->headerClick(Ljava/lang/Object;I)Z"

/** Tell me when read's number in the header menu, which Telegram's own items may never use. */
internal const val READ_NOTICES_ITEM = -78

internal const val RN_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
internal const val RN_BASE = "Lorg/telegram/messenger/BaseController;"
internal const val RN_STORAGE = "Lorg/telegram/messenger/MessagesStorage;"
internal const val RN_USER_CONFIG = "Lorg/telegram/messenger/UserConfig;"
internal const val RN_SHARED_CONFIG = "Lorg/telegram/messenger/SharedConfig;"
internal const val RN_UTILITIES = "Lorg/telegram/messenger/AndroidUtilities;"
internal const val RN_CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
internal const val RN_PEER = "Lorg/telegram/tgnet/TLRPC\$Peer;"
/** A private chat's or basic group's read mark, and a supergroup's. */
internal const val RN_READ_CHAT = "Lorg/telegram/tgnet/tl/TL_update\$TL_updateReadHistoryOutbox;"
internal const val RN_READ_GROUP = "Lorg/telegram/tgnet/tl/TL_update\$TL_updateReadChannelOutbox;"
private const val MARKS = "Lj\$/util/concurrent/ConcurrentHashMap;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val LONG = "Ljava/lang/Long;"
private const val UPDATE_PARAMETERS = "Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/util/ArrayList;ZI"

/** Every class the read notices read, apart from the chat screen the menu item sits on. */
internal val READ_NOTICES_TYPES = setOf(RN_CONTROLLER, RN_BASE, RN_STORAGE, RN_USER_CONFIG, RN_SHARED_CONFIG, RN_UTILITIES,
    NOTIFICATIONS, TL_USER, RN_CHAT, RN_PEER, RN_READ_CHAT, RN_READ_GROUP)

/**
 * Tell me when my message is read (#168): [updates], MessagesController.processUpdateArray, tells
 * the extension about read marks before Telegram stores them, and the chat screen [chat]'s menu at
 * the top gets the item that picks a chat.
 */
internal class ReadNoticesPlan(val updates: MutableMethod, val chat: String, val header: ChatHeader)

/**
 * What the read notices need, or why this build has none. Every body is built on a copy here, so
 * a build that refuses one keeps the rest of the patch and all of its own code.
 */
internal fun BytecodePatchContext.resolveReadNotices(patch: String): Pair<ReadNoticesPlan?, String?> = try {
    val plan = readNoticesPlan(patch)
    insertUpdates(MutableMethod(ImmutableMethod.of(plan.updates)))
    insertHeader(MutableMethod(ImmutableMethod.of(plan.header.visibility)))
    insertClick(MutableMethod(ImmutableMethod.of(plan.header.delegate)))
    writeStubs(plan, false)
    Pair(plan, null)
} catch (missing: PatchException) {
    Pair(null, missing.message)
}

internal fun BytecodePatchContext.installReadNotices(plan: ReadNoticesPlan) {
    writeStubs(plan, true)
    insertUpdates(plan.updates)
    insertHeader(plan.header.visibility)
    insertClick(plan.header.delegate)
}

private fun BytecodePatchContext.readNoticesPlan(patch: String): ReadNoticesPlan {
    requireStatusMethod("readNotices")
    controlHook(READ_NOTICES, "updates", listOf(OBJECT, OBJECT), "V")
    controlHook(READ_NOTICES_MENU, "headerMenu", listOf(OBJECT), "V")
    controlHook(READ_NOTICES_MENU, "headerClick", listOf(OBJECT, "I"), "Z")

    controlMembers(RN_READ_CHAT, "peer:$RN_PEER", "max_id:I")
    controlMembers(RN_READ_GROUP, "channel_id:J", "max_id:I")
    controlMembers(RN_PEER, "user_id:J", "chat_id:J")
    controlMembers(RN_CONTROLLER, "static getInstance(I)$RN_CONTROLLER", "getUser($LONG)$TL_USER", "getChat($LONG)$RN_CHAT",
        "dialogs_read_outbox_max:$MARKS")
    controlMembers(RN_STORAGE, "static getInstance(I)$RN_STORAGE", "getUserSync(J)$TL_USER", "getChatSync(J)$RN_CHAT")
    controlMembers(RN_USER_CONFIG, "static getInstance(I)$RN_USER_CONFIG", "getClientUserId()J")
    controlMembers(NOTIFICATIONS, "static getInstance(I)$NOTIFICATIONS", "openedDialogId:J")
    controlMembers(RN_UTILITIES, "static needShowPasscode()Z")
    controlMembers(RN_SHARED_CONFIG, "static isWaitingForPasscodeEnter:Z", "static showNotificationsForAllAccounts:Z")
    controlMembers(TL_USER, "first_name:$STRING", "last_name:$STRING", "self:Z", "bot:Z")
    controlMembers(RN_CHAT, "title:$STRING", "broadcast:Z")
    controlShape(tgClassDefByOrNull(RN_BASE)?.fields?.any { it.origName == "currentAccount" && it.type == "I" && !AccessFlags.STATIC.isSet(it.accessFlags) } == true,
        "$RN_BASE->currentAccount is no longer the account a controller serves")

    val updates = tgMutableClassDefByOrNull(RN_CONTROLLER)!!.methods.filter {
        it.origName == "processUpdateArray" && it.origParameterTypes.joinToString("") == UPDATE_PARAMETERS && it.origReturnType == "Z" &&
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
    }.controlSingle("MessagesController.processUpdateArray")
    val flow = ControlFlow.of(updates)
    controlShape(flow.normal.none { 0 in it } && flow.exceptional.none { 0 in it },
        "something jumps back to the start of MessagesController.processUpdateArray")
    updates.requireThisIntact(patch, listOf(0))

    val (chat, _) = messageMenuBuilders().controlSingle("message menu builder")
    val chatClass = tgMutableClassDefBy(chat)
    controlShape(AccessFlags.PUBLIC.isSet(chatClass.accessFlags), "the chat screen is inaccessible")
    return ReadNoticesPlan(updates, chat, resolveChatHeader(chat, chatClass, patch))
}

/** processUpdateArray(updates, users, chats, fromGetDifference, date): the controller and the updates. */
private fun insertUpdates(target: MutableMethod) = target.addInstructions(0, "invoke-static/range {p0 .. p1}, $READ_NOTICES_UPDATES")

/** The chat updates its Translate item when it's built, and the extension adds its own beside it. */
private fun insertHeader(target: MutableMethod) {
    val self = target.implementation!!.registerCount - 1
    target.addInstructions(0, "invoke-static/range {v$self .. v$self}, $READ_NOTICES_HEADER")
}

/** The header's choices go to the extension first, and its own item stops there. */
private fun insertClick(target: MutableMethod) {
    val first = target.implementation!!.registerCount - 2
    target.addInstructionsWithLabels(0, """
        invoke-static/range {v$first .. v${first + 1}}, $READ_NOTICES_CLICK
        move-result v0
        if-eqz v0, :hush_stock
        return-void
    """, ExternalLabel("hush_stock", target.getInstruction(0)))
}

/** The bodies of both classes' stubs, only built and checked unless [install] is true. */
private fun BytecodePatchContext.writeStubs(plan: ReadNoticesPlan, install: Boolean) {
    fun notice(name: String, registers: Int, smali: String) = writeStub(READ_NOTICES, name, registers, smali, install)
    fun menu(name: String, registers: Int, smali: String) = writeStub(READ_NOTICES_MENU, name, registers, smali, install)

    // Telegram reads a mark's peer the same way: a group's ID first, then a person's.
    notice("readDialog", 7, """
        instance-of v0, p0, $RN_READ_CHAT
        if-eqz v0, :group
        check-cast p0, $RN_READ_CHAT
        iget-object v0, p0, $RN_READ_CHAT->peer:$RN_PEER
        if-eqz v0, :none
        iget-wide v1, v0, $RN_PEER->chat_id:J
        const-wide/16 v3, 0x0
        cmp-long v5, v1, v3
        if-eqz v5, :person
        neg-long v1, v1
        return-wide v1
        :person
        iget-wide v1, v0, $RN_PEER->user_id:J
        return-wide v1
        :group
        instance-of v0, p0, $RN_READ_GROUP
        if-eqz v0, :none
        check-cast p0, $RN_READ_GROUP
        iget-wide v1, p0, $RN_READ_GROUP->channel_id:J
        neg-long v1, v1
        return-wide v1
        :none
        const-wide/16 v1, 0x0
        return-wide v1
    """)
    notice("readMark", 2, """
        instance-of v0, p0, $RN_READ_CHAT
        if-eqz v0, :group
        check-cast p0, $RN_READ_CHAT
        iget v0, p0, $RN_READ_CHAT->max_id:I
        return v0
        :group
        instance-of v0, p0, $RN_READ_GROUP
        if-eqz v0, :none
        check-cast p0, $RN_READ_GROUP
        iget v0, p0, $RN_READ_GROUP->max_id:I
        return v0
        :none
        const/4 v0, 0x0
        return v0
    """)
    notice("knownMark", 5, """
        check-cast p0, $RN_CONTROLLER
        iget-object v0, p0, $RN_CONTROLLER->dialogs_read_outbox_max:$MARKS
        invoke-static {p1, p2}, $LONG->valueOf(J)$LONG
        move-result-object v1
        invoke-virtual {v0, v1}, $MARKS->get($OBJECT)$OBJECT
        move-result-object v0
        check-cast v0, Ljava/lang/Integer;
        if-eqz v0, :none
        invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I
        move-result v0
        return v0
        :none
        const/4 v0, -0x1
        return v0
    """)
    notice("ownId", 3, """
        invoke-static {p0}, $RN_USER_CONFIG->getInstance(I)$RN_USER_CONFIG
        move-result-object v0
        invoke-virtual {v0}, $RN_USER_CONFIG->getClientUserId()J
        move-result-wide v0
        return-wide v0
    """)
    notice("openDialog", 3, """
        invoke-static {p0}, $NOTIFICATIONS->getInstance(I)$NOTIFICATIONS
        move-result-object v0
        iget-wide v0, v0, $NOTIFICATIONS->openedDialogId:J
        return-wide v0
    """)
    // The question Telegram's own notifications ask before they name anyone.
    notice("passcodeUp", 1, """
        invoke-static {}, $RN_UTILITIES->needShowPasscode()Z
        move-result v0
        if-nez v0, :up
        sget-boolean v0, $RN_SHARED_CONFIG->isWaitingForPasscodeEnter:Z
        :up
        return v0
    """)
    notice("everyAccount", 1, """
        sget-boolean v0, $RN_SHARED_CONFIG->showNotificationsForAllAccounts:Z
        return v0
    """)
    for ((name, lookup) in listOf("loadedUser" to "getUser($LONG)$TL_USER", "loadedGroup" to "getChat($LONG)$RN_CHAT")) {
        notice(name, 5, """
            invoke-static {p0}, $RN_CONTROLLER->getInstance(I)$RN_CONTROLLER
            move-result-object v0
            invoke-static {p1, p2}, $LONG->valueOf(J)$LONG
            move-result-object v1
            invoke-virtual {v0, v1}, $RN_CONTROLLER->$lookup
            move-result-object v0
            return-object v0
        """)
    }
    for ((name, lookup) in listOf("storedUser" to "getUserSync(J)$TL_USER", "storedGroup" to "getChatSync(J)$RN_CHAT")) {
        notice(name, 4, """
            invoke-static {p0}, $RN_STORAGE->getInstance(I)$RN_STORAGE
            move-result-object v0
            invoke-virtual {v0, p1, p2}, $RN_STORAGE->$lookup
            move-result-object v0
            return-object v0
        """)
    }
    for ((name, field) in listOf("firstName" to "$TL_USER->first_name", "lastName" to "$TL_USER->last_name", "title" to "$RN_CHAT->title")) {
        notice(name, 2, """
            check-cast p0, ${field.substringBefore("->")}
            iget-object v0, p0, $field:$STRING
            return-object v0
        """)
    }
    for ((name, field) in listOf("isSelf" to "$TL_USER->self", "isBot" to "$TL_USER->bot", "isBroadcast" to "$RN_CHAT->broadcast")) {
        notice(name, 2, """
            check-cast p0, ${field.substringBefore("->")}
            iget-boolean v0, p0, $field:Z
            return v0
        """)
    }

    val chat = plan.chat
    val header = plan.header
    // A null is no instance of anything, so a chat that built no item answers no.
    menu("hasHeader", 2, """
        check-cast p0, $chat
        iget-object v0, p0, ${header.translateItem}
        instance-of v0, v0, ${header.translateItem.type}
        return v0
    """)
    menu("addHeaderItem", 5, """
        check-cast p0, $chat
        iget-object v0, p0, ${header.headerItem}
        invoke-virtual {v0, p1, p2, p3}, ${header.lazyAdd}
        move-result-object v0
        return-object v0
    """)
    menu("setHeaderText", 2, """
        check-cast p0, ${header.lazyAdd.returnType}
        invoke-virtual {p0, p1}, ${header.setHeaderText}
        return-void
    """)
    menu("chatOf", 2, """
        check-cast p0, ${header.outer.definingClass}
        iget-object v0, p0, ${header.outer}
        return-object v0
    """)
    menu("dialogId", 3, """
        check-cast p0, $chat
        invoke-virtual {p0}, ${header.dialogGetter}
        move-result-wide v0
        return-wide v0
    """)
    menu("account", 2, """
        check-cast p0, $chat
        invoke-virtual {p0}, ${header.accountGetter}
        move-result v0
        return v0
    """)
}
