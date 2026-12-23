/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.blocked

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireThisIntact
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/*
 * The ignore list's places past the three it shares with Hide blocked users in groups (#127): the
 * pictures on reaction chips and the list of who reacted, typing, the chat list's preview, the
 * long press on a person's picture in a group, and telling the voice messages a group hides apart
 * (#177). Each one is found and put in on its own, so a build
 * one of them doesn't fit keeps the rest and the patch itself.
 */

internal const val IGNORED_USERS = "$EXTENSION_PACKAGE/misc/IgnoredUsers;"

/** IgnoredUsers.ITEM: the extension's Ignored in this group number in a group's menu at the top. */
internal const val IGNORED_IN_GROUP_ITEM = -73

private const val IGNORE_OBJECT = "Ljava/lang/Object;"
private const val IGNORE_LIST = "Ljava/util/List;"
private const val IGNORE_ARRAY_LIST = "Ljava/util/ArrayList;"
private const val IGNORE_STRING = "Ljava/lang/String;"
private const val IGNORE_RUNNABLE = "Ljava/lang/Runnable;"
private const val IGNORE_LONG = "Ljava/lang/Long;"
private const val IGNORE_USER = "Lorg/telegram/tgnet/TLRPC\$User;"
private const val IGNORE_CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private const val IGNORE_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
private const val RECENT_REACTIONS = "Lorg/telegram/tgnet/TLRPC\$MessageReactions;->recent_reactions:Ljava/util/ArrayList;"
private const val REACTIONS_PAGE = "Lorg/telegram/tgnet/TLRPC\$TL_messages_messageReactionsList;->reactions:Ljava/util/ArrayList;"
private const val PEER_REACTION = "Lorg/telegram/tgnet/TLRPC\$MessagePeerReaction;"
private const val PEER = "Lorg/telegram/tgnet/TLRPC\$Peer;"
private const val SORT = "Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V"
private const val PRINTING_USER = "Lorg/telegram/messenger/MessagesController\$PrintingUser;"
private const val ENTRY_KEY = "Ljava/util/Map\$Entry;->getKey()Ljava/lang/Object;"
private const val ENTRY_VALUE = "Ljava/util/Map\$Entry;->getValue()Ljava/lang/Object;"
private const val LONG_VALUE = "Ljava/lang/Long;->longValue()J"
private const val PRINTING_STRING = "$IGNORE_CONTROLLER->getPrintingString(JJZ)Ljava/lang/CharSequence;"
private const val POPUP_LAYOUT = "Lorg/telegram/ui/ActionBar/ActionBarPopupWindow\$ActionBarPopupWindowLayout;"
private const val IGNORE_VIEW = "Landroid/view/View;"
private const val IGNORE_VIEW_GROUP = "Landroid/view/ViewGroup;"
private const val IGNORE_CHAR_SEQUENCE = "Ljava/lang/CharSequence;"

internal const val REACTIONS_OF = "$BLOCKED_SENDERS->reactionsOf(Ljava/lang/Object;)V"
internal const val REACTORS = "$BLOCKED_SENDERS->reactors(Ljava/util/ArrayList;)Ljava/util/ArrayList;"
internal const val REACTED = "$BLOCKED_SENDERS->reacted(Ljava/lang/Object;Ljava/util/List;)V"
internal const val TYPING = "$BLOCKED_SENDERS->typing(Ljava/lang/Object;Ljava/util/ArrayList;)Ljava/util/ArrayList;"
internal const val PREVIEW = "$BLOCKED_SENDERS->preview(Ljava/util/ArrayList;)Ljava/util/ArrayList;"
internal const val AVATAR_PRESSED = "$IGNORED_USERS->avatarPressed(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val AVATAR_PREVIEW = "$IGNORED_USERS->avatarPreview(Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val AVATAR_ROWS = "$IGNORED_USERS->avatarRows(Ljava/lang/Object;)V"
internal const val AVATAR_OPTIONS = "$IGNORED_USERS->avatarOptions(Ljava/lang/Object;)V"
internal const val IS_VOICE = "$MESSAGE_OBJECT->isVoice()Z"
internal const val IS_ROUND_VIDEO = "$MESSAGE_OBJECT->isRoundVideo()Z"

/** Puts in each of the ignore list's other places, warning about any this build doesn't fit. */
internal fun BytecodePatchContext.applyIgnoreListPlaces() {
    ignoreListPlace("reaction pictures") { applyReactions(resolveReactionChips(), resolveWhoReacted()) }
    ignoreListPlace("typing") { applyTyping(resolveTyping()) }
    ignoreListPlace("chat list preview") { applyPreview(resolvePreview()) }
    ignoreListPlace("picture long press") { applyAvatar(resolveAvatar()) }
    ignoreListPlace("voice messages") { resolveVoices(); writeVoiceStubs(install = true) }
}

/** Hide replies to hidden people has a switch of its own, and a build it doesn't fit shows no row for it. Answers whether it went in. */
internal fun BytecodePatchContext.applyHiddenReplies(): Boolean = try {
    resolveHiddenReplies()
    writeHiddenReplyStubs(install = true)
    true
} catch (unfit: PatchException) {
    patchLog.warning("Hide blocked users in groups: ${unfit.message}. The patch goes on without hiding replies to hidden people.")
    false
}

private inline fun ignoreListPlace(what: String, place: () -> Unit) {
    try {
        place()
    } catch (unfit: PatchException) {
        patchLog.warning("Hide blocked users in groups: ${unfit.message}. The patch goes on without the ignore list's $what.")
    }
}

/** The build's own copy of [method] in its mutable class. */
private fun BytecodePatchContext.ignoreMutable(method: Method): MutableMethod =
    tgMutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.returnType == method.returnType &&
            it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }

