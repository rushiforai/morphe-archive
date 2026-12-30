package app.voidhack.patches.applemusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val HOOK = "Lapp/voidhack/extension/applemusic/library/ZeroVolumePause;"

@Suppress("unused")
val zeroVolumePausePatch = bytecodePatch(
    name = "Pause at zero volume",
    description = "Pauses playback when the media volume reaches zero and resumes when the volume is raised.",
    default = false,
) {
    dependsOn(recordApplied("Pause at zero volume"))
    category("Audio & Playback")

    compatibleWith(appleMusicCompatibility)
    extendWith("extensions/extension.mpe")
    dependsOn(appleMusicSettingsPatch)

    execute {
        val context = "Landroid/content/Context;"
        val session = "Landroid/media/session/MediaSession;"
        val parameters = listOf(context, "Ljava/lang/String;")
        for (signature in listOf(parameters, parameters + "Landroid/os/Bundle;")) {
            val factories = PlaybackSessionFactory(signature).matchAll()
            check(factories.isNotEmpty()) { "Missing platform MediaSession factory for $signature" }
            for (factory in factories) {
                val method = factory.method
                val index = factory.instructionMatches.first().index
                val call = method.instructions[index] as FiveRegisterInstruction
                method.addInstruction(
                    index + 1,
                    "invoke-static {v${call.registerD}, v${call.registerC}}, $HOOK->observe($context$session)V",
                )
            }
        }
        enableSettingsEntry("zeroVolume")
    }
}
