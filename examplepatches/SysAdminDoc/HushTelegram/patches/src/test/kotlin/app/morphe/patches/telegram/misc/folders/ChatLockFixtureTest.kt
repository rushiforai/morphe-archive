/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.folders

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.ads.GET_SPONSORED_PEERS
import app.morphe.patches.telegram.misc.drafts.GLOBAL_MESSAGES
import app.morphe.patches.telegram.misc.drafts.PUBLIC_POSTS
import app.morphe.patches.telegram.misc.drafts.USERNAMES
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origString
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.refusedByVerifier
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

/** Lock picked chats' gate at the start of the chat screen, on every pinned build. */
class ChatLockFixtureTest {
    private fun context(build: File, without: String? = null) =
        PatchContexts.of((ExtensionDex.classes() + menuHosts(build)).distinctBy { it.type }.filter { it.type != without })

    /** The chat screen's onFragmentCreate in [context]. */
    private fun create(context: app.morphe.patcher.patch.BytecodePatchContext, build: File) =
        context.tgMutableClassDefBy(CHAT_SCREENS.getValue(flavor(build))).methods.single { it.opensChatForTest() }

    private fun Method.stock() = controlBody().filter { it.opcode != Opcode.NOP }
        .map { listOf(it.opcode, it.namedRegisters(), it.origRef()) }

