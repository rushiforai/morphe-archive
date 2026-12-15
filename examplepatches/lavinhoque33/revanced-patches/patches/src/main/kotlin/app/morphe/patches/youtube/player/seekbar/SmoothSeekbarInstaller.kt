/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5532
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.player.seekbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.youtube.utils.extension.Constants.PLAYER_PATH
import app.morphe.patches.youtube.utils.playservice.is_21_04_or_greater
import app.morphe.patches.youtube.utils.seekbar.hookShortsSeekCommit
import app.morphe.patches.youtube.utils.seekbar.shortsSeekbarHooked
import app.morphe.patches.youtube.utils.videoEndFingerprint
import app.morphe.patches.youtube.video.information.PlayerInitFingerprint
import app.morphe.patches.youtube.video.information.SeekFingerprint
import app.morphe.patches.youtube.video.information.onCreateHookWithPlayer
import app.morphe.util.Utils.printWarn
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.containsStringInstruction
import app.morphe.util.updatePatchStatus
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val EXTENSION = "$PLAYER_PATH/SmoothSeekbarPatch;"
private const val PROGRESS_BAR_INTERFACE = "$PLAYER_PATH/SmoothSeekbarPatch\$ProgressBar;"
private const val PLAYBACK_CLOCK_INTERFACE = "$PLAYER_PATH/SmoothSeekbarPatch\$PlaybackClock;"

private const val RECT = "Landroid/graphics/Rect;"
private const val VIEW = "Landroid/view/View;"
private const val ENUM = "Ljava/lang/Enum;"

/**
 * The seekbar and the player controller are obfuscated differently in every app version. Each one of these was
 * traced to the shapes the fingerprints below look for, so the setting is offered on these versions only.
 */
private val SMOOTH_SEEKBAR_VERSIONS = setOf("20.05.46", "21.13.164", "21.39.525", "21.45.90", "21.49.128")

/**
 * The seek sources the extension starts a transition for. Their constant names are kept in the seek source enum.
 */
private val SEEK_SOURCE_NAMES = listOf(
    "SEEK_SOURCE_DOUBLE_TAP_TO_SEEK",
    "SEEK_SOURCE_DOUBLE_TAP_TO_SKIP_CHAPTER",
    "SEEK_SOURCE_MACRO_MARKER_LIST_ITEM",
)

internal fun isSmoothSeekbarVersionSupported(versionName: String?) =
    versionName != null && versionName in SMOOTH_SEEKBAR_VERSIONS

/**
 * Where a progress update of the seekbar copies the played part for drawing. The first instruction match reads
 * the drawing state of the seekbar, the last one sets the copy of the played part.
 * Older versions read the played part between the two stores of the drawing state, so the copy may follow
 * its stores after one instruction.
 */
private object SmoothSeekbarCopyPlayedRectFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this"),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            type = RECT,
            location = MatchAfterWithin(1),
        ),
        newInstance(RECT, location = MatchAfterWithin(1)),
        methodCall(
            smali = "Landroid/graphics/Rect;-><init>(Landroid/graphics/Rect;)V",
            location = MatchAfterImmediately(),
        ),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            type = RECT,
            location = MatchAfterImmediately(),
        ),
    ),
)

/**
 * The drawing of the seekbar: where it starts after the checks that skip it, and the x of the thumb,
 * kept between the ends of the seekbar. The second instruction match reads the x of the thumb.
 */
private object SmoothSeekbarOnDrawThumbXFingerprint : Fingerprint(
    name = "onDraw",
    filters = listOf(
        methodCall(smali = "Landroid/graphics/Canvas;->save()I"),
        fieldAccess(opcode = Opcode.IGET, definingClass = "this", type = "I"),
        methodCall(smali = "Ljava/lang/Math;->max(II)I", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        methodCall(smali = "Ljava/lang/Math;->min(II)I", location = MatchAfterImmediately()),
    ),
)

/**
 * The progress update of the seekbar. The second instruction match reads the bounds of the whole seekbar,
 * the fourth calls the getter of the time of the played part (followed by the getter of the time of the thumb),
 * the eighth calls the getter of whether the thumb is dragged, which then is at the time of the thumb,
 * and the last two read the holder of the duration the seekbar stands for and set its duration on change.
 */
private object SmoothSeekbarProgressScaleFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", type = RECT),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = RECT,
            location = MatchAfterImmediately(),
        ),
        methodCall(
            smali = "Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V",
            location = MatchAfterImmediately(),
        ),
        methodCall(parameters = listOf(), returnType = "J"),
        opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
        methodCall(parameters = listOf(), returnType = "J", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
        // Whether the thumb is dragged. Then the thumb is at the time of the thumb,
        // else at the time of the played part.
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        // VideoInformation can insert its length and dispatch calls before the constant and branch.
        opcode(Opcode.IF_EQ, location = MatchAfterWithin(3)),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this"),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = "J", location = MatchAfterImmediately()),
        opcode(Opcode.CMP_LONG, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IPUT_WIDE, type = "J", location = MatchAfterImmediately()),
    ),
)

