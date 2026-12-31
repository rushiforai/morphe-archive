/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.voice

import app.morphe.ExtensionDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Keep my music playing in Play voice messages one at a time, on the pinned builds. */
class ProfileMusicFixtureTest {
    @Test fun `the profile's music tap asks first and a yes skips the stop and the play and opens the player`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + lockedVoiceHosts(build))
            val tap = context.resolveProfileMusicTap()
            assertNull("$name: ${tap.missing}", tap.missing)
            val method = tap.method!!
            val stock = ImmutableMethod.of(method)
            val before = stock.controlBody()
            val stop = before.indexOfFirst { it.controlRef() == PM_CLEANUP }
            val play = before.indexOfFirst { it.controlRef() == PLAY_MESSAGE_PLAIN }
            assertEquals("$name: the hook goes where the player it stops is fetched", stop - 2, tap.at)
            assertEquals("$name: a yes goes where the player opens, right after the play", play + 1, tap.opens)
            assertTrue("$name: the player opens there", before[tap.opens].opcode == Opcode.NEW_INSTANCE)
            val stockFlow = ControlFlow.of(stock)
            val landing = (0 until tap.at).filter { tap.at in stockFlow.normal[it] }
            assertTrue("$name: Telegram jumps to the stop when the profile's track isn't the one playing", landing.isNotEmpty())
            tap.rehearse()
            assertEquals("$name: the rehearsal leaves the tap alone", before.map(::operands), method.controlBody().map(::operands))

            assertEquals(emptyList<String>(), PatchLogCapture.warnings { voiceOneAtATimePatch.execute(context) })
            val after = method.controlBody()
            assertEquals("$name: seven instructions in front of the stop", before.size + 7, after.size)
            val player = tap.player
            val message = tap.message
            assertEquals("$name: the hook", listOf(
                listOf(Opcode.INVOKE_STATIC, emptyList<Int>(), PM_PLAYER, null),
                listOf(Opcode.MOVE_RESULT_OBJECT, listOf(player), null, null),
                listOf(Opcode.IGET_OBJECT, listOf(message, player), PLAYING_MESSAGE, null),
                listOf(Opcode.IGET_BOOLEAN, listOf(player, player), PLAYER_PAUSED, null),
                listOf(Opcode.INVOKE_STATIC, listOf(message, player), PROFILE_MUSIC_KEEP, null),
                listOf(Opcode.MOVE_RESULT, listOf(player), null, null),
                listOf(Opcode.IF_NEZ, listOf(player), null, null),
            ), after.subList(tap.at, tap.at + 7).map(::operands))
            assertEquals("$name: Telegram's code in front stays", before.take(tap.at).map(::operands), after.take(tap.at).map(::operands))
            assertEquals("$name: Telegram's code from the stop on stays", before.drop(tap.at).map(::operands), after.drop(tap.at + 7).map(::operands))
            val flow = ControlFlow.of(method)
            assertEquals("$name: Telegram's jumps to the stop land on the hook", landing, (0 until tap.at).filter { tap.at in flow.normal[it] })
            assertEquals("$name: a no goes on to the stop, a yes to the player", setOf(tap.at + 7, tap.opens + 7), flow.normal[tap.at + 6].toSet())

            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "profileMusic" }.controlBody()
            assertEquals("$name: profileMusic", 1L, (status.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a tap that no longer stops the player keeps the rest of the patch and says why`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + lockedVoiceHosts(build))
            val method = context.resolveProfileMusicTap().method!!
            val stop = method.controlBody().indexOfFirst { it.controlRef() == PM_CLEANUP }
            method.replaceInstruction(stop, "nop")
            val before = method.controlBody().map(::operands)
            assertEquals(name, listOf("Play voice messages one at a time: the profile no longer has one music tap (0). " +
                "The patch goes on without Keep my music playing."), PatchLogCapture.warnings { voiceOneAtATimePatch.execute(context) })
            assertEquals("$name: the tap stays as it was", before, method.controlBody().map(::operands))
            for ((flag, value) in listOf("voiceOneAtATime" to 1L, "profileMusic" to 0L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    private fun operands(instruction: Instruction): List<Any?> = listOf(instruction.opcode, instruction.namedRegisters(),
        instruction.controlRef(), (instruction as? NarrowLiteralInstruction)?.narrowLiteral)
}
