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
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val MESSAGE_HISTORY = "$EXTENSION_PACKAGE/misc/MessageHistory;"
internal const val MH_SEARCH = "Lorg/telegram/messenger/MediaDataController;->searchMessagesInChat("
private const val MH_OBJECT = "Ljava/lang/Object;"
private const val MH_USER = "Lorg/telegram/tgnet/TLRPC\$User;"
private const val MH_CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private const val MH_ACTION = "Lorg/telegram/tgnet/TLRPC\$MessageAction;"
private const val MH_ACTION_EMPTY = "Lorg/telegram/tgnet/TLRPC\$TL_messageActionEmpty;"
private const val MH_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
private const val MH_CHATS = "Lorg/telegram/messenger/ChatObject;"
private const val MH_DRAWABLES = "Lorg/telegram/messenger/R\$drawable;"

/** Message history in the message menu: the stubs that open the chat's search from a sender, or why this build can't have the item. */
internal class MessageHistoryPlan(val missing: String?, private val stubs: List<Triple<String, Int, String>> = emptyList()) {
    fun apply(context: BytecodePatchContext) {
        for ((name, registers, smali) in stubs) context.writeStub(MESSAGE_HISTORY, name, registers, smali)
    }
}

/** The chat screen's search from a sender: [person] and [group] open it, [search] and [results] are what it needs first. */
internal class MessageHistorySite(val person: Method, val group: Method, val search: FieldReference, val results: FieldReference)

private fun Method.isOpenable() = !AccessFlags.STATIC.isSet(accessFlags) && AccessFlags.PUBLIC.isSet(accessFlags)
private fun FieldReference.smali() = "$definingClass->$name:$type"

/**
 * The item rides the menu's own fill and choose hooks. Choosing it does what Search messages does
 * from a member's picture in a group: the chat screen's opener for a person, or the one for a
 * channel or group a message is sent as, opens the chat's search bar when it's closed and hands the
 * sender to the one method that runs the chat's search from a sender. That method gives up without
 * a word when the screen has no search bar or no results panel, the two fields it reads first, but
 * by then the opener has hidden the top bar's buttons, so the extension reads both fields before.
 */
internal fun BytecodePatchContext.resolveMessageHistory(chat: String): MessageHistoryPlan = try {
    requireStatusMethod("messageHistory")
    controlHook(MESSAGE_HISTORY, "icon", listOf(), "I")
    controlHook(MESSAGE_HISTORY, "searchable", listOf(MH_OBJECT), "Z")
    controlHook(MESSAGE_HISTORY, "peer", listOf("I", "J"), MH_OBJECT)
    controlHook(MESSAGE_HISTORY, "open", listOf(MH_OBJECT, MH_OBJECT), "Z")
    controlHook(MESSAGE_HISTORY, "service", listOf(MH_OBJECT), "Z")
    controlHook(MESSAGE_HISTORY, "apart", listOf(MH_OBJECT), "Z")
    controlHook(MESSAGE_HISTORY, "broadcast", listOf("I", "J"), "Z")
    controlMembers(MH_DRAWABLES, "static msg_search:I")
    controlMembers(MH_CONTROLLER, "static getInstance(I)$MH_CONTROLLER", "getUser(Ljava/lang/Long;)$MH_USER", "getChat(Ljava/lang/Long;)$MH_CHAT")
    controlMembers(MH_CHATS, "static isChannelAndNotMegaGroup($MH_CHAT)Z")
    controlMembers(MESSAGE_OBJECT, "isQuickReply()Z", "scheduled:Z", "messageOwner:$TL_MESSAGE")
    controlMembers(TL_MESSAGE, "action:$MH_ACTION")
    controlMembers(MH_ACTION_EMPTY)
    val screen = tgClassDefByOrNull(chat) ?: throw PatchException("the chat screen is gone")
    val stubs = messageHistoryStubs(chat, messageHistorySite(screen))
    // Built and checked against the verifier first, so a refusal leaves the app untouched.
    for ((name, registers, smali) in stubs) writeStub(MESSAGE_HISTORY, name, registers, smali, install = false)
    MessageHistoryPlan(null, stubs)
} catch (refused: PatchException) {
    MessageHistoryPlan(refused.message ?: "the chat's search from a sender can't be opened")
} catch (failed: RuntimeException) {
    MessageHistoryPlan("the chat's search from a sender can't be opened (${failed.javaClass.simpleName}: ${failed.message})")
}

