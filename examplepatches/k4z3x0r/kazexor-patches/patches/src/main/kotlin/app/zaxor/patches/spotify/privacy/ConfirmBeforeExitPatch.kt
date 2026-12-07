// patches/src/main/kotlin/app/zaxor/patches/spotify/privacy/ConfirmBeforeExitPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Double-back press to exit confirmation

package app.zaxor.patches.spotify.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PRIVACY
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureMainActivityInputHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val confirmBeforeExitPatch = bytecodePatch(
    name = "Double-back to exit",
    description = "Prevents accidental exits by requiring two Back button presses within 2 seconds on the root Spotify screen (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PRIVACY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.CONFIRM_BEFORE_EXIT)
        ensureMainActivityInputHooked()
    }
}
