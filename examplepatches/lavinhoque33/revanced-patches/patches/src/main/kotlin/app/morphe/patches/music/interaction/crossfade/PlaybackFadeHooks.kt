/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-02.
 */

package app.morphe.patches.music.interaction.crossfade

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.music.video.information.ModernVideoEndFingerprint
import app.morphe.util.Utils.printWarn
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.util.logging.Logger

private const val PLAYBACK_FADES = "Lapp/morphe/extension/music/patches/crossfade/PlaybackFades;"
private const val AUDIO_TRACK = "Landroid/media/AudioTrack;"

/** The player's idle wake-up interval; the scheduling method that holds it is the one that is hooked. */
private const val IDLE_WAKE_UP_MS = 1000L

private class FadeEdit(val live: MutableMethod, val edit: MutableMethod.() -> Unit) {
    fun install() {
        live.edit()
    }
}

private class TrackCall(val index: Int, val register: Int)

private fun Instruction.trackCallRegister(): Int = when (this) {
    is FiveRegisterInstruction -> {
        check(registerCount == 1) { "AudioTrack call has more than a receiver" }
        registerC
    }
    is RegisterRangeInstruction -> {
        check(registerCount == 1) { "AudioTrack call has more than a receiver" }
        startRegister
    }
    else -> error("AudioTrack call has an unknown encoding")
}

/** Calls of a no-argument, no-result [AUDIO_TRACK] method, with the register that holds the track. */
private fun Method.trackCalls(name: String): List<TrackCall> {
    val code = implementation?.instructions ?: return emptyList()
    return code.withIndex().mapNotNull { (index, instruction) ->
        if (instruction.opcode != Opcode.INVOKE_VIRTUAL && instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
            return@mapNotNull null
        }
        val reference = instruction.getReference<MethodReference>() ?: return@mapNotNull null
        val matches = reference.definingClass == AUDIO_TRACK && reference.name == name &&
            reference.parameterTypes.isEmpty() && reference.returnType == "V"
        if (matches) TrackCall(index, instruction.trackCallRegister()) else null
    }
}

private fun MutableMethod.routeTrackCall(original: String, hook: String) {
    trackCalls(original).forEach { call ->
        replaceInstruction(
            call.index,
            "invoke-static/range {v${call.register} .. v${call.register}}, $PLAYBACK_FADES->$hook($AUDIO_TRACK)V",
        )
    }
}

/** Assemble against a detached copy first, so a bad edit is found before anything is changed. */
private fun BytecodePatchContext.validatedEdit(original: Method, edit: MutableMethod.() -> Unit): FadeEdit {
    val live = mutableClassDefBy(original.definingClass).methods.single {
        it.name == original.name && it.parameterTypes == original.parameterTypes &&
            it.returnType == original.returnType
    }
    ImmutableMethod.of(live).toMutable().apply(edit)
    return FadeEdit(live, edit)
}

private fun BytecodePatchContext.requirePlaybackFades() {
    val fades = classDefBy(PLAYBACK_FADES)
    val signatures = listOf(
        Triple("pauseTrack", listOf(AUDIO_TRACK), "V"),
        Triple("pauseForFlush", listOf(AUDIO_TRACK), "V"),
        Triple("playTrack", listOf(AUDIO_TRACK), "V"),
        Triple("flushTrack", listOf(AUDIO_TRACK), "V"),
        Triple("releaseTrack", listOf(AUDIO_TRACK), "V"),
        Triple("onSeek", listOf("J"), "V"),
        Triple("wakeIntervalMs", listOf("J"), "J"),
    )
    signatures.forEach { (name, parameters, result) ->
        check(fades.methods.any {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.name == name && it.returnType == result &&
                it.parameterTypes.map(CharSequence::toString) == parameters
        }) { "Playback fades method missing: $name" }
    }
}

/**
 * The sink pauses its track in two places, starts it in one, and discards it in the flush. Exactly one of
 * each must exist: a changed player would otherwise fade the wrong call.
 */
private fun BytecodePatchContext.prepareSinkEdits(discovery: PcmDiscovery): List<FadeEdit> {
    val sink = mutableClassDefBy(discovery.sinkConfigure.definingClass)
    val flush = sink.methods.single {
        it.name == discovery.sinkFlush.name && it.parameterTypes == discovery.sinkFlush.parameterTypes &&
            it.returnType == discovery.sinkFlush.returnType
    }
    check(flush.trackCalls("pause").size == 1 && flush.trackCalls("play").isEmpty()) {
        "Sink flush no longer pauses its track exactly once"
    }
    val others = sink.methods.filter { it !== flush }
    val pausing = others.filter { it.trackCalls("pause").isNotEmpty() }
    val playing = others.filter { it.trackCalls("play").isNotEmpty() }
    check(pausing.size == 1 && pausing.single().trackCalls("pause").size == 1) {
        "Sink pauses its track in ${pausing.size} methods instead of one"
    }
    check(playing.size == 1 && playing.single().trackCalls("play").size == 1) {
        "Sink starts its track in ${playing.size} methods instead of one"
    }

    return listOf(
        validatedEdit(flush) { routeTrackCall("pause", "pauseForFlush") },
        validatedEdit(pausing.single()) { routeTrackCall("pause", "pauseTrack") },
        validatedEdit(playing.single()) { routeTrackCall("play", "playTrack") },
    )
}

