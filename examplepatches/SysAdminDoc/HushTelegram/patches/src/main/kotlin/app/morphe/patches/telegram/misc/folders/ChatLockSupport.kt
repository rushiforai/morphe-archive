/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.folders

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.extension.localRegisterCount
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
import app.morphe.patches.telegram.ads.GET_SPONSORED_PEERS
import app.morphe.patches.telegram.misc.drafts.CHAT_MESSAGES
import app.morphe.patches.telegram.misc.drafts.GLOBAL_MESSAGES
import app.morphe.patches.telegram.misc.drafts.PUBLIC_POSTS
import app.morphe.patches.telegram.misc.drafts.USERNAMES
import app.morphe.patches.telegram.misc.mymessages.screenBase
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val CHAT_LOCK = "$EXTENSION_PACKAGE/misc/ChatLock;"
internal const val CHAT_LOCK_OPENS = "$CHAT_LOCK->opens(Ljava/lang/Object;)Z"
internal const val LAUNCH_ACTIVITY = "Lorg/telegram/ui/LaunchActivity;"
internal const val FINGERPRINT_LOCK = "$SHARED_CONFIG->useFingerprintLock:Z"
private const val CHAT_BUNDLE = "Landroid/os/Bundle;"

/** What the chat screen's onFragmentCreate reads from its arguments to know the chat it opens. */
internal val CHAT_SCREEN_KEYS = listOf("chat_id", "user_id", "enc_id", "dialog_folder_id")

/**
 * What the chat lock's stubs reach in this build: Telegram's BaseFragment [base], whose members keep
 * their names, and LaunchActivity's static getLastFragment() [last].
 */
internal class ChatLockRefs(val base: String, val last: String) {
    val arguments get() = "$base->getArguments()$CHAT_BUNDLE"
    val account get() = "$base->getCurrentAccount()I"
    val present get() = "$base->presentFragment($base)Z"
    val close get() = "$base->removeSelfFromStack()V"
}

/**
 * Where the chat lock asks: the start of the chat screen's onFragmentCreate [create], which every way
 * into a chat goes through. Or [missing], why this build's chat screen can't take it.
 */
internal class ChatLockPlan(val create: MutableMethod?, val refs: ChatLockRefs?, val missing: String?) {
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) {
        insertChatGate(into(create ?: return))
    }
}

/**
 * The extension answers first, through [hook]. A no makes onFragmentCreate answer false, which tells
 * Telegram not to show the screen at all, before the screen has read or registered anything; a yes
 * goes on to the stock first instruction.
 */
internal fun insertChatGate(target: MutableMethod, hook: String = CHAT_LOCK_OPENS) {
    val self = target.localRegisterCount()
    target.addInstructionsWithLabels(0, """
        invoke-static/range {v$self .. v$self}, $hook
        move-result v0
        if-nez v0, :hush_open
        const/4 v0, 0x0
        return v0
    """, ExternalLabel("hush_open", target.getInstruction(0)))
}

/** The extension's side of the chat lock: the hook and its stubs, or a throw that leaves the switch out. */
internal fun BytecodePatchContext.requireChatLockRuntime() {
    requireStatusMethod("chatLock")
    controlHook(CHAT_LOCK, "opens", listOf("Ljava/lang/Object;"), "Z")
    controlHook(CHAT_LOCK, "arguments", listOf("Ljava/lang/Object;"), CHAT_BUNDLE)
    controlHook(CHAT_LOCK, "account", listOf("Ljava/lang/Object;"), "I")
    controlHook(CHAT_LOCK, "present", listOf("Ljava/lang/Object;"), "Z")
    controlHook(CHAT_LOCK, "close", listOf("Ljava/lang/Object;"), "V")
    controlHook(CHAT_LOCK, "fingerprintOn", emptyList(), "Z")
    requireReachable(FINGERPRINT_LOCK, true)
}

/**
 * The chat screen is the one Telegram screen whose onFragmentCreate reads a chat, a user and a secret
 * chat from its arguments, and the folder it was opened in. Its base, BaseFragment, keeps its members'
 * names, and LaunchActivity's getLastFragment() is the static one that asks the screen stack for its
 * last screen. Found and assembled on a copy, or [ChatLockPlan.missing] says why not.
 */
internal fun BytecodePatchContext.resolveChatLock(): ChatLockPlan = try {
    chatLock().also { plan -> plan.apply { MutableMethod(ImmutableMethod.of(it)) } }
} catch (failed: PatchException) {
    ChatLockPlan(null, null, failed.message?.removePrefix("Local controls: ")?.removeSuffix(" (before editing)"))
} catch (failed: RuntimeException) {
    ChatLockPlan(null, null, "the chat screen can't be read (${failed.javaClass.simpleName}: ${failed.message})")
}

