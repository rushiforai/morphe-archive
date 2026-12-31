// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.patches.x.video

import app.mypatches.patches.shared.Constants.COMPATIBILITY_X
import app.mypatches.patches.shared.Constants.X_EXTENSION
import app.mypatches.patches.x.settings.includeInSettings
import app.mypatches.patches.x.settings.settingsPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS = "Lapp/mypatches/extension/x/PopupClose;"
private const val EXO_PLAYER = "Landroidx/media3/exoplayer/ExoPlayer;"

/** X's video tab docking its video: `docker.setContent(DockedVideo(player, ..., "immersive_docked"))`. */
private object DockVideoFingerprint : Fingerprint(
    filters = listOf(string("immersive_docked")),
)

/**
 * X closes a docked video by completing its `CompletableDeferred<...?>` with null, which it also does by
 * itself at the end of videos docked with its "dismiss at end" flag. The video tab leaves that flag off.
 * Do the same when a docked video ends. The picture-in-picture window needs no hook in X: the extension
 * sends its task to the back.
 */
@Suppress("unused")
val closePopupPatch =
    patch(
        name = "Close popup when video ends",
        description = "Closes the popup player (inside X and picture-in-picture) when its video ends.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_X)
        dependsOn(settingsPatch)
        extendWith(X_EXTENSION)

        execute {
            includeInSettings("closePopup")

            // region Docked video: remember its player, and how X dismisses it

            val (dockedClass, constructor) =
                DockVideoFingerprint.method.instructions
                    .filter { it.opcode == Opcode.NEW_INSTANCE }
                    .map { it.getReference<TypeReference>()!!.type }
                    .distinct()
                    .filter { it.startsWith("Lcom/x/") }
                    .mapNotNull { type ->
                        val candidate = mutableClassDefBy(type)
                        candidate.methods.singleOrNull { method ->
                            method.name == "<init>" && method.instructions.any { it.isPlayerRead() }
                        }?.let { candidate to it }
                    }.singleOrNull() ?: throw PatchException("X docked video not found")

            // deferred = CompletableDeferred(); this.dismissal = deferred; this.result = deferred;
            val code = constructor.instructions.toList()
            val dismissal =
                code.windowed(3).filter { (created, first, second) ->
                    created.opcode == Opcode.MOVE_RESULT_OBJECT &&
                        first.opcode == Opcode.IPUT_OBJECT && second.opcode == Opcode.IPUT_OBJECT &&
                        (first as TwoRegisterInstruction).registerA == (created as OneRegisterInstruction).registerA &&
                        (second as TwoRegisterInstruction).registerA == first.registerA &&
                        first.getReference<FieldReference>()!!.type == second.getReference<FieldReference>()!!.type
                }.map { it[1].getReference<FieldReference>()!! }
                    .singleOrNull() ?: throw PatchException("X docked video dismissal not found")

            // CompletableDeferredImpl.complete(T) is JobSupport.makeCompleting(Object). JobSupport's other
            // (Object) -> boolean, cancelImpl, wraps its argument in a new CompletedExceptionally.
            val jobSupport = mutableClassDefBy(mutableClassDefBy(dismissal.type).superclass!!)
            val complete =
                jobSupport.methods.filter { method ->
                    method.returnType == "Z" && method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") &&
                        method.implementation != null &&
                        method.instructions.none { it.opcode == Opcode.NEW_INSTANCE }
                }.singleOrNull() ?: throw PatchException("CompletableDeferred.complete not found")

            mutableClassDefBy(EXTENSION_CLASS).methods.single { it.name == "dismiss" }.addInstructions(
                0,
                """
                check-cast p0, ${dockedClass.type}
                iget-object p0, p0, $dismissal
                invoke-virtual {p0, p1}, ${dismissal.type}->${complete.name}(Ljava/lang/Object;)Z
                move-result p0
                return p0
                """.trimIndent(),
            )

            val playerIndex = code.indexOfFirst { it.isPlayerRead() }
            val playerRegister = (code[playerIndex] as TwoRegisterInstruction).registerA
            val self = constructor.p0Register
            // `this` must still be in its register there: X stores another field through it afterwards.
            val selfIntact =
                code.drop(playerIndex + 1).any {
                    it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerB == self &&
                        it.getReference<FieldReference>()!!.definingClass == dockedClass.type
                }
            if (!selfIntact || self > 15 || playerRegister > 15) {
                throw PatchException("X docked video registers unsupported: this=v$self player=v$playerRegister")
            }
            constructor.addInstructions(
                playerIndex + 1,
                "invoke-static {v$self, v$playerRegister}, " +
                    "$EXTENSION_CLASS->onDocked(Ljava/lang/Object;Ljava/lang/Object;)V",
            )

            // endregion

            // region Media3 ExoPlayerImpl.updatePlaybackInfo: a video ended

            val media3 = resolveMedia3Player()
            val index = media3.playbackInfoAssignedIndex()
            val (player, state, playWhenReady, reason) = media3.freeRegistersAt(index, 4).map { "v$it" }
            media3.updatePlaybackInfo.addInstructions(
                index,
                """
                move-object/from16 $player, p1
                iget $state, $player, ${media3.playbackStateField}
                iget-boolean $playWhenReady, $player, ${media3.playWhenReadyField}
                iget $reason, $player, ${media3.playWhenReadyChangeReasonField}
                move-object/from16 $player, p0
                invoke-static {$player, $state, $playWhenReady, $reason}, $EXTENSION_CLASS->onPlaybackInfo(Ljava/lang/Object;IZI)V
                """.trimIndent(),
            )

            // endregion
        }
    }

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isPlayerRead() =
    opcode == Opcode.IGET_OBJECT && getReference<FieldReference>()?.type == EXO_PLAYER
