package app.zaxor.patches.spotify.system

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SYSTEM
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val spotifyStorageCacheCleanerPatch = bytecodePatch(
    name = "Storage & cache diagnostics cleaner",
    description = "Safely measures and clears temporary image/UI caches inside Spotify X0R without ever touching login tokens or offline downloaded tracks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_SYSTEM)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.STORAGE_CACHE_CLEANER)
    }
}
