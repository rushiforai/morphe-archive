package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val MICROPHONE = "Lme/toidicakhia/extension/locket/camera/LocketMicrophone;"
private const val MIC_MODULE = "Lme/toidicakhia/extension/locket/camera/LocketMicModule;"

/**
 * Adds a mic button to the camera screen's React tree and makes VisionCamera's
 * recorder read the Extra setting when it prepares the next video.
 *
 * <p>[locketMicrophoneViewCodePatch] adds the button at the top-right of the
 * camera preview, level with the flash button.
 * The button reads and writes [MIC_MODULE], so the UI is a normal React
 * component and is not mounted by an Activity.
 *
 * <p>The stock video-output getter returns the JS `enableAudio` flag, which
 * [locketRecordVideoPatch] forces to true. Replacing the getter with the Extra
 * value lets the button mute the next clip without rebuilding the camera
 * output; the recorder calls this getter every time recording starts.
 */
@Suppress("unused")
val locketMicrophoneTogglePatch = bytecodePatch(
    name = "Microphone toggle",
    description = "Adds a mic button to the top-right of Locket's camera preview. Tap it to record " +
        "the next video with or without sound.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketRecordVideoPatch)
    dependsOn(locketMicrophoneViewCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketVideoOutputGetEnableAudioFingerprint.matchSingle().method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(
                0,
                """
                    invoke-static {}, $MICROPHONE->audioEnabled()Ljava/lang/Boolean;
                    move-result-object v0
                    return-object v0
                """.trimIndent()
            )
        }

        // Register the React Native module used by the button. The existing
        // Locket package builds its module list in this method; append ours
        // without changing any of the stock modules.
        LocketReactPackageCreateNativeModulesFingerprint.matchSingle().method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val listRegister = getInstruction<OneRegisterInstruction>(returnIndex).registerA
            addInstruction(
                returnIndex,
                "invoke-static {v$listRegister, p1}, $MIC_MODULE->install(" +
                    "Ljava/util/List;Lcom/facebook/react/bridge/ReactApplicationContext;)V"
            )
        }
    }
}
