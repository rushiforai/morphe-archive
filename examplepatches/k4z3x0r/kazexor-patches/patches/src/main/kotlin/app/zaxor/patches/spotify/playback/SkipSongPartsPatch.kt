// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/SkipSongPartsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Per-track skip ranges (intro/outro/skits) via Esperanto (spicetify GPL-3.0 parity)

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
val skipSongPartsPatch = bytecodePatch(
    name = "Skip song parts (Intro/Outro/Custom ranges)",
    description = "Mark custom [start, end] skip ranges on any song inside Spotify X0R to automatically jump over long intros, skits, or silent outros via Esperanto ContextPlayer (never touches ads or DRM; live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.SKIP_SONG_PARTS)
        ensureCosmosBridgeHooked()
    }
}
