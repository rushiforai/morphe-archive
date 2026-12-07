// patches/src/main/kotlin/app/zaxor/patches/spotify/privacy/VolumeKeyTrackSkipPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Long-press Volume Up/Down to skip tracks in foreground

package app.zaxor.patches.spotify.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PRIVACY
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureCosmosBridgeHooked
import app.zaxor.patches.spotify.shared.ensureMainActivityInputHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val volumeKeyTrackSkipPatch = bytecodePatch(
    name = "Long-press volume keys to skip tracks",
    description = "Long-press Volume Up for Next Track and Volume Down for Previous Track while Spotify is open (live toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PRIVACY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.VOLUME_KEY_TRACK_SKIP)
        ensureCosmosBridgeHooked()
        ensureMainActivityInputHooked()
    }
}
