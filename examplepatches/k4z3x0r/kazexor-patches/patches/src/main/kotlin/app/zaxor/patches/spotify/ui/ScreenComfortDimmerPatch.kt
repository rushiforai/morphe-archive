// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/ScreenComfortDimmerPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Keep Screen Awake, OLED Night Dimmer & Warm Blue-Light Tint

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val screenComfortDimmerPatch = bytecodePatch(
    name = "Screen comfort & OLED night dimmer",
    description = "Adds foreground Keep Screen Awake, ultra-low OLED night brightness dimmer (1%-60%), and warm night blue-light tint overlay (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.SCREEN_COMFORT_DIMMER)
    }
}
