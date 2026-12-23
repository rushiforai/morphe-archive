/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.mymessages

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.chattypefolders.switchCaseStart
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.BitSet

internal const val BOT_TOPICS = "$EXTENSION_PACKAGE/misc/BotTopics;"
/** BotTopics.ITEM: the extension's View as topics number in a bot chat's menu at the top. */
internal const val BOT_TOPICS_ITEM = -86
private const val TOPICS_OBJECT = "Ljava/lang/Object;"
private const val TOPICS_STRING = "Ljava/lang/String;"
private const val TOPICS_BUNDLE = "Landroid/os/Bundle;"
private const val TOPICS_MESSAGES = "Lorg/telegram/messenger/MessagesController;"
private const val TOPICS_CONTROLLER = "Lorg/telegram/messenger/TopicsController;"
private const val TOPICS_USERS = "Lorg/telegram/messenger/UserObject;"
private const val TOPICS_USER = "Lorg/telegram/tgnet/TLRPC\$User;"
private const val TOPICS_CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private const val TOPICS_TOPIC = "Lorg/telegram/tgnet/TLRPC\$TL_forumTopic;"
private const val TOPICS_MESSAGE = "Lorg/telegram/tgnet/TLRPC\$Message;"
private const val VIEW_AS_MESSAGES = "Lorg/telegram/tgnet/TLRPC\$TL_channels_toggleViewForumAsMessages;-><init>()V"
private const val PUT_LONG = "Landroid/os/BaseBundle;->putLong(Ljava/lang/String;J)V"
private const val PUT_LONG_BUNDLE = "Landroid/os/Bundle;->putLong(Ljava/lang/String;J)V"
private const val CHAT_ID = "chat_id"
private const val FOR_SELECT = "for_select"
/** ChatObject.ACTION_INVITE and ACTION_MANAGE_TOPICS, as Telegram's permission check takes them. */
private const val MAY_INVITE = 3
private const val MAY_MANAGE_TOPICS = 15

/** Telegram's `putLong("chat_id", id)` at [at] in [method], whose ID is negative when the topics are a bot's. */
internal class PeerWrite(val method: MutableMethod, val at: Int)

/**
 * The chat list's own way to open a screen [entry], the topic list [list] with the update [shown] every
 * change of it ends in, its menu's choices [click], and the places that hand its dialog on as a chat
 * [peers]. The topic list keeps its dialog in [dialog], whether it's open for a pick in [selecting],
 * its title bar in [avatar], its Add members item in [members], and whether it goes once the next screen
 * is in place in [leaving]. [topic] is the topic a chat screen was opened on, [fromTopics] marks a chat
 * opened from its topic list, [toTopics] puts a chat's topic list in the chat's place, and
 * [messagesItem] is the number of the list's View as Messages item.
 */
internal class BotTopicsSite(
    val base: String, val list: String, val entry: MutableMethod, val shown: MutableMethod, val click: MutableMethod,
    val peers: List<PeerWrite>, val dialog: FieldReference, val selecting: FieldReference, val avatar: FieldReference,
    val members: FieldReference, val leaving: FieldReference, val topic: FieldReference, val fromTopics: FieldReference,
    val outer: FieldReference, val toTopics: MethodReference, val messagesItem: Int,
)

/**
 * Two menus ask Telegram's server to show a group's topics as messages: the chat's, which My messages
 * already found, and the topic list's, which leads to the list itself. The list takes a bot already,
 * as a negative chat ID, and opening a topic of it or its profile are the two places that still write
 * that ID as a group's.
 */
