/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.lyrics

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.voice.MEDIA_CONTROLLER
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val SLEEP_TIMER = "$EXTENSION_PACKAGE/misc/SleepTimer;"
internal const val SLEEP_TRACK_ENDED = "$SLEEP_TIMER->trackEnded()Z"
internal const val RESTORE_MUSIC = "$MEDIA_CONTROLLER->restoreMusicPlaylistState()Z"
private const val PLAY_NEXT = "$MEDIA_CONTROLLER->playNextMessageWithoutOrder(Z)V"
private const val TIMED_MESSAGE = "Lorg/telegram/messenger/MessageObject;"
private const val PAUSE = "$MEDIA_CONTROLLER->pauseMessage(${TIMED_MESSAGE}Z)Z"
private const val PAUSED = "$MEDIA_CONTROLLER->isMessagePaused()Z"
/** 13.2 makes it void; the names table maps it there. */
private const val SEEK = "$MEDIA_CONTROLLER->seekToProgress(${TIMED_MESSAGE}F)Z"

/**
 * Where a track that played to its end asks whether music was waiting under a voice message, the
 * register that answer lands in, and where a yes goes: past the next track and the closing player.
 */
internal class SleepTimerSite(val method: MutableMethod, val restore: Int, val register: Int, val done: Int) {
    fun rehearse() = apply(MutableMethod(ImmutableMethod.of(method)))

    /** The register holds nothing the code after this still reads: the stock answer goes there next. */
    fun apply(target: MutableMethod = method) = target.addInstructionsWithLabels(restore, """
        invoke-static {}, $SLEEP_TRACK_ENDED
        move-result v$register
        if-nez v$register, :hush_held
    """.trimIndent(), ExternalLabel("hush_held", target.getInstruction(done)))
}

/**
 * The audio player's listener handles the end of a song or voice message: it brings back music a
 * voice message interrupted, or plays the next message, or closes the player.
 */
internal fun BytecodePatchContext.resolveSleepTimer(): SleepTimerSite {
    requireStatusMethod("sleepTimer")
    controlHook(SLEEP_TIMER, "trackEnded", emptyList(), "Z")
    controlHook(SLEEP_TIMER, "paused", emptyList(), "Z")
    controlHook(SLEEP_TIMER, "pause", listOf("Ljava/lang/Object;", "Z"), "V")
    controlHook(SLEEP_TIMER, "seekStart", listOf("Ljava/lang/Object;"), "V")
    controlMembers(MEDIA_CONTROLLER, "pauseMessage(${TIMED_MESSAGE}Z)Z", "isMessagePaused()Z")
    controlShape(tgClassDefByOrNull(MEDIA_CONTROLLER)!!.methods.count {
        it.origName == "seekToProgress" && it.origParameterTypes == listOf(TIMED_MESSAGE, "F") &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
    } == 1, "the player no longer seeks a message in one place")

    val found = mutableListOf<Triple<String, String, Int>>()
    forEachClassMentioning(Mention.reference(RESTORE_MUSIC) and Mention.reference(PLAY_NEXT)) { cls ->
        // The player itself asks too, as it closes and when a round video ends.
        if (cls.origType == MEDIA_CONTROLLER) return@forEachClassMentioning
        cls.methods.forEach { m ->
            val body = m.controlBody()
            if (body.none { it.controlRef() == PLAY_NEXT }) return@forEach
            body.indices.filter { body[it].controlRef() == RESTORE_MUSIC }.forEach { found += Triple(cls.type, "${m.origName}${m.origDescriptor}", it) }
        }
    }
    val (type, signature, restore) = found.controlSingle("the end of a song or voice message")
    val method = tgMutableClassDefBy(type).methods.single { "${it.origName}${it.origDescriptor}" == signature }
    val flow = ControlFlow.of(method)
    val body = flow.instructions
    val answer = body.getOrNull(restore + 1)
    val branch = body.getOrNull(restore + 2)
    controlShape(answer?.opcode == Opcode.MOVE_RESULT && branch?.opcode == Opcode.IF_NEZ &&
        answer.namedRegisters() == branch.namedRegisters(), "the end of a song no longer asks whether music was waiting")
    controlShape(flow.normal.withIndex().none { (from, to) -> restore in to && from != restore - 1 } && flow.exceptional.none { restore in it },
        "something jumps into the end of a song")
    val register = answer!!.namedRegisters().single()
    controlShape(register !in body[restore].namedRegisters(), "the end of a song has no register the hook can borrow")
    val done = flow.normal[restore + 2].filter { it != restore + 3 }.controlSingle("what follows once music is back")
    controlShape(done > restore && body.withIndex().any { (at, code) -> at in restore + 3 until done && code.controlRef() == PLAY_NEXT },
        "the end of a song no longer plays the next one")
    return SleepTimerSite(method, restore, register, done)
}

internal fun BytecodePatchContext.writeSleepTimerStubs() {
    val instance = "invoke-static {}, $MEDIA_CONTROLLER->getInstance()$MEDIA_CONTROLLER\nmove-result-object v0"
    writeStub(SLEEP_TIMER, "paused", 1, """
        $instance
        invoke-virtual {v0}, $PAUSED
        move-result v0
        return v0
    """)
    writeStub(SLEEP_TIMER, "pause", 3, """
        $instance
        check-cast p0, $TIMED_MESSAGE
        invoke-virtual {v0, p0, p1}, $PAUSE
        return-void
    """)
    writeStub(SLEEP_TIMER, "seekStart", 3, """
        $instance
        check-cast p0, $TIMED_MESSAGE
        const/4 v1, 0x0
        invoke-virtual {v0, p0, v1}, $SEEK
        return-void
    """)
}
