package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val MICROPHONE = "Lme/toidicakhia/extension/locket/camera/LocketMicrophone;"
private const val CAMERA_CONTROLS =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraControls;"

/**
 * Adds a mic button embedded in the camera preview (top-right corner,
 * mirroring the flash button). Tap it to record the next video with or
 * without sound; the state is kept in the Locket Extra preference and the
 * microphone permission is requested when audio is enabled. The button
 * only shows in video mode and hides and shows together with Locket's
 * camera controls by mirroring the flash button's AnimatedVisibility
 * state (`e02.a`) and the capture UI's video-mode flag.
 *
 * <p>Depends on the Record video patch, which provides the video mode and
 * the permission prompt.
 */
@Suppress("unused")
val locketMicrophoneTogglePatch = bytecodePatch(
    name = "Microphone toggle",
    description = "Adds a mic button to the top-right of Locket's camera preview in video " +
        "mode. Tap it to record the next video with or without sound.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketRecordVideoPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Insert before the final return-void: 2.4.1 appends a cold
        // null-check branch after it that overwrites p0 with a String, so
        // the old "before the last instruction" index would land there.
        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val returnIndex = onCreate.implementation!!.instructions
            .indexOfLast { it.opcode == Opcode.RETURN_VOID }
        onCreate.addInstruction(
            returnIndex,
            "invoke-static {p0}, $MICROPHONE->installButton(Landroid/app/Activity;)V"
        )

        // Gate the recorder's audio track on the toggle: PendingRecording
        // start stores the (R8-folded constant false) audio-enabled flag on
        // the new recording record via AtomicBoolean.set(false). Replace
        // that constant with the switch value read at recording start.
        val startMethod = LocketPendingRecordingStartFingerprint.matchSingle().method
        val startImplementation = startMethod.implementation
            ?: throw PatchException("PendingRecording start has no mutable implementation.")
        val startBody = startImplementation.instructions.toList()
        val newIndex = startBody.indexOfFirst { instruction ->
            instruction.opcode == Opcode.NEW_INSTANCE &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Ld51;"
        }
        if (newIndex < 0) {
            throw PatchException("Could not locate the recording record creation.")
        }
        val setIndex = (newIndex until minOf(startBody.size, newIndex + 16)).firstOrNull { index ->
            val instruction = startBody[index]
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                (instruction as? ReferenceInstruction)?.reference?.toString() ==
                "Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V"
        } ?: throw PatchException("Could not locate the recording audio flag write.")
        val setInvoke = startBody[setIndex] as? FiveRegisterInstruction
            ?: throw PatchException("The recording audio flag write is not a 35c invoke.")
        val audioRegister = setInvoke.registerD
        startMethod.addInstructions(
            setIndex,
            """
                invoke-static {}, $MICROPHONE->audioEnabled()Z
                move-result v$audioRegister
            """.trimIndent()
        )

        // p0 is the visibility flag, p3 the (remembered) content lambda:
        // the extension only reacts to the flash button's content.
        LocketCameraControlVisibilityFingerprint.matchSingle().method.apply {
            addInstruction(
                0,
                "invoke-static {p0, p3}, $CAMERA_CONTROLS->onCameraControlVisibility(ZLjava/lang/Object;)V"
            )
        }
    }
}