/**
 * A method of the player controller that restarts the playback at its current time, which it reads from
 * the getter of the playback time. The first instruction match calls that getter.
 */
private object SmoothSeekbarPlaybackTimeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "this", parameters = listOf(), returnType = "J"),
        literal(69, location = MatchAfterWithin(5)),
    ),
)

/**
 * A callback of the media player that logs its name. These stop and resume the seekbar clock after its native
 * progress updates confirm playback. The names are logged by YouTube 21.13 and newer,
 * and each one is in one method only. 20.05 does not log them, so the callbacks cannot be found there.
 */
private fun mediaPlayerEventFingerprint(logName: String) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    strings = listOf(logName),
)

private val mediaPlayerPausedFingerprint = mediaPlayerEventFingerprint("onPaused()")
private val mediaPlayerStoppedFingerprint = mediaPlayerEventFingerprint("onStopped()")

// The role of the player is logged in 21.45 and newer.
private val mediaPlayerPlayingFingerprints = listOf(
    mediaPlayerEventFingerprint("onPlaying()"),
    mediaPlayerEventFingerprint("onPlaying(role=%s)"),
)

/**
 * The callbacks that tell the Short that plays is paused or plays, or null if the pause or the play is not found.
 */
private class MediaPlayerPlaybackCallbacks(
    val pausing: List<MutableMethod>,
    val playing: MutableMethod,
)

private fun BytecodePatchContext.findMediaPlayerPlaybackCallbacks(): MediaPlayerPlaybackCallbacks? {
    val paused = mediaPlayerPausedFingerprint.matchOrNull()?.method ?: return null
    val playing = mediaPlayerPlayingFingerprints.firstNotNullOfOrNull { it.matchOrNull()?.method } ?: return null
    val stopped = mediaPlayerStoppedFingerprint.matchOrNull()?.method

    return MediaPlayerPlaybackCallbacks(listOfNotNull(paused, stopped), playing)
}

/**
 * Every spot the hooks are inserted at, found before any bytecode is changed.
 */
private class SmoothSeekbarSeams(
    val copyPlayedRect: Match,
    val progressScale: Match,
    val onDrawThumbX: Match,
    val seek: Match,
    val playbackTime: Match,
) {
    val seekbarRegister
        get() = copyPlayedRect.instructionMatches.first().getInstruction<TwoRegisterInstruction>().registerB
    val copiedRectRegister
        get() = copyPlayedRect.instructionMatches.last().getInstruction<TwoRegisterInstruction>().registerA
    val thumbLoad
        get() = onDrawThumbX.instructionMatches[THUMB_LOAD_FILTER].getInstruction<TwoRegisterInstruction>()

    /**
     * The hooks call the extension with a short invoke, which addresses only the registers v0 to v15.
     */
    fun hasShortInvokeRegisters() = listOf(
        seekbarRegister, copiedRectRegister, thumbLoad.registerA, thumbLoad.registerB
    ).all { it <= MAX_SHORT_INVOKE_REGISTER }
}

/**
 * Makes the played part of the player seekbar and its thumb move continuously instead of once per progress update.
 *
 * @return If the hooks were installed, so the setting is offered. If a spot is not found nothing is changed,
 * and a warning tells why the setting is not offered.
 */
