package app.voidhack.patches.applemusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

private const val SERVICE_TYPE = "Lcom/apple/android/music/player/MediaPlaybackService;"
private const val BACKGROUND = "Lapp/voidhack/extension/applemusic/library/BackgroundPlayback;"

@Suppress("unused")
val backgroundPlaybackPatch = bytecodePatch(
    name = "Keep playing after closing",
    description = "Keeps music playing after Apple Music is swiped away from recent apps.",
    default = true,
) {
    dependsOn(recordApplied("Keep playing after closing"))
    category("Audio & Playback")

    compatibleWith(appleMusicCompatibility)
    extendWith("extensions/extension.mpe")
    dependsOn(appleMusicSettingsPatch)

    execute {
        val parents = mutableMapOf<String, String?>()
        val overriding = mutableSetOf<String>()
        classDefForEach { c ->
            parents[c.type] = c.superclass
            if (c.methods.any { it.name == "onTaskRemoved" && it.implementation != null }) overriding += c.type
        }
        val targets = generateSequence(SERVICE_TYPE) { parents[it] }.filter { it in overriding }.toList()
        check(targets.isNotEmpty()) { "MediaPlaybackService does not override onTaskRemoved" }
        for (type in targets) {
            val method = mutableClassDefBy(type).methods.single {
                it.name == "onTaskRemoved" && it.parameterTypes.size == 1
            }
            check(method.implementation!!.registerCount > 2) { "No free register in onTaskRemoved" }
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p0 .. p0}, $BACKGROUND->keepPlaying(Landroid/content/Context;)Z
                    move-result v0
                    if-eqz v0, :voidhack_stop
                    return-void
                """,
                ExternalLabel("voidhack_stop", method.getInstruction(0)),
            )
        }
        enableSettingsEntry("backgroundPlayback")
    }
}
