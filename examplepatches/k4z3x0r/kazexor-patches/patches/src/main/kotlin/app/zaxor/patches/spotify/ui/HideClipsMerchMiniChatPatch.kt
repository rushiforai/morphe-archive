// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/HideClipsMerchMiniChatPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Hide Short Clips, Artist Merch Shelves & Floating MiniChat AI (opt-in)

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureHomeSectionFilterHooked
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlag
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import java.util.logging.Logger

@Suppress("unused")
val hideClipsMerchMiniChatPatch = bytecodePatch(
    name = "Hide short clips, merch & MiniChat AI",
    description = "Hides short-form music/audiobook clips, clip notes, artist merch shelves, and floating MiniChat AI widgets via native RemoteConfig flags and R8-immune Home section filtering while never suppressing ads (opt-in, restart-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_CLIPS_MERCH_MINICHAT)
        ensureHomeSectionFilterHooked()
        val hits = listOf(
            hookRemoteConfigBooleanFlag(
                "music_clips_enabled",
                "shouldShowClipsMerchOrMiniChat",
                scopeHint = "android-entity-segments",
            ),
            hookRemoteConfigBooleanFlag(
                "audiobook_clips_enabled",
                "shouldShowClipsMerchOrMiniChat",
                scopeHint = "android-entity-segments",
            ),
            hookRemoteConfigBooleanFlag(
                "clip_notes_enabled",
                "shouldShowClipsMerchOrMiniChat",
                scopeHint = "android-entity-segments",
            ),
            hookRemoteConfigBooleanFlag(
                "prompted_playlist_merchandizing_enabled",
                "shouldShowClipsMerchOrMiniChat",
                scopeHint = "android-feature-search",
            ),
            hookRemoteConfigBooleanFlag(
                "minichat_enabled",
                "shouldShowClipsMerchOrMiniChat",
                scopeHint = "android-martini-flags",
            ),
            hookRemoteConfigBooleanFlag(
                "minichat_bottom_placement_enabled",
                "shouldShowClipsMerchOrMiniChat",
                scopeHint = "android-martini-flags",
            ),
            hookRemoteConfigBooleanFlag(
                "minichat_agent_icon_animation_enabled",
                "shouldShowClipsMerchOrMiniChat",
                scopeHint = "android-martini-flags",
            ),
            hookRemoteConfigBooleanFlag(
                "minichat_thinking_glow_enabled",
                "shouldShowClipsMerchOrMiniChat",
                scopeHint = "android-martini-flags",
            ),
        ).count { it }
        if (hits == 0) {
            Logger.getLogger("SpotifyHideClipsMerch").warning("Clips/Merch/MiniChat RemoteConfig flags not found in this build.")
        }
    }
}