private fun BytecodePatchContext.chatLock(): ChatLockPlan {
    requireChatLockRuntime()
    val found = mutableListOf<Pair<String, String>>()
    forEachClassMentioning(Mention.string("enc_id") and Mention.string("dialog_folder_id")) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        cls.methods.filter { it.opensChat() }.forEach { found += cls.type to it.toString() }
    }
    val (type, wanted) = found.controlSingle("the chat screen")
    val create = tgMutableClassDefBy(type).methods.single { it.toString() == wanted }
    // The hook's answer goes in a register of the screen's own, under the one this takes.
    controlShape(create.localRegisterCount() >= 1, "the chat screen has no register to answer in")
    val flow = try {
        ControlFlow.of(create)
    } catch (failed: IllegalArgumentException) {
        throw PatchException("Local controls: the chat screen can't be read (${failed.message}) (before editing)")
    }
    controlShape(flow.normal.none { 0 in it } && flow.exceptional.none { 0 in it },
        "something jumps back to the start of the chat screen")

    val base = screenBase(type)
    controlShape(base != null, "the chat screen's base class is missing")
    controlMembers(base!!, "getArguments()$CHAT_BUNDLE", "getCurrentAccount()I", "presentFragment($base)Z", "removeSelfFromStack()V")

    // getLastFragment(), not getSafeLastFragment(): the screen in front, whatever it is.
    val launch = tgClassDefByOrNull(LAUNCH_ACTIVITY)
    controlShape(launch != null && AccessFlags.PUBLIC.isSet(launch.accessFlags), "Telegram's main screen is missing")
    val lasts = launch!!.methods.filter { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) && AccessFlags.PUBLIC.isSet(m.accessFlags) && m.parameterTypes.isEmpty() && m.returnType == base &&
            m.controlBody().filter { it.opcode == Opcode.INVOKE_INTERFACE }.mapNotNull { it.controlRef() }.let { calls ->
                calls.isNotEmpty() && calls.all { it.substringAfter("->") == "getLastFragment()$base" }
            }
    }
    val last = lasts.controlSingle("the main screen's last screen").toString()
    requireReachable(last, true)
    return ChatLockPlan(create, ChatLockRefs(base, last), null)
}

/** Whether this is a screen's onFragmentCreate that reads which chat to open from its arguments. */
private fun Method.opensChat() = origName == "onFragmentCreate" && parameterTypes.isEmpty() && origReturnType == "Z" &&
    !AccessFlags.STATIC.isSet(accessFlags) && controlBody().mapNotNull { it.controlString() }.toSet().containsAll(CHAT_SCREEN_KEYS)

/** Gives the chat lock's stubs this build's chat screen base, screen stack and fingerprint switch. */
internal fun BytecodePatchContext.writeChatLockStubs(refs: ChatLockRefs) {
    writeStub(CHAT_LOCK, "arguments", 2, """
        check-cast p0, ${refs.base}
        invoke-virtual {p0}, ${refs.arguments}
        move-result-object v0
        return-object v0
    """)
    writeStub(CHAT_LOCK, "account", 2, """
        check-cast p0, ${refs.base}
        invoke-virtual {p0}, ${refs.account}
        move-result v0
        return v0
    """)
    // Shown over the screen in front, the way Telegram opens a chat; with none, nothing to show it over.
    writeStub(CHAT_LOCK, "present", 3, """
        invoke-static {}, ${refs.last}
        move-result-object v0
        if-nez v0, :hush_show
        const/4 v1, 0x0
        return v1
        :hush_show
        check-cast p0, ${refs.base}
        invoke-virtual {v0, p0}, ${refs.present}
        move-result v1
        return v1
    """)
    writeStub(CHAT_LOCK, "close", 1, """
        check-cast p0, ${refs.base}
        invoke-virtual {p0}, ${refs.close}
        return-void
    """)
    writeStub(CHAT_LOCK, "fingerprintOn", 1, """
        sget-boolean v0, $FINGERPRINT_LOCK
        return v0
    """)
}

internal const val CHAT_LOCK_PROFILE = "$CHAT_LOCK->profileOpens(Ljava/lang/Object;)Z"
internal const val CHAT_LOCK_MEDIA = "$CHAT_LOCK->mediaOpens(Ljava/lang/Object;)Z"
internal const val CHAT_LOCK_TOPICS = "$CHAT_LOCK->topicsOpens(Ljava/lang/Object;)Z"

/** What the profile's onFragmentCreate reads: the person or group, a secret chat, and whether it's the profile tab. */
internal val PROFILE_SCREEN_KEYS = listOf("user_id", "chat_id", "dialog_id", "my_profile", "hasMainTabs")

/** What the shared media screen's onFragmentCreate reads. */
internal val MEDIA_SCREEN_KEYS = listOf("type", "dialog_id", "topic_id", "hashtag", "storiesCount", "start_from")

