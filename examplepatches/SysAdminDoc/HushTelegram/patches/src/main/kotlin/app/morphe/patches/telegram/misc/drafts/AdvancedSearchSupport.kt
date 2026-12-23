/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.drafts

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.CONNECTIONS_MANAGER
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.SendRequestGate
import app.morphe.patches.telegram.misc.extension.resolveSendRequestGate
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireCallable
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.TelegramNames
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val LIST = "Ljava/util/ArrayList;"
internal const val ADVANCED_SEARCH = "$EXTENSION_PACKAGE/misc/AdvancedSearch;"
internal const val ADVANCED_SEARCH_TAKES = "$ADVANCED_SEARCH->takes($OBJECT$OBJECT$OBJECT)Z"
internal const val ADVANCED_SEARCH_IN_CHAT = "$ADVANCED_SEARCH->inChat($OBJECT)V"

/** The hint of the search inside Saved Messages. The chat screen's search bar shows it, and so do the shared media pages. */
internal const val SAVED_SEARCH_HINT = "SavedTagSearchHint"
private const val SET_HINT = "setSearchFieldHint"

private const val TLRPC = "Lorg/telegram/tgnet/TLRPC\$"
private const val TLOBJECT = "Lorg/telegram/tgnet/TLObject;"
private const val MESSENGER = "Lorg/telegram/messenger"
private const val SQLITE = "Lorg/telegram/SQLite"

/** What every controller extends, with the number of its account in a field only they may read. The extension opens it. */
internal const val SEARCH_BASE = "$MESSENGER/BaseController;"

/** What the extension calls and reads by name, all of it public. A static one says so in front. */
internal val SEARCH_NEEDS: Map<String, List<String>> = mapOf(
    CONNECTIONS_MANAGER to listOf("sendRequest(${TLOBJECT}Lorg/telegram/tgnet/RequestDelegate;I)I"),
    "Lorg/telegram/tgnet/RequestDelegate;" to listOf("run($TLOBJECT${TLRPC}TL_error;)V"),
    "$MESSENGER/UserConfig;" to listOf("static getInstance(I)$MESSENGER/UserConfig;", "getClientUserId()J"),
    "$MESSENGER/MessagesController;" to listOf(
        "static getInstance(I)$MESSENGER/MessagesController;", "getInputPeer(J)${TLRPC}InputPeer;", "getInputPeer($TLOBJECT)${TLRPC}InputPeer;",
        "getUserOrChat($STRING)$TLOBJECT", "getUser(Ljava/lang/Long;)${TLRPC}User;", "getChat(Ljava/lang/Long;)${TLRPC}Chat;",
    ),
    "$MESSENGER/MessagesStorage;" to listOf(
        "static getInstance(I)$MESSENGER/MessagesStorage;", "getUsersInternal($LIST$LIST)V", "getChatsInternal($STRING$LIST)V",
        "getUser(J)${TLRPC}User;", "getChat(J)${TLRPC}Chat;",
    ),
    "$MESSENGER/DispatchQueue;" to listOf("postRunnable(Ljava/lang/Runnable;)"),
    "$SQLITE/SQLiteDatabase;" to listOf("queryFinalized($STRING[$OBJECT)$SQLITE/SQLiteCursor;"),
    "$SQLITE/SQLiteCursor;" to listOf("next()Z", "dispose()V", "intValue(I)I", "longValue(I)J"),
    "${TLRPC}TL_messages_search;" to listOf(
        "peer:${TLRPC}InputPeer;", "q:$STRING", "from_id:${TLRPC}InputPeer;", "saved_peer_id:${TLRPC}InputPeer;", "saved_reaction:$LIST",
        "top_msg_id:I", "filter:${TLRPC}MessagesFilter;", "min_date:I", "max_date:I", "offset_id:I", "add_offset:I", "limit:I", "min_id:I", "flags:I",
    ),
    "${TLRPC}TL_messages_searchGlobal;" to listOf(
        "q:$STRING", "filter:${TLRPC}MessagesFilter;", "min_date:I", "max_date:I", "offset_rate:I", "offset_peer:${TLRPC}InputPeer;", "offset_id:I",
        "limit:I", "flags:I", "folder_id:I", "users_only:Z", "groups_only:Z", "broadcasts_only:Z", "community:${TLRPC}InputChannel;",
    ),
    "${TLRPC}messages_Messages;" to listOf("messages:$LIST", "users:$LIST", "chats:$LIST", "count:I", "next_rate:I", "flags:I"),
    "${TLRPC}Message;" to listOf(
        "id:I", "date:I", "message:$STRING", "action:${TLRPC}MessageAction;", "peer_id:${TLRPC}Peer;", "from_id:${TLRPC}Peer;", "out:Z",
        "fwd_from:${TLRPC}MessageFwdHeader;", "entities:$LIST", "media:${TLRPC}MessageMedia;", "dialog_id:J",
    ),
    "${TLRPC}MessageEntity;" to listOf("offset:I", "length:I", "url:$STRING"),
    "${TLRPC}MessageMedia;" to listOf("webpage:${TLRPC}WebPage;", "document:${TLRPC}Document;"),
    "${TLRPC}WebPage;" to listOf("url:$STRING"),
    "${TLRPC}Document;" to listOf("attributes:$LIST"),
    "${TLRPC}DocumentAttribute;" to listOf("round_message:Z", "voice:Z", "file_name:$STRING"),
    "${TLRPC}Peer;" to listOf("user_id:J", "channel_id:J", "chat_id:J"),
    "${TLRPC}InputPeer;" to listOf("user_id:J", "channel_id:J", "chat_id:J"),
    "${TLRPC}User;" to listOf("id:J", "username:$STRING", "usernames:$LIST", "first_name:$STRING", "last_name:$STRING"),
    "${TLRPC}Chat;" to listOf("id:J", "username:$STRING", "usernames:$LIST", "title:$STRING", "broadcast:Z"),
    "${TLRPC}TL_username;" to listOf("username:$STRING"),
)