internal fun BytecodePatchContext.resolveBotTopics(site: MyMessagesSite): BotTopicsSite {
    requireStatusMethod("botTopics")
    controlHook(BOT_TOPICS, "opens", listOf(TOPICS_OBJECT, TOPICS_OBJECT), TOPICS_OBJECT)
    controlHook(BOT_TOPICS, "peer", listOf(TOPICS_BUNDLE, TOPICS_STRING, "J"), "V")
    controlHook(BOT_TOPICS, "listShown", listOf(TOPICS_OBJECT), "V")
    controlHook(BOT_TOPICS, "listClick", listOf(TOPICS_OBJECT, "I"), "Z")
    controlHook(BOT_TOPICS, "arguments", listOf(TOPICS_OBJECT), TOPICS_BUNDLE)
    controlHook(BOT_TOPICS, "account", listOf(TOPICS_OBJECT), "I")
    controlHook(BOT_TOPICS, "bot", listOf("I", "J"), "Z")
    controlHook(BOT_TOPICS, "name", listOf("I", "J"), TOPICS_STRING)
    controlHook(BOT_TOPICS, "empty", listOf("I", "J"), "Z")
    controlHook(BOT_TOPICS, "list", listOf("J"), TOPICS_OBJECT)
    controlHook(BOT_TOPICS, "listDialog", listOf(TOPICS_OBJECT), "J")
    controlHook(BOT_TOPICS, "dress", listOf(TOPICS_OBJECT, TOPICS_STRING), "V")
    controlHook(BOT_TOPICS, "listOf", listOf(TOPICS_OBJECT), TOPICS_OBJECT)
    controlHook(BOT_TOPICS, "messagesItem", emptyList(), "I")
    controlHook(BOT_TOPICS, "openChat", listOf(TOPICS_OBJECT, "J"), "Z")
    controlHook(BOT_TOPICS, "last", listOf(TOPICS_OBJECT), "Z")
    controlHook(BOT_TOPICS, "openList", listOf(TOPICS_OBJECT), "V")

    val chat = site.chat
    val base = screenBase(chat)
    controlShape(base != null, "the chat screen's base class is missing")
    controlMembers(base!!, "presentFragment($base)Z", "getArguments()$TOPICS_BUNDLE", "getCurrentAccount()I", "isLastFragment()Z")

    // The topic list's menu, and the list behind it.
    val menus = mutableListOf<Pair<String, Method>>()
    forEachClassMentioning(Mention.reference(VIEW_AS_MESSAGES)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/") || cls.type == site.header.delegate.definingClass) return@forEachClassMentioning
        cls.methods.filter { m -> m.controlBody().any { it.controlRef() == VIEW_AS_MESSAGES } }.forEach { menus += cls.type to it }
    }
    val (menu, found) = menus.controlSingle("the topic list's menu")
    controlShape(!AccessFlags.STATIC.isSet(found.accessFlags) && found.origReturnType == "V" && found.origParameterTypes == listOf("I"),
        "the topic list's menu no longer answers with an item's number")
    val click = tgMutableClassDefBy(menu).methods.single { it.toString() == found.toString() }
    val choices = click.controlBody()
    val outer = choices.filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.controlField() }
        .filter { it.definingClass == menu && extendsScreen(it.type, base) }.distinctBy { it.toString() }.controlSingle("the topic list behind its menu")
    val list = outer.type
    val listClass = tgMutableClassDefBy(list)

    // View as Messages asks the server, marks the list to go, and opens the chat marked as coming from it.
    val asks = choices.indices.filter { choices[it].controlRef() == VIEW_AS_MESSAGES }.controlSingle("the topic list's View as Messages")
    val after = choices.drop(asks + 1).take(30).filter { it.opcode == Opcode.IPUT_BOOLEAN }.mapNotNull { it.controlField() }
    val leaving = after.firstOrNull { it.definingClass == list }
    val marked = after.firstOrNull { it.definingClass == chat }
    controlShape(leaving != null && marked != null, "View as Messages no longer opens the chat in the topic list's place")
    val flow = ControlFlow.of(click)
    val messagesItem = choices.filterIsInstance<SwitchPayload>().flatMap { p -> p.switchElements.map { it.key } }.distinct()
        .filter { key -> switchCaseStart(choices, key)?.let { flow.reaches(it, asks) } == true }
        .controlSingle("the number of the topic list's View as Messages item")

    // The chat's own View as Topics puts the list in the chat's place.
    val toTopics = listClass.methods.filter { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) && m.origReturnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf(chat)
    }.controlSingle("the switch from a chat to its topics")
    val fromTopics = toTopics.controlBody().filter { it.opcode == Opcode.IPUT_BOOLEAN }.mapNotNull { it.controlField() }
        .filter { it.definingClass == chat }.distinctBy { it.toString() }.controlSingle("the chat's mark for a switch from its topics")
    controlShape(fromTopics.toString() == marked.toString(), "the two switches between a chat and its topics mark it differently")

    // What the list was opened with.
    val opened = listClass.methods.filter { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(TOPICS_BUNDLE) }
        .controlSingle("the topic list's constructor").controlBody()
    val dialog = opened.keptAfter(CHAT_ID, Opcode.IPUT_WIDE, list)
    val selecting = opened.keptAfter(FOR_SELECT, Opcode.IPUT_BOOLEAN, list)

    // The list's own updates: the title bar's, which shows a bot's picture already, and the one it ends with.
    val updates = listClass.methods.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.origReturnType == "V" && it.origParameterTypes == listOf("Z") }
    val header = updates.filter { m -> m.controlBody().any { it.setsUserAvatar() } }.controlSingle("the topic list's title bar update").controlBody()
    val pictured = header.indices.filter { header[it].setsUserAvatar() }.controlSingle("the bot's picture in the topic list")
    val avatar = header.ownFieldIn(header[pictured].namedRegisters().first(), pictured, list, "the topic list's title bar")
    val invites = header.permissionChecks().filter { it.second == MAY_INVITE }.map { it.first }.controlSingle("the topic list's Add members check")
    val hides = (invites + 1..minOf(invites + 12, header.lastIndex)).firstOrNull { header[it].call()?.let { c -> c.name == "setVisibility" && c.origParameterTypes == listOf("I") } == true }
    controlShape(hides != null, "the topic list no longer hides Add members")
    val members = header.ownFieldIn(header[hides!!].namedRegisters().first(), hides, list, "the topic list's Add members item")
    val shown = updates.filter { m -> m.controlBody().permissionChecks().any { it.second == MAY_MANAGE_TOPICS } }.controlSingle("the topic list's New topic update")
    controlShape(header.any { it.call()?.toString() == shown.toString() }, "the title bar's update no longer ends in the New topic one")

    // The two places that write the list's dialog as a chat's ID.
    val profile = updates.filter { m -> m.controlBody().chatIdWrites().isNotEmpty() }.controlSingle("the topic list's profile")
    val openers = mutableListOf<Pair<String, Method>>()
    val asked = listOf(base, "J", TOPICS_TOPIC, "I", TOPICS_BUNDLE).sorted()
    forEachClassMentioning(Mention.reference("$TOPICS_TOPIC->topicStartMessage:$TOPICS_MESSAGE")) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        cls.methods.filter { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == chat && m.origParameterTypes.sorted() == asked
        }.forEach { openers += cls.type to it }
    }
    val (owner, opener) = openers.controlSingle("the way Telegram opens a topic")
    val openerMethod = tgMutableClassDefBy(owner).methods.single { it.toString() == opener.toString() }
    val peers = listOf(profile, openerMethod).map { m -> PeerWrite(m, m.controlBody().chatIdWrites().controlSingle("the chat ID in ${m.name}")) }
    for (peer in peers) {
        val registers = peer.method.controlBody()[peer.at].namedRegisters()
        controlShape(registers.size == 4 && registers.all { it < 16 }, "the chat ID in ${peer.method.name} sits out of a hook's reach")
    }

    // The chat list, which has a presentFragment of its own that every chat it opens goes through.
    val entries = mutableListOf<String>()
    val made = "$list-><init>($TOPICS_BUNDLE)V"
    forEachClassMentioning(Mention.reference(made)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/") || cls.type == base || cls.type == list || extendsScreen(cls.type, list)) return@forEachClassMentioning
        if (cls.methods.any { it.presents(base) } && cls.methods.any { m -> m.controlBody().any { it.call()?.toString() == made } }) entries += cls.type
    }
    val entry = tgMutableClassDefBy(entries.controlSingle("the chat list")).methods.single { it.presents(base) }

    val topic = tgMutableClassDefBy(chat).fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.origType == TOPICS_TOPIC }
        .controlSingle("the chat screen's topic")

    for (reference in listOf(dialog, selecting, avatar, members, leaving!!, topic, fromTopics, outer).map { "${it.definingClass}->${it.name}:${it.type}" } +
        listOf(made, "$chat-><init>($TOPICS_BUNDLE)V", "${avatar.type}->setTitle(Ljava/lang/CharSequence;)V",
            "${avatar.type}->getSubtitleTextView()Landroid/view/View;")) requireReachable(reference, false)
    requireReachable(toTopics.toString(), true)
    controlMembers(TOPICS_MESSAGES, "static getInstance(I)$TOPICS_MESSAGES", "getUser(Ljava/lang/Long;)$TOPICS_USER", "topicsController:$TOPICS_CONTROLLER")
    controlMembers(TOPICS_CONTROLLER, "getTopics(J)Ljava/util/ArrayList;", "endIsReached(J)Z")
    controlMembers(TOPICS_USERS, "static isBotForum($TOPICS_USER)Z", "static getUserName($TOPICS_USER)$TOPICS_STRING")
    return BotTopicsSite(base, list, entry, shown, click, peers, dialog, selecting, avatar, members, leaving, topic, fromTopics, outer, toTopics, messagesItem)
}

