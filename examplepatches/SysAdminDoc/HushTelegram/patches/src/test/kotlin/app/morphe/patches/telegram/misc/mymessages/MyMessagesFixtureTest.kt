/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.mymessages

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.stateDigest
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.call
import app.morphe.patches.telegram.misc.translate.OUTSIDE_TRANSLATE
import app.morphe.patches.telegram.misc.translate.OutsideTranslateFixtureTest
import app.morphe.patches.telegram.misc.translate.outsideTranslatePatch
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.inTelegramPackage
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origRef
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The chat screen's instant search, its menu at the top and the click delegate My messages shares with Outside translate. */
class MyMessagesFixtureTest {
    private val user = "Lorg/telegram/tgnet/TLRPC\$User;"
    private val chat = "Lorg/telegram/tgnet/TLRPC\$Chat;"
    private val menu = "$MY_MESSAGES->headerMenu(Ljava/lang/Object;)V"
    private val click = "$MY_MESSAGES->headerClick(Ljava/lang/Object;I)Z"

    private fun Instruction.shape() = listOf(opcode, namedRegisters(), origRef())
    private fun Instruction.buildRef() = (this as? ReferenceInstruction)?.reference?.toString()

    /** Outside translate's slice of the chat screen, plus the user and chat classes the stubs read, and the screens Admin tools and a bot's topics use. */
    internal fun hosts(build: File): List<ClassDef> =
        (OutsideTranslateFixtureTest().hosts(build) + FixtureDex.classes(build, setOf(user, chat)).values.map(ImmutableClassDef::of) +
            adminHosts(build)).distinctBy { it.type }

    /**
     * The member lists, every screen they open with their base classes, the chat details Admin tools
     * reads, what the list of a bot's topics is found by: the topic list, its menu, the way Telegram
     * opens a topic and the chat list, and what Jump to first message asks and shows. A whole-APK
     * search, so once per build. Every test that runs My messages needs these, or the patch goes on
     * without the three and logs it.
     */
    internal fun adminHosts(build: File): List<ClassDef> = adminCache.getOrPut(build.path) {
        FixtureDex.namedBy(build) {
            val lists = FixtureDex.classesWhere(build, { dex -> dex.stringSection.any { it == "selectType" } }) { m ->
                m.name == "<init>" && m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") &&
                    m.controlBody().mapNotNull { it.controlString() }.let { "open_search" in it && "selectType" in it }
            }
            val opened = lists.flatMap { it.methods }.flatMap { m -> m.controlBody().mapNotNull { it.call() } }
                .filter { it.name == "<init>" && it.definingClass.inTelegramPackage("Lorg/telegram/ui/") }.map { it.definingClass }.toSet()
            val topics = topicHosts(build)
            val loaded = (lists + topics + FixtureDex.classes(build, opened + ADMIN_FIXED + TOPIC_FIXED + FIRST_MESSAGE_TYPES + DeleteMineFixtureTest.DELETE_MINE_HOSTS + topics.titleBars() + jumpSpinner(build)).values).distinctBy { it.type }.toMutableList()
            var next = loaded.mapNotNull { it.superclass }.filter { it.inTelegramPackage("Lorg/telegram/") }.toSet() - loaded.map { it.type }.toSet()
            while (next.isNotEmpty()) {
                val more = FixtureDex.classes(build, next).values
                loaded += more
                next = more.mapNotNull { it.superclass }.filter { it.inTelegramPackage("Lorg/telegram/") }.toSet() - loaded.map { it.type }.toSet()
            }
            loaded.map(ImmutableClassDef::of)
        }
    }

