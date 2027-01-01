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
            assertEquals(name, FOUND_ENDS.getValue(flavor(build)), plan.ends.map { "${it.part}: ${it.method}@${it.index} ${it.kept}" })
            val methods = plan.sites.map { it.method }.distinctBy { System.identityHashCode(it) }
            val before = methods.map { it.code() }
            val refused = methods.map { context.refusals(ImmutableMethod.of(it)) }
            val endsBefore = plan.ends.map { it.method.code() }
            val endsRefused = plan.ends.map { context.refusals(ImmutableMethod.of(it.method)) }
            assertEquals(name, FOUND_TOTALS.getValue(flavor(build)), plan.totals.map { "${it.part}: ${it.method}@${it.index}" })
            assertEquals("$name: every total's method is a list's", true, plan.totals.all { total -> methods.any { it === total.method } })
            assertEquals(name, FOUND_MAXES.getValue(flavor(build)), plan.maxes.map { "${it.part}: ${it.method}@${it.index}" })
            assertEquals("$name: every counter's method is a list's", true, plan.maxes.all { max -> methods.any { it === max.method } })
            val pager = plan.pager
            assertEquals("$name: the request send", true, pager != null)
            val pages = listOf(pager!!.send, pager.cancel)
            val pagesBefore = pages.map { it.stock() }
            val pagesRefused = pages.map { context.refusals(ImmutableMethod.of(it)) }
            val sendLocals = pager.send.localRegisterCount()
            val cancelLocals = pager.cancel.localRegisterCount()

            context.writeChatSearchStubs(plan)
            plan.apply()

            // The send's first registers hold nothing yet: the manager, request, callback (p2) and token (p10) go to the lock,
            // and its answer comes back as the callback.
            assertEquals("$name: the request send hands its callback to the lock first", listOf(
                listOf(Opcode.MOVE_OBJECT_FROM16, listOf(0, sendLocals), null),
                listOf(Opcode.MOVE_OBJECT_FROM16, listOf(1, sendLocals + 1), null),
                listOf(Opcode.MOVE_OBJECT_FROM16, listOf(2, sendLocals + 2), null),
                listOf(Opcode.MOVE_FROM16, listOf(3, sendLocals + 10), null),
                listOf(Opcode.INVOKE_STATIC, listOf(0, 1, 2, 3), CHAT_LOCK_FOUND_SEND),
                listOf(Opcode.MOVE_RESULT_OBJECT, listOf(2), null),
                listOf(Opcode.CHECK_CAST, listOf(2), REQUEST_CALLBACK_TYPE),
                listOf(Opcode.MOVE_OBJECT_FROM16, listOf(sendLocals + 2, 2), null),
            ) + pagesBefore[0], pager.send.stock())
            assertEquals("$name: the request cancel tells the lock first", listOf(listOf(Opcode.INVOKE_STATIC_RANGE, listOf(cancelLocals + 1), CHAT_LOCK_FOUND_CANCEL)) +
                pagesBefore[1], pager.cancel.stock())
            assertEquals("$name: the verifier's answer at the send", pagesRefused, pages.map { context.refusals(it) })

            for ((i, end) in plan.ends.withIndex()) {
                val stock = endsBefore[i]
                assertEquals("$name: ${end.part} reads the count", listOf(Opcode.IGET, "$FOUND_PAGE->count:I"), listOf(stock[end.index][0], stock[end.index][2]))
                val (count, page) = stock[end.index][1] as List<*>
                val expected = stock.take(end.index) + listOf(
                    listOf(Opcode.IGET_OBJECT, listOf(count, end.self), end.kept),
                    listOf(Opcode.INVOKE_STATIC, listOf(page, count), CHAT_LOCK_FOUND_COUNT),
                    listOf(Opcode.MOVE_RESULT, listOf(count), null),
                ) + stock.drop(end.index + 1)
                assertEquals("$name: ${end.part}, the count and nothing else", expected, end.method.code())
            }
            assertEquals("$name: the verifier's answer at the end", endsRefused, plan.ends.map { context.refusals(it.method) })

            for ((i, method) in methods.withIndex()) {
                val expected = before[i].toMutableList()
                for (site in plan.sites.filter { it.method === method }) {
                    val stock = expected[site.index]
                    val (call, hook) = FOUND_CALLS.getOrDefault(site.part, FOUND_CALLS.getValue(""))
                    assertEquals("$name: ${site.part} adds", listOf(Opcode.INVOKE_VIRTUAL, call), listOf(stock[0], stock[2]))
                    expected[site.index] = listOf(Opcode.INVOKE_STATIC, stock[1], hook)
                }
                for (max in plan.maxes.filter { it.method === method }) {
                    val stock = expected[max.index]
                    assertEquals("$name: ${max.part} takes the larger", listOf(Opcode.INVOKE_STATIC, "Ljava/lang/Math;->max(II)I"), listOf(stock[0], stock[2]))
                    expected[max.index] = listOf(Opcode.INVOKE_STATIC, stock[1], CHAT_LOCK_FOUND_MAX)
                }
                for (total in plan.totals.filter { it.method === method }.sortedByDescending { it.index }) {
                    val test = expected[total.index]
                    assertEquals("$name: ${total.part} tests", Opcode.IF_NE, test[0])
                    val (size, count) = test[1] as List<*>
                    expected.addAll(total.index, listOf(
                        listOf(Opcode.INVOKE_STATIC, listOf(total.page, total.account, size, count), CHAT_LOCK_FOUND_TOTAL),
                        listOf(Opcode.MOVE_RESULT, listOf(count), null),
                    ))
                }
                assertEquals("$name: $method, the add (and a counter or the music player's total) and nothing else", expected, method.code())
            }
            assertEquals("$name: the verifier's answer", refused, methods.map { context.refusals(it) })

            val stubs = context.tgMutableClassDefBy(CHAT_LOCK)
            fun refs(method: String) = stubs.methods.single { it.origName == method }.implementation!!.instructions
                .filterIsInstance<ReferenceInstruction>().map { it.reference.origString() }
            assertEquals("$name: its chat", listOf(MESSAGE_OBJECT, "$MESSAGE_OBJECT->getDialogId()J"), refs("foundChat"))
            assertEquals("$name: its account", listOf(MESSAGE_OBJECT, "$MESSAGE_OBJECT->currentAccount:I"), refs("foundAccount"))
            val entry = AUDIO_ENTRIES.getValue(flavor(build))
            assertEquals("$name: an entry's message", listOf(entry.substringBefore("->"), entry), refs("foundEntry"))
            assertEquals("$name: a page's count", listOf(FOUND_PAGE, "$FOUND_PAGE->count:I"), refs("pageCount"))
            assertEquals("$name: the chat a request names", listOf("$MESSAGES_CONTROLLER->getInstance(I)$MESSAGES_CONTROLLER",
                "$MESSAGES_CONTROLLER->getInputPeer(J)Lorg/telegram/tgnet/TLRPC\$InputPeer;"), refs("inputPeer"))
            assertEquals("$name: a page asked again", listOf(CONNECTIONS, "Lorg/telegram/tgnet/TLObject;", REQUEST_CALLBACK_TYPE,
                "$CONNECTIONS->sendRequest(Lorg/telegram/tgnet/TLObject;$REQUEST_CALLBACK_TYPE)I"), refs("resend"))
            assertEquals("$name: the callback's type", listOf(REQUEST_CALLBACK_TYPE), refs("callbackType"))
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
                "the posts a hashtag finds", "the Chats tab's public posts", "hashtag search in a chat", "the music search sheet",
                "the attach menu's music search", "the attach menu's file search", "the music player's next page"), plan.sites.map { it.part })
            plan.apply()
            val channels = plan.sites.single { it.part == "the Channels tab" }
            val expected = stock.toMutableList()
            if (channels.method.toString() == method.toString()) expected[channels.index] = listOf(Opcode.INVOKE_STATIC, stock[channels.index][1], CHAT_LOCK_FOUND)
            assertEquals("$name: the Apps tab as it was", expected, method.code())
        }
    }
}