    private fun BytecodePatchContext.refusals(method: Method) = refusedByVerifier(method, { tgClassDefByOrNull(it)?.superclass },
        { type -> tgClassDefByOrNull(type)?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } }).size

    @Test fun `the chat screen asks the lock first and a no keeps it from showing`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val plan = context.resolveChatLock()
            assertNull("$name: ${plan.missing}", plan.missing)
            val refs = plan.refs!!
            assertEquals("$name: BaseFragment keeps its name", BASE_FRAGMENT, refs.base)
            assertEquals("$name: getLastFragment()", "$LAUNCH_ACTIVITY->${LAST_FRAGMENT.getValue(flavor(build))}()$BASE_FRAGMENT", refs.last)

            val create = create(context, build)
            val before = create.stock()
            context.writeChatLockStubs(refs)
            plan.apply()

            val after = create.controlBody().filter { it.opcode != Opcode.NOP }
            assertEquals("$name: five instructions", before.size + 5, after.size)
            assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.CONST_4, Opcode.RETURN),
                after.take(5).map { it.opcode })
            assertEquals(CHAT_LOCK_OPENS, after[0].controlRef())
            assertEquals("$name: the screen itself", listOf(create.localRegisterCount()), after[0].namedRegisters())
            assertEquals(listOf(0), after[1].namedRegisters())
            assertEquals(listOf(0), after[2].namedRegisters())
            assertEquals(listOf(0), after[4].namedRegisters())
            assertEquals("$name: a yes runs the stock screen", listOf(3, 5), ControlFlow.of(create).normal[2].sorted())
            assertEquals("$name: the stock screen after", before, after.drop(5).map { listOf(it.opcode, it.namedRegisters(), it.origRef()) })

            val stubs = context.tgMutableClassDefBy(CHAT_LOCK)
            fun refs(method: String) = stubs.methods.single { it.origName == method }.implementation!!.instructions
                .filterIsInstance<ReferenceInstruction>().map { it.reference.origString() }
            assertEquals("$name: arguments", listOf(BASE_FRAGMENT, "$BASE_FRAGMENT->getArguments()Landroid/os/Bundle;"), refs("arguments"))
            assertEquals("$name: account", listOf(BASE_FRAGMENT, "$BASE_FRAGMENT->getCurrentAccount()I"), refs("account"))
            assertEquals("$name: shown over the screen in front", listOf(refs.last, BASE_FRAGMENT, "$BASE_FRAGMENT->presentFragment($BASE_FRAGMENT)Z"), refs("present"))
            assertEquals("$name: close", listOf(BASE_FRAGMENT, "$BASE_FRAGMENT->removeSelfFromStack()V"), refs("close"))
            assertEquals("$name: Telegram's fingerprint switch", listOf(FINGERPRINT_LOCK), refs("fingerprintOn"))
        }
    }

    @Test fun `a locked chat's profile, media and topic list ask first and the side panel heeds the answer`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val screens = context.resolveChatLockScreens(BASE_FRAGMENT)
            assertNull("$name: ${screens.profile.missing}", screens.profile.missing)
            assertNull("$name: ${screens.media.missing}", screens.media.missing)
            val topics = screens.topics
            assertNull("$name: ${topics.missing}", topics.missing)
            assertEquals("$name: the topic list", TOPICS_SCREENS.getValue(flavor(build)), topics.topics)
            assertEquals("$name: the side panel", PANELS.getValue(flavor(build)), topics.panel.toString())
            assertEquals("$name: the chat list it hands its topic list", PANEL_PARENTS.getValue(flavor(build)), topics.parent)

            val creates = listOf(screens.profile.create!!, screens.media.create!!, topics.create!!)
            assertEquals("$name: each screen", screenHooks(build).map { it.first }, creates.map { it.definingClass })
            val stock = creates.map { it.stock() }
            val panel = topics.panel!!
            val before = panel.controlBody()
            val call = before.indexOfFirst { it.controlRef() == "${topics.topics}->onFragmentCreate()Z" }
            // The paused check's way past: `iget-boolean vP, panel.paused; if-nez vP, past`, just before the call.
            val check = (call - 1 downTo call - 4).first { before[it].opcode == Opcode.IF_NEZ && before[it - 1].opcode == Opcode.IGET_BOOLEAN }
            val past = before[ControlFlow.of(panel).normal[check].single { it != check + 1 }]
            val refused = (creates + panel).map { context.refusals(ImmutableMethod.of(it)) }

            context.writeTopicsStubs(topics)
            screens.profile.apply()
            screens.media.apply()
            topics.apply()

            for ((i, create) in creates.withIndex()) {
                val hook = screenHooks(build)[i].second
                val after = create.controlBody().filter { it.opcode != Opcode.NOP }
                assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.CONST_4, Opcode.RETURN),
                    after.take(5).map { it.opcode })
                assertEquals("$name: $hook", hook, after[0].controlRef())
                assertEquals("$name: the screen itself", listOf(create.localRegisterCount()), after[0].namedRegisters())
                assertEquals("$name: a yes runs the stock screen", listOf(3, 5), ControlFlow.of(create).normal[2].sorted())
                assertEquals("$name: the stock screen after", stock[i], after.drop(5).map { listOf(it.opcode, it.namedRegisters(), it.origRef()) })
            }

            // The two can move a switch's payload, and dexlib2 pads it with a nop of its own.
            val after = panel.controlBody()
            // And a goto the two push out of reach comes back wider.
            fun List<Instruction>.code() = filter { it.opcode != Opcode.NOP }.map {
                listOf(if (it.opcode == Opcode.GOTO_16 || it.opcode == Opcode.GOTO_32) Opcode.GOTO else it.opcode, it.namedRegisters(), it.origRef())
            }
            assertEquals("$name: two instructions", before.code().size + 2, after.code().size)
            assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ), listOf(after[call + 1].opcode, after[call + 2].opcode))
            assertEquals("$name: the answer is what it checks", after[call + 1].namedRegisters(), after[call + 2].namedRegisters())
            assertEquals("$name: a no goes the paused way past", listOf(call + 3, after.indexOf(past)).sorted(),
                ControlFlow.of(panel).normal[call + 2].sorted())
            assertEquals("$name: the rest as it was", before.drop(call + 1).code(), after.drop(call + 3).code())
            assertEquals("$name: the verifier's answer", refused, (creates + panel).map { context.refusals(it) })

            val stubs = context.tgMutableClassDefBy(CHAT_LOCK)
            fun refs(method: String) = stubs.methods.single { it.origName == method }.implementation!!.instructions
                .filterIsInstance<ReferenceInstruction>().map { it.reference.origString() }
            assertEquals("$name: a side panel's own", listOf(topics.topics, topics.parent), refs("slidingTopics"))
            assertEquals("$name: a full screen one", listOf(BASE_FRAGMENT, "$BASE_FRAGMENT->getArguments()Landroid/os/Bundle;", topics.topics,
                "${topics.topics}-><init>(Landroid/os/Bundle;)V"), refs("freshTopics"))
        }
    }

    @Test fun `a screen the gate can't take is left out on its own`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val profile = context.tgMutableClassDefBy(PROFILE_SCREEN).methods.single { it.origName == "onFragmentCreate" && it.parameterTypes.isEmpty() }
            profile.addInstructionsWithLabels(1, "goto :hush_back", ExternalLabel("hush_back", profile.getInstruction(0)))
            val stockProfile = profile.stock()
            val screens = context.resolveChatLockScreens(BASE_FRAGMENT)
            assertEquals("$name: jump", "something jumps back to the start of the profile", screens.profile.missing)
            assertNull("$name: media goes on", screens.media.missing)
            assertNull("$name: topics go on", screens.topics.missing)
            screens.profile.apply()
            assertEquals("$name: nothing edited", stockProfile, profile.stock())

            // A side panel that opens a forum without checking it's paused has no way past to send a no.
            val panel = screens.topics.panel!!
            val body = panel.controlBody()
            val call = body.indexOfFirst { it.controlRef() == "${screens.topics.topics}->onFragmentCreate()Z" }
            val check = (call - 1 downTo call - 4).first { body[it].opcode == Opcode.IF_NEZ }
            panel.addInstructionsWithLabels(check, "nop")
            val stockPanel = panel.stock()
            val stockTopics = screens.topics.create!!.stock()
            val unchecked = context.resolveChatLockScreens(BASE_FRAGMENT).topics
            assertEquals("$name: paused", "the side panel no longer checks it's paused before it opens a topic list", unchecked.missing)
            unchecked.apply()
            assertEquals("$name: side panel untouched", stockPanel, panel.stock())
            assertEquals("$name: topic list untouched", stockTopics, screens.topics.create!!.stock())
        }
    }

    @Test fun `a chat screen the gate can't take is left as it is`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val looped = context(build)
            val create = create(looped, build)
            create.addInstructionsWithLabels(1, "goto :hush_back", ExternalLabel("hush_back", create.getInstruction(0)))
            val before = create.stock()
            val plan = looped.resolveChatLock()
            assertEquals("$name: jump", "something jumps back to the start of the chat screen", plan.missing)
            plan.apply()
            assertEquals("$name: nothing edited", before, create.stock())

            val noMain = context(build, without = LAUNCH_ACTIVITY)
            val stock = create(noMain, build).stock()
            val missing = noMain.resolveChatLock()
            assertEquals("$name: main screen", "Telegram's main screen is missing", missing.missing)
            missing.apply()
            assertEquals("$name: nothing edited", stock, create(noMain, build).stock())
        }
    }

    @Test fun `search hands each message it found in every chat to the lock before it lists it`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val plan = context.resolveChatSearchLists()
            assertEquals("$name: gaps", emptyList<String>(), plan.gaps.map { "${it.part}: ${it.why}" })
            assertEquals(name, FOUND_ADDS.getValue(flavor(build)), plan.sites.map { it.part to "${it.method}@${it.index}" })
            val methods = plan.sites.map { it.method }.distinctBy { System.identityHashCode(it) }
            val before = methods.map { it.code() }
            val refused = methods.map { context.refusals(ImmutableMethod.of(it)) }

            context.writeChatSearchStubs()
            plan.apply()

            for ((i, method) in methods.withIndex()) {
                val expected = before[i].toMutableList()
                for (site in plan.sites.filter { it.method === method }) {
                    val stock = expected[site.index]
                    assertEquals("$name: ${site.part} adds", listOf(Opcode.INVOKE_VIRTUAL, "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z"),
                        listOf(stock[0], stock[2]))
                    expected[site.index] = listOf(Opcode.INVOKE_STATIC, stock[1], CHAT_LOCK_FOUND)
                }
                assertEquals("$name: $method, the add and nothing else", expected, method.code())
            }
            assertEquals("$name: the verifier's answer", refused, methods.map { context.refusals(it) })

            val stubs = context.tgMutableClassDefBy(CHAT_LOCK)
            fun refs(method: String) = stubs.methods.single { it.origName == method }.implementation!!.instructions
                .filterIsInstance<ReferenceInstruction>().map { it.reference.origString() }
            assertEquals("$name: its chat", listOf(MESSAGE_OBJECT, "$MESSAGE_OBJECT->getDialogId()J"), refs("foundChat"))
            assertEquals("$name: its account", listOf(MESSAGE_OBJECT, "$MESSAGE_OBJECT->currentAccount:I"), refs("foundAccount"))
        }
    }

    @Test fun `a search list the hook can't take is left out on its own`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            // The Apps tab's add turned into something else: nothing adds a message to its list any more.
            val apps = FOUND_ADDS.getValue(flavor(build)).single { it.first == "the Apps tab" }.second
            val method = context.tgMutableClassDefBy(apps.substringBefore("->")).methods.single { it.toString() == apps.substringBefore("@") }
            val index = apps.substringAfter("@").toInt()
            val (list, message) = method.getInstruction(index).namedRegisters()
            method.replaceInstruction(index, "invoke-virtual {v$list, v$message}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z")
            val stock = method.code()

            val plan = context.resolveChatSearchLists()
            assertEquals("$name: only the Apps tab", listOf("the Apps tab: what adds to the list the Apps tab shows is missing or ambiguous"),
                plan.gaps.map { "${it.part}: ${it.why}" })
            assertEquals("$name: the others go on", listOf("the Chats tab's Messages", "the Channels tab", "the media tabs", "the Posts tab",
                "the posts a hashtag finds", "the Chats tab's public posts", "hashtag search in a chat"), plan.sites.map { it.part })
            plan.apply()
            val channels = plan.sites.single { it.part == "the Channels tab" }
            val expected = stock.toMutableList()
            if (channels.method.toString() == method.toString()) expected[channels.index] = listOf(Opcode.INVOKE_STATIC, stock[channels.index][1], CHAT_LOCK_FOUND)
            assertEquals("$name: the Apps tab as it was", expected, method.code())
        }
    }
}

