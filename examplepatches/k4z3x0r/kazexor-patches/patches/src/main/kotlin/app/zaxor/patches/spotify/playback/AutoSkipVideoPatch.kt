// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/AutoSkipVideoPatch.kt
// Derived from DesmondNdunda/Nightwave (GPL-3.0).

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
val autoSkipVideoPatch = bytecodePatch(
    name = "Auto-skip music videos",
    description = "Automatically skips non-ad music video items for uninterrupted audio-only playback (opt-in, live toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureCosmosBridgeHooked()
        markSpotifyFeatureApplied(SpotifyFeatureId.AUTO_SKIP_VIDEO)
    }
}
