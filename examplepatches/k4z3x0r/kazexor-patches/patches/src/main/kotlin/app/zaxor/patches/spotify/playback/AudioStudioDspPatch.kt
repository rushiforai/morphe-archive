// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/AudioStudioDspPatch.kt
// Standard Android AudioEffect DSP attached to Spotify's audioSessionId (zero audio capture, zero DRM touch).

package app.zaxor.patches.spotify.playback

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureAudioSessionHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val audioStudioDspPatch = bytecodePatch(
    name = "Audio Studio DSP (EQ, Bass & Loudness)",
    description = "Attaches standard Android AudioEffect EQ (12 studio presets), Bass Boost, Loudness Enhancer (+0..+15 dB), and Safe Volume Ceiling cleanly to Spotify's audio session.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureAudioSessionHooked()
        markSpotifyFeatureApplied(SpotifyFeatureId.AUDIO_STUDIO_DSP)
    }
}
