// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/KeepRepeatOnePatch.kt
// Inspired by spicetify/morphe-patches (GPL-3.0).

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
val keepRepeatOnePatch = bytecodePatch(
    name = "Keep Repeat One across track changes",
    description = "Preserves Repeat One mode automatically when switching tracks manually.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureCosmosBridgeHooked()
        markSpotifyFeatureApplied(SpotifyFeatureId.KEEP_REPEAT_ONE)
    }
}
