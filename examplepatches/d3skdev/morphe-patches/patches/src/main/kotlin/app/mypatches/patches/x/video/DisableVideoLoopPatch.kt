// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.patches.x.video

import app.mypatches.patches.shared.Constants.COMPATIBILITY_X
import app.mypatches.patches.shared.Constants.X_EXTENSION
import app.mypatches.patches.x.settings.includeInSettings
import app.mypatches.patches.x.settings.settingsPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Media3 ExoPlayerImpl.setRepeatMode(int):
 *
 *   verifyApplicationThread();
 *   if (this.repeatMode != repeatMode) {
 *       this.repeatMode = repeatMode;
 *       internalPlayer.handler.obtainMessage(MSG_SET_REPEAT_MODE = 11, repeatMode, 0).sendToTarget();
 *       listeners.queueEvent(EVENT_REPEAT_MODE_CHANGED = 8, ...);
 *   }
 */
internal object ExoPlayerSetRepeatModeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        opcode(Opcode.IGET),
        opcode(Opcode.IF_EQ, location = MatchAfterImmediately()),
        opcode(Opcode.IPUT, location = MatchAfterImmediately()),
        literal(11),
        literal(8),
    ),
)

/**
 * Media3 ExoPlayerImpl.setPauseAtEndOfMediaItems(boolean):
 *
 *   verifyApplicationThread();
 *   if (this.pauseAtEndOfMediaItems == value) return;
 *   this.pauseAtEndOfMediaItems = value;
 *   internalPlayer.handler.obtainMessage(MSG_SET_PAUSE_AT_END_OF_WINDOW = 23, value, 0).sendToTarget();
 */
private object ExoPlayerSetPauseAtEndOfMediaItemsFingerprint : Fingerprint(
    classFingerprint = ExoPlayerSetRepeatModeFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        opcode(Opcode.IGET_BOOLEAN),
        opcode(Opcode.IF_NE, location = MatchAfterImmediately()),
        literal(23),
    ),
)

private const val EXTENSION_CLASS = "Lapp/mypatches/extension/x/VideoEndPause;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val TRANSPORT_CONTROLS_LABEL = "TransportControls(isPlaying="
private const val ON_SET_PLAYING_LABEL = ", onSetPlaying="

/** X `TransportControls(isPlaying, onSeekBy, onSetPlaying)` data class (play/pause button state). */
private object TransportControlsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string(TRANSPORT_CONTROLS_LABEL)),
)

/**
 * Smali deciding Media3 pause-at-end for the player in [player], whose repeat mode is in [repeat].
 * Clobbers [item] and [result]; jumps to [skipLabel] when the player must be left untouched.
 */
private fun pauseAtEndSmali(
    player: String,
    repeat: String,
    item: String,
    result: String,
    getCurrentMediaItem: String,
    setPauseAtEnd: String,
    skipLabel: String,
) = """
    invoke-virtual {$player}, $getCurrentMediaItem
    move-result-object $item
    invoke-static {$item, $repeat}, $EXTENSION_CLASS->pauseAtEnd(Ljava/lang/Object;I)I
    move-result $result
    if-ltz $result, :$skipLabel
    if-eqz $result, :${skipLabel}_false
    const/4 $result, 0x1
    goto :${skipLabel}_set
    :${skipLabel}_false
    const/4 $result, 0x0
    :${skipLabel}_set
    invoke-virtual {$player, $result}, $setPauseAtEnd
""".trimIndent()

/**
 * X handles "auto-advance off" by looping the video forever (repeat mode ONE/ALL) and advances to
 * the next video whenever playback reaches STATE_ENDED. Turning repeat off therefore makes the video
 * tab scroll away at the end.
 *
 * Instead, keep X's repeat mode and enable Media3's pause-at-end-of-media-item whenever X asks for
 * looping a video: the player pauses on the last frame (STATE_READY, never ENDED), so it neither loops
 * nor auto-advances. GIFs (`/tweet_video/`, `/dm_gif/`) and non-X media are left alone. The decision
 * is re-evaluated when the repeat mode changes and whenever the playback info (current item) changes.
 *
 * When the player pauses at the end, X's own play/pause state is flipped through
 * `TransportControls.onSetPlaying(false)`, so the controls show a play button that restarts the video.
 */
