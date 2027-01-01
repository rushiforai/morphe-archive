package app.voidhack.patches.applemusic.nowplaying

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.voidhack.patches.applemusic.integrations.observePlaybackSessions
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicNowPlayingExtension
import app.voidhack.patches.applemusic.shared.enableSettingsEntry

private const val CONTROLLER = "Lapp/voidhack/extension/applemusic/analysis/TempoKeyController;"

@Suppress("unused")
val songTempoKeyPatch = appleMusicBytecodePatch(
    name = "Song tempo and key",
    description = "Shows the tempo and key of the current song below the audio quality badge on Now Playing.",
    default = false,
) {
    category("Now Playing")
    dependsOn(appleMusicNowPlayingExtension)

    compatibleWith(appleMusicCompatibility)

    execute {
        enableSettingsEntry("tempoKey")
        observePlaybackSessions(CONTROLLER)

        mutableClassDefBy("Lcom/apple/android/music/AppleMusicApplication;")
            .methods.first { it.name == "onCreate" }
            .addInstruction(0, "invoke-static/range {p0 .. p0}, $CONTROLLER->init(Landroid/app/Application;)V")
    }
}
