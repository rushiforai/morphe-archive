// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/EnableVocalRemovalPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Unlock native Sing-Along vocal removal RemoteConfig flags (opt-in)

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
val enableVocalRemovalPatch = bytecodePatch(
    name = "Enable Sing-Along vocal removal",
    description = "Unlocks Spotify's native Sing-Along karaoke vocal removal & mask RemoteConfig flags where supported by your track and account (opt-in, restart-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.ENABLE_VOCAL_REMOVAL)
        val a = hookRemoteConfigBooleanFlag(
            "enable_vocal_removal",
            "shouldEnableVocalRemoval",
            scopeHint = "android-libs-singalong",
        )
        val b = hookRemoteConfigBooleanFlag(
            "enable_vocal_removal_mask_v2",
            "shouldEnableVocalRemoval",
            scopeHint = "android-lyrics-vocal-removal-core",
        )
        if (!a && !b) {
            Logger.getLogger("SpotifyVocalRemoval").warning("Sing-Along vocal removal RemoteConfig flags not found in this build.")
        }
    }
}