private const val MESSAGE_OBJECT = "Lorg/telegram/messenger/MessageObject;"
private const val CONNECTIONS = "Lorg/telegram/tgnet/ConnectionsManager;"
private const val MESSAGES_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
private const val BASE_CONTROLLER = "Lorg/telegram/messenger/BaseController;"
private const val REQUEST_CALLBACK_TYPE = "Lorg/telegram/tgnet/RequestDelegate;"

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
        "hashtag search in a chat" to "Lmb5;->run()V@41", "the music search sheet" to "Lrv9;->run()V@594",
        "the attach menu's music search" to "Lty1;->a(Ljava/lang/Object;Ljava/lang/Object;)V@62",
        "the attach menu's file search" to "Lfd1;->run()V@110", "the music player's next page" to "Lgw0;->run()V@479"),
    "play" to listOf("the Chats tab's Messages" to "Lvg3;->run()V@138", "the Channels tab" to "Lsf3;->run()V@464", "the Apps tab" to "Lsf3;->run()V@517",
        "the media tabs" to "Lgc4;->a(Ljava/lang/Object;Ljava/lang/Object;)V@24", "the Posts tab" to "Ltg8;->run()V@46",
        "the posts a hashtag finds" to "Lbl6;->f()V@56", "the Chats tab's public posts" to "Lbl6;->run()V@114",
        "hashtag search in a chat" to "Lib5;->run()V@41", "the music search sheet" to "Low9;->run()V@633",
        "the attach menu's music search" to "Lty1;->a(Ljava/lang/Object;Ljava/lang/Object;)V@62",
        "the attach menu's file search" to "Led1;->run()V@110", "the music player's next page" to "Liw0;->run()V@479"),
    "plus" to listOf("the Chats tab's Messages" to "Lg64;->run()V@160", "the Channels tab" to "Ld54;->run()V@428", "the Apps tab" to "Ld54;->run()V@481",
        "the media tabs" to "Lj65;->a(Ljava/lang/Object;Ljava/lang/Object;)V@24", "the Posts tab" to "Lr2a;->run()V@46",
        "the posts a hashtag finds" to "Lra6;->run()V@1244", "the Chats tab's public posts" to "Lhy7;->b()V@54",
        "hashtag search in a chat" to "Lna6;->run()V@41", "the music search sheet" to "Ls9b;->run()V@149",
        "the attach menu's music search" to "Lmd2;->a(Ljava/lang/Object;Ljava/lang/Object;)V@62",
        "the attach menu's file search" to "Lhq1;->run()V@110", "the music player's next page" to "Ly71;->run()V@503"),
)