/** Whether this is a screen's own presentFragment, which takes the screen to open. */
private fun Method.presents(base: String) = origName == "presentFragment" && returnType == "Z" &&
    parameterTypes.map(CharSequence::toString) == listOf(base) && controlBody().isNotEmpty()

private fun Instruction.setsUserAvatar() = call()?.let { it.name == "setUserAvatar" && it.origParameterTypes == listOf(TOPICS_USER) } == true

/** Whether running on from [from] can get to [to]. */
private fun ControlFlow.reaches(from: Int, to: Int): Boolean {
    val seen = BitSet()
    val pending = ArrayDeque(listOf(from))
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        if (at == to) return true
        if (seen[at]) continue
        seen.set(at)
        pending += normal[at]
        pending += exceptional[at]
    }
    return false
}

/** The field of [owner] that keeps what the argument [key] says, written with [write] right after it's read. */
private fun List<Instruction>.keptAfter(key: String, write: Opcode, owner: String): FieldReference {
    val read = indices.filter { this[it].controlString() == key }.controlSingle("the topic list's $key argument")
    val kept = drop(read + 1).take(6).firstOrNull { it.opcode == write }?.controlField()
    controlShape(kept != null && kept.definingClass == owner, "the topic list no longer keeps its $key argument")
    return kept!!
}