/** What the extension makes one of, each with a public constructor that takes nothing. */
internal val SEARCH_MAKES: List<String> = listOf(
    "TL_messages_search", "TL_messages_searchGlobal", "TL_messages_messagesSlice", "TL_inputPeerEmpty",
    "TL_inputMessagesFilterPhotos", "TL_inputMessagesFilterVideo", "TL_inputMessagesFilterRoundVideo", "TL_inputMessagesFilterVoice",
    "TL_inputMessagesFilterMusic", "TL_inputMessagesFilterGif", "TL_inputMessagesFilterDocument", "TL_inputMessagesFilterUrl",
    "TL_inputMessagesFilterPhotoVideo", "TL_inputMessagesFilterRoundVoice",
).map { "$TLRPC$it;" }

/** Right after the chat screen gives its search bar a hint, with the bar's menu item in [item]. */
internal class SearchBarSite(val method: MutableMethod, val index: Int, val item: Int) {
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) = into(method).addInstructionsAtControlFlowLabel(
        index, "invoke-static/range {v$item .. v$item}, $ADVANCED_SEARCH_IN_CHAT")
}

/** [gate] is null when this build can't take the operators at all; [missing] says what was left out and why. */
internal class AdvancedSearchPlan(val gate: SendRequestGate?, val bar: SearchBarSite?, val missing: String?) {
    fun apply() {
        gate?.apply(ADVANCED_SEARCH_TAKES)
        bar?.apply()
    }
}

/**
 * Both of Telegram's message searches leave through its one request send, so the operators are read
 * there: the extension takes a search over, asks Telegram's server for what it can answer and hands
 * the rest back through the callback the search came with. The buttons for a regex and for case go
 * in the chat screen's search bar as Telegram makes it; the main search bar's are added at run time,
 * where the other chat list buttons are. A build without the first keeps the stock searches, and one
 * without the second types its operators without the buttons in a chat.
 */
