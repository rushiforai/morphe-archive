package app.morphe.patches.music.aidj

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.music.settings.PATCHLAB_MUSIC_AIDJ_DESCRIPTOR
import app.morphe.patches.music.settings.patchLabMusicSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

internal object MusicMediaSessionSetMetadataFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/support/v4/media/MediaMetadataCompat;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/session/MediaSession;",
            name = "setMetadata",
        ),
    ),
)

internal object MusicMediaSessionSetPlaybackStateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/support/v4/media/session/PlaybackStateCompat;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/session/MediaSession;",
            name = "setPlaybackState",
        ),
    ),
)

@Suppress("unused")
val aiDjBridgePatch = patch(
    name = "AI DJ MediaSession bridge",
    description = "Adds a passive, toggleable MediaSession metadata, playback-state, and AudioFocus ducking " +
        "bridge in PatchLab Music settings to prepare YouTube Music for Stage 2 AI DJ integration. " +
        "Disabled by default in settings; makes zero network calls.",
    default = true,
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    dependsOn(patchLabMusicSettingsPatch)

    execute {
        MusicMediaSessionSetMetadataFingerprint.let { match ->
            val idx = match.instructionMatches.first().index
            val call = match.method.instructions[idx] as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected MediaSession.setMetadata call format")
            val sessionReg = call.registerC
            val metaReg = call.registerD
            match.method.addInstructions(
                idx + 1,
                """
                    invoke-static/range { v$sessionReg .. v$sessionReg }, $PATCHLAB_MUSIC_AIDJ_DESCRIPTOR->onMediaSessionBound(Landroid/media/session/MediaSession;)V
                    invoke-static/range { v$metaReg .. v$metaReg }, $PATCHLAB_MUSIC_AIDJ_DESCRIPTOR->onMetadataChanged(Landroid/media/MediaMetadata;)V
                """.trimIndent(),
            )
        }

        MusicMediaSessionSetPlaybackStateFingerprint.let { match ->
            val idx = match.instructionMatches.first().index
            val call = match.method.instructions[idx] as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected MediaSession.setPlaybackState call format")
            val sessionReg = call.registerC
            val stateReg = call.registerD
            match.method.addInstructions(
                idx + 1,
                """
                    invoke-static/range { v$sessionReg .. v$sessionReg }, $PATCHLAB_MUSIC_AIDJ_DESCRIPTOR->onMediaSessionBound(Landroid/media/session/MediaSession;)V
                    invoke-static/range { v$stateReg .. v$stateReg }, $PATCHLAB_MUSIC_AIDJ_DESCRIPTOR->onPlaybackStateChanged(Landroid/media/session/PlaybackState;)V
                """.trimIndent(),
            )
        }
    }
}