/** The search from a sender is the screen's one method that takes a group and a person and runs Telegram's search in a chat. */
internal fun messageHistorySite(screen: ClassDef): MessageHistorySite {
    val setters = screen.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.origParameterTypes == listOf(MH_CHAT, MH_USER) && method.origReturnType == "V" &&
            method.controlBody().any { it.controlRef()?.startsWith(MH_SEARCH) == true }
    }
    controlShape(setters.size == 1, "the chat screen no longer runs its search from a sender in one place (${setters.size})")
    val setter = setters.single()
    val body = setter.controlBody()
    val call = body.indexOfFirst { it.controlRef()?.startsWith(MH_SEARCH) == true }
    // The two fields it gives up on: each read from the screen and checked for null at once, before the search.
    val needs = (0 until call).filter { at ->
        body[at].opcode == Opcode.IGET_OBJECT && body[at].controlField()?.definingClass == screen.type &&
            body.getOrNull(at + 1)?.let { next ->
                next.opcode == Opcode.IF_EQZ && (next as OneRegisterInstruction).registerA == (body[at] as OneRegisterInstruction).registerA
            } == true
    }.map { body[it].controlField()!! }
    controlShape(needs.size >= 2, "the chat screen's search from a sender no longer checks its search bar and results first")
    val (search, results) = needs[0] to needs[1]
    controlShape(listOf(search, results).all { field ->
        screen.fields.any { it.name == field.name && it.type == field.type && AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }
    }, "the chat screen's search bar or results panel can't be read from outside it")

    val calls = setter.toString()
    fun opener(type: String, what: String): Method {
        val found = screen.methods.filter { method ->
            method.origParameterTypes == listOf(type) && method.origReturnType == "V" &&
                method.controlBody().any { (it as? ReferenceInstruction)?.reference?.toString() == calls }
        }
        controlShape(found.size == 1 && found.single().isOpenable(), "the chat screen no longer has one search from $what to open")
        return found.single()
    }
    return MessageHistorySite(opener(MH_USER, "a person"), opener(MH_CHAT, "a channel or group"), search, results)
}

private fun messageHistoryStubs(chat: String, site: MessageHistorySite): List<Triple<String, Int, String>> = listOf(
    Triple("icon", 1, "sget v0, $MH_DRAWABLES->msg_search:I\nreturn v0"),
    Triple("searchable", 2, """
        check-cast p0, $chat
        iget-object v0, p0, ${site.search.smali()}
        if-eqz v0, :hush_no_search
        iget-object v0, p0, ${site.results.smali()}
        if-eqz v0, :hush_no_results
        const/4 v0, 0x1
        return v0
        :hush_no_search
        const/4 v0, 0x0
        return v0
        :hush_no_results
        const/4 v0, 0x0
        return v0
    """),
    // A positive id is a person, a negative one a channel or group, as Telegram numbers senders.
    Triple("peer", 7, """
        invoke-static {p0}, $MH_CONTROLLER->getInstance(I)$MH_CONTROLLER
        move-result-object v0
        const-wide/16 v1, 0x0
        cmp-long v3, p1, v1
        if-lez v3, :hush_group
        invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v1
        invoke-virtual {v0, v1}, $MH_CONTROLLER->getUser(Ljava/lang/Long;)$MH_USER
        move-result-object v0
        return-object v0
        :hush_group
        neg-long v1, p1
        invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v1
        invoke-virtual {v0, v1}, $MH_CONTROLLER->getChat(Ljava/lang/Long;)$MH_CHAT
        move-result-object v0
        return-object v0
    """),
    Triple("open", 3, """
        check-cast p0, $chat
        iget-object v0, p0, ${site.search.smali()}
        if-eqz v0, :hush_no_search
        iget-object v0, p0, ${site.results.smali()}
        if-eqz v0, :hush_no_results
        instance-of v0, p1, $MH_USER
        if-eqz v0, :hush_not_person
        check-cast p1, $MH_USER
        invoke-virtual {p0, p1}, $chat->${site.person.name}($MH_USER)V
        const/4 v0, 0x1
        return v0
        :hush_not_person
        instance-of v0, p1, $MH_CHAT
        if-eqz v0, :hush_no_peer
        check-cast p1, $MH_CHAT
        invoke-virtual {p0, p1}, $chat->${site.group.name}($MH_CHAT)V
        const/4 v0, 0x1
        return v0
        :hush_no_search
        const/4 v0, 0x0
        return v0
        :hush_no_results
        const/4 v0, 0x0
        return v0
        :hush_no_peer
        const/4 v0, 0x0
        return v0
    """),
    // Telegram's own test for a service message: an action that isn't the empty one.
    Triple("service", 2, """
        check-cast p0, $MESSAGE_OBJECT
        iget-object v0, p0, $MESSAGE_OBJECT->messageOwner:$TL_MESSAGE
        iget-object v0, v0, $TL_MESSAGE->action:$MH_ACTION
        if-eqz v0, :hush_no
        instance-of v0, v0, $MH_ACTION_EMPTY
        if-nez v0, :hush_no
        const/4 v0, 0x1
        return v0
        :hush_no
        const/4 v0, 0x0
        return v0
    """),
    Triple("apart", 2, """
        check-cast p0, $MESSAGE_OBJECT
        iget-boolean v0, p0, $MESSAGE_OBJECT->scheduled:Z
        if-nez v0, :hush_apart
        invoke-virtual {p0}, $MESSAGE_OBJECT->isQuickReply()Z
        move-result v0
        :hush_apart
        return v0
    """),
    Triple("broadcast", 6, """
        invoke-static {p0}, $MH_CONTROLLER->getInstance(I)$MH_CONTROLLER
        move-result-object v0
        neg-long v1, p1
        invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v1
        invoke-virtual {v0, v1}, $MH_CONTROLLER->getChat(Ljava/lang/Long;)$MH_CHAT
        move-result-object v0
        invoke-static {v0}, $MH_CHATS->isChannelAndNotMegaGroup($MH_CHAT)Z
        move-result v0
        return v0
    """),
)