private const val MESSAGE_OBJECT = "Lorg/telegram/messenger/MessageObject;"

/** Every instruction of a method, nops included, so an index reads the same before and after. */
private fun Method.code() = controlBody().map { listOf(it.opcode, it.namedRegisters(), it.origRef()) }

/**
 * Where each pinned build adds a message search found to the Chats tab's Messages, the Channels and
 * Apps tabs, the filtered search view behind the media tabs, the Posts tab, the posts a hashtag finds
 * (and the first few the Chats tab shows above them), and a chat's hashtag search, from the dex.
 */
private val FOUND_ADDS = mapOf(
    "web" to listOf("the Chats tab's Messages" to "Lvg3;->run()V@138", "the Channels tab" to "Lsf3;->run()V@464", "the Apps tab" to "Lsf3;->run()V@517",
        "the media tabs" to "Lkc4;->a(Ljava/lang/Object;Ljava/lang/Object;)V@24", "the Posts tab" to "Lfh8;->run()V@46",
        "the posts a hashtag finds" to "Ldl6;->run()V@66", "the Chats tab's public posts" to "Ldl6;->a()V@54",
        "hashtag search in a chat" to "Lmb5;->run()V@41"),
    "play" to listOf("the Chats tab's Messages" to "Lvg3;->run()V@138", "the Channels tab" to "Lsf3;->run()V@464", "the Apps tab" to "Lsf3;->run()V@517",
        "the media tabs" to "Lgc4;->a(Ljava/lang/Object;Ljava/lang/Object;)V@24", "the Posts tab" to "Ltg8;->run()V@46",
        "the posts a hashtag finds" to "Lbl6;->f()V@56", "the Chats tab's public posts" to "Lbl6;->run()V@114",
        "hashtag search in a chat" to "Lib5;->run()V@41"),
    "plus" to listOf("the Chats tab's Messages" to "Lg64;->run()V@160", "the Channels tab" to "Ld54;->run()V@428", "the Apps tab" to "Ld54;->run()V@481",
        "the media tabs" to "Lj65;->a(Ljava/lang/Object;Ljava/lang/Object;)V@24", "the Posts tab" to "Lr2a;->run()V@46",
        "the posts a hashtag finds" to "Lra6;->run()V@1244", "the Chats tab's public posts" to "Lhy7;->b()V@54",
        "hashtag search in a chat" to "Lna6;->run()V@41"),
)