/** An invoke of [reference] with [registers], plain when they all fit four bits, a range when they're in a row. */
internal fun ignoreInvoke(registers: List<Int>, reference: String): String {
    if (registers.all { it <= 15 }) return "invoke-static {${registers.joinToString { "v$it" }}}, $reference"
    controlShape(registers.zipWithNext().all { (a, b) -> b == a + 1 }, "the registers for $reference can't be passed")
    return "invoke-static/range {v${registers.first()} .. v${registers.last()}}, $reference"
}

private fun Instruction.ignoreCall(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.ignoreType(): String? = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type
private fun ignoreStatic(flags: Int) = AccessFlags.STATIC.isSet(flags)
private fun ClassDef.ignoreOwn() = origType.startsWith("Lapp/hushtelegram/")
private fun FieldReference.ignoreRef() = "$definingClass->$name:$type"

/** Whether nothing but [at] itself goes on to [at] + 1, so code put in there runs on every way through. */
private fun ControlFlow.onlyFrom(at: Int) = normal.indices.filter { at + 1 in normal[it] } == listOf(at)

/** A user's ID, or 0 for anything else: what the reaction pictures and the picture's press read. */
private fun BytecodePatchContext.writeUserOf() {
    writeStub(BLOCKED_SENDERS, "userOf", 3, """
        instance-of v0, p0, $IGNORE_USER
        if-eqz v0, :hush_none
        check-cast p0, $IGNORE_USER
        iget-wide v0, p0, $IGNORE_USER->id:J
        return-wide v0
        :hush_none
        const-wide/16 v0, 0x0
        return-wide v0
    """)
}

// ---- Reaction pictures ------------------------------------------------------------------------

/** The method that lays out a message's reaction chips [method], and its calls handing a chip its pictures [calls]. */
internal class ChipSite(val method: MutableMethod, val calls: List<Int>)

/**
 * A message lays its reaction chips out in one method of the reactions layout, which takes the
 * message, reads its recent reactions and hands each chip the users to picture, an ArrayList, in
 * one call per kind of chip.
 */
internal fun BytecodePatchContext.resolveReactionChips(): ChipSite {
    controlHook(BLOCKED_SENDERS, "reactionsOf", listOf(IGNORE_OBJECT), "V")
    controlHook(BLOCKED_SENDERS, "reactors", listOf(IGNORE_ARRAY_LIST), IGNORE_ARRAY_LIST)
    controlHook(BLOCKED_SENDERS, "userOf", listOf(IGNORE_OBJECT), "J")
    requireReachable("$IGNORE_USER->id:J", false)
    val found = mutableListOf<Method>()
    forEachClassMentioning(Mention.reference(RECENT_REACTIONS)) { cls ->
        if (cls.ignoreOwn()) return@forEachClassMentioning
        cls.methods.filterTo(found) { m ->
            !ignoreStatic(m.accessFlags) && m.origReturnType == "V" && m.origParameterTypes.size == 3 &&
                m.origParameterTypes[0] == MESSAGE_OBJECT && m.origParameterTypes[1] == "Z" &&
                m.controlBody().any { it.controlRef() == RECENT_REACTIONS }
        }
    }
    val method = ignoreMutable(found.controlSingle("the reaction chips' layout"))
    val body = method.controlBody()
    val calls = body.indices.filter { i ->
        val call = body[i].ignoreCall()
        body[i].opcode == Opcode.INVOKE_VIRTUAL && call != null && !call.definingClass.startsWith("Ljava/") &&
            call.origReturnType == "V" && call.origParameterTypes == listOf(IGNORE_ARRAY_LIST)
    }
    controlShape(calls.isNotEmpty(), "the reaction chips no longer get their pictures as a list")
    controlShape(calls.map { body[it].ignoreCall().toString() }.distinct().size == 1, "the reaction chips get their pictures in more than one way")
    return ChipSite(method, calls)
}

/** The list of who reacted to a message [owner], the field holding its message [message], and its sorts of the rows. */
internal class WhoReacted(val owner: String, val message: String, val sorts: List<Pair<MutableMethod, Int>>)

/**
 * The list of who reacted is the one class that reads a page of reactions from the server and
 * keeps a single message. Each time rows come in, it sorts its own ArrayList of them.
 */
internal fun BytecodePatchContext.resolveWhoReacted(): WhoReacted {
    controlHook(BLOCKED_SENDERS, "reacted", listOf(IGNORE_OBJECT, IGNORE_LIST), "V")
    controlHook(BLOCKED_SENDERS, "reactedMessage", listOf(IGNORE_OBJECT), IGNORE_OBJECT)
    controlHook(BLOCKED_SENDERS, "peerUser", listOf(IGNORE_OBJECT), "J")
    requireReachable("$PEER_REACTION->peer_id:$PEER", false)
    requireReachable("$PEER->user_id:J", false)
    val owners = mutableListOf<ClassDef>()
    forEachClassMentioning(Mention.reference(REACTIONS_PAGE)) { cls ->
        if (cls.ignoreOwn()) return@forEachClassMentioning
        val reads = cls.methods.any { m -> !ignoreStatic(m.accessFlags) && m.controlBody().any { it.controlRef() == REACTIONS_PAGE } }
        if (reads && cls.fields.count { !ignoreStatic(it.accessFlags) && it.origType == MESSAGE_OBJECT } == 1) owners += cls
    }
    val owner = owners.controlSingle("the list of who reacted")
    val message = owner.fields.single { !ignoreStatic(it.accessFlags) && it.origType == MESSAGE_OBJECT }
    val messageRef = "${owner.type}->${message.name}:${message.type}"
    requireReachable(messageRef, false)
    val rows = mutableSetOf<String>()
    val sorts = mutableListOf<Pair<Method, Int>>()
    for (m in owner.methods) {
        if (ignoreStatic(m.accessFlags)) continue
        val body = m.controlBody()
        val flow by lazy { ControlFlow.of(m) }
        for (i in body.indices) {
            if (body[i].controlRef() != SORT) continue
            val (list) = body[i].namedRegisters()
            val writes = flow.writesReaching(i, list)
            val fields = writes.map { w -> body.getOrNull(w)?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.controlField() }
            if (fields.isEmpty() || fields.any { it == null || it.definingClass != owner.type || it.type != IGNORE_ARRAY_LIST }) continue
            fields.forEach { rows += it!!.ignoreRef() }
            m.requireThisIntact("the list of who reacted", listOf(i))
            sorts += m to i
        }
    }
    controlShape(sorts.isNotEmpty() && rows.size == 1, "the list of who reacted no longer sorts one list of rows")
    return WhoReacted(owner.type, messageRef, sorts.map { (m, i) -> ignoreMutable(m) to i })
}

internal fun BytecodePatchContext.applyReactions(chips: ChipSite, list: WhoReacted) {
    // Assembled on copies first, so a refusal leaves the app untouched.
    insertChips(MutableMethod(ImmutableMethod.of(chips.method)), chips.calls)
    list.sorts.forEach { (method, sort) -> insertReacted(MutableMethod(ImmutableMethod.of(method)), sort) }
    writeUserOf()
    writeStub(BLOCKED_SENDERS, "reactedMessage", 2, """
        check-cast p0, ${list.owner}
        iget-object v0, p0, ${list.message}
        return-object v0
    """)
    writeStub(BLOCKED_SENDERS, "peerUser", 4, """
        instance-of v0, p0, $PEER_REACTION
        if-eqz v0, :hush_none
        check-cast p0, $PEER_REACTION
        iget-object v2, p0, $PEER_REACTION->peer_id:$PEER
        if-eqz v2, :hush_none
        iget-wide v0, v2, $PEER->user_id:J
        return-wide v0
        :hush_none
        const-wide/16 v0, 0x0
        return-wide v0
    """)
    insertChips(chips.method, chips.calls)
    // Last first, so a method with two sorts still finds its second where it was.
    list.sorts.sortedByDescending { it.second }.forEach { (method, sort) -> insertReacted(method, sort) }
}

/** Each chip's pictures go through the extension, and the layout's message is noted first. */
private fun insertChips(target: MutableMethod, calls: List<Int>) {
    val body = target.controlBody()
    for (call in calls.sortedDescending()) {
        val (_, users) = body[call].namedRegisters()
        target.addInstructionsAtControlFlowLabel(call, """
            invoke-static/range {v$users .. v$users}, $REACTORS
            move-result-object v$users
        """)
    }
    target.addInstructions(0, "invoke-static/range {p1 .. p1}, $REACTIONS_OF")
}

/** The list's rows go through the extension before it sorts them. */
private fun insertReacted(target: MutableMethod, sort: Int) {
    val (list) = target.controlBody()[sort].namedRegisters()
    target.addInstructionsAtControlFlowLabel(sort, ignoreInvoke(listOf(target.localRegisterCount(), list), REACTED))
}

// ---- Typing -----------------------------------------------------------------------------------

/** MessagesController.updatePrintingStrings [method], where it casts one thread's typing list [cast] in [list], and the register with the chat's ID [dialog]. */
internal class TypingSite(val method: MutableMethod, val cast: Int, val list: Int, val dialog: Int)

/**
 * Telegram builds every chat's "is typing" lines in MessagesController.updatePrintingStrings, from
 * a map of chats to maps of threads to the people typing. The people come out of a thread's map
 * entry as an ArrayList, and the chat's ID, its own entry's key cast to a Long, is read right after.
 */
internal fun BytecodePatchContext.resolveTyping(): TypingSite {
    controlHook(BLOCKED_SENDERS, "typing", listOf(IGNORE_OBJECT, IGNORE_ARRAY_LIST), IGNORE_ARRAY_LIST)
    controlHook(BLOCKED_SENDERS, "typingUser", listOf(IGNORE_OBJECT), "J")
    requireReachable("$PRINTING_USER->userId:J", false)
    val method = tgMutableClassDefBy(IGNORE_CONTROLLER).methods
        .filter { it.origName == "updatePrintingStrings" && it.parameterTypes.isEmpty() && it.origReturnType == "V" }
        .controlSingle("MessagesController.updatePrintingStrings")
    val body = method.controlBody()
    val cast = body.indices.filter { i ->
        i >= 2 && body[i].opcode == Opcode.CHECK_CAST && body[i].ignoreType() == IGNORE_ARRAY_LIST &&
            body[i - 1].opcode == Opcode.MOVE_RESULT_OBJECT && body[i - 1].namedRegisters() == body[i].namedRegisters() &&
            body[i - 2].controlRef() == ENTRY_VALUE
    }.controlSingle("the typing list of a chat")
    val (list) = body[cast].namedRegisters()
    val read = (cast + 1 until body.size).firstOrNull { body[it].controlRef() == LONG_VALUE }
    controlShape(read != null, "the typing list's chat ID is gone")
    val (dialog) = body[read!!].namedRegisters()
    val flow = ControlFlow.of(method)
    val key = flow.writesReaching(cast + 1, dialog).singleOrNull()
    controlShape(key != null && key >= 2 && body[key].opcode == Opcode.CHECK_CAST && body[key].ignoreType() == IGNORE_LONG &&
        body[key - 1].opcode == Opcode.MOVE_RESULT_OBJECT && body[key - 2].controlRef() == ENTRY_KEY,
        "the typing list's chat ID isn't a chat's key")
    controlShape(flow.writesReaching(read, dialog) == setOf(key) && dialog != list, "the typing list's chat ID changes before it's read")
    controlShape(flow.onlyFrom(cast), "something jumps into the typing list")
    return TypingSite(method, cast, list, dialog)
}

internal fun BytecodePatchContext.applyTyping(site: TypingSite) {
    insertTyping(MutableMethod(ImmutableMethod.of(site.method)), site)
    writeStub(BLOCKED_SENDERS, "typingUser", 3, """
        instance-of v0, p0, $PRINTING_USER
        if-eqz v0, :hush_none
        check-cast p0, $PRINTING_USER
        iget-wide v0, p0, $PRINTING_USER->userId:J
        return-wide v0
        :hush_none
        const-wide/16 v0, 0x0
        return-wide v0
    """)
    insertTyping(site.method, site)
}

private fun insertTyping(target: MutableMethod, site: TypingSite) {
    target.addInstructions(site.cast + 1, """
        ${ignoreInvoke(listOf(site.dialog, site.list), TYPING)}
        move-result-object v${site.list}
    """)
}

// ---- Chat list preview ------------------------------------------------------------------------

/** The chat list row's update [method] and its casts of a chat's newest messages [casts]. */
internal class ChatPreviewSite(val method: MutableMethod, val casts: List<Int>)

/**
 * A chat list row reads the chat's newest messages from MessagesController.dialogMessage, an
 * ArrayList per chat, in the one method that also reads the chat's typing line. Each read gets the
 * map, takes the chat's entry and casts it to an ArrayList.
 */
internal fun BytecodePatchContext.resolvePreview(): ChatPreviewSite {
    controlHook(BLOCKED_SENDERS, "preview", listOf(IGNORE_ARRAY_LIST), IGNORE_ARRAY_LIST)
    controlHook(BLOCKED_SENDERS, "account", listOf(IGNORE_OBJECT), "I")
    controlHook(BLOCKED_SENDERS, "messageId", listOf(IGNORE_OBJECT), "I")
    requireReachable("$MESSAGE_OBJECT->currentAccount:I", false)
    requireReachable("$MESSAGE_OBJECT->getId()I", false)
    val found = mutableListOf<Pair<Method, List<Int>>>()
    forEachClassMentioning(Mention.member(IGNORE_CONTROLLER, "dialogMessage")) { cls ->
        if (cls.ignoreOwn()) return@forEachClassMentioning
        for (m in cls.methods) {
            val body = m.controlBody()
            if (body.none { it.controlRef() == PRINTING_STRING }) continue
            val casts = previewCasts(m, body)
            if (casts.isNotEmpty()) found += m to casts
        }
    }
    val (method, casts) = found.controlSingle("the chat list row's preview")
    controlShape(ControlFlow.of(method).let { flow -> casts.all { flow.onlyFrom(it) } }, "something jumps into the chat list row's preview")
    return ChatPreviewSite(ignoreMutable(method), casts)
}

/** Each cast to ArrayList of an entry the method just took out of dialogMessage. */
private fun previewCasts(method: Method, body: List<Instruction>): List<Int> {
    val flow by lazy { ControlFlow.of(method) }
    return body.indices.filter { i ->
        if (i < 2 || body[i].opcode != Opcode.CHECK_CAST || body[i].ignoreType() != IGNORE_ARRAY_LIST) return@filter false
        if (body[i - 1].opcode != Opcode.MOVE_RESULT_OBJECT || body[i - 1].namedRegisters() != body[i].namedRegisters()) return@filter false
        val get = body[i - 2].ignoreCall()
        if (get == null || get.origParameterTypes != listOf("J") || get.origReturnType != IGNORE_OBJECT) return@filter false
        val map = body[i - 2].namedRegisters().first()
        val writes = flow.writesReaching(i - 2, map)
        writes.isNotEmpty() && writes.all { w ->
            val field = body.getOrNull(w)?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.controlField()
            field != null && field.origDefiningClass == IGNORE_CONTROLLER && field.origName == "dialogMessage"
        }
    }
}

internal fun BytecodePatchContext.applyPreview(site: ChatPreviewSite) {
    insertPreview(MutableMethod(ImmutableMethod.of(site.method)), site.casts)
    writeMessageKeyStubs(install = true)
    insertPreview(site.method, site.casts)
}

/** What tells one message from another: its account and its ID. The preview and hidden replies both ask. */
internal fun BytecodePatchContext.writeMessageKeyStubs(install: Boolean) {
    writeStub(BLOCKED_SENDERS, "account", 2, """
        check-cast p0, $MESSAGE_OBJECT
        iget v0, p0, $MESSAGE_OBJECT->currentAccount:I
        return v0
    """, install)
    writeStub(BLOCKED_SENDERS, "messageId", 2, """
        check-cast p0, $MESSAGE_OBJECT
        invoke-virtual {p0}, $MESSAGE_OBJECT->getId()I
        move-result v0
        return v0
    """, install)
}

private fun insertPreview(target: MutableMethod, casts: List<Int>) {
    val body = target.controlBody()
    for (cast in casts.sortedDescending()) {
        val (messages) = body[cast].namedRegisters()
        target.addInstructions(cast + 1, """
            invoke-static/range {v$messages .. v$messages}, $PREVIEW
            move-result-object v$messages
        """)
    }
}

// ---- Voice messages (#177) ----------------------------------------------------------------------

/**
 * A group's hidden voice messages ride the same hooks as an ignored person's messages and only need
 * to tell a voice message or a round video apart, which MessageObject's own isVoice() and
 * isRoundVideo() do for its bubbles and player. Until the stubs are written the extension knows no
 * voice message, and the picture's long press doesn't offer to hide them.
 */
internal fun BytecodePatchContext.resolveVoices() {
    controlHook(BLOCKED_SENDERS, "voiceOrRound", listOf(IGNORE_OBJECT), "Z")
    controlHook(BLOCKED_SENDERS, "voicesKnown", emptyList(), "Z")
    requireReachable(IS_VOICE, false)
    requireReachable(IS_ROUND_VIDEO, false)
    writeVoiceStubs(install = false)
}

internal fun BytecodePatchContext.writeVoiceStubs(install: Boolean) {
    writeStub(BLOCKED_SENDERS, "voiceOrRound", 2, """
        check-cast p0, $MESSAGE_OBJECT
        invoke-virtual {p0}, $IS_VOICE
        move-result v0
        if-nez v0, :hush_yes
        invoke-virtual {p0}, $IS_ROUND_VIDEO
        move-result v0
        :hush_yes
        return v0
    """, install)
    writeStub(BLOCKED_SENDERS, "voicesKnown", 1, """
        const/4 v0, 0x1
        return v0
    """, install)
}

// ---- A long press on a person's picture --------------------------------------------------------

/**
 * The chat screen's long press handler for a person's picture [handler], the fields from its
 * delegate to the chat screen [outer] and on to the chat [chat], the preview data's person [data],
 * the picture preview's fill-in [preview] with its setShowing call [showing] at the end (true
 * there, false to close it), its static row adder [addRow], and its menu [popup] and theme [theme]
 * fields; and where there's no preview, the picture's own menu's show call in the handler [show]
 * and its row adder [addOption], or null where the build has no such menu.
 */
internal class AvatarSite(
    val handler: MutableMethod, val outer: String, val chat: String, val data: String,
    val preview: MutableMethod, val showing: Int, val showingCall: String, val addRow: String, val popup: String, val theme: String,
    val show: Int?, val addOption: MethodReference?,
)

/** A static factory of the picture preview's data: (TLRPC.User, int, an array of menu items) to its own class. */
private fun Method.isPreviewFactory() = ignoreStatic(accessFlags) && parameterTypes.size == 3 &&
    parameterTypes[0].toString() == IGNORE_USER && parameterTypes[1].toString() == "I" &&
    parameterTypes[2].toString().startsWith("[") && returnType == definingClass

/**
 * A long press on a person's picture beside their message goes to one method of the chat screen's
 * cell delegate, taking the cell and the person. It builds the picture preview's data with a static
 * factory and reads the chat off the chat screen the delegate holds. The preview's layout fills
 * itself in from that data in one method, which adds its menu rows through a static adder and ends
 * on its setShowing(true); where the preview can't show, the handler opens the picture's own menu.
 */
internal fun BytecodePatchContext.resolveAvatar(): AvatarSite {
    controlHook(IGNORED_USERS, "avatarPressed", listOf(IGNORE_OBJECT, IGNORE_OBJECT, IGNORE_OBJECT), "V")
    controlHook(IGNORED_USERS, "avatarPreview", listOf(IGNORE_OBJECT, IGNORE_OBJECT), "V")
    controlHook(IGNORED_USERS, "avatarRows", listOf(IGNORE_OBJECT), "V")
    controlHook(IGNORED_USERS, "avatarOptions", listOf(IGNORE_OBJECT), "V")
    controlHook(IGNORED_USERS, "avatarGroup", listOf(IGNORE_OBJECT), "J")
    controlHook(IGNORED_USERS, "previewObject", listOf(IGNORE_OBJECT), IGNORE_OBJECT)
    controlHook(IGNORED_USERS, "addPreviewRow", listOf(IGNORE_OBJECT, "I", IGNORE_STRING, "Z"), IGNORE_OBJECT)
    controlHook(IGNORED_USERS, "closePreview", listOf(IGNORE_OBJECT), "V")
    controlHook(IGNORED_USERS, "addOption", listOf(IGNORE_OBJECT, "I", IGNORE_STRING, IGNORE_RUNNABLE), "V")
    controlHook(BLOCKED_SENDERS, "userOf", listOf(IGNORE_OBJECT), "J")
    requireReachable("$IGNORE_USER->id:J", false)
    controlMembers(IGNORE_CHAT, "broadcast:Z", "monoforum:Z", "id:J")

    val factories = mutableListOf<Method>()
    classDefForEach { cls -> if (!cls.ignoreOwn()) cls.methods.filterTo(factories) { it.isPreviewFactory() } }
    val dataType = factories.map { it.definingClass }.distinct().controlSingle("the picture preview's data")
    val person = tgMutableClassDefBy(dataType).fields.filter { !ignoreStatic(it.accessFlags) && it.type == IGNORE_OBJECT }
        .controlSingle("the picture preview's person")
    val data = "$dataType->${person.name}:${person.type}"
    requireReachable(data, false)

    class Handler(val method: Method, val open: Boolean, val outer: FieldReference, val chat: FieldReference)
    val handlers = mutableListOf<Handler>()
    val previews = mutableListOf<Method>()
    forEachClassMentioning(Mention.type(dataType)) { cls ->
        if (cls.ignoreOwn()) return@forEachClassMentioning
        for (m in cls.methods) {
            if (ignoreStatic(m.accessFlags)) continue
            val types = m.parameterTypes.map(CharSequence::toString)
            if (types == listOf(dataType) && m.origReturnType == "V" && cls.fields.any { it.type == POPUP_LAYOUT }) previews += m
            if (types.size != 2 || !types[0].startsWith("L") || types[1] != IGNORE_USER || m.origReturnType != "Z") continue
            val body = m.controlBody()
            if (body.none { it.opcode == Opcode.INVOKE_STATIC && it.ignoreCall()?.definingClass == dataType }) continue
            val outers = body.mapNotNull { i -> i.takeIf { it.opcode == Opcode.IGET_OBJECT }?.controlField()?.takeIf { it.definingClass == cls.type } }
            val pairs = body.mapNotNull { i ->
                val field = i.takeIf { it.opcode == Opcode.IGET_OBJECT }?.controlField()
                if (field == null || field.type != IGNORE_CHAT) null
                else outers.firstOrNull { it.type == field.definingClass }?.let { it to field }
            }.distinctBy { "${it.first.ignoreRef()}|${it.second.ignoreRef()}" }
            if (pairs.size == 1) handlers += Handler(m, AccessFlags.PUBLIC.isSet(cls.accessFlags), pairs[0].first, pairs[0].second)
        }
    }
    val found = handlers.controlSingle("the long press on a person's picture in a chat")
    controlShape(found.open, "the picture's long press handler is out of reach")
    val handler = ignoreMutable(found.method)
    requireReachable(found.outer.ignoreRef(), false)
    requireReachable(found.chat.ignoreRef(), false)

    val preview = ignoreMutable(previews.controlSingle("the picture preview's fill-in"))
    val layout = preview.definingClass
    val body = preview.controlBody()
    val end = body.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    val showing = end - 1
    val showingCall = body.getOrNull(showing)?.ignoreCall()
    controlShape(end > 0 && body[showing].opcode == Opcode.INVOKE_VIRTUAL && showingCall != null &&
        showingCall.definingClass == layout && showingCall.origParameterTypes == listOf("Z") && showingCall.origReturnType == "V",
        "the picture preview no longer ends on showing itself")
    val adders = body.mapNotNull { it.takeIf { i -> i.opcode == Opcode.INVOKE_STATIC_RANGE || i.opcode == Opcode.INVOKE_STATIC }?.ignoreCall() }
        .filter { it.parameterTypes.size == 7 && it.parameterTypes.take(6).map(CharSequence::toString) == listOf("Z", "Z", IGNORE_VIEW_GROUP, "I", IGNORE_CHAR_SEQUENCE, "Z") }
        .distinctBy { it.toString() }
    val addRow = adders.controlSingle("the picture preview's row adder")
    val themeType = addRow.parameterTypes[6].toString()
    val layoutClass = tgMutableClassDefBy(layout)
    val popup = layoutClass.fields.filter { !ignoreStatic(it.accessFlags) && it.type == POPUP_LAYOUT }.controlSingle("the picture preview's menu")
    val theme = layoutClass.fields.filter { !ignoreStatic(it.accessFlags) && it.type == themeType }.controlSingle("the picture preview's theme")
    val popupRef = "$layout->${popup.name}:${popup.type}"
    val themeRef = "$layout->${theme.name}:${theme.type}"
    requireReachable(addRow.toString(), true)
    requireReachable(showingCall.toString(), false)
    requireReachable(popupRef, false)
    requireReachable(themeRef, false)

    // The picture's own menu, where the preview can't show: built by a static factory of its own
    // class taking a view, filled with rows, and shown by a call right before the handler's return.
    val steps = handler.controlBody()
    val menus = steps.mapNotNull { it.takeIf { i -> i.opcode == Opcode.INVOKE_STATIC }?.ignoreCall() }
        .filter { it.returnType == it.definingClass && IGNORE_VIEW in it.parameterTypes.map(CharSequence::toString) }
        .map { it.definingClass }.distinct()
    var show: Int? = null
    var addOption: MethodReference? = null
    if (menus.isNotEmpty()) {
        val menu = menus.controlSingle("the picture's own menu")
        show = steps.indices.filter { i ->
            val call = steps[i].ignoreCall()
            i + 1 < steps.size && steps[i + 1].opcode == Opcode.RETURN && steps[i].opcode == Opcode.INVOKE_VIRTUAL &&
                call != null && call.definingClass == menu && call.parameterTypes.isEmpty() && call.origReturnType == "V"
        }.controlSingle("the picture's own menu's show call")
        val adds = tgMutableClassDefBy(menu).methods.filter { m ->
            !ignoreStatic(m.accessFlags) && m.origReturnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("I", IGNORE_CHAR_SEQUENCE, IGNORE_RUNNABLE, "Z") &&
                // The other adder of that shape reads its flag as whether to add the row at all, and returns first.
                m.controlBody().take(3).none { it.opcode == Opcode.RETURN_VOID }
        }
        addOption = adds.controlSingle("the picture's own menu's row adder")
        requireReachable(addOption.toString(), false)
    }
    return AvatarSite(handler, found.outer.ignoreRef(), found.chat.ignoreRef(), data, preview, showing, showingCall.toString(),
        addRow.toString(), popupRef, themeRef, show, addOption)
}

internal fun BytecodePatchContext.applyAvatar(site: AvatarSite) {
    insertAvatar(MutableMethod(ImmutableMethod.of(site.handler)), MutableMethod(ImmutableMethod.of(site.preview)), site)
    writeUserOf()
    // A group's dialog ID is its chat ID negated; a channel and a channel's direct messages are no group.
    writeStub(IGNORED_USERS, "avatarGroup", 4, """
        check-cast p0, ${site.handler.definingClass}
        iget-object v2, p0, ${site.outer}
        if-eqz v2, :hush_none
        iget-object v2, v2, ${site.chat}
        if-eqz v2, :hush_none
        iget-boolean v0, v2, $IGNORE_CHAT->broadcast:Z
        if-nez v0, :hush_none
        iget-boolean v0, v2, $IGNORE_CHAT->monoforum:Z
        if-nez v0, :hush_none
        iget-wide v0, v2, $IGNORE_CHAT->id:J
        neg-long v0, v0
        return-wide v0
        :hush_none
        const-wide/16 v0, 0x0
        return-wide v0
    """)
    writeStub(IGNORED_USERS, "previewObject", 2, """
        check-cast p0, ${site.data.substringBefore("->")}
        iget-object v0, p0, ${site.data}
        return-object v0
    """)
    // Added the way the preview adds its own rows: not the first, the given last, no red text.
    writeStub(IGNORED_USERS, "addPreviewRow", 11, """
        check-cast p0, ${site.preview.definingClass}
        const/4 v0, 0x0
        move v1, p3
        iget-object v2, p0, ${site.popup}
        move v3, p1
        move-object v4, p2
        const/4 v5, 0x0
        iget-object v6, p0, ${site.theme}
        invoke-static/range {v0 .. v6}, ${site.addRow}
        move-result-object v0
        return-object v0
    """)
    writeStub(IGNORED_USERS, "closePreview", 2, """
        check-cast p0, ${site.preview.definingClass}
        const/4 v0, 0x0
        invoke-virtual {p0, v0}, ${site.showingCall}
        return-void
    """)
    site.addOption?.let { add ->
        writeStub(IGNORED_USERS, "addOption", 5, """
            check-cast p0, ${add.definingClass}
            const/4 v0, 0x0
            invoke-virtual {p0, p1, p2, p3, v0}, $add
            return-void
        """)
    }
    insertAvatar(site.handler, site.preview, site)
}

/** The handler's press goes to the extension first, the preview's rows before it shows, and the menu's before it shows. */
private fun insertAvatar(handler: MutableMethod, preview: MutableMethod, site: AvatarSite) {
    site.show?.let { show ->
        val (menu) = handler.controlBody()[show].namedRegisters()
        handler.addInstructionsAtControlFlowLabel(show, "invoke-static/range {v$menu .. v$menu}, $AVATAR_OPTIONS")
    }
    handler.addInstructions(0, "invoke-static/range {p0 .. p2}, $AVATAR_PRESSED")
    val (layout) = preview.controlBody()[site.showing].namedRegisters()
    preview.addInstructionsAtControlFlowLabel(site.showing, "invoke-static/range {v$layout .. v$layout}, $AVATAR_ROWS")
    preview.addInstructions(0, "invoke-static/range {p0 .. p1}, $AVATAR_PREVIEW")
}