/** What the topic list's constructor reads from the arguments it keeps: the forum, and what it's picked for. */
internal val TOPICS_SCREEN_KEYS = listOf("chat_id", "for_select", "forward_to", "bot_share_to")

/** A screen of a locked chat with its own gate: its onFragmentCreate [create], or [missing] says why not. */
internal class ChatScreenGate(val what: String, val create: MutableMethod?, val hook: String, val missing: String?) {
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) {
        insertChatGate(into(create ?: return), hook)
    }
}

/**
 * A locked forum's topic list and the chat list's side panel. The side panel opens a forum by calling
 * the topic list's onFragmentCreate itself and showing the screen whatever it answers, so its [panel]
 * method has to heed the answer too. The stubs reach [topics], the topic list's class, and [parent],
 * the field the side panel's own topic lists keep the chat list in.
 */
internal class TopicsGate(
    val create: MutableMethod?,
    val panel: MutableMethod?,
    val topics: String?,
    val parent: String?,
    val base: String?,
    val missing: String?,
    private val origTopics: String? = topics,
) {
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) {
        insertChatGate(into(create ?: return), CHAT_LOCK_TOPICS)
        into(panel!!).heedPanel(origTopics!!)
    }
}

/** The other screens a locked chat shows: its profile, its shared media and a locked forum's topic list. */
internal class ChatLockScreens(val profile: ChatScreenGate, val media: ChatScreenGate, val topics: TopicsGate)

/**
 * Finds the profile, shared media and topic list screens, and rehearses each one's gate on a copy.
 * Each is on its own: one this build can't gate comes back with why, and the lock goes on without it.
 * [base] is BaseFragment, which the chat lock's stubs cast a screen to.
 */
internal fun BytecodePatchContext.resolveChatLockScreens(base: String) = ChatLockScreens(
    profile = rehearsedGate("the profile") { screenGate("the profile", CHAT_LOCK_PROFILE, base, PROFILE_SCREEN_KEYS) },
    media = rehearsedGate("shared media") { screenGate("shared media", CHAT_LOCK_MEDIA, base, MEDIA_SCREEN_KEYS) },
    topics = try {
        topicsGate(base).also { plan -> plan.apply { MutableMethod(ImmutableMethod.of(it)) } }
    } catch (failed: PatchException) {
        TopicsGate(null, null, null, null, null, gateMissing(failed))
    } catch (failed: RuntimeException) {
        TopicsGate(null, null, null, null, null, "the topic list can't be read (${failed.javaClass.simpleName}: ${failed.message})")
    },
)

private fun gateMissing(failed: PatchException) = failed.message?.removePrefix("Local controls: ")?.removeSuffix(" (before editing)")

private fun rehearsedGate(what: String, find: () -> ChatScreenGate): ChatScreenGate = try {
    find().also { plan -> plan.apply { MutableMethod(ImmutableMethod.of(it)) } }
} catch (failed: PatchException) {
    ChatScreenGate(what, null, "", gateMissing(failed))
} catch (failed: RuntimeException) {
    ChatScreenGate(what, null, "", "$what can't be read (${failed.javaClass.simpleName}: ${failed.message})")
}

/** The one screen whose onFragmentCreate reads every one of [keys], ready for a gate through [hook]. */
private fun BytecodePatchContext.screenGate(what: String, hook: String, base: String, keys: List<String>): ChatScreenGate {
    controlHook(CHAT_LOCK, hook.substringAfter("->").substringBefore("("), listOf("Ljava/lang/Object;"), "Z")
    val found = mutableListOf<Pair<String, String>>()
    forEachClassMentioning(keys.map(Mention::string).reduce { all, key -> all and key }) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        cls.methods.filter { it.isFragmentCreate() && it.loadsAll(keys) }.forEach { found += cls.type to it.toString() }
    }
    val (type, wanted) = found.controlSingle(what)
    val create = tgMutableClassDefBy(type).methods.single { it.toString() == wanted }
    requireGateFits(create, what, type, base)
    return ChatScreenGate(what, create, hook, null)
}

/** Whether a gate can go at the start of [create]: a register to answer in, nothing jumping back there, a screen of [base]'s. */
private fun BytecodePatchContext.requireGateFits(create: Method, what: String, type: String, base: String) {
    controlShape(create.localRegisterCount() >= 1, "$what has no register to answer in")
    val flow = try {
        ControlFlow.of(create)
    } catch (failed: IllegalArgumentException) {
        throw PatchException("Local controls: $what can't be read (${failed.message}) (before editing)")
    }
    controlShape(flow.normal.none { 0 in it } && flow.exceptional.none { 0 in it }, "something jumps back to the start of $what")
    controlShape(screenBase(type) == base, "$what isn't a screen the chat lock's stubs reach")
}

private fun Method.isFragmentCreate() = origName == "onFragmentCreate" && parameterTypes.isEmpty() && origReturnType == "Z" &&
    !AccessFlags.STATIC.isSet(accessFlags) && implementation != null