/** Throws unless each list search fills with messages found in every chat in [context] hands them to the lock. */
internal fun assertChatSearchAsks(context: BytecodePatchContext, build: File) {
    for ((part, site) in FOUND_ADDS.getValue(flavor(build))) {
        val method = context.tgMutableClassDefBy(site.substringBefore("->")).methods.single { it.toString() == site.substringBefore("@") }
        assertEquals("${build.name}: $part", CHAT_LOCK_FOUND, method.controlBody()[site.substringAfter("@").toInt()].controlRef())
    }
}

private const val BASE_FRAGMENT = "Lorg/telegram/ui/ActionBar/e;"

/** Each pinned build's chat screen (ChatActivity) and LaunchActivity's getLastFragment(), from the dex. */
private val CHAT_SCREENS = mapOf("web" to "Lvr1;", "play" to "Lvr1;", "plus" to "Ll62;")
private val LAST_FRAGMENT = mapOf("web" to "P", "play" to "O", "plus" to "W")

/** ProfileActivity keeps its name; MediaActivity and TopicsFragment don't. From the dex. */
private const val PROFILE_SCREEN = "Lorg/telegram/ui/ProfileActivity;"
private val MEDIA_SCREENS = mapOf("web" to "Lci6;", "play" to "Lzh6;", "plus" to "Lns7;")
private val TOPICS_SCREENS = mapOf("web" to "Lwvb;", "play" to "Lvub;", "plus" to "Lgyd;")

