// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.patches.x.video

import app.mypatches.patches.shared.Constants.COMPATIBILITY_X
import app.mypatches.patches.shared.Constants.X_EXTENSION
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/mypatches/extension/x/VideoScreenTimeout;"

/**
 * Compose `KeepScreenOnNode.onAttach()` (from `Modifier.keepScreenOn()`):
 *
 *   owner.keepScreenOnCount += 1
 *   owner.view.setKeepScreenOn(owner.keepScreenOnCount > 0)
 *
 * The node's `onDetach()` (count -= 1) lives in the same class and is hooked too.
 */
private object KeepScreenOnNodeAttachFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/ui/",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.ADD_INT_2ADDR),
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "setKeepScreenOn",
            parameters = listOf("Z"),
            returnType = "V",
        ),
    ),
)

/**
 * X keeps the screen awake for as long as a video player is visible (`Modifier.keepScreenOn()` when
 * `PlayerConfiguration.keepScreenOn`), even when the video is paused or stopped at its end.
 *
 * Gate that flag on real playback: Media3 `ExoPlayerImpl.updatePlaybackInfo` reports each player's
 * state to the extension, and Compose's keep-screen-on node asks the extension before holding the
 * screen. With nothing playing the flag is released and the OS screen timeout applies.
 */
@Suppress("unused")
val videoScreenTimeoutPatch =
    patch(
        name = "Screen timeout when video stops",
        description = "Lets the screen turn off after the system timeout when no video is playing " +
            "(paused or stopped at the end) instead of keeping it awake.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_X)
        extendWith(X_EXTENSION)

        execute {
            // region Media3 ExoPlayerImpl.updatePlaybackInfo(PlaybackInfo, int, boolean, int, long, int, boolean)

            val media3 = resolveMedia3Player()
            val updateMethod = media3.updatePlaybackInfo
            val playbackStateField = media3.playbackStateField
            val playWhenReadyField = media3.playWhenReadyField

            // Nothing is live at index 0 except the parameters, so low registers are free.
            val (player, info, state) = listOf(0, 1, 2)
            updateMethod.addInstructions(
                0,
                """
                move-object/from16 v$player, p0
                move-object/from16 v$info, p1
                iget v$state, v$info, $playbackStateField
                iget-boolean v$info, v$info, $playWhenReadyField
                invoke-static {v$player, v$state, v$info}, $EXTENSION_CLASS->onPlaybackInfoChanged(Ljava/lang/Object;IZ)V
                """.trimIndent(),
            )

            // endregion

            // region Compose KeepScreenOnNode attach/detach

            val nodeClass = mutableClassDefBy(KeepScreenOnNodeAttachFingerprint.method.definingClass)
            var hooked = 0
            nodeClass.methods.forEach { method ->
                method.instructions
                    .withIndex()
                    .filter { (_, instruction) ->
                        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                            instruction.getReference<MethodReference>()?.let {
                                it.definingClass == "Landroid/view/View;" && it.name == "setKeepScreenOn"
                            } == true
                    }.map { it.index }
                    .toList()
                    .forEach { index ->
                        val call = method.instructions[index] as FiveRegisterInstruction
                        method.replaceInstruction(
                            index,
                            "invoke-static {v${call.registerC}, v${call.registerD}}, " +
                                "$EXTENSION_CLASS->setKeepScreenOn(Landroid/view/View;Z)V",
                        )
                        hooked++
                    }
            }
            if (hooked < 2) {
                throw PatchException("X KeepScreenOnNode: expected attach+detach hooks, found $hooked")
            }

            // endregion
        }
    }
