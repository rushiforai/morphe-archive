// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/ShakeControlsPatch.kt

package app.zaxor.patches.spotify.playback

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val shakeControlsPatch = bytecodePatch(
    name = "Shake phone to skip or pause",
    description = "Foreground-only accelerometer gesture to skip to Next Track or toggle Play/Pause with configurable sensitivity (opt-in, zero background drain).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.SHAKE_CONTROLS)
    }
}
