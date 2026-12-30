package app.voidhack.patches.applemusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FADE_HOOK = "Lapp/voidhack/extension/applemusic/library/PlaybackFade;"

@Suppress("unused")
val playbackFadePatch = bytecodePatch(
    name = "Fade on pause and resume",
    description = "Fades the volume out when playback pauses and back in when it resumes.",
    default = true,
) {
    dependsOn(recordApplied("Fade on pause and resume"))
    category("Audio & Playback")

    compatibleWith(appleMusicCompatibility)
    extendWith("extensions/extension.mpe")
    dependsOn(appleMusicSettingsPatch)

    execute {
        mutableClassDefBy("Lcom/apple/android/music/AppleMusicApplication;")
            .methods.first { it.name == "onCreate" }
            .addInstruction(0, "invoke-static/range {p0 .. p0}, $FADE_HOOK->init(Landroid/content/Context;)V")

        val replaced = mutableSetOf<String>()
        for (method in mutableClassDefBy(DEFAULT_AUDIO_SINK).methods) {
            val calls = method.implementation?.instructions?.toList().orEmpty().withIndex().mapNotNull { (index, code) ->
                val target = (code as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                if (target.definingClass != "Landroid/media/AudioTrack;" || target.parameterTypes.isNotEmpty() ||
                    target.name !in listOf("pause", "play")
                ) {
                    return@mapNotNull null
                }
                val register = when (code) {
                    is FiveRegisterInstruction -> code.registerC
                    is Instruction3rc -> code.startRegister
                    else -> return@mapNotNull null
                }
                Triple(index, target.name, register)
            }
            for ((index, name, register) in calls) {
                method.replaceInstruction(
                    index,
                    "invoke-static/range {v$register .. v$register}, $FADE_HOOK->$name(Landroid/media/AudioTrack;)V",
                )
                replaced += name
            }
        }
        check(replaced.size == 2) { "Expected AudioTrack pause and play in DefaultAudioSink, found $replaced" }
    }
}
