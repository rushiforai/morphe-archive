// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/HdCoverArtSaverPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / HD Cover Art Viewer & Zero-Permission MediaStore Saver

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureCosmosBridgeHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val hdCoverArtSaverPatch = bytecodePatch(
    name = "HD cover art viewer & saver",
    description = "Previews full-resolution public album artwork from official Spotify CDN allowlist and saves directly to Pictures/Spotify X0R via zero-permission MediaStore (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HD_COVER_ART_SAVER)
        ensureCosmosBridgeHooked()
    }
}