/** The field of [owner] that [register] holds at [at], which the code before it reads. */
private fun List<Instruction>.ownFieldIn(register: Int, at: Int, owner: String, what: String): FieldReference {
    val field = (at - 1 downTo 0).firstOrNull { i -> this[i].opcode.setsRegister() && (this[i] as? OneRegisterInstruction)?.registerA == register }
        ?.let { this[it] }?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.controlField()
    controlShape(field != null && field.definingClass == owner, "$what isn't the topic list's own")
    return field!!
}

/** Each of Telegram's permission checks on a chat, by its place and the action it asks about. */
private fun List<Instruction>.permissionChecks(): List<Pair<Int, Int>> = indices.mapNotNull { at ->
    this[at].takeIf { it.opcode == Opcode.INVOKE_STATIC }?.call()
        ?.takeIf { it.origReturnType == "Z" && it.origParameterTypes == listOf("I", TOPICS_CHAT) } ?: return@mapNotNull null
    val register = this[at].namedRegisters().first()
    val action = (at - 1 downTo maxOf(0, at - 6)).map { this[it] }
        .firstOrNull { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == register } as? NarrowLiteralInstruction
    action?.let { at to it.narrowLiteral }
}

/** Where a bundle gets a `chat_id` of its own. */
private fun List<Instruction>.chatIdWrites(): List<Int> = indices.filter { at ->
    if (this[at].controlRef() != PUT_LONG && this[at].controlRef() != PUT_LONG_BUNDLE) return@filter false
    val key = this[at].namedRegisters()[1]
    (at - 1 downTo 0).firstOrNull { i -> this[i].opcode.setsRegister() && (this[i] as? OneRegisterInstruction)?.registerA == key }
        ?.let { this[it].controlString() } == CHAT_ID
}