private fun Method.loadsAll(keys: List<String>) = controlBody().mapNotNull { it.controlString() }.toSet().containsAll(keys)

/**
 * The topic list is the screen whose constructor reads a forum and what it's picked for from its
 * arguments. The side panel is the one place that calls its onFragmentCreate and drops the answer.
 */
private fun BytecodePatchContext.topicsGate(base: String): TopicsGate {
    controlHook(CHAT_LOCK, "topicsOpens", listOf("Ljava/lang/Object;"), "Z")
    controlHook(CHAT_LOCK, "slidingTopics", listOf("Ljava/lang/Object;"), "Z")
    controlHook(CHAT_LOCK, "freshTopics", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;")
    val found = mutableListOf<String>()
    forEachClassMentioning(Mention.string("for_select") and Mention.string("bot_share_to")) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        if (cls.methods.any { it.origName == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(CHAT_BUNDLE) && it.loadsAll(TOPICS_SCREEN_KEYS) }) {
            found += cls.type
        }
    }
    val topics = found.controlSingle("the topic list")
    val cls = tgMutableClassDefBy(topics)
    val init = cls.methods.single { it.origName == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(CHAT_BUNDLE) }
    controlShape(AccessFlags.PUBLIC.isSet(cls.accessFlags) && !AccessFlags.ABSTRACT.isSet(cls.accessFlags) && AccessFlags.PUBLIC.isSet(init.accessFlags),
        "the topic list can't be made from outside it")
    val create = cls.methods.filter { it.isFragmentCreate() }.controlSingle("the topic list's onFragmentCreate")
    requireGateFits(create, "the topic list", topics, base)
    controlMembers(base, "getArguments()$CHAT_BUNDLE")

    val panels = mutableListOf<Pair<String, String>>()
    val origTopics = cls.origType
    forEachClassMentioning(Mention.type(origTopics)) { owner ->
        owner.methods.filter { method -> method.controlBody().let { body -> body.indices.any { body.dropsAnswerOf(it, origTopics) } } }
            .forEach { panels += owner.type to it.toString() }
    }
    val (owner, wanted) = panels.controlSingle("the chat list's side panel")
    val panel = tgMutableClassDefBy(owner).methods.single { it.toString() == wanted }
    val parent = panel.panelParent(origTopics)
    panel.panelCall(origTopics)
    return TopicsGate(create, panel, topics, parent, base, null, origTopics)
}

