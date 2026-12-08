// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/QueuePlaylistPowerToolsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Unlock Swipe-to-Play-Next, Automix, Waveform Minimap & Playlist History

package app.zaxor.patches.spotify.playback

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlag
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import java.util.logging.Logger

@Suppress("unused")
val queuePlaylistPowerToolsPatch = bytecodePatch(
    name = "Queue swipe, Automix & playlist history",
    description = "Unlocks Spotify's native Swipe-to-Play-Next in Queue, Swipe-to-Queue, Automix track order menu, Waveform minimap immediate snapping, Playlist editing history, and Sort by Recently Played (restart-toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.QUEUE_PLAYLIST_POWER_TOOLS)
        val hits = listOf(
            hookRemoteConfigBooleanFlag(
                "is_swipe_to_play_next_in_queue_enabled",
                "shouldEnableQueuePowerTools",
                scopeHint = "android-feature-nowplaying-queue-bottom-sheet",
            ),
            hookRemoteConfigBooleanFlag(
                "swipe_to_queue_enabled",
                "shouldEnableQueuePowerTools",
                scopeHint = "android-feature-recents-config",
            ),
            hookRemoteConfigBooleanFlag(
                "playlist_history_enabled",
                "shouldEnableQueuePowerTools",
                scopeHint = "android-system-playlist-editing-history",
            ),
            hookRemoteConfigBooleanFlag(
                "restore_playlist_history_labels_enabled",
                "shouldEnableQueuePowerTools",
                scopeHint = "android-system-playlist-editing-history",
            ),
            hookRemoteConfigBooleanFlag(
                "automix_track_order_context_menu_enabled",
                "shouldEnableQueuePowerTools",
                scopeHint = "android-list-ux-platform-consumers-mixing-contextmenuitems-automix",
            ),
            hookRemoteConfigBooleanFlag(
                "waveform_minimap_immediate_snapping_enabled",
                "shouldEnableQueuePowerTools",
                scopeHint = "android-playlist-curation-mats-impl",
            ),
            hookRemoteConfigBooleanFlag(
                "enable_sortby_recently_played",
                "shouldEnableQueuePowerTools",
                scopeHint = "android-libs-your-episodes-flags",
            ),
        ).count { it }
        if (hits == 0) {
            Logger.getLogger("SpotifyQueuePowerTools").warning("No Queue/Automix/History RemoteConfig flags found in this build.")
        }
    }
}
