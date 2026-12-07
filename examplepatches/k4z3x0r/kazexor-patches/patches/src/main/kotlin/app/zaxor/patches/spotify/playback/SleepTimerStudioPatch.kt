// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/SleepTimerStudioPatch.kt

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
val sleepTimerStudioPatch = bytecodePatch(
    name = "Sleep timer dial & fade-out",
    description = "Adds a bilingual circular Sleep Timer dial (5–180 min) with quick presets, end-of-current-track mode, +5 min extend, and smooth 30s fade-out.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureCosmosBridgeHooked()
        markSpotifyFeatureApplied(SpotifyFeatureId.SLEEP_TIMER_STUDIO)
    }
}
