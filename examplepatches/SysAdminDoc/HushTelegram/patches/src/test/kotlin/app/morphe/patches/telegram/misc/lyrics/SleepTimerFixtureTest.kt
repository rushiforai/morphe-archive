/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.lyrics

import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.voice.MEDIA_CONTROLLER
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The end of a song or voice message, where the sleep timer can hold the player, and what it calls. */
class SleepTimerFixtureTest {
    private fun Instruction.shape() = listOf(opcode, namedRegisters(), origRef())
    private fun Method.code() = controlBody().filter { it.opcode != Opcode.NOP }
    private fun Instruction.lands() = (this as BuilderOffsetInstruction).target.location.index

    private fun status(context: BytecodePatchContext, name: String) =
        context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody()

    @Test fun `the end of a track asks the timer first and a yes skips the next track and the close`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(lyricsHosts(build))
            val site = context.resolveSleepTimer()
            assertEquals(name, "onStateChanged", site.method.origName)
            assertTrue("$name: in the player's own listener", site.method.definingClass != MEDIA_CONTROLLER)
            val stock = ImmutableMethod.of(site.method).code()
            val done = site.method.controlBody()[site.restore + 2].lands()
            assertEquals("$name: where the stock yes goes", done, site.done)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { lyricsPatch.execute(context) })

            val body = site.method.controlBody()
            val at = site.restore
            assertEquals(SLEEP_TRACK_ENDED, body[at].controlRef())
            assertEquals(Opcode.INVOKE_STATIC, body[at].opcode)
            assertEquals(Opcode.MOVE_RESULT, body[at + 1].opcode)
            assertEquals(Opcode.IF_NEZ, body[at + 2].opcode)
            assertEquals("$name: borrows the register the stock answer lands in", stock[at + 1].namedRegisters(), body[at + 1].namedRegisters())
            assertEquals(body[at + 1].namedRegisters(), body[at + 2].namedRegisters())
            assertEquals("$name: a yes goes where Telegram's own does", done + 3, body[at + 2].lands())
            assertEquals("$name: and Telegram's still does", done + 3, body[at + 5].lands())
            assertEquals("$name: then the stock question", RESTORE_MUSIC, body[at + 3].controlRef())

            val after = site.method.code()
            assertEquals("$name: three instructions added", stock.size + 3, after.size)
            for (i in stock.indices) {
                assertEquals("$name: stock $i", stock[i].shape(), after[if (i < at) i else i + 3].shape())
            }
            assertEquals("$name: on", 1L, (status(context, "sleepTimer").first() as WideLiteralInstruction).wideLiteral)

            val stub = { n: String -> context.tgMutableClassDefBy(SLEEP_TIMER).methods.single { it.origName == n }.controlBody().mapNotNull { it.controlRef() } }
            for ((hook, call) in listOf("paused" to "isMessagePaused(", "pause" to "pauseMessage(", "seekStart" to "seekToProgress(")) {
                val calls = stub(hook)
                assertTrue("$name: $hook asks the player", calls.first().endsWith("getInstance()$MEDIA_CONTROLLER"))
                assertTrue("$name: $hook calls $call", calls.any { it.startsWith("$MEDIA_CONTROLLER->$call") })
            }
            // Nothing the timer calls can close the player or move it on.
            val forbidden = listOf("cleanupPlayer(", "playNextMessage", "playMessage(", "setPlaylist(")
            for (hook in listOf("paused", "pause", "seekStart")) {
                assertTrue("$name: $hook only pauses", stub(hook).none { ref -> forbidden.any { "->$it" in ref } })
            }
        }
    }

    @Test fun `a build whose track end changed keeps Lyrics and says the timer is missing`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val all = lyricsHosts(build)
            val listener = PatchContexts.of(all).resolveSleepTimer().method.definingClass
            val context = PatchContexts.of(all.filter { it.type != listener })
            assertTrue("$name: resolving refuses", runCatching { context.resolveSleepTimer() }.exceptionOrNull() is PatchException)
            val before = status(context, "sleepTimer").map { it.opcode }
            val warnings = PatchLogCapture.warnings { lyricsPatch.execute(context) }
            assertEquals("$name: one warning", 1, warnings.size)
            assertTrue("$name: names the timer", warnings.single().contains("without the sleep timer"))
            assertEquals("$name: Lyrics is on", 1L, (status(context, "lyrics").first() as WideLiteralInstruction).wideLiteral)
            assertEquals("$name: the timer stays off", before, status(context, "sleepTimer").map { it.opcode })
        }
    }
}
