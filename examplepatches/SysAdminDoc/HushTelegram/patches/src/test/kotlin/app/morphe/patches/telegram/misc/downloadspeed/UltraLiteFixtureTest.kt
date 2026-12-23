/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.downloadspeed

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.autoforward.ON_NEW_MESSAGES
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.stateDigest
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.numberOfParameterRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private const val UTILITIES = "Lorg/telegram/messenger/Utilities;"

/** What Ultra lite mode edits on [build], and every class the runtime calls or reads there. */
internal fun ultraLiteHosts(build: File): List<ClassDef> = UltraLiteFixtureTest.HOSTS.hostsOf(build.path) {
    val hosts = FixtureDex.classes(build, LITE_NEEDS.keys + LITE_READS.keys + LITE_TYPES + NOTIFICATIONS_CONTROLLER + UTILITIES)
    val open = hosts.getValue(MESSAGES_CONTROLLER).fields.single { it.origName == "needShortPollChannels" }.type
    (hosts.values + FixtureDex.classes(build, setOf(open)).values).distinctBy { it.type }
}

/** Ultra lite mode (#138) on the pinned builds: the four places in Telegram that ask it. */
class UltraLiteFixtureTest {
    @Test fun `each place asks first and goes on as Telegram wrote it`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = contextFor(build)
            val before = snapshot(context, build)
            val plan = context.resolveUltraLite()
            assertNull("${build.name}: ${plan.missing}", plan.missing)
            assertEquals("${build.name}: resolving edits nothing", before, snapshot(context, build))
            assertEquals("${build.name}: every place", LiteGate.entries.toSet(), plan.gates.keys)
            assertEquals("${build.name}: each its own", LiteGate.entries.size, plan.gates.values.distinct().size)
            val stock = plan.gates.mapValues { ImmutableMethod.of(it.value) }
            plan.apply()

            for ((gate, method) in plan.gates) {
                val where = "${build.name}, ${gate.label}"
                val body = method.controlBody()
                val self = method.implementation!!.registerCount - method.numberOfParameterRegisters
                val added = when (gate) {
                    LiteGate.PICTURE -> asks(where, method, SKIP_PICTURE, (self + 1..self + 5).toList())
                    LiteGate.DIFFERENCE -> asks(where, method, HOLD_DIFFERENCE, (self..self + 5).toList())
                    LiteGate.NEW_MESSAGES -> swaps(where, body, listOf(self + 1))
                    LiteGate.UNREAD -> swaps(where, body, listOf(self + 1, self + 3))
                }
                assertEquals("$where: the rest is Telegram's", stock.getValue(gate).controlBody().operations(), body.drop(added).operations())
            }
            assertEquals("${build.name}: a picture's place", "createLoadOperationForImageReceiver", plan.gates.getValue(LiteGate.PICTURE).origName)
            assertEquals("${build.name}: a channel's update", "getChannelDifference", plan.gates.getValue(LiteGate.DIFFERENCE).origName)
        }
    }

    /** A held notification is still a new message to forward, whichever of the two patches went first. */
    @Test fun `auto forwarding reads every new message before the mode holds any back`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = contextFor(build)
            val process = context.resolveUltraLite().gates.getValue(LiteGate.NEW_MESSAGES)
            val self = process.implementation!!.registerCount - process.numberOfParameterRegisters
            process.addInstructions(0, """
                move-object/from16 v0, v${self + 1}
                move/from16 v1, v${self + 3}
                invoke-static {v0, v1}, $ON_NEW_MESSAGES
            """)
            val plan = context.resolveUltraLite()
            assertNull("${build.name}: ${plan.missing}", plan.missing)
            plan.apply()
            assertEquals("${build.name}: every message, then the ones that may notify", listOf(ON_NEW_MESSAGES, NOTICES),
                process.controlBody().subList(2, 4).map { it.origRef() })
        }
    }

    /** A yes returns with nothing done, and a no runs the stock method from its first instruction. */
    private fun asks(where: String, method: MutableMethod, hook: String, handed: List<Int>): Int {
        val body = method.controlBody()
        assertEquals("$where: the mode is asked first", hook, body[0].origRef())
        assertEquals("$where: with what it asks about", handed, body[0].namedRegisters())
        assertEquals("$where: a yes stops there", listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), body.subList(1, 4).map { it.opcode })
        assertEquals("$where: a no goes on", setOf(3, 4), ControlFlow.of(method).normal[2].toSet())
        return 4
    }

    /** Each list is handed over and what comes back takes its place. */
    private fun swaps(where: String, body: List<Instruction>, lists: List<Int>): Int {
        for ((at, list) in lists.withIndex()) {
            assertEquals("$where: list ${at + 1} is handed over", NOTICES, body[at * 2].origRef())
            assertEquals("$where: list ${at + 1}", listOf(list), body[at * 2].namedRegisters())
            assertEquals("$where: list ${at + 1} comes back", Opcode.MOVE_RESULT_OBJECT, body[at * 2 + 1].opcode)
            assertEquals("$where: in its own place", listOf(list), body[at * 2 + 1].namedRegisters())
        }
        return lists.size * 2
    }

    /** What the runtime tells apart by the end of a type's name, where a renamed one would only show as a picture that waits or a call that doesn't ring. */
    @Test fun `the types the runtime knows by name keep them`() {
        val named = listOf("TL_photoStrippedSize", "TL_photoPathSize", "TL_messageActionConferenceCall").map { "Lorg/telegram/tgnet/TLRPC\$$it;" }.toSet()
        for (build in Fixtures.declaredBuilds()) {
            assertEquals(build.name, named, FixtureDex.classes(build, named).values.map { it.type }.toSet())
        }
    }

    @Test fun `a build that lost any part goes without the whole mode and says why`() {
        for (build in Fixtures.declaredBuilds()) for (gone in listOf(IMAGE_LOADER, NOTIFICATIONS_CONTROLLER, MESSAGES_CONTROLLER, UTILITIES, LITE_TYPES.first())) {
            val where = "${build.name} without $gone"
            val context = contextFor(build, gone)
            val before = snapshot(context, build, gone)
            val plan = context.resolveUltraLite()
            assertTrue("$where: ${plan.missing}", plan.missing.orEmpty().isNotEmpty())
            assertTrue("$where: ${plan.gates.keys}", plan.gates.isEmpty())
            plan.apply()
            assertEquals("$where: nothing is edited", before, snapshot(context, build, gone))
        }
    }

    private fun contextFor(build: File, without: String? = null): BytecodePatchContext =
        PatchContexts.of((ExtensionDex.classes() + ultraLiteHosts(build).filter { it.origType != without }).distinctBy { it.type })

    private fun snapshot(context: BytecodePatchContext, build: File, without: String? = null): Map<String, List<String>> =
        ultraLiteHosts(build).filter { it.origType != without }.map { it.type }
            .associateWith { type -> context.tgMutableClassDefBy(type).methods.map { stateDigest(it.controlBody().operations()) } }

    /** What each instruction does, nops left out and every goto read alike, since an insert can widen one. */
    private fun List<Instruction>.operations(): List<Any?> = filter { it.opcode != Opcode.NOP }.map {
        val opcode = if (it.opcode == Opcode.GOTO_16 || it.opcode == Opcode.GOTO_32) Opcode.GOTO else it.opcode
        listOf(opcode, it.origRef())
    }

    companion object {
        internal val HOSTS = KeptClasses<String, ClassDef>()

        @AfterClass @JvmStatic fun letGo() = HOSTS.kept.clear()
    }
}
