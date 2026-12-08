// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/QueueTimeCalculatorPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Live queue remaining playback time via Esperanto GetState (spicetify GPL-3.0 parity)

package app.zaxor.patches.spotify.playback

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureCosmosBridgeHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val queueTimeCalculatorPatch = bytecodePatch(
    name = "Queue remaining time calculator",
    description = "Reads the active queue up to spotify:delimiter over Esperanto ContextPlayer.GetState and calculates total remaining listening duration inside Spotify X0R (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.QUEUE_TIME_CALCULATOR)
        ensureCosmosBridgeHooked()
    }
}
