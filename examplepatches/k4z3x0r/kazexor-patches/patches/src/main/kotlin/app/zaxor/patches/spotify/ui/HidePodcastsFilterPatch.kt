// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/HidePodcastsFilterPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Live-toggleable podcast & audiobook shelf filter (non-ad only)

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureCosmosBridgeHooked
import app.zaxor.patches.spotify.shared.ensureHomeSectionFilterHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val hidePodcastsFilterPatch = bytecodePatch(
    name = "Hide podcasts & audiobooks shelves",
    description = "Filters podcast and audiobook shelves out of Home recommendations for a pure music-focused feed (live toggleable; never alters ad placements).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_PODCASTS_FILTER)
        ensureHomeSectionFilterHooked()
        ensureCosmosBridgeHooked()
    }
}
