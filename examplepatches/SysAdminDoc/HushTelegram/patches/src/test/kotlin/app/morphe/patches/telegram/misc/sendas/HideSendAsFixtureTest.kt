/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.sendas

import app.morphe.ExtensionDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import app.morphe.util.names.origName
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching

/** The message box's Send as updater, Telegram's peer types and the runtime. */
class HideSendAsFixtureTest {
    @Test fun `the extension gets who you'd post as and the decision before the button is built`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val gate = context.resolveSendAsGate()
            assertNotEquals(gate.peer, gate.shown)
            val old = ImmutableMethod.of(gate.method)
            val before = old.controlBody()
            val oldFlow = ControlFlow.of(old)
            val ways = before.indices.filter { gate.index in oldFlow.normal[it] }
            assertTrue("$name: the decision is reached from both of its answers", ways.size >= 2)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { hideSendAsPatch.execute(context) })

            val after = gate.method.controlBody()
            assertEquals("$name: two instructions", before.size + 2, after.size)
            assertEquals(Opcode.INVOKE_STATIC, after[gate.index].opcode)
            assertEquals(SHOW_SEND_AS, after[gate.index].controlRef())
            assertEquals(listOf(gate.peer, gate.shown), after[gate.index].namedRegisters())
            assertEquals(Opcode.MOVE_RESULT, after[gate.index + 1].opcode)
            assertEquals(listOf(gate.shown), after[gate.index + 1].namedRegisters())
            // Every way into the decision now passes the extension first.
            val flow = ControlFlow.of(gate.method)
            for (way in ways) assertTrue("$name: $way", gate.index in flow.normal[way])
            for (i in before.indices) {
                val j = if (i < gate.index) i else i + 2
                assertEquals("$name: stock $i", listOf(before[i].opcode, before[i].namedRegisters(), before[i].controlRef()),
                    listOf(after[j].opcode, after[j].namedRegisters(), after[j].controlRef()))
            }

            val stub = context.tgMutableClassDefBy(SEND_AS).methods.single { it.origName == "isUser" }.controlBody()
            assertEquals(listOf(Opcode.INSTANCE_OF, Opcode.RETURN), stub.map { it.opcode })
            assertEquals(PEER_USER, stub[0].controlRef())
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideSendAs" }.controlBody()
            assertEquals(1L, (status.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `the gift, bot commands and bell buttons ask the extension where Telegram settles them`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val edits = context.resolveMessageBar().edits
            assertEquals(name, listOf(GIFT_HOOK, SLASH_HOOK, BELL_HOOK), edits.map { it.hook })
            val gate = context.resolveSendAsGate().method
            assertTrue("$name: the Send as button is settled apart from them", edits.none { it.method === gate })
            val stock = edits.map { it.method.controlBody().toList() }
            val stockFlow = edits.map { ControlFlow.of(it.method).normal.toList() }
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { hideSendAsPatch.execute(context) })
            edits.forEachIndexed { n, edit ->
                val at = edit.at
                val before = stock[n]
                val after = edit.method.controlBody()
                val now = ControlFlow.of(edit.method).normal
                val added = if (edit.hides == null) 2 else 3
                assertEquals("$name: ${edit.hook}", before.size + added, after.size)
                /** A jump to the decision lands on the hook in front of it. */
                fun lands(i: Int) = if (i > at) i + added else i
                fun sits(i: Int) = if (i >= at) i + added else i
                for (i in before.indices) {
                    assertEquals("$name: ${edit.hook} stock $i", before[i].settled(), after[sits(i)].settled())
                    assertEquals("$name: ${edit.hook} path $i", stockFlow[n][i].map(::lands).sorted(), now[sits(i)].sorted())
                }
                assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT), after.subList(at, at + 2).map { it.opcode })
                assertEquals(edit.hook, after[at].controlRef())
                assertEquals("$name: ${edit.hook} gets Telegram's answer", listOf(edit.answer), after[at].namedRegisters())
                assertEquals(listOf(edit.scratch), after[at + 1].namedRegisters())
                if (edit.hook == BELL_HOOK) {
                    // Whether you can post is kept as it was, and nothing after the hook brings the bell back.
                    val store = before.bellStore()
                    assertTrue("$name: the channel check is kept first", store < at)
                    val shows = (at until before.size).filter { before[it].opcode == Opcode.IF_EQZ && before[it].namedRegisters() == listOf(edit.answer) }
                    assertTrue("$name: the bell shows by it", shows.size >= 2)
                    val reads = ControlFlow.of(edit.method)
                    for (show in shows) {
                        assertEquals("$name: the bell's check at $show reads the hook", setOf(at + 1), reads.writesReaching(sits(show), edit.answer))
                    }
                }
                edit.hides?.let { hides ->
                    assertNotEquals("$name: the Menu button's answer is kept", edit.answer, edit.scratch)
                    assertEquals(Opcode.IF_NEZ, after[at + 2].opcode)
                    assertEquals(listOf(edit.scratch), after[at + 2].namedRegisters())
                    assertEquals("$name: a yes leaves the button out the way Telegram does", listOf(at + 3, lands(hides)).sorted(), now[at + 2].sorted())
                } ?: assertEquals("$name: the answer goes back where it was", edit.answer, edit.scratch)
            }
            assertEquals("$name: the switches show", 1L, context.flag("messageBarButtons"))
        }
    }

    @Test fun `a button settled another way costs only the message box switches`() {
        for (build in Fixtures.declaredBuilds()) {
            fun List<MessageBarEdit>.of(hook: String) = single { it.hook == hook }
            val cases: List<Pair<String, (BytecodePatchContext, List<MessageBarEdit>) -> Unit>> = listOf(
                "no gift decision" to { _, all -> all.of(GIFT_HOOK).let { it.method.replaceInstruction(it.at, "nop") } },
                "a gift settled again" to { _, all -> all.of(GIFT_HOOK).let { it.method.replaceInstruction(it.at + 5, "const/4 v${it.answer}, 0x1") } },
                "a slash left out elsewhere" to { _, all -> all.of(SLASH_HOOK).let { it.method.replaceInstruction(it.hides!! + 2, "nop") } },
                "a bell kept elsewhere" to { _, all -> all.of(BELL_HOOK).method.let { it.replaceInstruction(it.controlBody().bellStore(), "nop") } },
                "a bell settled another way" to { _, all -> all.of(BELL_HOOK).let { it.method.replaceInstruction(it.at - 1, "neg-int v${it.answer}, v${it.answer}") } },
                "missing hook" to { c, _ -> c.tgMutableClassDefBy(MESSAGE_BAR).methods.removeAll { it.origName == "slash" } },
                "missing build flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "messageBarButtons" } },
            )
            for ((case, change) in cases) {
                val context = context(build)
                change(context, context.resolveMessageBar().edits)
                val warned = PatchLogCapture.warnings { hideSendAsPatch.execute(context) }
                assertTrue("${build.name}: $case: $warned", warned.single().endsWith("The patch goes on without the message box button switches."))
                val calls = context.tgMutableClassDefBy(ENTER_VIEW).methods.flatMap { m -> m.controlBody().mapNotNull { it.controlRef() } }
                assertEquals("${build.name}: $case", emptyList<String>(), calls.filter { it in listOf(GIFT_HOOK, SLASH_HOOK, BELL_HOOK) })
                assertEquals("${build.name}: $case", 1, calls.count { it == SHOW_SEND_AS })
                assertEquals("${build.name}: $case", 1L, context.flag("hideSendAs"))
                if (case != "missing build flag") assertEquals("${build.name}: $case", 0L, context.flag("messageBarButtons"))
            }
        }
    }

    companion object {
        @AfterClass @JvmStatic fun release() = AiButtonHosts.release()
    }

    /** Where Telegram keeps whether you can post in the channel. */
    private fun List<Instruction>.bellStore() = indices.single { i ->
        this[i].opcode == Opcode.IPUT_BOOLEAN && (maxOf(0, i - 8) until i).any { this[it].controlRef() == "Lorg/telegram/tgnet/TLRPC\$Chat;->megagroup:Z" }
    }

    private fun context(build: File) =
        PatchContexts.of(ExtensionDex.classes() + AiButtonHosts.of(build))

    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as WideLiteralInstruction).wideLiteral

    /** What an instruction does, with a goto's size left out, which grows when an insert puts its target out of reach. */
    private fun Instruction.settled() =
        listOf(if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode, namedRegisters(), controlRef())
}
