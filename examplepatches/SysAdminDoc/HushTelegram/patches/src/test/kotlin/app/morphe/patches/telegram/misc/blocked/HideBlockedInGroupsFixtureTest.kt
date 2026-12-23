/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.blocked

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.deleted.FORCE_UPDATE
import app.morphe.patches.telegram.misc.deleted.NOTIFICATION_CENTER
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.notifications.NOTIFICATIONS
import app.morphe.patches.telegram.misc.notifications.runsNotificationsLambda
import app.morphe.patches.telegram.misc.notifications.runsUnder
import app.morphe.util.ControlFlow
import app.morphe.util.branchTarget
import app.morphe.util.namedRegisters
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import app.morphe.util.names.origRef
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy

/** The open chat's three type tests, the new-message notification skip, the reply header check, the stubs and the runtime. */
class HideBlockedInGroupsFixtureTest {
    private val hostTypes = setOf(MESSAGE_OBJECT, "Lorg/telegram/messenger/MessagesController;", PEERS, "Lorg/telegram/tgnet/TLRPC\$Message;", REPLY_HEADER,
        NOTIFICATIONS, NOTIFICATION_CENTER)

    internal fun hosts(build: File): List<ClassDef> {
        val hosts = FixtureDex.classesWhere(build, { true }) { m ->
            m.origDefiningClass in hostTypes || m.runsNotificationsLambda() || m.controlBody().any { it.opcode == Opcode.INSTANCE_OF && it.controlRef() == MIGRATE_TO }
        }.map(ImmutableClassDef::of)
        // The ignore list's own places too, or the patch goes on without them and logs it.
        return (hosts + IgnoreListFixtureTest.ignoreHosts(build)).distinctBy { it.type }
    }