private const val FOUND_PAGE = "Lorg/telegram/tgnet/TLRPC\$messages_Messages;"

/**
 * Where each pinned build's media tabs read the count of a page the server sent, and the field their
 * runnable keeps what the page added in, from the dex.
 */
private val FOUND_ENDS = mapOf(
    "web" to listOf("the media tabs' end: Llc4;->run()V@67 Llc4;->n:Ljava/util/ArrayList;"),
    "play" to listOf("the media tabs' end: Lhc4;->run()V@67 Lhc4;->n:Ljava/util/ArrayList;"),
    "plus" to listOf("the media tabs' end: Lk65;->run()V@67 Lk65;->n:Ljava/util/ArrayList;"),
)

/** Where each pinned build's music player tests a search playlist's size against the total the search found, from the dex. */
private val FOUND_TOTALS = mapOf(
    "web" to listOf("the music player's end: Lgw0;->run()V@495"),
    "play" to listOf("the music player's end: Liw0;->run()V@495"),
    "plus" to listOf("the music player's end: Ly71;->run()V@519"),
)

/** Where each pinned build's hashtag search in a chat counts a page by the larger of its count and size, from the dex. */
private val FOUND_MAXES = mapOf(
    "web" to listOf("hashtag search in a chat's counter: Lmb5;->run()V@88"),
    "play" to listOf("hashtag search in a chat's counter: Lib5;->run()V@88"),
    "plus" to listOf("hashtag search in a chat's counter: Lna6;->run()V@88"),
)

