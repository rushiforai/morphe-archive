// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/BlockCoverImagesPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Live-toggleable Minimal Data Saver (cover image decode filter)
// Derived from menipdf-svg/Spotify-patch (GPL-3.0), upgraded to an opt-in live switch.

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureMediaFilterHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val blockCoverImagesPatch = bytecodePatch(
    name = "Minimal data saver (Block cover images)",
    description = "Optionally skips decoding downloaded cover art and banners for ultra-low-bandwidth or distraction-free listening (live toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.BLOCK_COVER_IMAGES)
        ensureMediaFilterHooked()
    }
}
