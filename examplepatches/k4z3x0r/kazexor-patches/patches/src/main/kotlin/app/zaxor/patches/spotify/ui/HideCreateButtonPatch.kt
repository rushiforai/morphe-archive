// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/HideCreateButtonPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Hide "+ Create" bottom navbar button via native RemoteConfig flags

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.hookBooleanPrefRepositoryInitialValue
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlag
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import java.util.logging.Logger

@Suppress("unused")
val hideCreateButtonPatch = bytecodePatch(
    name = "Hide '+ Create' navbar button",
    description = "Hides the bottom navigation '+ Create' button and AI Create entry point via native RemoteConfig flags and preference repository hooks for a cleaner Home/Search/Library navigation bar (opt-in, restart-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_CREATE_BUTTON)
        val a = hookBooleanPrefRepositoryInitialValue(
            "create_button_enabled",
            "shouldShowCreateButton",
            runtimeFlowWrapperMethod = "wrapCreateButtonFlow",
        )
        val b = hookRemoteConfigBooleanFlag(
            "create_menu_entry_point_enabled",
            "shouldShowCreateButton",
            scopeHint = "android-feature-ai-playlist-configuration",
        )
        val c = hookRemoteConfigBooleanFlag("luc_create_menu_enabled", "shouldShowCreateButton")
        if (!a && !b && !c) {
            Logger.getLogger("SpotifyHideCreate").warning("Create button RemoteConfig flags not found in this build.")
        }
    }
}