/** The chat list asks which screen to open: the chat it built, or the bot's topics in its place. */
internal fun insertBotTopicsEntry(target: MutableMethod, base: String) {
    val self = target.implementation!!.registerCount - 2
    target.addInstructions(0, """
        invoke-static/range {v$self .. v${self + 1}}, $BOT_TOPICS->opens($TOPICS_OBJECT$TOPICS_OBJECT)$TOPICS_OBJECT
        move-result-object v${self + 1}
        check-cast v${self + 1}, $base
    """)
}

/** The bundle's ID goes in as a bot's when it is one, in the registers Telegram's own call used. */
internal fun replacePeerWrite(target: MutableMethod, at: Int) {
    val registers = target.controlBody()[at].namedRegisters().joinToString(", ") { "v$it" }
    target.replaceInstruction(at, "invoke-static {$registers}, $BOT_TOPICS->peer($TOPICS_BUNDLE${TOPICS_STRING}J)V")
}

internal fun insertBotTopicsShown(target: MutableMethod) {
    val self = target.implementation!!.registerCount - 2
    target.addInstructions(0, "invoke-static/range {v$self .. v$self}, $BOT_TOPICS->listShown($TOPICS_OBJECT)V")
}

/** The topic list's choices go to the extension first, and a bot's View as Messages stops there. */
internal fun insertBotTopicsClick(target: MutableMethod) {
    val self = target.implementation!!.registerCount - 2
    target.addInstructionsWithLabels(0, """
        invoke-static/range {v$self .. v${self + 1}}, $BOT_TOPICS->listClick(${TOPICS_OBJECT}I)Z
        move-result v0
        if-eqz v0, :hush_stock
        return-void
    """, ExternalLabel("hush_stock", target.getInstruction(0)))
}

