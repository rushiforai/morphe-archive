// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/LyricsStudioComfortPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Fullscreen Lyrics keep-awake + native track-swipe enablement

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlag
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val lyricsStudioComfortPatch = bytecodePatch(
    name = "Fullscreen Lyrics Comfort & Track Swipe",
    description = "Keeps the screen awake automatically on Fullscreen Lyrics and enables Spotify's native fullscreen lyrics track switching (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LYRICS_STUDIO_COMFORT)
        hookRemoteConfigBooleanFlag(
            "enable_fullscreen_track_change",
            "shouldEnableLyricsTrackSwipe",
            scopeHint = "android-libs-lyrics",
        )
    }
}