internal fun BytecodePatchContext.installSmoothSeekbar(): Boolean {
    val versionName = packageMetadata.versionName
    if (!isSmoothSeekbarVersionSupported(versionName)) {
        printWarn("\"Smooth seekbar\" is not supported on $versionName: the seekbar was not traced on this version.")
        return false
    }

    val seams = findSmoothSeekbarSeams() ?: return false
    val playbackCallbacks = findMediaPlayerPlaybackCallbacks()

    installSmoothSeekbarHooks(seams)

    if (playbackCallbacks == null || !shortsSeekbarHooked) {
        val missingHook = if (playbackCallbacks == null) "media-player pause or play callback" else "scrub completion"
        printWarn("\"Smooth seekbar\" keeps native Shorts drawing: $missingHook could not be resolved.")
    } else {
        hookShortsSeekCommit("$EXTENSION->onShortsSeekCommitted(${VIEW}J)V")

        // The seekbar of Shorts is drawn as the app does unless the required hooks are installed.
        // The player is `this`, which is above v15 in a method with many registers, so the range form is used.
        playbackCallbacks.pausing.forEach {
            it.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $EXTENSION->onShortsPlayerPaused(Ljava/lang/Object;)V"
            )
        }
        playbackCallbacks.playing.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION->onShortsPlayerPlaying(Ljava/lang/Object;)V"
        )
        updatePatchStatus(EXTENSION, "isShortsPauseHookInstalled")
    }
    return true
}

private fun BytecodePatchContext.findSmoothSeekbarSeams(): SmoothSeekbarSeams? {
    fun missing(seam: String): SmoothSeekbarSeams? {
        printWarn("\"Smooth seekbar\" is not supported: $seam could not be resolved.")
        return null
    }

    val seekbarClass = SeekbarFingerprint.matchOrNull()?.originalClassDef
        ?: return missing("native seekbar view")
    val copyPlayedRect = SmoothSeekbarCopyPlayedRectFingerprint.matchAllOrNull(seekbarClass)?.singleOrNull()
        ?: return missing("played rectangle copy in ${seekbarClass.type}")
    val progressScale = SmoothSeekbarProgressScaleFingerprint.matchOrNull(copyPlayedRect.originalMethod, seekbarClass)
        ?: return missing("progress scale in ${seekbarClass.type}")
    val onDrawThumbX = SmoothSeekbarOnDrawThumbXFingerprint.matchAllOrNull(seekbarClass)?.singleOrNull()
        ?: return missing("thumb draw in ${seekbarClass.type}")

    val seek = findSeekMethod() ?: return missing("native seek method")
    if (!isSeekMethod(seek.originalMethod)) return missing("seek sources")

    val playerClass = classDefByOrNull(seek.originalMethod.definingClass) ?: return missing("player controller")
    val playbackTime = SmoothSeekbarPlaybackTimeFingerprint.matchAllOrNull(playerClass)?.singleOrNull()
        ?: return missing("playback clock in ${playerClass.type}")

    val seams = SmoothSeekbarSeams(copyPlayedRect, progressScale, onDrawThumbX, seek, playbackTime)
    return if (seams.hasShortInvokeRegisters()) seams else missing("seekbar invoke registers")
}

/**
 * The seek method of the player controller, which takes the time and the source of the seek.
 * It is resolved as [app.morphe.patches.youtube.video.information.videoInformationPatch] resolves it.
 */
private fun BytecodePatchContext.findSeekMethod(): Match? {
    if (is_21_04_or_greater) {
        val playerClass = PlayerInitFingerprint.matchOrNull()?.originalClassDef ?: return null
        return SeekFingerprint.matchOrNull(playerClass)
    }

    return videoEndFingerprint.second.matchOrNull()
}

/**
 * The seek method is `seek(long time, SeekSource source): boolean`, and calls with a transition are told apart
 * by the name of the source, so the source must be the enum that names them.
 */
private fun BytecodePatchContext.isSeekMethod(method: Method): Boolean {
    val parameterTypes = method.parameterTypes.map { it.toString() }
    if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Z" ||
        parameterTypes.size != 2 || parameterTypes[0] != "J"
    ) {
        return false
    }

    val sourceClass = classDefByOrNull(parameterTypes[1]) ?: return false
    return sourceClass.superclass == ENUM &&
        SEEK_SOURCE_NAMES.all { name -> sourceClass.methods.any { it.containsStringInstruction(name) } }
}

