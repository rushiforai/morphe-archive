// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.patches.x.video

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Media3 (R8-obfuscated in X) members shared by the video loop / screen timeout patches.
 * Everything is resolved from stable code shapes, never from obfuscated names.
 */
internal class Media3Player(
    /** ExoPlayerImpl.updatePlaybackInfo(PlaybackInfo, int, boolean, int, long, int, boolean). */
    val updatePlaybackInfo: MutableMethod,
    val playbackInfoType: String,
    /** PlaybackInfo.isPlaying(), as an invoke-virtual target. */
    val isPlaying: String,
    /** ExoPlayerImpl.release(). */
    val release: MutableMethod,
    val playbackStateField: FieldReference,
    val playWhenReadyField: FieldReference,
    val playWhenReadyChangeReasonField: FieldReference,
    /** BasePlayer.getCurrentMediaItem(), as an invoke-virtual target. */
    val getCurrentMediaItem: String,
) {
    /**
     * Index right after `this.playbackInfo = newPlaybackInfo` in updatePlaybackInfo, where the player's
     * getters already report the new state.
     */
    fun playbackInfoAssignedIndex(): Int {
        val instructions = updatePlaybackInfo.instructions
        val index =
            instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.IPUT_OBJECT &&
                    instruction.getReference<FieldReference>()?.let {
                        it.definingClass == updatePlaybackInfo.definingClass && it.type == playbackInfoType
                    } == true
            }
        if (index < 0) throw PatchException("X updatePlaybackInfo: playbackInfo assignment not found")
        return index + 1
    }

    /**
     * Low registers that are still undefined at [index]: nothing before it writes them, so the
     * original code never reads them there.
     */
    fun freeRegistersAt(index: Int, count: Int): List<Int> {
        val method = updatePlaybackInfo
        val implementation = method.implementation!!
        val firstParameter = implementation.registerCount - method.parameterTypes.sumOf {
            if (it.toString() == "J" || it.toString() == "D") 2 else 1
        } - 1
        val written = mutableSetOf<Int>()
        method.instructions.take(index).forEach { instruction ->
            when (instruction) {
                is OneRegisterInstruction -> written += instruction.registerA
                is TwoRegisterInstruction -> written += instruction.registerA
            }
        }
        val free = (0 until minOf(firstParameter, 16)).filter { it !in written }.take(count)
        if (free.size < count) throw PatchException("X updatePlaybackInfo: not enough free registers")
        return free
    }
}

private val PLAYBACK_INFO_IS_PLAYING_OPCODES =
    listOf(
        Opcode.IGET, // playbackState
        Opcode.CONST_4, // STATE_READY
        Opcode.IF_NE,
        Opcode.IGET_BOOLEAN, // playWhenReady
        Opcode.IF_EQZ,
        Opcode.IGET, // playbackSuppressionReason
        Opcode.IF_NEZ,
    )

internal fun resolveMedia3Player(): Media3Player {
    val playerClass = mutableClassDefBy(ExoPlayerSetRepeatModeFingerprint.method.definingClass)

    val updateMethod =
        playerClass.methods.filter { method ->
            val params = method.parameterTypes.map { it.toString() }
            method.returnType == "V" &&
                params.size == 7 &&
                params[0].startsWith("Landroidx/media3/exoplayer/") &&
                params.drop(1) == listOf("I", "Z", "I", "J", "I", "Z")
        }.singleOrNull() ?: throw PatchException("X ExoPlayerImpl.updatePlaybackInfo not found")
    val playbackInfoType = updateMethod.parameterTypes[0].toString()
    val playbackInfoClass = mutableClassDefBy(playbackInfoType)

    // PlaybackInfo.isPlaying(): playbackState == READY && playWhenReady && suppressionReason == NONE.
    val isPlayingMethod =
        playbackInfoClass.methods.filter { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@filter false
            method.returnType == "Z" &&
                method.parameterTypes.isEmpty() &&
                instructions.size >= PLAYBACK_INFO_IS_PLAYING_OPCODES.size &&
                instructions.take(PLAYBACK_INFO_IS_PLAYING_OPCODES.size).map { it.opcode } ==
                PLAYBACK_INFO_IS_PLAYING_OPCODES &&
                (instructions[1] as NarrowLiteralInstruction).narrowLiteral == 3
        }.singleOrNull() ?: throw PatchException("X PlaybackInfo.isPlaying not found")
    val isPlaying = isPlayingMethod.instructions.toList()
    val stateField = isPlaying[0].getReference<FieldReference>()!!
    val playWhenReadyField = isPlaying[3].getReference<FieldReference>()!!
    val suppressionField = isPlaying[5].getReference<FieldReference>()!!

    // PlaybackInfo has exactly three int fields: playbackState, playWhenReadyChangeReason and
    // playbackSuppressionReason.
    val reasonField =
        playbackInfoClass.instanceFields.filter { field ->
            field.type == "I" && field.name != stateField.name && field.name != suppressionField.name
        }.singleOrNull() ?: throw PatchException("X PlaybackInfo.playWhenReadyChangeReason not found")

    // BasePlayer.getCurrentMediaItem():
    //   timeline = getCurrentTimeline(); if (timeline.isEmpty()) return null;
    //   return timeline.getWindow(getCurrentMediaItemIndex(), window).mediaItem;
    val basePlayerClass = mutableClassDefBy(playerClass.superclass!!)
    val getCurrentMediaItem =
        basePlayerClass.methods.filter { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@filter false
            method.parameterTypes.isEmpty() &&
                method.returnType.startsWith("Landroidx/media3/common/") &&
                instructions.map { it.opcode } == listOf(
                    Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT,
                    Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT,
                    Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN_OBJECT,
                    Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT,
                    Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
                    Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT,
                ) &&
                instructions[12].getReference<FieldReference>()?.type == method.returnType
        }.singleOrNull() ?: throw PatchException("X BasePlayer.getCurrentMediaItem not found")

    // ExoPlayerImpl.release() logs "Release <hash> [AndroidXMedia3/<version>] ...".
    val release =
        playerClass.methods.filter { method ->
            method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any {
                    it.getReference<StringReference>()?.string == "Release "
                } == true
        }.singleOrNull() ?: throw PatchException("X ExoPlayerImpl.release not found")

    return Media3Player(
        updatePlaybackInfo = updateMethod,
        playbackInfoType = playbackInfoType,
        isPlaying = "$playbackInfoType->${isPlayingMethod.name}()Z",
        release = release,
        playbackStateField = stateField,
        playWhenReadyField = playWhenReadyField,
        playWhenReadyChangeReasonField = reasonField,
        getCurrentMediaItem =
            "${getCurrentMediaItem.definingClass}->${getCurrentMediaItem.name}()${getCurrentMediaItem.returnType}",
    )
}

/** First field read by ExoPlayerImpl.setRepeatMode: `if (this.repeatMode != repeatMode)`. */
internal fun MutableMethod.firstIgetField(): FieldReference =
    instructions.first { it.opcode == Opcode.IGET }.getReference<FieldReference>()!!
