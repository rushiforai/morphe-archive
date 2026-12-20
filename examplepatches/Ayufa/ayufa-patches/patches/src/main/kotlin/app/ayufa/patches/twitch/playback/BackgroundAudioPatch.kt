package app.ayufa.patches.twitch.playback

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_FEATURES
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal object BackgroundAudioSettingFingerprint : Fingerprint(
    returnType = "L",
    parameters = emptyList(),
    strings = listOf("background_audio_setting", "never", "headphones_speaker", "always"),
)

@Suppress("unused")
val backgroundAudioPatch = bytecodePatch(
    name = "Background audio",
    description = "Changes the default background audio playback mode when leaving a stream (Always, Headphones/Speaker, or Never).",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        val method = BackgroundAudioSettingFingerprint.method
        val instructions = method.implementation!!.instructions.toList()
        val never = instructions.indices.singleOrNull { index ->
            instructions[index].opcode == Opcode.CONST_STRING &&
                ((instructions[index] as ReferenceInstruction).reference as StringReference).string == "never"
        } ?: throw PatchException("Twitch: background audio default changed")
        val reg = (instructions[never] as OneRegisterInstruction).registerA
        method.addInstructions(
            never + 1,
            """
                invoke-static/range { v$reg .. v$reg }, $TWITCH_FEATURES->backgroundAudioDefault(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$reg
            """,
        )
    }
}
