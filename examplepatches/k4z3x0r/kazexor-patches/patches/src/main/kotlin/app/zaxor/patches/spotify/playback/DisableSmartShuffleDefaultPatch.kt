// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/DisableSmartShuffleDefaultPatch.kt
// Kotlin / Morphe Patcher 2.7 / Version-resilient Disable Smart Shuffle default (zero hardcoded Lp/*)
// Inspired by dunecache/oyasumi-patches (GPL-3.0), upgraded to structural resolution & runtime switch.

package app.zaxor.patches.spotify.playback

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlag
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val disableSmartShuffleDefaultPatch = bytecodePatch(
    name = "Disable Smart Shuffle default",
    description = "Prevents Smart Shuffle from activating as the default shuffle mode on playlists and Liked Songs, keeping your queue order clean.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.DISABLE_SMART_SHUFFLE_DEFAULT)
        val liked = hookRemoteConfigBooleanFlag("smart_shuffle_as_default_for_liked_songs", "shouldAllowSmartShuffleDefault")
        val playlist = hookRemoteConfigBooleanFlag("smart_shuffle_as_default_for_playlist", "shouldAllowSmartShuffleDefault")
        if (!liked && !playlist) {
            throw PatchException("Spotify: Could not locate Smart Shuffle default remote-config flags.")
        }
    }
}