/** The runnable that flushes and releases a discarded track off the playback thread. */
private fun BytecodePatchContext.prepareReleaseEdit(): FadeEdit {
    val releasers = mutableListOf<Method>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.trackCalls("flush").isNotEmpty() && method.trackCalls("release").isNotEmpty()) {
                releasers.add(method)
            }
        }
    }
    val releaser = releasers.singleOrNull() ?: error("Track release runnable matched ${releasers.size} methods")
    check(releaser.trackCalls("flush").size == 1 && releaser.trackCalls("release").size == 1) {
        "Track release runnable no longer flushes and releases once"
    }

    return validatedEdit(releaser) {
        routeTrackCall("flush", "flushTrack")
        routeTrackCall("release", "releaseTrack")
    }
}

private fun BytecodePatchContext.prepareSeekEdit(): FadeEdit {
    val seek = ModernVideoEndFingerprint.method
    check(seek.parameterTypes.firstOrNull() == "J" && !AccessFlags.STATIC.isSet(seek.accessFlags)) {
        "Native seek signature changed"
    }

    return validatedEdit(seek) {
        addInstruction(0, "invoke-static/range {p1 .. p2}, $PLAYBACK_FADES->onSeek(J)V")
    }
}

/**
 * The player's work loop sleeps for a second once playback is paused, so a paused track is no longer fed.
 * Its scheduling method ends by posting the next wake-up as `now + interval`; the interval goes through
 * [PLAYBACK_FADES] so the loop keeps feeding the track for as long as a pause fades out.
 */
private class WakeUpSite(val method: Method, val addIndex: Int, val intervalRegister: Int)

private fun Method.wakeUpSite(): WakeUpSite? {
    val code = implementation?.instructions?.toList() ?: return null
    val shape = AccessFlags.PRIVATE.isSet(accessFlags) && !AccessFlags.STATIC.isSet(accessFlags) &&
        returnType == "V" && parameterTypes.map(CharSequence::toString) == listOf("J")
    if (!shape || code.size > 400 || code.lastOrNull()?.opcode != Opcode.RETURN_VOID) return null

    val additions = code.withIndex().filter { it.value.opcode == Opcode.ADD_LONG_2ADDR }
    if (additions.size != 1) return null

    val add = additions.single()
    val post = code.getOrNull(add.index + 1) ?: return null
    val postReference = post.getReference<MethodReference>()
    val posts = post.opcode == Opcode.INVOKE_INTERFACE && postReference?.returnType == "V" &&
        postReference.parameterTypes.map(CharSequence::toString) == listOf("I", "J")
    val idle = code.any { (it as? WideLiteralInstruction)?.wideLiteral == IDLE_WAKE_UP_MS }
    val timeRegister = (implementation?.registerCount ?: return null) - 2
    val addition = add.value as TwoRegisterInstruction
    if (!posts || !idle || addition.registerA != timeRegister) return null

    return WakeUpSite(this, add.index, addition.registerB)
}

private fun BytecodePatchContext.prepareWakeUpEdit(): FadeEdit {
    val sites = mutableListOf<WakeUpSite>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method -> method.wakeUpSite()?.let(sites::add) }
    }
    val site = sites.singleOrNull() ?: error("Player work loop scheduling matched ${sites.size} methods")
    val register = site.intervalRegister

    return validatedEdit(site.method) {
        addInstructions(
            site.addIndex,
            """
                invoke-static/range {v$register .. v${register + 1}}, $PLAYBACK_FADES->wakeIntervalMs(J)J
                move-result-wide v$register
            """,
        )
    }
}

/**
 * Hooks the sink's track pause, start, flush and release, the native seek and the player's work loop, for
 * the pause, resume and seek fades. Independent of the track crossfade: a failure here warns and leaves
 * crossfade untouched. Returns whether the fades are installed, which decides if their settings are shown.
 */
internal fun BytecodePatchContext.installPlaybackFades(discovery: PcmDiscovery): Boolean {
    val edits = runCatching {
        requirePlaybackFades()
        prepareSinkEdits(discovery) + prepareReleaseEdit() + prepareSeekEdit() + prepareWakeUpEdit()
    }.getOrElse {
        printWarn("Pause, resume and seek fades unavailable; track crossfade is unaffected: ${it.message}")
        return false
    }

    edits.forEach { it.install() }
    Logger.getLogger("Playback fades").info(
        "Hooked ${discovery.sinkConfigure.definingClass} pause/play/flush, the track release runnable, " +
            "the seek and the player work loop.",
    )
    return true
}