internal fun BytecodePatchContext.resolveAdvancedSearch(): AdvancedSearchPlan {
    try {
        controlHook(ADVANCED_SEARCH, "takes", listOf(OBJECT, OBJECT, OBJECT), "Z")
        for ((owner, members) in SEARCH_NEEDS) for (member in members) requireCallable(owner, member)
        controlShape(tgClassDefByOrNull(SEARCH_BASE)?.fields?.any { it.origName == "currentAccount" && it.type == "I" &&
            !AccessFlags.STATIC.isSet(it.accessFlags) } == true, "$SEARCH_BASE no longer has currentAccount")
        for (type in SEARCH_MAKES) requireReachable("$type-><init>()V", false)
    } catch (missing: PatchException) {
        return AdvancedSearchPlan(null, null, missing.message)
    }
    val gate = resolveSendRequestGate(ADVANCED_SEARCH_TAKES)
    if (gate.missing != null) return AdvancedSearchPlan(null, null, gate.missing)
    return try {
        AdvancedSearchPlan(gate, searchBar().also { it.apply { method -> MutableMethod(ImmutableMethod.of(method)) } }, null)
    } catch (missing: PatchException) {
        AdvancedSearchPlan(gate, null, missing.message)
    }
}

private fun BytecodePatchContext.searchBar(): SearchBarSite {
    controlHook(ADVANCED_SEARCH, "inChat", listOf(OBJECT), "V")
    val id = TelegramNames.of(this).resourceId("string", SAVED_SEARCH_HINT)
    controlShape(id != null, "Telegram no longer names the hint of a search in Saved Messages")
    val found = mutableListOf<Triple<String, Method, Int>>()
    forEachClassMentioning(Mention.member(SET_HINT)) { cls ->
        // A shared media page makes its search bar where it's built, and changes its hint elsewhere. Only a screen has a createView.
        for (method in cls.methods) if (method.makesScreen()) method.hintsWith(id!!).forEach { found += Triple(cls.type, method, it) }
    }
    val (type, method, at) = found.controlSingle("the chat screen's search bar")
    val call = method.controlBody()[at]
    val item = tgClassDefByOrNull(call.call()!!.definingClass)
    controlShape(item != null && AccessFlags.PUBLIC.isSet(item.accessFlags), "the search bar's menu item isn't public")
    for ((name, parameters) in listOf("getSearchField" to emptyList(), "getSearchContainer" to emptyList(),
        "setSearchAdditionalButton" to listOf("Landroid/view/View;"))) {
        controlShape(item!!.methods.any { it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }, "the search bar's menu item no longer has $name")
    }
    val target = tgMutableClassDefBy(type).methods.single { it.name == method.name && it.returnType == method.returnType &&
        it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString) }
    return SearchBarSite(target, at + 1, call.namedRegisters().first())
}

private fun Method.makesScreen() = origName == "createView" && returnType == "Landroid/view/View;" &&
    parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")

/** Where this method hands a search bar the text of string [id], among the texts it may be handed. */
private fun Method.hintsWith(id: Int): List<Int> {
    val body = controlBody()
    if (body.none { it.loads(id) }) return emptyList()
    val flow = ControlFlow.of(this)
    return body.indices.filter { at ->
        val call = body[at].call()
        call?.name == SET_HINT && call.parameterTypes.map(CharSequence::toString) == listOf(CHAR_SEQUENCE) &&
            flow.writes(at, body[at].namedRegisters()[1]).any { text ->
                val get = body.getOrNull(text - 1)?.call()
                body[text].opcode == Opcode.MOVE_RESULT_OBJECT && get?.returnType == STRING &&
                    get.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                    flow.writes(text - 1, body[text - 1].namedRegisters().first()).any { body[it].loads(id) }
            }
    }
}

private fun ControlFlow.writes(at: Int, register: Int) = writesReaching(at, register).filter { it >= 0 }

private fun Instruction.loads(id: Int) = (opcode == Opcode.CONST || opcode == Opcode.CONST_HIGH16) &&
    (this as NarrowLiteralInstruction).narrowLiteral == id