/** What each list's add calls and the hook it calls instead, by part; "" for a list that adds a message. */
private val FOUND_CALLS = mapOf(
    "" to ("Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z" to CHAT_LOCK_FOUND),
    "the attach menu's music search" to ("Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z" to CHAT_LOCK_FOUND_ENTRY),
    "the music player's next page" to ("Ljava/util/ArrayList;->add(ILjava/lang/Object;)V" to CHAT_LOCK_FOUND_AT),
)

/** The field an entry of the attach menu's music search (MediaController.AudioEntry) keeps its message in, from the dex. */
private val AUDIO_ENTRIES = mapOf("web" to "Lbk6;->e:$MESSAGE_OBJECT", "play" to "Lzj6;->e:$MESSAGE_OBJECT", "plus" to "Lnu7;->e:$MESSAGE_OBJECT")

/** Throws unless each list search fills with messages found in every chat in [context] hands them to the lock. */
internal fun assertChatSearchAsks(context: BytecodePatchContext, build: File) {
    for ((part, site) in FOUND_ADDS.getValue(flavor(build))) {
        val method = context.tgMutableClassDefBy(site.substringBefore("->")).methods.single { it.toString() == site.substringBefore("@") }
        assertEquals("${build.name}: $part", FOUND_CALLS.getOrDefault(part, FOUND_CALLS.getValue("")).second,
            method.controlBody()[site.substringAfter("@").toInt()].controlRef())
    }
    for (end in FOUND_ENDS.getValue(flavor(build))) {
        val site = end.substringAfter(": ").substringBefore(" ")
        val method = context.tgMutableClassDefBy(site.substringBefore("->")).methods.single { it.toString() == site.substringBefore("@") }
        assertEquals("${build.name}: ${end.substringBefore(":")}", CHAT_LOCK_FOUND_COUNT, method.controlBody()[site.substringAfter("@").toInt() + 1].controlRef())
    }
    for (max in FOUND_MAXES.getValue(flavor(build))) {
        val site = max.substringAfter(": ")
        val method = context.tgMutableClassDefBy(site.substringBefore("->")).methods.single { it.toString() == site.substringBefore("@") }
        assertEquals("${build.name}: ${max.substringBefore(":")}", CHAT_LOCK_FOUND_MAX, method.controlBody()[site.substringAfter("@").toInt()].controlRef())
    }
    for (total in FOUND_TOTALS.getValue(flavor(build))) {
        val site = total.substringAfter(": ")
        val method = context.tgMutableClassDefBy(site.substringBefore("->")).methods.single { it.toString() == site.substringBefore("@") }
        assertEquals("${build.name}: ${total.substringBefore(":")}", CHAT_LOCK_FOUND_TOTAL, method.controlBody()[site.substringAfter("@").toInt()].controlRef())
    }
    val manager = context.tgMutableClassDefBy(CONNECTIONS)
    val send = manager.methods.single { it.origName == "sendRequestInternal" }
    assertEquals("${build.name}: the request send", true, send.controlBody().any { it.controlRef() == CHAT_LOCK_FOUND_SEND })
    val cancel = manager.methods.single { it.origName == "cancelRequest" && it.parameterTypes.size == 3 }
    assertEquals("${build.name}: the request cancel", CHAT_LOCK_FOUND_CANCEL, cancel.controlBody().first().controlRef())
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
 * holder of a chat's hashtag search), and what hands one of those lists to another. And every search
 * for messages in every chat (the music sheet, the attach menu, the music player), the owners of the
 * lists they page through, each class that adds to one of those, and the entries those adds make.
 * And what the classes those runnables make make in turn, the media tabs' page runnable among them.
 */
private fun chatSearchHosts(build: File): List<ClassDef> {
    fun Method.buildsForTest(request: String) = controlBody().any { it.opcode == Opcode.NEW_INSTANCE && it.controlRef() == request }
    val posts = FixtureDex.classesWhere(build, { true }) { m -> m.buildsForTest(PUBLIC_POSTS) }
    val global = FixtureDex.classesWhere(build, { true }) { m -> m.buildsForTest(GLOBAL_MESSAGES) }
    fun Method.fieldsForTest() = controlBody().mapNotNull { ((it as? ReferenceInstruction)?.reference as? FieldReference) }
    val read = posts.flatMap { it.methods }.filter { it.buildsForTest(PUBLIC_POSTS) }.flatMap { it.fieldsForTest() }.map { it.definingClass }
        .filterNot { it.startsWith("Ljava/") || it.startsWith("Lorg/telegram/tgnet/") }.toSet()
    // The owners of the lists a search for messages in every chat pages through.
    val listOwners = global.flatMap { it.methods }.filter { it.buildsForTest(GLOBAL_MESSAGES) }.flatMap { it.fieldsForTest() }
        .filter { it.type == "Ljava/util/ArrayList;" && !it.definingClass.startsWith("Ljava/") }.map { it.definingClass }.toSet()
    val searches = FixtureDex.classesWhere(build, { true }) { m ->
        val made = m.controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }.map { it.controlRef() }
        GET_SPONSORED_PEERS in made || GLOBAL_MESSAGES in made && USERNAMES in made
    } + posts + global + FixtureDex.classes(build, read + listOwners).values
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
    val adds = setOf(
        "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z", "Ljava/util/ArrayList;->add(ILjava/lang/Object;)V",
        "Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z",
    )
    fun Method.addsForTest() = controlBody().any { it.opcode == Opcode.INVOKE_VIRTUAL && it.controlRef() in adds }
    fun Method.readsForTest(of: Set<String>) =
        controlBody().any { it.opcode == Opcode.IGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).definingClass in of }
    val adders = FixtureDex.classesWhere(build, { true }) { m ->
        val body = m.controlBody()
        m.readsForTest(owners) && (
            body.any { it.opcode == Opcode.INVOKE_VIRTUAL && it.controlRef() == "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z" } &&
                body.any { (it.opcode == Opcode.NEW_INSTANCE || it.opcode == Opcode.CHECK_CAST) && it.controlRef() == MESSAGE_OBJECT } ||
                body.any { it.opcode == Opcode.INVOKE_VIRTUAL && it.controlRef() == "Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z" }) ||
            m.addsForTest() && m.readsForTest(listOwners)
    }
    // An entry the attach menu's music search lists, which the stub reads its message off.
    val entries = adders.flatMap { it.methods }.filter { it.addsForTest() }.flatMap { m ->
        m.controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }.map { ((it as ReferenceInstruction).reference as TypeReference).type }
    }.filterNot { it.startsWith("Ljava/") }.toSet()
    // What those make in turn: the runnable the filtered search view's callback hands each page to.
    val handed = FixtureDex.classes(build, made).values.flatMap { it.methods }.flatMap { m ->
        m.controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }.map { ((it as ReferenceInstruction).reference as TypeReference).type }
    }.filterNot { it.startsWith("Ljava/") }.toSet()
    // The request send the lock pages through, and what it asks a page again with.
    return (searches + adders + views + runnables + FixtureDex.classes(build, made + entries + handed).values +
        FixtureDex.classes(build, setOf(MESSAGE_OBJECT, CONNECTIONS, MESSAGES_CONTROLLER, BASE_CONTROLLER)).values).distinctBy { it.type }
}

private fun Method.loadsForTest(keys: List<String>) = controlBody().mapNotNull { it.controlString() }.toSet().containsAll(keys)