@Suppress("unused")
val disableVideoLoopPatch =
    patch(
        name = "Disable video loop",
        description = "Pauses videos at the end instead of repeating them, without auto-advancing, and shows the play button. GIFs keep looping.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_X)
        dependsOn(settingsPatch)
        extendWith(X_EXTENSION)

        execute {
            includeInSettings("disableVideoLoop")

            val pauseMethod = ExoPlayerSetPauseAtEndOfMediaItemsFingerprint.method
            val setPauseAtEnd = "${pauseMethod.definingClass}->${pauseMethod.name}(Z)V"
            val media3 = resolveMedia3Player()

            // region setRepeatMode(int)

            val setRepeatMode = ExoPlayerSetRepeatModeFingerprint.method
            val repeatModeField = setRepeatMode.firstIgetField()
            val p0 = setRepeatMode.p0Register
            if (p0 < 2 || p0 + 1 > 15) {
                throw PatchException("X setRepeatMode registers unsupported: p0=v$p0")
            }
            setRepeatMode.addInstructions(
                0,
                pauseAtEndSmali(
                    player = "p0",
                    repeat = "p1",
                    item = "v0",
                    result = "v1",
                    getCurrentMediaItem = media3.getCurrentMediaItem,
                    setPauseAtEnd = setPauseAtEnd,
                    skipLabel = "piko_repeat_skip",
                ),
                ExternalLabel("piko_repeat_skip", setRepeatMode.getInstruction(0)),
            )

            // endregion

            // region updatePlaybackInfo: current item changed / play-when-ready changed

            val update = media3.updatePlaybackInfo
            val index = media3.playbackInfoAssignedIndex()
            val (player, item, value, reason) = media3.freeRegistersAt(index, 4).map { "v$it" }
            update.addInstructions(
                index,
                """
                move-object/from16 $player, p0
                iget $reason, $player, $repeatModeField
                ${pauseAtEndSmali(player, reason, item, value, media3.getCurrentMediaItem, setPauseAtEnd, "piko_info_skip")}
                :piko_info_skip
                move-object/from16 $item, p1
                iget-boolean $value, $item, ${media3.playWhenReadyField}
                iget $reason, $item, ${media3.playWhenReadyChangeReasonField}
                invoke-static {$player, $value, $reason}, $EXTENSION_CLASS->onPlayWhenReady(Ljava/lang/Object;ZI)V
                """.trimIndent(),
            )

            // endregion

            // region X TransportControls(onSeekBy, onSetPlaying, isPlaying)

            val controlsClass = mutableClassDefBy(TransportControlsToStringFingerprint.method.definingClass)
            val toString = TransportControlsToStringFingerprint.method.instructions.toList()
            val labelIndex =
                toString.indexOfFirst {
                    it.opcode == Opcode.CONST_STRING &&
                        it.getReference<com.android.tools.smali.dexlib2.iface.reference.StringReference>()
                            ?.string == ON_SET_PLAYING_LABEL
                }
            if (labelIndex < 0) throw PatchException("X TransportControls: onSetPlaying label not found")
            val onSetPlayingField =
                toString.drop(labelIndex).firstNotNullOfOrNull { instruction ->
                    instruction.takeIf { it.opcode == Opcode.IGET_OBJECT }
                        ?.getReference<FieldReference>()?.takeIf { it.type == FUNCTION1 }
                } ?: throw PatchException("X TransportControls: onSetPlaying field not found")

            val constructor =
                controlsClass.methods.singleOrNull { method ->
                    method.name == "<init>" &&
                        method.parameterTypes.map { it.toString() } == listOf(FUNCTION1, FUNCTION1, "Z")
                } ?: throw PatchException("X TransportControls constructor not found")
            fun iputSource(opcode: Opcode, matches: (FieldReference) -> Boolean): Int =
                constructor.instructions.first { instruction ->
                    instruction.opcode == opcode && instruction.getReference<FieldReference>()?.let(matches) == true
                }.let { (it as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerA }
            val onSetPlayingRegister = iputSource(Opcode.IPUT_OBJECT) { it.name == onSetPlayingField.name }
            val isPlayingRegister = iputSource(Opcode.IPUT_BOOLEAN) { it.type == "Z" }
            val firstParameter = constructor.p0Register + 1
            if (onSetPlayingRegister < firstParameter || isPlayingRegister < firstParameter) {
                throw PatchException("X TransportControls: iput sources are not parameters")
            }
            constructor.addInstructions(
                0,
                "invoke-static {v$onSetPlayingRegister, v$isPlayingRegister}, " +
                    "$EXTENSION_CLASS->onTransportControls(Ljava/lang/Object;Z)V",
            )

            // endregion
        }
    }
