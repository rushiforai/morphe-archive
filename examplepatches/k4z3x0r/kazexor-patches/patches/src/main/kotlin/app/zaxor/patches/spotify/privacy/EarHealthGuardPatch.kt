// patches/src/main/kotlin/app/zaxor/patches/spotify/privacy/EarHealthGuardPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Headphone High-Volume Exposure & Safe Listening Guard (opt-in)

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
val earHealthGuardPatch = bytecodePatch(
    name = "Ear health & safe listening guard",
    description = "Monitors continuous high-volume headphone/Bluetooth/USB playback (>=80%) and alerts or gently steps down volume (-15%) after your configured safe listening limit (opt-in, live toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PRIVACY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.EAR_HEALTH_GUARD)
        ensureCosmosBridgeHooked()
    }
}
