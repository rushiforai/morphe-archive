package app.voidhack.patches.applemusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val CONTROLLER = "Lapp/voidhack/extension/applemusic/analysis/TempoKeyController;"

@Suppress("unused")
val songTempoKeyPatch = bytecodePatch(
    name = "Song tempo and key",
    description = "Shows the tempo and key of the current song below the audio quality badge on Now Playing.",
    default = false,
) {
    dependsOn(recordApplied("Song tempo and key"))
    category("Now Playing")

    compatibleWith(appleMusicCompatibility)
    extendWith("extensions/extension.mpe")
    dependsOn(appleMusicSettingsPatch, appleMusicLibraryBindings)

    execute {
        enableSettingsEntry("tempoKey")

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
                    "invoke-static {v${call.registerD}, v${call.registerC}}, $CONTROLLER->observe($context$session)V",
                )
            }
        }

        mutableClassDefBy("Lcom/apple/android/music/AppleMusicApplication;")
            .methods.first { it.name == "onCreate" }
            .addInstruction(0, "invoke-static/range {p0 .. p0}, $CONTROLLER->init(Landroid/app/Application;)V")
    }
}