/** Whether [at] calls [topics]' onFragmentCreate and goes on without reading the answer. */
private fun List<Instruction>.dropsAnswerOf(at: Int, topics: String) =
    (this[at].opcode == Opcode.INVOKE_VIRTUAL || this[at].opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
        this[at].controlRef() == "$topics->onFragmentCreate()Z" && getOrNull(at + 1)?.opcode != Opcode.MOVE_RESULT

/** Where the side panel opens a topic list, the paused check's way past it, and a register free between them. */
private class PanelCall(val call: Int, val skip: Int, val free: Int)

private fun Method.panelCall(topics: String): PanelCall {
    val body = controlBody()
    val call = body.indices.filter { body.dropsAnswerOf(it, topics) }.controlSingle("the side panel's topic list")
    // The side panel opens nothing while it's paused: `iget-boolean vP, panel.paused; if-nez vP, past`.
    val check = (call - 1 downTo maxOf(1, call - 4)).firstOrNull { at ->
        body[at].opcode == Opcode.IF_NEZ && body[at - 1].opcode == Opcode.IGET_BOOLEAN &&
            body[at].namedRegisters().first() == body[at - 1].namedRegisters().first()
    }
    controlShape(check != null, "the side panel no longer checks it's paused before it opens a topic list")
    val flow = try {
        ControlFlow.of(this)
    } catch (failed: IllegalArgumentException) {
        throw PatchException("Local controls: the side panel can't be read (${failed.message}) (before editing)")
    }
    val skip = flow.normal[check!!].filter { it != check + 1 }.controlSingle("the side panel's way past a topic list")
    controlShape(flow.normal.withIndex().none { (at, next) -> at != call && call + 1 in next } && flow.exceptional.none { call + 1 in it },
        "something jumps into the side panel right after it opens a topic list")
    val free = freeLocalsAt("the side panel's answer", call + 1, 1, listOf(skip), highest = 255).single()
    return PanelCall(call, skip, free)
}

/**
 * The field the side panel writes the chat list into on its topic list, between making it and asking
 * it: `iput-object chatList, topics, Topics->parent`. Its type is the side panel's own class.
 */
private fun Method.panelParent(topics: String): String {
    val body = controlBody()
    val call = body.indices.single { body.dropsAnswerOf(it, topics) }
    val screen = body[call].namedRegisters().first()
    val made = (call - 1 downTo 0).firstOrNull { at ->
        body[at].opcode == Opcode.INVOKE_DIRECT && body[at].controlRef() == "$topics-><init>($CHAT_BUNDLE)V" && body[at].namedRegisters().first() == screen
    }
    controlShape(made != null, "the side panel no longer makes the topic list it opens")
    val writes = (made!! + 1 until call).filter { at ->
        body[at].opcode == Opcode.IPUT_OBJECT && body[at].namedRegisters().getOrNull(1) == screen && body[at].controlField()?.let { field ->
            field.origDefiningClass == topics && field.type == definingClass
        } == true
    }
    val write = writes.controlSingle("the chat list the side panel hands its topic list")
    return body[write].controlField()!!.toString()
}

/**
 * Makes the side panel heed the topic list's answer: right after the call, a no takes the same way
 * past as a paused side panel, so nothing of the forum shows.
 */
internal fun MutableMethod.heedPanel(origTopics: String) {
    val site = panelCall(origTopics)
    addInstructionsWithLabels(site.call + 1, """
        move-result v${site.free}
        if-eqz v${site.free}, :hush_past
    """, ExternalLabel("hush_past", getInstruction(site.skip)))
}

/** Gives the topic list's stubs this build's class and the side panel's field. */
internal fun BytecodePatchContext.writeTopicsStubs(gate: TopicsGate) {
    writeStub(CHAT_LOCK, "slidingTopics", 2, """
        check-cast p0, ${gate.topics}
        iget-object v0, p0, ${gate.parent}
        if-eqz v0, :hush_own
        const/4 v0, 0x1
        return v0
        :hush_own
        const/4 v0, 0x0
        return v0
    """)
    writeStub(CHAT_LOCK, "freshTopics", 3, """
        check-cast p0, ${gate.base}
        invoke-virtual {p0}, ${gate.base}->getArguments()$CHAT_BUNDLE
        move-result-object v0
        new-instance v1, ${gate.topics}
        invoke-direct {v1, v0}, ${gate.topics}-><init>($CHAT_BUNDLE)V
        return-object v1
    """)
}

internal const val CHAT_LOCK_FOUND = "$CHAT_LOCK->keepFound(Ljava/util/ArrayList;Ljava/lang/Object;)Z"
private const val FOUND_MESSAGE = "Lorg/telegram/messenger/MessageObject;"
private const val FOUND_LIST = "Ljava/util/ArrayList;"
private const val FOUND_ADD = "$FOUND_LIST->add(Ljava/lang/Object;)Z"
private const val FOUND_JOIN = "$FOUND_LIST->addAll(Ljava/util/Collection;)Z"
private const val FOUND_TEXT = "Ljava/lang/String;"
private const val FOUND_REQUESTS = "Lorg/telegram/tgnet/"

/** A list search shows that the hook can't take: [part] names it, and [why] says what's off. */
internal class FoundGap(val part: String, val why: String)

/** Instruction [index] of [method] adds a message search found to the list [part] shows. */
internal class FoundSite(val part: String, val method: MutableMethod, val index: Int) {
    /** Hands the add to the extension, which leaves a locked chat's message out: same registers, same size. */
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) {
        val target = into(method)
        val add = target.getInstruction(index)
        check(add.opcode == Opcode.INVOKE_VIRTUAL && add.controlRef() == FOUND_ADD) { "$part's add moved" }
        val (list, message) = add.namedRegisters()
        target.replaceInstruction(index, "invoke-static {v$list, v$message}, $CHAT_LOCK_FOUND")
    }
}

/** The lists search fills with messages it found in every chat: each one's add, or why it's left out. */
internal class ChatSearchPlan(val sites: List<FoundSite>, val gaps: List<FoundGap>) {
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) = sites.forEach { it.apply(into) }
}

/**
 * Search's lists of messages found in every chat: the Chats tab's Messages, under the chats and
 * contacts, and the Channels and Apps tabs. Each pages through `messages.searchGlobal` by the last
 * message of the list it shows, and one place adds each message the server sends to that list. That
 * add goes to the extension instead, which leaves out a locked chat's message. Each list is found on
 * its own and rehearsed on a copy, and one this build can't take comes back as a gap.
 *
 * The chat search adapter is the class that builds the sponsored accounts request; the Channels and
 * Apps tabs are the two searches that ask for messages and for public accounts, told apart by the
 * kind of account each asks for.
 *
 * Public posts come the same way, from `channels.searchPosts`: the Posts tab asks with the text you
 * typed, and the posts a hashtag finds page through a list of their own, told apart by the field the
 * text goes in. The Chats tab shows the first few posts for a hashtag in a list Show more hands that
 * one, and that hand-over is how the Chats tab's list is found. A chat's hashtag search asks for your
 * messages, the chat's and public posts in one method, and pages by numbers kept in a holder whose
 * list it fills.
 */
