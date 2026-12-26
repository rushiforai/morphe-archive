package app.morphe.patches.youtube.audio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.patches.youtube.settings.registerInstalledPatchKey
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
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
        "with anti-clipping protection, live hardware stereo balance, audio profiles, and Bluetooth awareness " +
        "directly onto YouTube's ExoPlayer AudioTrack/AudioSessionId. Performs zero processing when disabled.",
    default = true,
) {
    category("Audio")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        registerInstalledPatchKey("audio_engine")

        DefaultAudioSinkSessionIdFingerprint.let { match ->
            val cls = match.classDef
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

            // Also hook DefaultAudioSink.setVolumeInternal() (the 0-arg V method calling
            // AudioTrack.setVolume(F)I on the same class) so Stereo Balance works live in real time.
            val setVolumeMethod = cls.methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.isEmpty() &&
                    m.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.INVOKE_VIRTUAL &&
                            insn.getReference<MethodReference>()?.let {
                                it.definingClass == "Landroid/media/AudioTrack;" && it.name == "setVolume"
                            } == true
                    } == true
            }
            if (setVolumeMethod != null) {
                val volInsns = setVolumeMethod.instructions.toList()
                val volCallIdx = volInsns.indexOfFirst { insn ->
                    insn.opcode == Opcode.INVOKE_VIRTUAL &&
                        insn.getReference<MethodReference>()?.let {
                            it.definingClass == "Landroid/media/AudioTrack;" && it.name == "setVolume"
                        } == true
                }
                val call = volInsns.getOrNull(volCallIdx) as? FiveRegisterInstruction
                if (volCallIdx >= 0 && call != null) {
                    setVolumeMethod.replaceInstruction(
                        volCallIdx,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, $AUDIO_ENGINE_DESCRIPTOR->applyAudioTrackVolume(Landroid/media/AudioTrack;F)I",
                    )
                }
            }
        }
    }
}
