package app.morphe.patches.youtube.audio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.patches.youtube.settings.registerInstalledPatchKey
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AUDIO_ENGINE_DESCRIPTOR = "Lapp/patchlab/youtube/audio/AudioEngine;"

internal object DefaultAudioSinkSessionIdFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/nio/ByteBuffer;", "J", "I"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/AudioTrack;",
            name = "getAudioSessionId",
        ),
    ),
)

@Suppress("unused")
val advancedAudioEnginePatch = patch(
    name = "PatchLab Advanced Audio Engine",
    description = "Integrates native Android 5-to-10 band Equalizer, BassBoost, LoudnessEnhancer normalization " +
        "with anti-clipping protection, stereo balance, audio profiles, and Bluetooth awareness directly onto " +
        "YouTube's ExoPlayer AudioSessionId. Performs zero processing when disabled.",
    default = true,
) {
    category("Audio")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerInstalledPatchKey("audio_engine")

        DefaultAudioSinkSessionIdFingerprint.let { match ->
            val method = match.method
            val insns = method.instructions.toList()
            val callIdx = match.instructionMatches.first().index
            if (callIdx + 1 >= insns.size || insns[callIdx + 1].opcode != Opcode.MOVE_RESULT) {
                throw PatchException("Expected move-result after AudioTrack.getAudioSessionId() in ${method.definingClass}->${method.name}")
            }
            val sessionReg = (insns[callIdx + 1] as OneRegisterInstruction).registerA
            method.addInstructions(
                callIdx + 2,
                "invoke-static/range { v$sessionReg .. v$sessionReg }, $AUDIO_ENGINE_DESCRIPTOR->onAudioSessionId(I)V",
            )
        }
    }
}
