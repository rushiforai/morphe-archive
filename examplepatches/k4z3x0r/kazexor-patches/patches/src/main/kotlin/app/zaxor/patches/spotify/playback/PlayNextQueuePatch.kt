// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/PlayNextQueuePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Play Next queue insertion via Esperanto PlayAsNextInQueue (spicetify GPL-3.0 parity)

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
val playNextQueuePatch = bytecodePatch(
    name = "Play Next queue insertion",
    description = "Inserts tracks directly at the front of the active queue via Spotify's native ContextPlayer.PlayAsNextInQueue Esperanto RPC while strictly honoring server player restrictions (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.PLAY_NEXT_QUEUE)
        ensureCosmosBridgeHooked()
    }
}
