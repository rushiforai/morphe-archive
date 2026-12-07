// patches/src/main/kotlin/app/zaxor/patches/spotify/privacy/LocalListeningStatsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 100% offline local listening statistics via Cosmos PlayerBridge

package app.zaxor.patches.spotify.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PRIVACY
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureCosmosBridgeHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val localListeningStatsPatch = bytecodePatch(
    name = "Offline local listening statistics",
    description = "Tracks total plays, listening minutes, peak listening hour, and Top 10 songs/artists 100% locally on your device with zero network telemetry (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PRIVACY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LOCAL_LISTENING_STATS)
        ensureCosmosBridgeHooked()
    }
}
