/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.sendconfirm

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.namedRegisters
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origRef
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** R8's helper that joins a chat's flag from its two parts and reads it, which the sender's class doesn't hold. */
internal fun isJoinedRead(m: Method) = AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Z" &&
    m.origParameterTypes == JOINED_READ && m.controlBody().any { it.controlRef() == FLAG_READ }

/** Send without sound: which reads of a chat's silent flag the extension answers on every build, and what a changed build loses. */
class SilentSendFixtureTest {
    private val enterView = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
    private val message = SILENT_STORES[0]
    private val forward = SILENT_STORES[1]
    private val game = SILENT_STORES[2]

    private fun context(build: File, change: (FixtureDex.FixtureClassDef) -> ImmutableClassDef = { it }): BytecodePatchContext {
        val classes = FixtureDex.classes(build, setOf(SEND_HELPER, enterView)).values + FixtureDex.classesWhere(build, { true }, ::isJoinedRead)
        return PatchContexts.of(ExtensionDex.classes() + classes.distinctBy { it.type }.map { change(it as FixtureDex.FixtureClassDef) })
    }

    private fun signature(m: Method) = "${m.definingClass}->${m.name}(${m.parameterTypes.joinToString("")})${m.returnType}"

    private fun shapes(body: List<Instruction>) = body.map { listOf(it.opcode, it.namedRegisters(), it.origRef()) }

    @Test fun `every read a send stores is answered by the extension and nothing else changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val site = context(build).resolveSilentSend()
            assertNull("$name: ${site.missing}", site.missing)
            assertEquals("$name: one message, one forward and a game's three",
                mapOf(message to 1, forward to 1, game to 3), site.reads.filter { it.hook != SILENT_BELL }.groupingBy { it.store }.eachCount())
            val bell = site.reads.single { it.hook == SILENT_BELL }
            assertTrue("$name: the bell's own field, ${bell.store}", bell.store.startsWith("$enterView->") && bell.store.endsWith(":Z"))
            assertEquals("$name: R8 gave only the forward's read a helper", listOf(forward), site.reads.filter { it.hook == SILENT_JOINED }.map { it.store })

            val before = site.reads.map { it.method }.distinct().associateWith { ImmutableMethod.of(it).controlBody() }
            val places = site.reads.associateWith { read -> before.getValue(read.method).let { read.method.controlBody().indexOfFirst { i -> i === read.call } } }
            site.rehearse()
            for ((method, body) in before) assertEquals("$name ${method.name}: a rehearsal leaves it alone", shapes(body), shapes(method.controlBody()))
            site.apply()
            for ((method, body) in before) {
                val key = "$name ${method.definingClass}->${method.name}"
                val hooked = places.filterKeys { it.method === method }.entries.associate { (read, at) -> at to read.hook }
                val after = method.controlBody()
                assertEquals("$key: no instruction more or less", body.size, after.size)
                for ((at, hook) in hooked) {
                    assertEquals("$key @$at", hook, after[at].controlRef())
                    assertTrue("$key @$at", after[at].opcode == Opcode.INVOKE_STATIC || after[at].opcode == Opcode.INVOKE_STATIC_RANGE)
                    assertEquals("$key @$at: what Telegram handed its own read", body[at].namedRegisters(), after[at].namedRegisters())
                    // Same size, so no branch or try block around it moves.
                    assertEquals("$key @$at", body[at].codeUnits, after[at].codeUnits)
                }
                assertEquals("$key: Telegram's code as it was", shapes(body).filterIndexed { i, _ -> i !in hooked },
                    shapes(after).filterIndexed { i, _ -> i !in hooked })
            }
        }
    }

    /** A build that lost one of its reads keeps Telegram's way of sending everywhere, never half of it. */
    @Test fun `a build without one of the reads leaves the whole switch out`() {
        val build = Fixtures.declaredBuilds().first()
        val gone = mapOf(
            message to "nothing stores a chat's silent flag in Message any more",
            forward to "nothing stores a chat's silent flag in TL_messages_forwardMessages any more",
            game to "nothing stores a chat's silent flag in TL_messages_sendMedia any more",
            enterView to "the chat bar's bell is missing or ambiguous (0)",
        )
        val stock = context(build).resolveSilentSend().reads
        for ((lost, why) in gone) {
            val readers = stock.filter { it.store == lost || (lost == enterView && it.hook == SILENT_BELL) }.map { signature(it.method) }.toSet()
            assertTrue("$lost: found", readers.isNotEmpty())
            val context = context(build) { host ->
                // Still a class of this build, or its names would be read as Telegram's own.
                FixtureDex.FixtureClassDef(host.versionCode, ImmutableClassDef(host.type, host.accessFlags, host.superclass, host.interfaces,
                    host.sourceFile, host.annotations, host.fields, host.methods.filter { signature(it) !in readers }))
            }
            val site = context.resolveSilentSend()
            assertEquals(why, site.missing)
            assertTrue(why, site.reads.isEmpty())
        }
    }
}
