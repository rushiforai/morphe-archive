/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.volume

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.stateDigest
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Pause videos when you leave Telegram, which only calls the player: nothing of Telegram's changes. */
class BackgroundVideoFixtureTest {
    @Test fun `a video is paused through the player's own members and the player stays Telegram's`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + KeepVideosMutedFixtureTest().hosts(build))
            val plan = context.resolveBackgroundVideo()
            assertEquals(name, null, plan.missing)
            val site = plan.site!!
            val player = context.playerState(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { keepVideosMutedPatch.execute(context) })
            assertEquals("$name: the player", player, context.playerState(build))
            assertEquals("$name: backgroundVideo", 1L, context.flag("backgroundVideo"))

            val stubs = context.tgMutableClassDefBy(BACKGROUND_VIDEO)
            fun stub(called: String) = stubs.methods.single { it.origName == called }
            fun refs(called: String) = stub(called).controlBody().mapNotNull { it.controlRef() }
            val now = "$SOUND_PLAYER->getInstance()$SOUND_PLAYER"
            val message = "Lorg/telegram/messenger/MessageObject;"
            assertEquals("$name: playing", listOf(now, "$SOUND_PLAYER->playingMessageObject:$message"), refs("playing"))
            assertEquals("$name: video", listOf("$message->isRoundVideo()Z", "$message->isVideo()Z"), refs("video").filter { "->" in it })
            assertEquals("$name: casting", listOf(site.caster, site.casting), refs("casting"))
            if (name.contains("-74219")) {
                fun built(called: String) = stub(called).controlBody().mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
                assertEquals("$name: the caster", listOf("Lve2;->H()Lve2;", "Lve2;->J()Z"), built("casting"))
                assertEquals("$name: the note to carry on after a call", "$SOUND_PLAYER->Z:Z", built("forgetFocus").last())
            }
            assertEquals("$name: forgetFocus", listOf(now, site.resume), refs("forgetFocus"))
            assertEquals("$name: paused", listOf(now, "$SOUND_PLAYER->isMessagePaused()Z"), refs("paused"))
            assertEquals("$name: pause", listOf(now, "$SOUND_PLAYER->pauseMessage(${message}Z)Z"), refs("pause").filter { "->" in it })

            // The note is cleared, never set, and the pause is the plain one, without the fade some calls ask for.
            for (called in listOf("forgetFocus", "pause")) {
                val body = stub(called).controlBody()
                assertEquals("$name: $called passes no", listOf(0), body.filter { it.opcode == Opcode.CONST_4 }
                    .map { (it as NarrowLiteralInstruction).narrowLiteral })
            }
            val pause = stub("pause")
            val own = pause.implementation!!.registerCount - 1
            assertEquals("$name: the player, then the message, then no", listOf(0, own, 1),
                pause.controlBody().single { it.call()?.returnType == "Z" }.namedRegisters())
        }
    }

    @Test fun `a player that keeps no note for after a call leaves the rest of the patch`() {
        val build = Fixtures.declaredBuilds().first()
        val context = PatchContexts.of(ExtensionDex.classes() + KeepVideosMutedFixtureTest().hosts(build))
        val site = context.resolveBackgroundVideo().site!!
        val change = context.tgMutableClassDefBy(playerFocusType(build)).methods.single { it.origName == "run" }
        for (at in change.controlBody().indices.filter { change.controlBody()[it].let { i -> i.opcode == Opcode.IPUT_BOOLEAN && i.controlField().toString() == site.resume } }) {
            change.replaceInstruction(at, "nop")
        }
        fun stubs() = context.tgMutableClassDefBy(BACKGROUND_VIDEO).methods.map { m ->
            m.name to stateDigest(m.controlBody().map { listOf(it.opcode, it.namedRegisters(), it.controlRef()) }) }
        val before = stubs()
        val warnings = PatchLogCapture.warnings { keepVideosMutedPatch.execute(context) }
        assertTrue(warnings.toString(), warnings.single().let { "note to carry on after a call" in it && "goes on without pausing videos when you leave Telegram" in it })
        assertEquals(mapOf("keepVideosMuted" to 1L, "videoSeek" to 1L, "videoFiles" to 1L, "externalPlayer" to 1L, "backgroundVideo" to 0L),
            listOf("keepVideosMuted", "videoSeek", "videoFiles", "externalPlayer", "backgroundVideo").associateWith { context.flag(it) })
        assertEquals("the runtime's own answers stay", before, stubs())
    }

    private fun BytecodePatchContext.playerState(build: File) = backgroundVideoHosts(build).associate { host ->
        host.type to tgMutableClassDefBy(host.type).methods.map { m ->
            listOf(m.name, m.parameterTypes.map(CharSequence::toString), m.accessFlags, stateDigest(m.controlBody().map { listOf(it.opcode, it.namedRegisters(), it.controlRef()) }))
        }
    }

    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as WideLiteralInstruction).wideLiteral
}

private fun soundPlayer(build: File) = FixtureDex.classes(build, setOf(SOUND_PLAYER)).values.single()

/** What the player's sound focus listener posts, which holds its note to carry on after a call. */
private fun playerFocusType(build: File): String = FixtureDex.namedBy(build) {
    soundPlayer(build).methods.single { it.origName == "onAudioFocusChange" }.controlBody()
        .filter { it.opcode == Opcode.NEW_INSTANCE }.map { ((it as ReferenceInstruction).reference as TypeReference).type }.distinct().single()
}

/** The player for sound, what its sound focus listener posts, and the casters its pause asks. */
internal fun backgroundVideoHosts(build: File): List<ClassDef> = FixtureDex.namedBy(build) {
    val player = soundPlayer(build)
    val casters = player.methods.filter { it.origName == "pauseMessage" }.flatMap { it.controlBody() }.filter { it.opcode == Opcode.INVOKE_STATIC }
        .mapNotNull { it.call() }.filter { it.returnType == it.definingClass && it.parameterTypes.isEmpty() }.map { it.definingClass }
    (listOf(player) + FixtureDex.classes(build, casters.toSet() + playerFocusType(build)).values).distinctBy { it.type }.map(ImmutableClassDef::of)
}
