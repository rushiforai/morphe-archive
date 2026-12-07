// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/PlayAlongWithOtherAppsPatch.kt

package app.zaxor.patches.spotify.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyConstants.PLAYBACK_EXTRAS_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.localRegisterCount
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import java.util.logging.Logger

private const val FOCUS_LISTENER = "Landroid/media/AudioManager\$OnAudioFocusChangeListener;"

@Suppress("unused")
val playAlongWithOtherAppsPatch = bytecodePatch(
    name = "Play along with other apps",
    description = "Allows Spotify to continue playing alongside videos, games, or navigation while still pausing automatically for phone and VoIP calls (opt-in, live toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.PLAY_ALONG_WITH_OTHER_APPS)
        val targets = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (FOCUS_LISTENER !in cls.interfaces) return@classDefForEach
            if (cls.methods.any { it.name == "onAudioFocusChange" && it.parameterTypes.map(CharSequence::toString) == listOf("I") && it.implementation != null }) {
                targets += cls.type
            }
        }
        var hooked = 0
        for (type in targets) {
            val m = mutableClassDefBy(type).methods.firstOrNull {
                it.name == "onAudioFocusChange" && it.parameterTypes.map(CharSequence::toString) == listOf("I") && it.implementation != null
            } ?: continue
            if (m.localRegisterCount() < 1) continue
            val first = m.getInstruction(0)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $PLAYBACK_EXTRAS_CLASS->shouldKeepPlayingOnFocusLoss(I)Z
                    move-result v0
                    if-eqz v0, :handle_focus
                    return-void
                """.trimIndent(),
                ExternalLabel("handle_focus", first),
            )
            hooked++
        }
        Logger.getLogger("SpotifyMixAudio").info("Hooked $hooked OnAudioFocusChangeListener implementations")
    }
}
