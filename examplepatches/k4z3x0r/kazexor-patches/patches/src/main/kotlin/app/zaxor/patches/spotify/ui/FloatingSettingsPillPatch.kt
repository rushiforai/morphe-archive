// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/FloatingSettingsPillPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Draggable translucent X0R pill (tap: Hub, long-press: Sleep Timer)

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val floatingSettingsPillPatch = bytecodePatch(
    name = "Floating X0R quick-access button",
    description = "Adds a draggable translucent emerald X0R pill to open Spotify X0R Control Hub anytime (long-press opens Sleep Timer directly; live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.FLOATING_SETTINGS_PILL)
    }
}