private fun installSmoothSeekbarHooks(seams: SmoothSeekbarSeams) {
    // Everything the hooks need is read before the first change moves an index.
    val scale = seams.progressScale.instructionMatches
    val thumbX = seams.onDrawThumbX.instructionMatches
    val seekbarRegister = seams.seekbarRegister
    val rectRegister = seams.copiedRectRegister
    val thumbLoad = seams.thumbLoad
    val copyHookIndex = seams.copyPlayedRect.instructionMatches.last().index + 1
    val thumbField = thumbX[THUMB_LOAD_FILTER].fieldReference
    val thumbHookIndex = thumbX[THUMB_LOAD_FILTER].index + 1
    val drawHookIndex = thumbX.first().index

    val boundsField = scale[SCALE_BOUNDS_FILTER].fieldReference
    val playedTimeGetter = scale[SCALE_PLAYED_TIME_FILTER].methodReference
    val draggedGetter = scale[SCALE_DRAGGED_FILTER].methodReference
    val durationHolderField = scale[SCALE_DURATION_HOLDER_FILTER].fieldReference
    val durationField = scale[SCALE_DURATION_FILTER].fieldReference

    val playbackTimeGetter = seams.playbackTime.instructionMatches.first().methodReference

    val seekbarClass = seams.progressScale.classDef
    val playerClass = seams.seek.classDef

    seekbarClass.interfaces.add(PROGRESS_BAR_INTERFACE)
    seekbarClass.methods.add(
        bridgeMethod(
            seekbarClass.type, "patch_getProgressBarBounds", RECT,
            """
                iget-object v0, p0, $boundsField
                return-object v0
            """
        )
    )
    seekbarClass.methods.add(
        bridgeMethod(
            seekbarClass.type, "patch_getProgressDuration", "J",
            """
                iget-object v0, p0, $durationHolderField
                iget-wide v0, v0, $durationField
                return-wide v0
            """
        )
    )
    seekbarClass.methods.add(
        bridgeMethod(
            seekbarClass.type, "patch_getProgressTime", "J",
            """
                invoke-virtual { p0 }, $playedTimeGetter
                move-result-wide v0
                return-wide v0
            """
        )
    )
    seekbarClass.methods.add(
        bridgeMethod(
            seekbarClass.type, "patch_isThumbDragged", "Z",
            """
                invoke-virtual { p0 }, $draggedGetter
                move-result v0
                return v0
            """
        )
    )
    seekbarClass.methods.add(
        bridgeMethod(
            seekbarClass.type, "patch_getThumbX", "I",
            """
                iget v0, p0, $thumbField
                return v0
            """
        )
    )

    // The player controller tells the time the video really is at, not the time of the last progress update.
    playerClass.interfaces.add(PLAYBACK_CLOCK_INTERFACE)
    playerClass.methods.add(
        bridgeMethod(
            playerClass.type, "patch_getVideoTime", "J",
            """
                invoke-virtual { p0 }, $playbackTimeGetter
                move-result-wide v0
                return-wide v0
            """
        )
    )
    onCreateHookWithPlayer(EXTENSION, "setPlayer")

    seams.seek.method.addInstruction(
        0,
        "invoke-static/range { p3 .. p3 }, $EXTENSION->onSeek(Ljava/lang/Enum;)V"
    )

    // The progress update is hooked after the copy is stored, which no branch targets.
    seams.progressScale.method.addInstruction(
        copyHookIndex,
        "invoke-static { v$seekbarRegister, v$rectRegister }, $EXTENSION->setPlayedRect($VIEW$RECT)V"
    )

    // The thumb first, as it is after the start of the drawing, and the branches that skip the drawing
    // target the first instruction of it.
    val onDrawMethod = seams.onDrawThumbX.method
    onDrawMethod.addInstructions(
        thumbHookIndex,
        """
            invoke-static { v${thumbLoad.registerB}, v${thumbLoad.registerA} }, $EXTENSION->getThumbX($VIEW I)I
            move-result v${thumbLoad.registerA}
        """
    )
    onDrawMethod.addInstructionsAtControlFlowLabel(
        drawHookIndex,
        "invoke-static/range { p0 .. p0 }, $EXTENSION->onSeekbarDraw($VIEW)V"
    )
}

private fun bridgeMethod(definingClass: String, name: String, returnType: String, smali: String): MutableMethod =
    ImmutableMethod(
        definingClass,
        name,
        listOf(),
        returnType,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable().apply {
        addInstructions(0, smali)
    }

// A short invoke addresses only the registers v0 to v15.
private const val MAX_SHORT_INVOKE_REGISTER = 15

// Positions of the filters of the fingerprints above.
private const val THUMB_LOAD_FILTER = 1
private const val SCALE_BOUNDS_FILTER = 1
private const val SCALE_PLAYED_TIME_FILTER = 3
private const val SCALE_DRAGGED_FILTER = 7
private const val SCALE_DURATION_HOLDER_FILTER = 10
private const val SCALE_DURATION_FILTER = 11
