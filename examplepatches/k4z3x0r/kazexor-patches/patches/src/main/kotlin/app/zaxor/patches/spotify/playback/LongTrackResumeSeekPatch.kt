// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/LongTrackResumeSeekPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Long-Track Auto-Resume Bookmarks & Custom Relative Seek Jump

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
val longTrackResumeSeekPatch = bytecodePatch(
    name = "Long-track resume & custom seek jump",
    description = "Automatically bookmarks and resumes long mixes, DJ sets, and live tracks (>=10 min configurable) with 60-entry LRU persistence and one-tap -30s / -10s / +10s / +30s seek jump controls (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LONG_TRACK_RESUME_SEEK)
        ensureCosmosBridgeHooked()
    }
}
