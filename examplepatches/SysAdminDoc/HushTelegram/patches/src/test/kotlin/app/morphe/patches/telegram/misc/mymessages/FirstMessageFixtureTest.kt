/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.mymessages

import app.morphe.ExtensionDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.stateDigest
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Jump to first message, which rides on My messages' hooks and takes the chat's own jump to a date. */
class FirstMessageFixtureTest {
    private fun Instruction.buildRef() = (this as? ReferenceInstruction)?.reference?.toString()
    private fun Instruction.number() = (this as? NarrowLiteralInstruction)?.narrowLiteral

    @Test fun `the first message is reached by the chat's own jump, scroll and spinner`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + MyMessagesFixtureTest().hosts(build))
            val site = context.resolveMyMessages()
            val found = context.resolveFirstMessage(site)
            if (name.contains("-74219")) {
                assertEquals("Lvr1;->l8(I)V", found.jump)
                assertEquals("Lvr1;->M6:Ljava/util/ArrayList;", found.messages)
                assertEquals("Lvr1;->d7:J", found.older)
                assertEquals("k", found.scroll.name)
                assertEquals("Lsd;", found.spinner)
            }
            val jump = context.tgMutableClassDefBy(site.chat).methods.single { it.name == found.jump.substringAfter("->").substringBefore('(') && it.parameterTypes.map(CharSequence::toString) == listOf("I") }
            val stock = jump.controlBody().map { listOf(it.opcode, it.namedRegisters(), it.buildRef()) }
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { myMessagesPatch.execute(context) })
            assertEquals("$name: the jump itself stays Telegram's", stock, jump.controlBody().map { listOf(it.opcode, it.namedRegisters(), it.buildRef()) })

            val stubs = context.tgMutableClassDefBy(FIRST_MESSAGE)
            fun stub(called: String) = stubs.methods.single { it.origName == called }
            fun refs(called: String) = stub(called).controlBody().mapNotNull { it.buildRef() }
            fun names(called: String) = stub(called).controlBody().mapNotNull { it.controlRef() }
            assertEquals("$name: open", listOf(site.chat, found.activity), refs("open"))
            assertEquals("$name: loaded", listOf(site.chat, found.messages, "Ljava/util/ArrayList;->isEmpty()Z"), refs("loaded"))
            assertEquals("$name: olderHalf", listOf(site.chat, found.older), refs("olderHalf"))
            assertEquals("$name: account", listOf(site.chat, site.header.accountGetter.toString()), refs("account"))
            assertEquals("$name: jump", listOf(site.chat, found.jump), refs("jump"))

            // The scroll gets the message, a yes for the older half, and the numbers Telegram's own call passes everywhere else.
            val show = stub("show").controlBody()
            val call = show.single { it.call() != null }
            assertEquals("$name: show", found.scroll.toString(), call.buildRef())
            assertEquals("$name: the chat, then one register for each parameter", found.scroll.parameterTypes.size + 1, call.namedRegisters().size)
            val own = stub("show").implementation!!.registerCount
            val passed = call.namedRegisters().drop(1).map { register ->
                show.filter { it != call && it.namedRegisters().firstOrNull() == register }.last().let { if (it.opcode == Opcode.MOVE) "message" to it.namedRegisters()[1] else "number" to it.number()!! }
            }
            assertEquals("$name: one message, from the stub's own parameter", listOf("message" to own - 1), passed.filter { it.first == "message" })
            val types = found.scroll.parameterTypes.map(CharSequence::toString)
            assertEquals("$name: the message's number is no yes or no", "I", types[passed.indexOfFirst { it.first == "message" }])
            assertEquals("$name: the half", 1, passed[found.scrollArguments.indexOf(ScrollArgument.HALF)].second)
            assertEquals("$name: the half is a number", "I", types[found.scrollArguments.indexOf(ScrollArgument.HALF)])
            assertEquals("$name: two numbers and one yes or no are 0", listOf("I", "I", "Z"),
                types.filterIndexed { at, _ -> found.scrollArguments[at] == ScrollArgument.ZERO }.sorted())

            val messages = "Lorg/telegram/messenger/MessagesController;"
            val request = names("request")
            assertEquals("$name: request", listOf("$messages->getInstance(I)$messages", FIRST_GET_PEER, FIRST_HISTORY, "$FIRST_HISTORY-><init>()V") +
                listOf("peer:Lorg/telegram/tgnet/TLRPC\$InputPeer;", "offset_date:I", "add_offset:I", "limit:I").map { "$FIRST_HISTORY->$it" }, request)
            val asked = stub("request").controlBody().mapNotNull { it.number() }
            assertEquals("$name: ten from five below the date", listOf(-5, 10), asked)
            assertEquals("$name: requestDelegate", listOf(FIRST_CALLBACK), names("requestDelegate"))
            assertTrue("$name: sendRequest", names("sendRequest").last().startsWith("Lorg/telegram/tgnet/ConnectionsManager;->sendRequest("))

            val spinner = stub("spinner").controlBody()
            val built = spinner.single { it.call()?.name == "<init>" }
            assertEquals("$name: the kind that's only a spinner", 3, spinner.first { it.number() == 3 }.number())
            assertEquals("$name: four registers for the spinner's constructor", 4, built.namedRegisters().toSet().size)
            assertEquals("$name: shown after a second", 1000L, (spinner.single { it.opcode == Opcode.CONST_WIDE_16 } as WideLiteralInstruction).wideLiteral)
            assertEquals("$name: showDelayed", found.showDelayed, refs("spinner").last())

            for (stub in stubs.methods.filter { it.origName in STUBS }) for (instruction in stub.controlBody()) {
                assertTrue("$name: ${stub.name} ${instruction.opcode}", instruction.namedRegisters().all { it < stub.implementation!!.registerCount })
            }
            assertEquals("$name: firstMessage", 1L, context.flag("firstMessage"))
        }
    }

    @Test fun `a build that shows another spinner keeps the rest of My messages`() {
        val build = Fixtures.declaredBuilds().first()
        val hosts = MyMessagesFixtureTest().hosts(build)
        val probe = PatchContexts.of(ExtensionDex.classes() + hosts)
        val spinner = probe.resolveFirstMessage(probe.resolveMyMessages()).spinner
        val context = PatchContexts.of(ExtensionDex.classes() + hosts.filter { it.type != spinner })
        fun state() = context.tgMutableClassDefBy(FIRST_MESSAGE).methods.filter { it.origName in STUBS }
            .map { m -> m.name to stateDigest(m.controlBody().map { listOf(it.opcode, it.namedRegisters(), it.buildRef()) }) }
        val before = state()
        val warnings = PatchLogCapture.warnings { myMessagesPatch.execute(context) }
        assertTrue(warnings.toString(), warnings.single().contains("spinner") && warnings.single().contains("without Jump to first message"))
        assertEquals(mapOf("myMessages" to 1L, "adminTools" to 1L, "botTopics" to 1L, "firstMessage" to 0L),
            listOf("myMessages", "adminTools", "botTopics", "firstMessage").associateWith { context.flag(it) })
        assertEquals(before, state())
    }

    private fun app.morphe.patcher.patch.BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as WideLiteralInstruction).wideLiteral

    private companion object {
        val STUBS = setOf("open", "loaded", "olderHalf", "account", "jump", "show", "request", "requestDelegate", "sendRequest", "spinner")
    }
}