internal fun BytecodePatchContext.resolveChatSearchLists(): ChatSearchPlan {
    try {
        controlHook(CHAT_LOCK, "keepFound", listOf(FOUND_LIST, "Ljava/lang/Object;"), "Z")
        controlHook(CHAT_LOCK, "foundChat", listOf("Ljava/lang/Object;"), "J")
        controlHook(CHAT_LOCK, "foundAccount", listOf("Ljava/lang/Object;"), "I")
        controlMembers(FOUND_MESSAGE, "currentAccount:I", "getDialogId()J")
    } catch (failed: PatchException) {
        return ChatSearchPlan(emptyList(), listOf(FoundGap("search", gateMissing(failed) ?: "the search hook is missing")))
    }
    val searches = mutableListOf<Method>()
    forEachClassMentioning(Mention.type(GLOBAL_MESSAGES)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        cls.methods.filterTo(searches) { it.builds(GLOBAL_MESSAGES) }
    }
    val sites = mutableListOf<FoundSite>()
    val gaps = mutableListOf<FoundGap>()
    fun part(part: String, find: () -> FoundSite) {
        try {
            sites += find().also { site -> site.apply { MutableMethod(ImmutableMethod.of(it)) } }
        } catch (failed: PatchException) {
            gaps += FoundGap(part, gateMissing(failed) ?: "$part can't be read")
        } catch (failed: RuntimeException) {
            gaps += FoundGap(part, "$part can't be read (${failed.javaClass.simpleName}: ${failed.message})")
        }
    }
    fun paged(part: String, find: () -> Method) =
        part(part) { foundAdd(part, listOf(find().pagedLists(GLOBAL_MESSAGES).controlSingle("the list $part pages through"))) }
    var adapter: String? = null
    paged("the Chats tab's Messages") {
        val builders = mutableListOf<Method>()
        forEachClassMentioning(Mention.type(GET_SPONSORED_PEERS)) { cls ->
            if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
            cls.methods.filterTo(builders) { it.builds(GET_SPONSORED_PEERS) }
        }
        adapter = builders.controlSingle("chat search").definingClass
        searches.filter { it.definingClass == adapter }.controlSingle("chat search's message search")
    }
    for ((part, kind) in listOf("the Channels tab" to "broadcasts", "the Apps tab" to "bots")) {
        paged(part) {
            searches.filter { search ->
                search.definingClass != adapter && search.builds(USERNAMES) &&
                    search.controlBody().any { it.opcode == Opcode.IPUT_BOOLEAN && it.controlRef() == "$USERNAMES->$kind:Z" }
            }.controlSingle("$part's search")
        }
    }
    part("the media tabs") { filteredAdd("the media tabs", searches) }
    val posts = mutableListOf<Method>()
    forEachClassMentioning(Mention.type(PUBLIC_POSTS)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        cls.methods.filterTo(posts) { it.builds(PUBLIC_POSTS) }
    }
    fun pagedPosts(part: String, field: String) = posts.filter { it.stores("$PUBLIC_POSTS->$field:$FOUND_TEXT") }
        .flatMap { it.pagedLists(PUBLIC_POSTS) }.toSet().also { controlShape(it.isNotEmpty(), "the list $part pages through is missing") }
    part("the Posts tab") { foundAdd("the Posts tab", pagedPosts("the Posts tab", "query")) }
    var hashtags = emptySet<String>()
    part("the posts a hashtag finds") {
        hashtags = pagedPosts("the posts a hashtag finds", "hashtag")
        foundAdd("the posts a hashtag finds", hashtags)
    }
    part("the Chats tab's public posts") { foundAdd("the Chats tab's public posts", listOf(handedList(adapter, hashtags))) }
    part("hashtag search in a chat") {
        val search = searches.filter { it.builds(CHAT_MESSAGES) && it.builds(PUBLIC_POSTS) }.controlSingle("hashtag search in a chat")
        val holder = search.offsetHolders().controlSingle("what hashtag search in a chat pages by")
        val lists = tgClassDefByOrNull(holder)?.fields?.toList().orEmpty().filter { it.type == FOUND_LIST }
            .map { "${it.definingClass}->${it.name}:${it.type}" }
        foundAdd("hashtag search in a chat", lists)
    }
    return ChatSearchPlan(sites, gaps)
}

/**
 * The list of [owner]'s, the chat search adapter, that Show more hands one of [lists]:
 * `invoke-virtual {l, o}, ArrayList.addAll` where `l` can only be one of [lists] and `o` only a list read off [owner].
 */
