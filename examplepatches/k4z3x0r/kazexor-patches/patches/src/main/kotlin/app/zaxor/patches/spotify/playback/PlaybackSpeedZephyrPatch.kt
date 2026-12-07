// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/PlaybackSpeedZephyrPatch.kt
// Pure bytecode enablement of Spotify's built-in android-zephyr song speed menu flags (zero native binary blobs).
// Inspired by miercolesv/miercolesv-patches (GPL-3.0).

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
val playbackSpeedZephyrPatch = bytecodePatch(
    name = "Native song speed menu (Zephyr)",
    description = "Enables Spotify's built-in android-zephyr song playback speed menu flags cleanly in bytecode (no native binary modifications).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.PLAYBACK_SPEED_ZEPHYR)
        val a = hookRemoteConfigBooleanFlag("enabled", "shouldEnableZephyrSpeed", scopeHint = "android-zephyr")
        val b = hookRemoteConfigBooleanFlag("track_context_menu_enabled", "shouldEnableZephyrSpeed", scopeHint = "android-zephyr")
        if (!a && !b) {
            Logger.getLogger("SpotifyZephyr").warning("android-zephyr flags not matched in this Spotify build.")
        }
    }
}