/** The stubs' bodies, from the screens [topics] found. */
internal fun BytecodePatchContext.writeBotTopicsStubs(site: MyMessagesSite, topics: BotTopicsSite) {
    val chat = site.chat
    val base = topics.base
    val list = topics.list
    val user = """
        invoke-static {p0}, $TOPICS_MESSAGES->getInstance(I)$TOPICS_MESSAGES
        move-result-object v0
        invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v1
        invoke-virtual {v0, v1}, $TOPICS_MESSAGES->getUser(Ljava/lang/Long;)$TOPICS_USER
        move-result-object v0
    """
    // What a chat screen was opened with, or nothing for another screen or a chat already on a topic.
    writeStub(BOT_TOPICS, "arguments", 2, """
        instance-of v0, p0, $chat
        if-eqz v0, :none
        check-cast p0, $chat
        iget-object v0, p0, ${topics.topic}
        if-nez v0, :none
        invoke-virtual {p0}, $base->getArguments()$TOPICS_BUNDLE
        move-result-object v0
        return-object v0
        :none
        const/4 v0, 0x0
        return-object v0
    """)
    writeStub(BOT_TOPICS, "account", 2, """
        check-cast p0, $base
        invoke-virtual {p0}, $base->getCurrentAccount()I
        move-result v0
        return v0
    """)
    writeStub(BOT_TOPICS, "bot", 5, """
        $user
        invoke-static {v0}, $TOPICS_USERS->isBotForum($TOPICS_USER)Z
        move-result v0
        return v0
    """)
    writeStub(BOT_TOPICS, "name", 5, """
        $user
        invoke-static {v0}, $TOPICS_USERS->getUserName($TOPICS_USER)$TOPICS_STRING
        move-result-object v0
        return-object v0
    """)
    // Telegram keeps a bot's topics under its negative ID. None in the list says nothing until its end is known.
    writeStub(BOT_TOPICS, "empty", 6, """
        invoke-static {p0}, $TOPICS_MESSAGES->getInstance(I)$TOPICS_MESSAGES
        move-result-object v0
        iget-object v0, v0, $TOPICS_MESSAGES->topicsController:$TOPICS_CONTROLLER
        neg-long v1, p1
        invoke-virtual {v0, v1, v2}, $TOPICS_CONTROLLER->endIsReached(J)Z
        move-result p0
        if-eqz p0, :no
        invoke-virtual {v0, v1, v2}, $TOPICS_CONTROLLER->getTopics(J)Ljava/util/ArrayList;
        move-result-object v0
        if-eqz v0, :yes
        invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z
        move-result p0
        return p0
        :yes
        const/4 p0, 0x1
        return p0
        :no
        const/4 p0, 0x0
        return p0
    """)
    writeStub(BOT_TOPICS, "list", 4, """
        new-instance v0, $TOPICS_BUNDLE
        invoke-direct {v0}, $TOPICS_BUNDLE-><init>()V
        const-string v1, "$CHAT_ID"
        neg-long p0, p0
        invoke-virtual {v0, v1, p0, p1}, $PUT_LONG
        new-instance v1, $list
        invoke-direct {v1, v0}, $list-><init>($TOPICS_BUNDLE)V
        return-object v1
    """)
    writeStub(BOT_TOPICS, "listDialog", 3, """
        check-cast p0, $list
        iget-boolean v0, p0, ${topics.selecting}
        if-nez v0, :none
        iget-wide v0, p0, ${topics.dialog}
        return-wide v0
        :none
        const-wide/16 v0, 0x0
        return-wide v0
    """)
    writeStub(BOT_TOPICS, "dress", 4, """
        check-cast p0, $list
        iget-object v0, p0, ${topics.avatar}
        if-eqz v0, :members
        invoke-virtual {v0, p1}, ${topics.avatar.type}->setTitle(Ljava/lang/CharSequence;)V
        invoke-virtual {v0}, ${topics.avatar.type}->getSubtitleTextView()Landroid/view/View;
        move-result-object v0
        if-eqz v0, :members
        const/16 v1, 0x8
        invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
        :members
        iget-object v0, p0, ${topics.members}
        if-eqz v0, :done
        const/16 v1, 0x8
        invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
        :done
        return-void
    """)
    writeStub(BOT_TOPICS, "listOf", 2, """
        check-cast p0, ${topics.outer.definingClass}
        iget-object v0, p0, ${topics.outer}
        return-object v0
    """)
    writeStub(BOT_TOPICS, "messagesItem", 1, """
        const v0, ${topics.messagesItem}
        return v0
    """)
    // As the list's own View as Messages does after it asks the server, with a bot's ID as a person's.
    writeStub(BOT_TOPICS, "openChat", 5, """
        check-cast p0, $list
        new-instance v0, $TOPICS_BUNDLE
        invoke-direct {v0}, $TOPICS_BUNDLE-><init>()V
        const-string v1, "user_id"
        invoke-virtual {v0, v1, p1, p2}, $PUT_LONG
        new-instance v1, $chat
        invoke-direct {v1, v0}, $chat-><init>($TOPICS_BUNDLE)V
        const/4 v0, 0x1
        iput-boolean v0, v1, ${topics.fromTopics}
        iput-boolean v0, p0, ${topics.leaving}
        invoke-virtual {p0, v1}, $base->presentFragment($base)Z
        move-result v0
        if-nez v0, :done
        iput-boolean v0, p0, ${topics.leaving}
        :done
        return v0
    """)
    writeStub(BOT_TOPICS, "last", 2, """
        check-cast p0, $base
        invoke-virtual {p0}, $base->isLastFragment()Z
        move-result v0
        return v0
    """)
    writeStub(BOT_TOPICS, "openList", 1, """
        check-cast p0, $chat
        invoke-static {p0}, ${topics.toTopics}
        return-void
    """)
}