    @Test fun `the extension answers each type test before the open chat skips a message`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val sites = context.resolveHideBlockedInGroups()
            assertEquals("$name: a page load and a new-message method", 2, sites.size)
            assertEquals("$name: one load test, two new-message tests", listOf(1, 2), sites.map { it.second.size }.sorted())
            assertEquals("$name: one chat screen", 1, sites.map { it.first.definingClass }.distinct().size)
            val old = sites.map { ImmutableMethod.of(it.first) }
            val (notify, answer) = context.resolveBlockedNotificationSkip()
            assertTrue("$name: the new-message loop", context.runsUnder(context.tgMutableClassDefBy(NOTIFICATIONS))(notify).any { it.contains("processNewMessages") })
            val oldNotify = ImmutableMethod.of(notify).controlBody()
            assertEquals(Opcode.MOVE_RESULT, oldNotify[answer].opcode)
            assertEquals(IMPORTED_FORWARD, oldNotify[answer - 1].controlRef())
            val check = context.resolveBlockedReplyQuote()
            val reply = check.method
            assertEquals("$name: the message's own reply check", listOf(MESSAGE_OBJECT, VALID_REPLY),
                listOf(reply.origDefiningClass, "${reply.origName}${reply.origDescriptor}"))
            val oldReply = ImmutableMethod.of(reply).controlBody()
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { hideBlockedInGroupsPatch.execute(context) })

            val newReply = reply.controlBody()
            val thisRegister = reply.implementation!!.registerCount - 1
            // 13.4 walks the replied-to message through this's register, so this goes to a local first.
            val copied = if (check.copyAt == null) 0 else 1
            val yes = check.yes + copied
            assertEquals("$name: five instructions before the reply header's yes", oldReply.size + 5 + copied, newReply.size)
            val flow = ControlFlow.of(reply)
            check.copyAt?.let { copyAt ->
                assertTrue("$name: the copy is a local", check.self < thisRegister)
                assertEquals("$name: this copied", listOf(listOf(check.self, thisRegister)), listOf(newReply[copyAt].namedRegisters()))
                assertTrue("$name: an object move", newReply[copyAt].opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16))
                assertEquals("$name: this is whole at the copy", setOf(-1), flow.writesReaching(copyAt, thisRegister))
            }
            val self = if (check.copyAt == null) thisRegister else check.self
            assertEquals("$name: only this reaches the hook", setOf(check.copyAt ?: -1), flow.writesReaching(yes, self))
            val (said) = oldReply[check.yes].namedRegisters()
            assertEquals("$name: the reply goes to the extension", listOf(Opcode.INVOKE_STATIC, HIDE_REPLY, listOf(self)),
                listOf(newReply[yes].opcode, newReply[yes].controlRef(), newReply[yes].namedRegisters()))
            assertEquals(listOf(Opcode.MOVE_RESULT, listOf(said)), listOf(newReply[yes + 1].opcode, newReply[yes + 1].namedRegisters()))
            assertEquals(listOf(Opcode.IF_EQZ, listOf(said)), listOf(newReply[yes + 2].opcode, newReply[yes + 2].namedRegisters()))
            assertEquals("$name: a no from the extension goes on to Telegram's yes", yes + 5, newReply.branchTarget(yes + 2) { error(it) })
            assertEquals("$name: a yes answers no header", listOf(Opcode.CONST_4, listOf(said), 0),
                listOf(newReply[yes + 3].opcode, newReply[yes + 3].namedRegisters(), (newReply[yes + 3] as NarrowLiteralInstruction).narrowLiteral))
            assertEquals(listOf(Opcode.RETURN, listOf(said)), listOf(newReply[yes + 4].opcode, newReply[yes + 4].namedRegisters()))
            for (i in oldReply.indices) {
                val j = i + (if (check.copyAt != null && i >= check.copyAt) 1 else 0) + (if (i >= check.yes) 5 else 0)
                assertEquals("$name: stock reply check $i", listOf(oldReply[i].opcode, oldReply[i].namedRegisters(), oldReply[i].controlRef()),
                    listOf(newReply[j].opcode, newReply[j].namedRegisters(), newReply[j].controlRef()))
            }

            val newNotify = notify.controlBody()
            assertEquals("$name: two instructions in the notification loop", oldNotify.size + 2, newNotify.size)
            val (message) = oldNotify[answer - 1].namedRegisters()
            val (skip) = oldNotify[answer].namedRegisters()
            assertEquals(SKIP_NOTIFICATION, newNotify[answer + 1].controlRef())
            assertEquals("$name: the message and Telegram's answer", listOf(message, skip), newNotify[answer + 1].namedRegisters())
            assertEquals(Opcode.MOVE_RESULT, newNotify[answer + 2].opcode)
            assertEquals(listOf(skip), newNotify[answer + 2].namedRegisters())
            assertEquals("$name: Telegram's own skip follows", listOf(Opcode.IF_NEZ, listOf(skip)),
                listOf(newNotify[answer + 3].opcode, newNotify[answer + 3].namedRegisters()))
            for (i in oldNotify.indices) {
                val j = if (i <= answer) i else i + 2
                assertEquals("$name: stock notification $i", listOf(oldNotify[i].opcode, oldNotify[i].controlRef()),
                    listOf(newNotify[j].opcode, newNotify[j].controlRef()))
            }

            sites.forEachIndexed { s, (method, reads) ->
                val before = old[s].controlBody()
                val after = method.controlBody()
                assertEquals("$name: two instructions a test", before.size + 2 * reads.size, after.size)
                var shift = 0
                for (i in before.indices) {
                    assertEquals("$name: stock $i", listOf(before[i].opcode, before[i].namedRegisters(), before[i].origRef()),
                        listOf(after[i + shift].opcode, after[i + shift].namedRegisters(), after[i + shift].origRef()))
                    if (i !in reads) continue
                    val (type, message) = before[i].namedRegisters()
                    assertEquals(Opcode.INVOKE_STATIC, after[i + shift + 1].opcode)
                    assertEquals(BLOCKED_TYPE, after[i + shift + 1].controlRef())
                    assertEquals("$name: the message and its type", listOf(message, type), after[i + shift + 1].namedRegisters())
                    assertEquals(Opcode.MOVE_RESULT, after[i + shift + 2].opcode)
                    assertEquals(listOf(type), after[i + shift + 2].namedRegisters())
                    assertEquals("$name: Telegram's own skip follows", Opcode.IF_LTZ, after[i + shift + 3].opcode)
                    shift += 2
                }
            }

            val stub = { n: String -> context.tgMutableClassDefBy(BLOCKED_SENDERS).methods.single { it.origName == n }.controlBody().map { it.controlRef() } }
            assertTrue("$MESSAGE_OBJECT->getDialogId()J" in stub("chat"))
            assertTrue("$MESSAGE_OBJECT->getFromChatId()J" in stub("sender"))
            assertTrue(POST in stub("post"))
            assertTrue(REPLY_MESSAGE in stub("quoted"))
            assertTrue(BLOCKED_PEERS in stub("blocked"))
            assertTrue("$PEERS->indexOfKey(J)I" in stub("blocked"))
            assertEquals("$name: the next page only when the list isn't complete or loading", listOf(BLOCKED_END, BLOCKED_LOADING, BLOCKED_PAGE),
                stub("loadMoreBlocked").filter { it in setOf(BLOCKED_END, BLOCKED_LOADING, BLOCKED_PAGE) })
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideBlockedInGroups" }.controlBody()
            assertEquals(1L, (status.first() as WideLiteralInstruction).wideLiteral)

            // Replies to hidden people: whose message it is, whether someone wrote it, and what it answers.
            assertEquals("$name: the message's own answer", listOf("$MESSAGE_OBJECT->isOut()Z"), stub("own").filter { it?.startsWith("$MESSAGE_OBJECT->") == true })
            assertTrue("$name: a service line has an action", ACTION in stub("wrote"))
            assertEquals("$name: an answer to another chat's message has no ID here", listOf(REPLY_TO, REPLY_ELSEWHERE, "$MESSAGE_OBJECT->getReplyMsgId()I"),
                stub("answeredId").filter { it in setOf(REPLY_TO, REPLY_ELSEWHERE, "$MESSAGE_OBJECT->getReplyMsgId()I") })
            assertTrue("$name: a message's account and ID", "$MESSAGE_OBJECT->currentAccount:I" in stub("account") && "$MESSAGE_OBJECT->getId()I" in stub("messageId"))
            assertEquals("$name: the replies' switch shows", 1L, context.repliesFlag())
        }
    }

    @Test fun `the open chat's notice of a changed blocked list goes to the extension too`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val chat = context.resolveHideBlockedInGroups().first().first.definingClass
            val (stock, changed) = context.resolveBlockedNotice(chat)
            val before = ImmutableMethod.of(stock).controlBody()
            assertEquals("$name: right after the test of the notice's number", listOf(Opcode.SGET, BLOCKED_LOADED, Opcode.IF_NE),
                listOf(before[changed - 2].opcode, before[changed - 2].controlRef(), before[changed - 1].opcode))
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { hideBlockedInGroupsPatch.execute(context) })

            val after = stock.controlBody()
            val calls = after.indices.filter { after[it].controlRef() == BLOCKED_LIST_CHANGED }
            assertEquals("$name: one call", 1, calls.size)
            val call = calls.single()
            assertEquals("$name: it takes nothing", listOf(Opcode.INVOKE_STATIC, emptyList<Int>()), listOf(after[call].opcode, after[call].namedRegisters()))
            assertEquals("$name: only the notice's own test leads there", listOf(call - 1),
                ControlFlow.of(stock).normal.let { normal -> normal.indices.filter { call in normal[it] } })
            assertEquals("$name: the test reads the notice's number", BLOCKED_LOADED, after[call - 2].controlRef())
            // The same method may hold the chat's type tests, so what this patch adds comes out of both sides.
            val added = setOf(BLOCKED_LIST_CHANGED, BLOCKED_TYPE)
            val kept = after.indices.filter { after[it].controlRef() !in added && !(it > 0 && after[it - 1].controlRef() == BLOCKED_TYPE) && after[it].opcode != Opcode.NOP }
            assertEquals("$name: Telegram's own handling stays", before.filter { it.opcode != Opcode.NOP }.map { kind(it.opcode) to it.controlRef() },
                kept.map { kind(after[it].opcode) to after[it].controlRef() })

            val stub = { n: String -> context.tgMutableClassDefBy(LISTED_MESSAGES).methods.single { it.origName == n }.controlBody().mapNotNull { it.controlRef() } }
            assertTrue("$name: a scheduled message or quick reply stays", "$MESSAGE_OBJECT->scheduled:Z" in stub("apart") && "$MESSAGE_OBJECT->isQuickReply()Z" in stub("apart"))
            assertTrue("$name: the chat's own deleted notice", "$NOTIFICATION_CENTER->messagesDeleted:I" in stub("vanish"))
        }
    }

    @Test fun `a build whose open chat no longer hears of it keeps the rest`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val chat = context.resolveHideBlockedInGroups().first().first.definingClass
            val (notices, changed) = context.resolveBlockedNotice(chat)
            val (number) = notices.controlBody()[changed - 2].namedRegisters()
            notices.replaceInstruction(changed - 2, "const/16 v$number, 0x1")
            val warned = PatchLogCapture.warnings { hideBlockedInGroupsPatch.execute(context) }
            assertTrue("$name: $warned", warned.single().contains("what a chat already lists stays until it's opened again"))
            val stubs = context.tgMutableClassDefBy(LISTED_MESSAGES).methods
            assertTrue("$name: nothing vanishes", stubs.single { it.origName == "vanish" }.controlBody().none { it.opcode == Opcode.CHECK_CAST })
            assertTrue("$name: the type tests are in", context.tgMutableClassDefBy(chat).methods.any { m -> m.controlBody().any { it.controlRef() == BLOCKED_TYPE } })
        }
    }

    @Test fun `the part a reply quotes goes to the extension before it alone earns a header`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val (layout, read, message) = context.resolveQuotedText()
            val before = ImmutableMethod.of(layout).controlBody()
            val (text) = before[read].namedRegisters()
            assertEquals("$name: the first read of the part", read, before.indexOfFirst { it.controlRef() == QUOTE_TEXT })
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { hideBlockedInGroupsPatch.execute(context) })

            val after = layout.controlBody()
            assertEquals("$name: one call", listOf(read + 1), after.indices.filter { after[it].controlRef() == QUOTED_TEXT })
            assertEquals("$name: the message and the part", listOf(Opcode.INVOKE_STATIC, listOf(message, text)), listOf(after[read + 1].opcode, after[read + 1].namedRegisters()))
            assertEquals("$name: the answer takes the part's place", listOf(Opcode.MOVE_RESULT_OBJECT, listOf(text)), listOf(after[read + 2].opcode, after[read + 2].namedRegisters()))
            assertEquals("$name: Telegram then asks whether there's any", listOf("Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z", listOf(text)),
                listOf(after[read + 3].controlRef(), after[read + 3].namedRegisters()))
            val kept = after.filterIndexed { i, it -> i != read + 1 && i != read + 2 && it.opcode != Opcode.NOP }
            assertEquals("$name: Telegram's own layout stays", before.filter { it.opcode != Opcode.NOP }.map { listOf(kind(it.opcode), it.controlRef(), it.namedRegisters()) },
                kept.map { listOf(kind(it.opcode), it.controlRef(), it.namedRegisters()) })

            // A bubble asks the reply header's check before it asks whether it has to be built again, so the check can ask for that.
            assertTrue("$name: the message's own mark", FORCE_UPDATE in context.tgMutableClassDefBy(BLOCKED_SENDERS).methods.single { it.origName == "rebuild" }.controlBody().map { it.controlRef() })
            val binds = context.tgMutableClassDefBy(layout.definingClass).methods.filter { m ->
                val refs = m.controlBody().map { it.controlRef() }
                FORCE_UPDATE in refs && "$MESSAGE_OBJECT->$VALID_REPLY" in refs && refs.any { it?.contains("->$LAYS_OUT(") == true }
            }
            assertEquals("$name: one method binds a message", 1, binds.size)
            val refs = binds.single().controlBody().map { it.controlRef() }
            assertTrue("$name: the check comes first", refs.indexOf("$MESSAGE_OBJECT->$VALID_REPLY") < refs.indexOf(FORCE_UPDATE))
        }
    }

    @Test fun `a build whose bubble no longer tests the quoted part keeps the rest`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val (layout, read, _) = context.resolveQuotedText()
            layout.replaceInstruction(read, "const/4 v${layout.controlBody()[read].namedRegisters().first()}, 0x0")
            val warned = PatchLogCapture.warnings { hideBlockedInGroupsPatch.execute(context) }
            assertTrue("$name: $warned", warned.single().endsWith("a reply that quotes a part of a hidden person's message still shows that part."))
            val stubs = context.tgMutableClassDefBy(BLOCKED_SENDERS).methods
            assertTrue("$name: nothing is built again", stubs.single { it.origName == "rebuild" }.controlBody().none { it.opcode == Opcode.CHECK_CAST })
            assertTrue("$name: a reply still drops a whole quote", context.resolveBlockedReplyQuoteHook())
        }
    }

    private fun BytecodePatchContext.resolveBlockedReplyQuoteHook() =
        tgMutableClassDefBy(MESSAGE_OBJECT).methods.any { m -> m.controlBody().any { it.controlRef() == HIDE_REPLY } }

    /** A plain jump, whichever reach it needs. */
    private fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode

    @Test fun `a build whose reply header changed keeps everything but the replies' switch`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            context.tgMutableClassDefBy(REPLY_HEADER).fields.removeAll { it.origName == "reply_to_peer_id" }
            val warned = PatchLogCapture.warnings { hideBlockedInGroupsPatch.execute(context) }
            assertTrue("$name: $warned", warned.single().endsWith("The patch goes on without hiding replies to hidden people."))
            assertEquals(name, 0L, context.repliesFlag())
            val stubs = context.tgMutableClassDefBy(BLOCKED_SENDERS).methods
            for (stub in listOf("own", "wrote", "answeredId")) {
                assertTrue("$name: $stub is the extension's own", stubs.single { it.origName == stub }.controlBody().none { it.opcode == Opcode.CHECK_CAST })
            }
            assertTrue("$name: blocked people still go", stubs.single { it.origName == "blocked" }.controlBody().any { it.controlRef() == BLOCKED_PEERS })
        }
    }

    private fun BytecodePatchContext.repliesFlag() =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hiddenReplies" }.controlBody().first() as WideLiteralInstruction).wideLiteral

    private companion object {
        const val REPLY_HEADER = "Lorg/telegram/tgnet/TLRPC\$MessageReplyHeader;"
        const val ACTION = "Lorg/telegram/tgnet/TLRPC\$Message;->action:Lorg/telegram/tgnet/TLRPC\$MessageAction;"
        const val REPLY_TO = "Lorg/telegram/tgnet/TLRPC\$Message;->reply_to:$REPLY_HEADER"
        const val REPLY_ELSEWHERE = "$REPLY_HEADER->reply_to_peer_id:Lorg/telegram/tgnet/TLRPC\$Peer;"
    }
}
