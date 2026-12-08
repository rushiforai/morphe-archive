// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/HideNpvCommentsPollsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Hide Now Playing & Episode Comments and Polls Cards (opt-in)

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
val hideNpvCommentsPollsPatch = bytecodePatch(
    name = "Hide Now Playing comments & polls",
    description = "Hides comment cards and interactive episode polls in Now Playing and episode pages via native RemoteConfig flags for a distraction-free player (opt-in, restart-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_NPV_COMMENTS_POLLS)
        val a = hookRemoteConfigBooleanFlag(
            "enable_comments_card",
            "shouldShowNpvCommentsOrPolls",
            scopeHint = "android-feature-podcast-episode",
        )
        val b = hookRemoteConfigBooleanFlag(
            "should_show_polls_feature_in_episode_page",
            "shouldShowNpvCommentsOrPolls",
            scopeHint = "android-libs-podcast-interactivity-polls",
        )
        if (!a && !b) {
            Logger.getLogger("SpotifyHideComments").warning("Comments/Polls RemoteConfig flags not found in this build.")
        }
    }
}