    /** The spinner the chat's jump to a date makes, which Jump to first message shows as well. */
    private fun jumpSpinner(build: File): Set<String> =
        FixtureDex.methodsWhere(build, { true }) { it.jumpsToDate(it.definingClass) }
            .flatMap { m -> m.controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.controlRef() } }.toSet()

    private fun topicHosts(build: File): List<ClassDef> {
        val found = FixtureDex.classesWhere(build, { true }) { m ->
            m.name == "<init>" && m.parameterTypes.map(CharSequence::toString) == listOf(BUNDLE) &&
                m.controlBody().mapNotNull { it.controlString() }.let { "for_select" in it && "chat_id" in it } ||
                m.origParameterTypes == listOf("I") && m.controlBody().any { it.controlRef() == VIEW_AS_MESSAGES } ||
                AccessFlags.STATIC.isSet(m.accessFlags) && m.origParameterTypes.let { it.size == 5 && "Lorg/telegram/tgnet/TLRPC\$TL_forumTopic;" in it && BUNDLE in it } ||
                m.origName == "presentFragment" && m.returnType == "Z" && m.parameterTypes.size == 1
        }
        // Many screens have a presentFragment of their own. The chat list is the one that also makes topic lists.
        val made = found.filter { c -> c.methods.any { m -> m.name == "<init>" && m.controlBody().any { it.controlString() == "for_select" } } }
            .map { "${it.type}-><init>($BUNDLE)V" }.toSet()
        return found.filter { c -> c.methods.none { it.origName == "presentFragment" } || c.methods.any { m -> m.controlBody().any { it.call()?.toString() in made } } }
    }

    private fun List<ClassDef>.titleBars() = flatMap { it.methods }.flatMap { m -> m.controlBody().mapNotNull { it.call() } }
        .filter { it.name == "setUserAvatar" }.map { it.definingClass }.toSet()

    @Test fun `the header updater and click delegate ask first and the search takes Telegram's own steps`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val site = context.resolveMyMessages()
            if (name.contains("-74219")) {
                // Read from the build's own instant search: open the search, press the member button, pick the member.
                assertEquals("Lvr1;", site.chat)
                assertEquals("Lvr1;->Ba(Ljava/lang/String;)V", site.openSearch.toString())
                assertEquals("Lvr1;->i3:Landroid/widget/ImageView;", site.searchButton.toString())
                assertEquals("Lvr1;->vb($chat$user)V", site.searchUser.toString())
            }
            assertEquals("$name: the member button", "Landroid/widget/ImageView;", site.searchButton.type)
            val shownBefore = ImmutableMethod.of(site.header.visibility).controlBody()
            val clickBefore = ImmutableMethod.of(site.header.delegate).controlBody().filter { it.opcode != Opcode.NOP }
            val admin = context.resolveAdminTools(site)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { myMessagesPatch.execute(context) })

            val shown = site.header.visibility.controlBody()
            assertEquals("$name: one instruction", shownBefore.size + 1, shown.size)
            assertEquals(menu, shown[0].controlRef())
            assertEquals("$name: the chat", listOf(site.header.visibility.implementation!!.registerCount - 1), shown[0].namedRegisters())
            for (i in shownBefore.indices) assertEquals("$name: stock updater $i", shownBefore[i].shape(), shown[i + 1].shape())

            val clicked = site.header.delegate.controlBody().filter { it.opcode != Opcode.NOP }
            val top = site.header.delegate.implementation!!.registerCount - 2
            assertEquals("$name: four instructions", clickBefore.size + 4, clicked.size)
            assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), clicked.take(4).map { it.opcode })
            assertEquals(click, clicked[0].controlRef())
            assertEquals("$name: the delegate and the ID", listOf(top, top + 1), clicked[0].namedRegisters())
            for (i in clickBefore.indices) assertEquals("$name: stock click $i", clickBefore[i].shape(), clicked[i + 4].shape())

            val stub = { n: String -> context.tgMutableClassDefBy(MY_MESSAGES).methods.single { it.origName == n } }
            val search = stub("search")
            val steps = search.controlBody()
            val self = search.implementation!!.registerCount - 1
            val at = { ref: String -> steps.indexOfFirst { it.buildRef() == ref } }
            val order = listOf(at(site.openSearch.toString()), at(site.searchButton.toString()), at(site.searchUser.toString()))
            assertTrue("$name: open, press, pick, in Telegram's order: $order", order.all { it >= 0 } && order == order.sorted())
            assertTrue("$name: the account's own user", steps.indexOfFirst { it.controlRef() == "Lorg/telegram/messenger/MessagesController;->getUser(Ljava/lang/Long;)$user" } in 0 until order[0])
            assertTrue("$name: from the account's user ID", steps.any { it.controlRef() == "Lorg/telegram/messenger/UserConfig;->getClientUserId()J" })
            val pick = steps[order[2]]
            assertEquals("$name: the user goes in the user's place and no chat in the other",
                listOf(self) + site.searchUser.origParameterTypes.map { if (it == user) 0 else 1 }, pick.namedRegisters())
            val press = steps.indexOfFirst { it.controlRef() == "Landroid/view/View;->callOnClick()Z" }
            assertTrue("$name: the button is pressed only when the chat has one", press > order[1] &&
                steps[order[1] + 1].opcode == Opcode.IF_EQZ && order[2] - 1 in ControlFlow.of(search).normal[order[1] + 1])

            val group = stub("group").controlBody().mapNotNull { it.controlRef() }
            assertTrue("$name: the chat behind the dialog", "Lorg/telegram/messenger/MessagesController;->getChat(Ljava/lang/Long;)$chat" in group)
            assertTrue("$name: channels and direct messages answer no", "$chat->broadcast:Z" in group && "$chat->monoforum:Z" in group)
            assertEquals("$name: the delegate's chat", site.header.outer.toString(),
                stub("chatOf").controlBody().single { it.opcode == Opcode.IGET_OBJECT }.buildRef())
            assertEquals("$name: the item adder Telegram's own Translate uses", site.header.lazyAdd.toString(),
                stub("addHeaderItem").controlBody().single { it.opcode == Opcode.INVOKE_VIRTUAL }.buildRef())
            // The ignore list's item (#127) reads the group it's in through the chat's own dialog ID.
            assertEquals("$name: the chat's dialog ID", site.header.dialogGetter.toString(),
                stub("dialog").controlBody().single { it.opcode == Opcode.INVOKE_VIRTUAL }.buildRef())
            assertEquals("$name: cast to the chat first", site.chat, stub("dialog").controlBody().first().buildRef())

            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "myMessages" }.controlBody()
            assertEquals(1L, (status.first() as WideLiteralInstruction).wideLiteral)
            context.assertAdminTools(name, site, admin)
        }
    }

    /** Admin tools opens the screens Telegram's own member lists open, the way they open them. */
    private fun BytecodePatchContext.assertAdminTools(name: String, site: MyMessagesSite, admin: AdminToolsSite) {
        if (name.contains("-74219")) {
            assertEquals("Lmd2;", admin.members)
            assertEquals("Lxc1;", admin.log)
            assertEquals("Lcg6;", admin.links)
            assertEquals("m0", admin.linksInfo.name)
            assertEquals(listOf("J", "I", "J"), admin.linksParameters)
            assertEquals(0, admin.linksChatId)
        }
        assertEquals("$name: Invite Links' constructor", listOf("I", "J", "J"), admin.linksParameters.sorted())
        assertEquals("$name: the chat's link", listOf("Lorg/telegram/tgnet/TLRPC\$ChatFull;", "exported_invite"),
            listOf(admin.invite.definingClass, admin.invite.name))
        val tools = tgMutableClassDefBy(ADMIN_TOOLS)
        fun refs(stub: String) = tools.methods.single { it.origName == stub }.controlBody().mapNotNull { it.controlRef() }
        val messages = "Lorg/telegram/messenger/MessagesController;"
        val getChat = "$messages->getChat(Ljava/lang/Long;)$chat"
        assertEquals("$name: rights", listOf(site.chat, site.header.dialogGetter.toString(), "Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;",
            site.header.accountGetter.toString(), "$messages->getInstance(I)$messages", getChat, "$chat->monoforum:Z", "$chat->creator:Z",
            "$chat->admin_rights:$RIGHTS", "$RIGHTS->ban_users:Z", "$RIGHTS->invite_users:Z", "$chat->broadcast:Z", "$chat->megagroup:Z"),
            refs("rights"))
        assertTrue("$name: chatFull", "$messages->getChatFull(J)Lorg/telegram/tgnet/TLRPC\$ChatFull;" in refs("chatFull"))
        assertEquals("$name: activity", listOf(site.chat, admin.parentActivity), refs("activity"))
        assertEquals("$name: recentActions", listOf(admin.log, "${admin.log}-><init>($chat)V", admin.present),
            refs("recentActions").dropWhile { it != admin.log })
        val members = refs("members")
        assertTrue("$name: members $members", members.containsAll(listOf("${admin.members}-><init>(Landroid/os/Bundle;)V",
            admin.membersInfo.toString(), admin.present, "Landroid/os/Bundle;->putLong(Ljava/lang/String;J)V",
            "Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V")))
        // The chat's ID goes in at the constructor parameter Telegram's row puts it in, and zeros everywhere else.
        val links = tools.methods.single { it.origName == "inviteLinks" }
        val body = links.controlBody()
        val made = body.single { it.controlRef()?.startsWith("${admin.links}-><init>") == true }
        val registers = made.namedRegisters()
        var at = 1
        val starts = admin.linksParameters.map { type -> at.also { at += if (type == "J") 2 else 1 } }
        val negated = (body.single { it.opcode == Opcode.NEG_LONG } as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerA
        assertEquals("$name: the chat's ID", registers[starts[admin.linksChatId]], negated)
        assertTrue("$name: inviteLinks", refs("inviteLinks").containsAll(listOf(admin.linksInfo.toString(), admin.present)))
        for (stub in tools.methods.filter { it.origName in ADMIN_STUBS }) {
            for (instruction in stub.controlBody()) {
                assertTrue("$name: ${stub.name} ${instruction.opcode}", instruction.namedRegisters().all { it < stub.implementation!!.registerCount })
            }
        }
        val status = tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "adminTools" }.controlBody()
        assertEquals("$name: adminTools", 1L, (status.first() as WideLiteralInstruction).wideLiteral)
    }

    @Test fun `a bot's topics open in its chat's place and View as messages leads back`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val site = context.resolveMyMessages()
            val topics = context.resolveBotTopics(site)
            if (name.contains("-74219")) {
                assertEquals("Lwvb;", topics.list)
                assertEquals("Lgf3;->presentFragment(${topics.base})Z", topics.entry.toString())
                assertEquals("Lwvb;->U0(Z)V", topics.shown.toString())
                assertEquals("Lhvb;->b(I)V", topics.click.toString())
                assertEquals("Lwvb;->M0(Lvr1;)V", topics.toTopics.toString())
                assertEquals(setOf("Lwvb;->L0", "Lbk4;->h"), topics.peers.map { it.method.toString().substringBefore('(') }.toSet())
                assertEquals(listOf("Lwvb;->J:Z", "Lvr1;->Ia:Z", "Lvr1;->r4:Lorg/telegram/tgnet/TLRPC\$TL_forumTopic;"),
                    listOf(topics.leaving, topics.fromTopics, topics.topic).map { it.toString() })
            }
            val hooked = listOf(topics.entry, topics.shown, topics.click) + topics.peers.map { it.method }
            val before = hooked.map { ImmutableMethod.of(it).controlBody() }
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { myMessagesPatch.execute(context) })

            val entry = topics.entry.controlBody()
            val self = topics.entry.implementation!!.registerCount - 2
            assertEquals("$name: the screen to open goes through the extension", listOf(
                listOf(Opcode.INVOKE_STATIC_RANGE, listOf(self, self + 1), "$BOT_TOPICS->opens(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"),
                listOf(Opcode.MOVE_RESULT_OBJECT, listOf(self + 1), null)), entry.take(2).map { it.shape() })
            assertEquals("$name: and comes back as a screen", listOf(Opcode.CHECK_CAST, topics.base), listOf(entry[2].opcode, entry[2].buildRef()))
            assertEquals("$name: stock opening", before[0].map { it.shape() }, entry.drop(3).map { it.shape() })

            val shown = topics.shown.controlBody()
            assertEquals("$name: the topic list's update", listOf(Opcode.INVOKE_STATIC_RANGE, listOf(topics.shown.implementation!!.registerCount - 2),
                "$BOT_TOPICS->listShown(Ljava/lang/Object;)V"), shown[0].shape())
            assertEquals("$name: stock update", before[1].map { it.shape() }, shown.drop(1).map { it.shape() })

            val clicked = topics.click.controlBody().filter { it.opcode != Opcode.NOP }
            val top = topics.click.implementation!!.registerCount - 2
            assertEquals("$name: the topic list's menu", listOf(Opcode.INVOKE_STATIC_RANGE, listOf(top, top + 1),
                "$BOT_TOPICS->listClick(Ljava/lang/Object;I)Z"), clicked[0].shape())
            assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), clicked.subList(1, 4).map { it.opcode })
            assertEquals("$name: a no runs Telegram's code", setOf(3, 4), ControlFlow.of(topics.click).normal[2].toSet())
            assertEquals("$name: stock choices", before[2].filter { it.opcode != Opcode.NOP }.map { it.shape() }, clicked.drop(4).map { it.shape() })

            topics.peers.forEachIndexed { i, peer ->
                val stock = before[3 + i]
                val body = peer.method.controlBody()
                assertEquals("$name: ${peer.method.name} keeps its length", stock.size, body.size)
                assertEquals("$name: ${peer.method.name}'s one call", listOf(peer.at), body.indices.filter { body[it].shape() != stock[it].shape() })
                assertEquals("$name: in the registers Telegram's call used", listOf(Opcode.INVOKE_STATIC, stock[peer.at].namedRegisters(),
                    "$BOT_TOPICS->peer(${BUNDLE}Ljava/lang/String;J)V"), body[peer.at].shape())
            }
            context.assertTopicStubs(name, site, topics)
        }
    }

    private fun BytecodePatchContext.assertTopicStubs(name: String, site: MyMessagesSite, topics: BotTopicsSite) {
        // The list's own View as Messages item: the number it's added to the menu with, next to its text.
        val labeled = tgMutableClassDefBy(topics.list).methods.flatMap { m ->
            val body = m.controlBody()
            body.indices.filter { body[it].controlRef() == "Lorg/telegram/messenger/R\$string;->TopicViewAsMessages:I" }.map { at ->
                val add = (at + 1..body.lastIndex).first { i -> body[i].call()?.origParameterTypes?.let { it.take(2) == listOf("I", "I") && it.size == 3 } == true }
                val number = body[add].namedRegisters()[1]
                (body.take(add).last { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == number } as NarrowLiteralInstruction).narrowLiteral
            }
        }
        assertEquals("$name: View as Messages in the topic list's menu", listOf(topics.messagesItem), labeled)

        val stubs = tgMutableClassDefBy(BOT_TOPICS)
        fun body(stub: String) = stubs.methods.single { it.origName == stub }.controlBody()
        fun refs(stub: String) = body(stub).mapNotNull { it.controlRef() }
        val messages = "Lorg/telegram/messenger/MessagesController;"
        val controller = "Lorg/telegram/messenger/TopicsController;"
        assertEquals("$name: messagesItem", topics.messagesItem, (body("messagesItem").first() as NarrowLiteralInstruction).narrowLiteral)
        assertEquals("$name: bot", listOf("$messages->getInstance(I)$messages", "Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;",
            "$messages->getUser(Ljava/lang/Long;)$user", "Lorg/telegram/messenger/UserObject;->isBotForum($user)Z"), refs("bot"))
        assertEquals("$name: empty", listOf("$messages->getInstance(I)$messages", "$messages->topicsController:$controller", "$controller->endIsReached(J)Z",
            "$controller->getTopics(J)Ljava/util/ArrayList;", "Ljava/util/ArrayList;->isEmpty()Z"), refs("empty"))
        assertEquals("$name: the list of a bot's topics takes its negative ID", 1, body("list").count { it.opcode == Opcode.NEG_LONG })
        val open = body("openChat")
        val at = { ref: String -> open.indexOfFirst { it.buildRef() == ref } }
        val order = listOf(at("${site.chat}-><init>($BUNDLE)V"), at(topics.fromTopics.toString()), at(topics.leaving.toString()),
            open.indexOfFirst { it.controlRef()?.endsWith("->presentFragment(${topics.base})Z") == true || it.buildRef() == "${topics.base}->presentFragment(${topics.base})Z" })
        assertTrue("$name: the chat is marked and the list set to go before it opens: $order", order.all { it >= 0 } && order == order.sorted())
        assertTrue("$name: a chat with a bot opens by its user ID", open.any { it.controlString() == "user_id" } && open.none { it.controlString() == "chat_id" })
        assertEquals("$name: openList", listOf(site.chat, topics.toTopics.toString()), body("openList").mapNotNull { it.buildRef() })
        assertEquals("$name: a list open for a pick has no dialog of its own", listOf(topics.list, topics.selecting.toString(), topics.dialog.toString()),
            body("listDialog").mapNotNull { it.buildRef() })
        for (stub in stubs.methods.filter { it.origName in TOPIC_STUBS }) for (instruction in stub.controlBody()) {
            assertTrue("$name: ${stub.name} ${instruction.opcode}", instruction.namedRegisters().all { it < stub.implementation!!.registerCount })
        }
        val status = tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "botTopics" }.controlBody()
        assertEquals("$name: botTopics", 1L, (status.first() as WideLiteralInstruction).wideLiteral)
    }

    @Test fun `a build that opens topics another way keeps My messages and Admin tools and changes no topic list`() {
        val build = Fixtures.declaredBuilds().first()
        val probe = PatchContexts.of(ExtensionDex.classes() + hosts(build))
        val found = probe.resolveBotTopics(probe.resolveMyMessages())
        val opener = found.peers.map { it.method.definingClass }.single { it != found.list }
        val context = PatchContexts.of(ExtensionDex.classes() + hosts(build).filter { it.type != opener })
        fun state() = (listOf(found.list, found.entry.definingClass, found.click.definingClass).flatMap { context.tgMutableClassDefBy(it).methods } +
            context.tgMutableClassDefBy(BOT_TOPICS).methods.filter { it.origName in TOPIC_STUBS }).map { m -> m.toString() to stateDigest(m.controlBody().map { it.shape() }) }
        val before = state()
        val warnings = PatchLogCapture.warnings { myMessagesPatch.execute(context) }
        assertTrue(warnings.toString(), warnings.single().contains("opens a topic") && warnings.single().contains("without the list of a bot's topics"))
        for ((flag, on) in listOf("myMessages" to 1L, "adminTools" to 1L, "botTopics" to 0L)) {
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
            assertEquals(flag, on, (status.first() as WideLiteralInstruction).wideLiteral)
        }
        assertEquals(before, state())
    }

    @Test fun `a build whose member lists can't be found keeps My messages without Admin tools`() {
        val build = Fixtures.declaredBuilds().first()
        val probe = PatchContexts.of(ExtensionDex.classes() + hosts(build))
        val members = probe.resolveAdminTools(probe.resolveMyMessages()).members
        val context = PatchContexts.of(ExtensionDex.classes() + hosts(build).filter { it.type != members })
        val before = context.tgMutableClassDefBy(ADMIN_TOOLS).methods.filter { it.origName in ADMIN_STUBS }
            .associate { m -> m.name to m.controlBody().map { it.opcode } }
        val warnings = PatchLogCapture.warnings { myMessagesPatch.execute(context) }
        assertTrue(warnings.toString(), warnings.single().contains("member lists") && warnings.single().contains("without Admin tools"))
        for ((flag, on) in listOf("myMessages" to 1L, "adminTools" to 0L)) {
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
            assertEquals(flag, on, (status.first() as WideLiteralInstruction).wideLiteral)
        }
        assertEquals(before, context.tgMutableClassDefBy(ADMIN_TOOLS).methods.filter { it.origName in ADMIN_STUBS }
            .associate { m -> m.name to m.controlBody().map { it.opcode } })
    }

    private companion object {
        val adminCache = KeptClasses<String, ClassDef>()
        const val RIGHTS = "Lorg/telegram/tgnet/TLRPC\$TL_chatAdminRights;"
        val ADMIN_FIXED = setOf("Lorg/telegram/tgnet/TLRPC\$ChatFull;", RIGHTS, "Lorg/telegram/tgnet/TLRPC\$ExportedChatInvite;",
            "Lorg/telegram/tgnet/TLRPC\$TL_chatInviteExported;")
        val ADMIN_STUBS = setOf("rights", "chatFull", "activity", "recentActions", "members", "inviteLinks")
        const val BUNDLE = "Landroid/os/Bundle;"
        const val VIEW_AS_MESSAGES = "Lorg/telegram/tgnet/TLRPC\$TL_channels_toggleViewForumAsMessages;-><init>()V"
        val TOPIC_FIXED = setOf("Lorg/telegram/messenger/MessagesController;", "Lorg/telegram/messenger/TopicsController;", "Lorg/telegram/messenger/UserObject;")
        val TOPIC_STUBS = setOf("arguments", "account", "bot", "name", "empty", "list", "listDialog", "dress", "listOf", "messagesItem", "openChat", "last", "openList")
    }

    /** Both patches put their calls at the top of the same updater and delegate, whichever runs first. */
    @Test fun `Outside translate and My messages share the header in either order`() {
        // Outside translate is offered on Telegram's own two builds only.
        for (build in Fixtures.declaredBuilds().filterNot { it.name.startsWith("plus-") }) for (mineFirst in listOf(true, false)) {
            val name = "${build.name} (${if (mineFirst) "My messages first" else "My messages last"})"
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val site = context.resolveMyMessages()
            val shownBefore = ImmutableMethod.of(site.header.visibility).controlBody()
            val clickBefore = ImmutableMethod.of(site.header.delegate).controlBody().filter { it.opcode != Opcode.NOP }
            for (patch in if (mineFirst) listOf(myMessagesPatch, outsideTranslatePatch) else listOf(outsideTranslatePatch, myMessagesPatch)) {
                assertEquals("$name: ${patch.name}", emptyList<String>(), PatchLogCapture.warnings { patch.execute(context) })
            }

            val shown = site.header.visibility.controlBody()
            assertEquals("$name: two calls", shownBefore.size + 2, shown.size)
            assertEquals(setOf(menu, "$OUTSIDE_TRANSLATE->headerMenu(Ljava/lang/Object;)V"), shown.take(2).map { it.controlRef() }.toSet())
            for (i in shownBefore.indices) assertEquals("$name: stock updater $i", shownBefore[i].shape(), shown[i + 2].shape())

            val clicked = site.header.delegate.controlBody().filter { it.opcode != Opcode.NOP }
            assertEquals("$name: two prefixes", clickBefore.size + 8, clicked.size)
            assertEquals(setOf(click, "$OUTSIDE_TRANSLATE->headerClick(Ljava/lang/Object;I)Z"), listOf(clicked[0], clicked[4]).map { it.controlRef() }.toSet())
            // Neither prefix holds padding, so their eight instructions sit at the top of the body as they are.
            val flow = ControlFlow.of(site.header.delegate)
            assertEquals("$name: a no from the first asks the second", setOf(3, 4), flow.normal[2].toSet())
            assertEquals("$name: a no from the second runs Telegram's code", setOf(7, 8), flow.normal[6].toSet())
            for (i in clickBefore.indices) assertEquals("$name: stock click $i", clickBefore[i].shape(), clicked[i + 8].shape())

            for (flag in listOf("myMessages", "outsideTranslate")) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", 1L, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `a build without the chat's channel flags refuses before changing anything`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build).filter { it.type != chat })
            val refused = runCatching { context.resolveMyMessages() }.exceptionOrNull()
            assertTrue("${build.name}: resolving refuses", refused is PatchException)
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "myMessages" }.controlBody()
            assertThrows(PatchException::class.java) { myMessagesPatch.execute(context) }
            assertEquals("${build.name}: the switch stays off", status.map { it.opcode },
                context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "myMessages" }.controlBody().map { it.opcode })
            val stubs = context.tgMutableClassDefBy(MY_MESSAGES).methods.filter { it.origName in setOf("hasHeader", "group", "search") }
            assertTrue("${build.name}: the stubs keep their stock bodies", stubs.all { m -> m.controlBody().none { it.controlRef()?.inTelegramPackage("Lorg/telegram/") == true } })
        }
    }
}