/** DialogsActivity's click handler, which opens a forum in its side panel, and the field it hands the topic list itself in. */
private val PANELS = mapOf("web" to "Lgf3;->D4(Landroid/view/View;ILg49;)V", "play" to "Lgf3;->C4(Landroid/view/View;ILy39;)V",
    "plus" to "Lr44;->B5(Landroid/view/View;ILrra;)V")
private val PANEL_PARENTS = mapOf("web" to "Lwvb;->N0:Lgf3;", "play" to "Lvub;->N0:Lgf3;", "plus" to "Lgyd;->f1:Lr44;")

/** Which screen's onFragmentCreate takes which gate, on [build]. */
private fun screenHooks(build: File) = listOf(PROFILE_SCREEN to CHAT_LOCK_PROFILE,
    MEDIA_SCREENS.getValue(flavor(build)) to CHAT_LOCK_MEDIA, TOPICS_SCREENS.getValue(flavor(build)) to CHAT_LOCK_TOPICS)

/** Throws unless the profile, shared media and topic list in [context] each ask their gate first, and the side panel heeds it. */
internal fun assertChatScreensAsk(context: BytecodePatchContext, build: File) {
    for ((type, hook) in screenHooks(build)) {
        val create = context.tgMutableClassDefBy(type).methods.single { it.origName == "onFragmentCreate" && it.parameterTypes.isEmpty() }
        assertEquals("${build.name}: $type", hook, create.controlBody().first().controlRef())
    }
    val panel = PANELS.getValue(flavor(build))
    val body = context.tgMutableClassDefBy(panel.substringBefore("->")).methods.single { it.toString() == panel }.controlBody()
    val call = body.indexOfFirst { it.controlRef() == "${TOPICS_SCREENS.getValue(flavor(build))}->onFragmentCreate()Z" }
    assertEquals("${build.name}: the side panel reads the answer", Opcode.MOVE_RESULT, body[call + 1].opcode)
}

private fun flavor(build: File) = when {
    build.name.startsWith("plus-") -> "plus"
    build.name.startsWith("telegram-play-") -> "play"
    else -> "web"
}

private fun Method.opensChatForTest() = origName == "onFragmentCreate" && parameterTypes.isEmpty() && origReturnType == "Z" &&
    controlBody().mapNotNull { it.controlString() }.toSet().containsAll(CHAT_SCREEN_KEYS)

private val CHAT_SCREEN_HOSTS = KeptClasses<String, ClassDef>()

/**
 * The chat screen, with its parents up to BaseFragment, and LaunchActivity, which the chat lock's stubs
 * reach. And the other screens of a locked chat: its profile, its shared media, the topic list, and the
 * class whose side panel opens a forum. And search's lists of messages found in every chat
 * ([chatSearchHosts]).
 */