private fun BytecodePatchContext.handedList(owner: String?, lists: Set<String>): String {
    controlShape(owner != null && lists.isNotEmpty(), "the lists Show more joins are missing")
    val handed = mutableSetOf<String>()
    forEachClassMentioning(Mention.anyOf(lists.map { Mention.type(it.substringBefore("->")) })) { cls ->
        for (method in cls.methods) {
            val body = method.controlBody()
            val joins = body.indices.filter { body[it].opcode == Opcode.INVOKE_VIRTUAL && body[it].controlRef() == FOUND_JOIN }
            if (joins.isEmpty()) continue
            val flow = ControlFlow.of(method)
            for (at in joins) {
                val (into, from) = body[at].namedRegisters()
                val target = flow.writesReaching(at, into).singleOrNull()?.takeIf { it >= 0 } ?: continue
                val source = flow.writesReaching(at, from).singleOrNull()?.takeIf { it >= 0 } ?: continue
                if (body[target].opcode != Opcode.IGET_OBJECT || body[target].controlField()?.key() !in lists) continue
                val field = body[source].controlField() ?: continue
                if (body[source].opcode == Opcode.IGET_OBJECT && field.type == FOUND_LIST && field.definingClass == owner) handed += field.key()
            }
        }
    }
    return handed.toList().controlSingle("the list Show more hands the posts a hashtag finds")
}

/** The classes whose number a search reads each request's `offset_id` from, `iget`, the one write that reaches the store. */
private fun Method.offsetHolders(): List<String> {
    val body = controlBody()
    val flow = ControlFlow.of(this)
    val holders = mutableSetOf<String>()
    for (at in body.indices) {
        val field = body[at].controlField() ?: continue
        if (body[at].opcode != Opcode.IPUT || field.name != "offset_id" || !field.definingClass.startsWith(FOUND_REQUESTS)) continue
        val read = flow.writesReaching(at, body[at].namedRegisters()[0]).singleOrNull()?.takeIf { it >= 0 } ?: continue
        if (body[read].opcode == Opcode.IGET) body[read].controlField()?.let { holders += it.definingClass }
    }
    return holders.toList()
}

/** Whether this method stores [field] (`Lowner;->name:Type`) in an object. */
private fun Method.stores(field: String) = controlBody().any { it.opcode == Opcode.IPUT_OBJECT && it.controlRef() == field }

/**
 * The media tabs, and the Chats tab with a date or chat filter, show what the filtered search view
 * finds. Its search (a chat, three more numbers, a filter, a switch, the text and whether to clear)
 * starts a runnable that asks for messages in every chat, and the callback the runnable hands its
 * request makes a message of each one the server sends and adds it to a list of its own, which goes
 * to the view on the main thread. That add is the one place, among everything those runnables make.
 */
private fun BytecodePatchContext.filteredAdd(part: String, searches: List<Method>): FoundSite {
    val found = mutableListOf<Pair<String, Pair<String, Int>>>()
    for (run in searches.filter { it.origName == "run" && it.parameterTypes.isEmpty() && it.origReturnType == "V" }) {
        val runnable = run.definingClass
        var started = false
        forEachClassMentioning(Mention.type(runnable)) { cls ->
            if (cls.methods.any { it.isFilteredSearch() && it.controlBody().any { made -> made.makes(runnable) } }) started = true
        }
        if (!started) continue
        val made = run.controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }.map { it.madeType() }.toSet() - runnable
        for (type in made) {
            val callback = tgClassDefByOrNull(type) ?: continue
            for (method in callback.methods) {
                val body = method.controlBody()
                val adds = body.indices.filter { body[it].opcode == Opcode.INVOKE_VIRTUAL && body[it].controlRef() == FOUND_ADD }
                if (adds.isEmpty()) continue
                val flow = ControlFlow.of(method)
                for (at in adds) {
                    val (into, message) = body[at].namedRegisters()
                    val lists = flow.writesReaching(at, into)
                    if (lists.size != 1 || lists.single() < 0 || !body[lists.single()].makes(FOUND_LIST)) continue
                    if (!flow.madeMessage(body, at, message)) continue
                    found += callback.type to (method.toString() to at)
                }
            }
        }
    }
    val (type, site) = found.controlSingle("what adds to the list $part show")
    val method = tgMutableClassDefBy(type).methods.single { it.toString() == site.first }
    return FoundSite(part, method, site.second)
}

/** Whether this is the filtered search view's search: four numbers, a filter, a switch, the text and a switch. */
private fun Method.isFilteredSearch(): Boolean {
    val params = parameterTypes.map(CharSequence::toString)
    return origReturnType == "V" && !AccessFlags.STATIC.isSet(accessFlags) && params.size == 8 &&
        params.take(4) == listOf("J", "J", "J", "J") && params.drop(5) == listOf("Z", "Ljava/lang/String;", "Z")
}

/** The class a `new-instance` makes, as the build names it. */
private fun Instruction.madeType() = ((this as ReferenceInstruction).reference as TypeReference).type

private fun Instruction.makes(type: String) = opcode == Opcode.NEW_INSTANCE && (madeType() == type || controlRef() == type)

