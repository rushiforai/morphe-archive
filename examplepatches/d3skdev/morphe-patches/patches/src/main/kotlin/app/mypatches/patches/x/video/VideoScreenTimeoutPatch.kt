// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.patches.x.video

import app.mypatches.patches.shared.Constants.COMPATIBILITY_X
import app.mypatches.patches.shared.Constants.X_EXTENSION
import app.mypatches.patches.x.settings.includeInSettings
import app.mypatches.patches.x.settings.settingsPatch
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
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS = "Lapp/mypatches/extension/x/VideoScreenTimeout;"
private const val MODIFIER = "Landroidx/compose/ui/Modifier;"
private const val EXO_PLAYER = "Landroidx/media3/exoplayer/ExoPlayer;"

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
 * Only players shown on screen count, so a hidden or closed player can never keep the screen on.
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
        dependsOn(settingsPatch)
        extendWith(X_EXTENSION)

        execute {
            includeInSettings("videoScreenTimeout")

            // region Media3 ExoPlayerImpl: updatePlaybackInfo and release

            val media3 = resolveMedia3Player()
            val index = media3.playbackInfoAssignedIndex()
            val (player, item, playing) = media3.freeRegistersAt(index, 3).map { "v$it" }
            media3.updatePlaybackInfo.addInstructions(
                index,
                """
                move-object/from16 $item, p1
                invoke-virtual {$item}, ${media3.isPlaying}
                move-result $playing
                move-object/from16 $player, p0
                invoke-virtual {$player}, ${media3.getCurrentMediaItem}
                move-result-object $item
                invoke-static {$player, $item, $playing}, $EXTENSION_CLASS->onPlaybackInfoChanged(Ljava/lang/Object;Ljava/lang/Object;Z)V
                """.trimIndent(),
            )

            // release() assigns the final state itself, so updatePlaybackInfo never reports it.
            media3.release.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, $EXTENSION_CLASS->onPlayerReleased(Ljava/lang/Object;)V",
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

            // region X player composables: which players are on screen

            // Modifier.keepScreenOn() = this then KeepScreenOnElement; the element creates the node.
            val nodeType = nodeClass.type
            val elementType =
                Fingerprint(
                    definingClass = "Landroidx/compose/ui/",
                    parameters = emptyList(),
                    custom = { method, _ ->
                        method.implementation?.instructions?.any {
                            it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == nodeType
                        } == true
                    },
                ).method.definingClass
            val keepScreenOnModifier =
                Fingerprint(
                    definingClass = "Landroidx/compose/ui/",
                    returnType = MODIFIER,
                    parameters = listOf(MODIFIER),
                    custom = { method, _ ->
                        method.implementation?.instructions?.any {
                            it.opcode == Opcode.SGET_OBJECT && it.getReference<FieldReference>()?.type == elementType
                        } == true
                    },
                ).method

            // Static composables taking the ExoPlayer first and applying keepScreenOn() to it:
            // X's video player and its live broadcast player.
            val playerComposables =
                Fingerprint(
                    returnType = "V",
                    custom = { method, _ ->
                        AccessFlags.STATIC.isSet(method.accessFlags) &&
                            method.parameterTypes.firstOrNull()?.toString() == EXO_PLAYER &&
                            method.implementation?.instructions?.any { instruction ->
                                instruction.getReference<MethodReference>()?.let {
                                    it.definingClass == keepScreenOnModifier.definingClass &&
                                        it.name == keepScreenOnModifier.name &&
                                        it.parameterTypes.map { type -> type.toString() } == listOf(MODIFIER)
                                } == true
                            } == true
                    },
                ).matchAll()
            playerComposables.forEach { match ->
                match.method.addInstructions(
                    0,
                    "invoke-static/range {p0 .. p0}, $EXTENSION_CLASS->onPlayerShown(Ljava/lang/Object;)V",
                )
            }

            // endregion
        }
    }