internal fun chatScreenHosts(build: File): List<ClassDef> = CHAT_SCREEN_HOSTS.hostsOf(build.path) {
    val screens = FixtureDex.classesWhere(build, { true }) { it.opensChatForTest() }
    val found = screens.toMutableList()
    var parent = screens.singleOrNull()?.superclass
    while (parent != null && parent.startsWith("Lorg/telegram/")) {
        val cls = FixtureDex.classes(build, setOf(parent))[parent] ?: break
        found += cls
        parent = cls.superclass
    }
    found += FixtureDex.classesWhere(build, { true }) { m ->
        m.origName == "onFragmentCreate" && m.loadsForTest(PROFILE_SCREEN_KEYS) || m.origName == "onFragmentCreate" && m.loadsForTest(MEDIA_SCREEN_KEYS) ||
            m.origName == "<init>" && m.loadsForTest(TOPICS_SCREEN_KEYS) && m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
    }
    val topics = TOPICS_SCREENS.getValue(flavor(build))
    found += FixtureDex.classesWhere(build, { true }) { m -> m.controlBody().any { it.controlRef() == "$topics->onFragmentCreate()Z" } }
    found + FixtureDex.classes(build, setOf(LAUNCH_ACTIVITY)).values + chatSearchHosts(build)
}

/**
 * The chat search adapter (it builds the sponsored accounts request), every search that asks for
 * messages and public accounts both (the Channels and Apps tabs), each class that adds a message to a
 * list one of them owns, and the message class the stubs reach. And the filtered search view behind
 * the media tabs, every runnable that asks for messages in every chat, and what those make. And every
 * search for public posts, each class whose fields one of those reads (a list it pages through, the
 * holder of a chat's hashtag search), and what hands one of those lists to another.
 */
private fun chatSearchHosts(build: File): List<ClassDef> {
    val posts = FixtureDex.classesWhere(build, { true }) { m -> m.controlBody().any { it.opcode == Opcode.NEW_INSTANCE && it.controlRef() == PUBLIC_POSTS } }
    val read = posts.flatMap { it.methods }.filter { m -> m.controlBody().any { it.opcode == Opcode.NEW_INSTANCE && it.controlRef() == PUBLIC_POSTS } }
        .flatMap { m -> m.controlBody().mapNotNull { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass } }
        .filterNot { it.startsWith("Ljava/") || it.startsWith("Lorg/telegram/tgnet/") }.toSet()
    val searches = FixtureDex.classesWhere(build, { true }) { m ->
        val made = m.controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }.map { it.controlRef() }
        GET_SPONSORED_PEERS in made || GLOBAL_MESSAGES in made && USERNAMES in made
    } + posts + FixtureDex.classes(build, read).values
    val views = FixtureDex.classesWhere(build, { true }) { m ->
        val params = m.parameterTypes.map(CharSequence::toString)
        m.returnType == "V" && params.size == 8 && params.take(4) == listOf("J", "J", "J", "J") && params.drop(5) == listOf("Z", "Ljava/lang/String;", "Z")
    }
    val runnables = FixtureDex.classesWhere(build, { true }) { m ->
        m.name == "run" && m.parameterTypes.isEmpty() && m.controlBody().any { it.opcode == Opcode.NEW_INSTANCE && it.controlRef() == GLOBAL_MESSAGES }
    }
    val made = runnables.flatMap { cls -> cls.methods.filter { it.name == "run" } }.flatMap { run ->
        run.controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }.map { ((it as ReferenceInstruction).reference as TypeReference).type }
    }.toSet()
    val owners = searches.map { it.type }.toSet()
    val adders = FixtureDex.classesWhere(build, { true }) { m ->
        val body = m.controlBody()
        body.any { it.opcode == Opcode.IGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).definingClass in owners } && (
            body.any { it.opcode == Opcode.INVOKE_VIRTUAL && it.controlRef() == "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z" } &&
                body.any { (it.opcode == Opcode.NEW_INSTANCE || it.opcode == Opcode.CHECK_CAST) && it.controlRef() == MESSAGE_OBJECT } ||
                body.any { it.opcode == Opcode.INVOKE_VIRTUAL && it.controlRef() == "Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z" })
    }
    return (searches + adders + views + runnables + FixtureDex.classes(build, made).values +
        FixtureDex.classes(build, setOf(MESSAGE_OBJECT)).values).distinctBy { it.type }
}

private fun Method.loadsForTest(keys: List<String>) = controlBody().mapNotNull { it.controlString() }.toSet().containsAll(keys)