/** Whether [register] can only hold a message just made or cast when it reaches [at]. */
private fun ControlFlow.madeMessage(body: List<Instruction>, at: Int, register: Int): Boolean {
    val made = writesReaching(at, register)
    return made.isNotEmpty() && made.none { it < 0 || body[it].opcode !in MADE || body[it].controlRef() != FOUND_MESSAGE }
}

/** Whether this method makes a [request]. */
private fun Method.builds(request: String) = controlBody().any { it.opcode == Opcode.NEW_INSTANCE && it.controlRef() == request }

/**
 * The lists this search pages through: each value it puts in a [request] (an offset id, peer or rate)
 * followed back, the one write that reaches each step, through moves, casts, calls and field reads to
 * a list field: the list it took its last message from, `offset_id = ((Message) last(list)).getId()`.
 */
private fun Method.pagedLists(request: String): List<String> {
    val body = controlBody()
    val flow = ControlFlow.of(this)
    val lists = mutableSetOf<String>()
    val seen = mutableSetOf<Pair<Int, Int>>()
    fun back(use: Int, register: Int, steps: Int) {
        if (steps > PAGE_STEPS || !seen.add(use to register)) return
        val at = flow.writesReaching(use, register).singleOrNull()?.takeIf { it >= 0 } ?: return
        val write = body[at]
        when (write.opcode) {
            Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT ->
                if (at > 0) body[at - 1].namedRegisters().forEach { back(at - 1, it, steps + 1) }
            in PAGE_MOVES -> back(at, write.namedRegisters().last(), steps + 1)
            in PAGE_READS -> {
                val field = write.controlField()
                if (write.opcode == Opcode.IGET_OBJECT && field?.type == FOUND_LIST) lists += field.key()
                else back(at, write.namedRegisters()[1], steps + 1)
            }
            else -> Unit
        }
    }
    for (at in body.indices) {
        if (body[at].opcode in PAGE_STORES && body[at].controlField()?.definingClass == request) back(at, body[at].namedRegisters()[0], 0)
    }
    return lists.toList()
}

private const val PAGE_STEPS = 10
private val PAGE_MOVES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16, Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16, Opcode.CHECK_CAST)
private val PAGE_READS = setOf(Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN)
private val PAGE_STORES = setOf(Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN)

private fun FieldReference.key() = "$definingClass->$name:$type"

/**
 * The one place in the app that adds a message to one of [lists]: `invoke-virtual {l, m}, ArrayList.add`
 * where `l` can only be one of [lists] read off its owner and `m` only a message just made or cast.
 */
private fun BytecodePatchContext.foundAdd(part: String, lists: Collection<String>): FoundSite {
    val found = mutableListOf<Pair<String, Pair<String, Int>>>()
    controlShape(lists.isNotEmpty(), "the list $part shows is missing")
    forEachClassMentioning(Mention.anyOf(lists.map { Mention.type(it.substringBefore("->")) }.distinct())) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        for (method in cls.methods) {
            val body = method.controlBody()
            val adds = body.indices.filter { body[it].opcode == Opcode.INVOKE_VIRTUAL && body[it].controlRef() == FOUND_ADD }
            if (adds.isEmpty()) continue
            val flow = ControlFlow.of(method)
            for (at in adds) {
                val (into, message) = body[at].namedRegisters()
                if (!flow.readsOnly(body, at, into, lists)) continue
                if (!flow.madeMessage(body, at, message)) continue
                found += cls.type to (method.toString() to at)
            }
        }
    }
    val (type, site) = found.controlSingle("what adds to the list $part shows")
    val method = tgMutableClassDefBy(type).methods.single { it.toString() == site.first }
    return FoundSite(part, method, site.second)
}

private val MADE = setOf(Opcode.NEW_INSTANCE, Opcode.CHECK_CAST)

/**
 * Whether [register] at [at] can only hold one of [lists] read off its owner. The Posts tab picks its
 * list by a flag (`iget-object` of one field or the other), so every write reaching it has to be such a read.
 */
private fun ControlFlow.readsOnly(body: List<Instruction>, at: Int, register: Int, lists: Collection<String>): Boolean {
    val reads = writesReaching(at, register)
    return reads.isNotEmpty() && reads.all {
        it >= 0 && body[it].opcode == Opcode.IGET_OBJECT && body[it].controlField()?.key() in lists
    }
}

/** Gives the search hook's stubs Telegram's message: the chat it's in and its account. */
internal fun BytecodePatchContext.writeChatSearchStubs() {
    writeStub(CHAT_LOCK, "foundChat", 3, """
        check-cast p0, $FOUND_MESSAGE
        invoke-virtual {p0}, $FOUND_MESSAGE->getDialogId()J
        move-result-wide v0
        return-wide v0
    """)
    writeStub(CHAT_LOCK, "foundAccount", 2, """
        check-cast p0, $FOUND_MESSAGE
        iget v0, p0, $FOUND_MESSAGE->currentAccount:I
        return v0
    """)
}
