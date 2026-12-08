// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/EnableLyricsTranslationPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Unlock native Lyrics & Transcript Translation RemoteConfig flags

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlag
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import java.util.logging.Logger

@Suppress("unused")
val enableLyricsTranslationPatch = bytecodePatch(
    name = "Enable lyrics & transcript translation",
    description = "Unlocks Spotify's native lyrics translation, read-along transcript translation, and translated lyrics request sharing flags via version-resilient RemoteConfig hooks (restart-toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.ENABLE_LYRICS_TRANSLATION)
        val hits = listOf(
            hookRemoteConfigBooleanFlag(
                "enable_translation",
                "shouldEnableLyricsTranslation",
                scopeHint = "android-feature-transcript-npv",
            ),
            hookRemoteConfigBooleanFlag(
                "enable_transcript_translation",
                "shouldEnableLyricsTranslation",
                scopeHint = "android-read-along-list",
            ),
            hookRemoteConfigBooleanFlag(
                "enable_translated_lyrics_request_sharing",
                "shouldEnableLyricsTranslation",
                scopeHint = "android-feature-lyrics-repository",
            ),
        ).count { it }
        if (hits == 0) {
            Logger.getLogger("SpotifyLyricsTranslation").warning("Lyrics translation RemoteConfig flags not found in this build.")
        }
    }
}
