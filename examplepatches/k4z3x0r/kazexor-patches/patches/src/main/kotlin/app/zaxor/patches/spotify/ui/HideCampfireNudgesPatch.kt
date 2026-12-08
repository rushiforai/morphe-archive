// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/HideCampfireNudgesPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Hide Spotify Campfire Chat & Annoying UI Nudges (opt-in)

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
val hideCampfireNudgesPatch = bytecodePatch(
    name = "Hide Campfire chat & UI nudges",
    description = "Hides Spotify's in-app Campfire chat sidebar rows, Jam education snackbars, sleep-timer nudges, and XR account-linking nudges via native RemoteConfig flags (opt-in, restart-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_CAMPFIRE_NUDGES)
        val hits = listOf(
            hookRemoteConfigBooleanFlag(
                "campfire_feature_enabled",
                "shouldShowCampfireOrNudge",
                scopeHint = "android-feature-campfire",
            ),
            hookRemoteConfigBooleanFlag(
                "load_sidedrawer_campfire_rows",
                "shouldShowCampfireOrNudge",
                scopeHint = "android-social-sidedrawer",
            ),
            hookRemoteConfigBooleanFlag(
                "jam_education_snackbar_enabled",
                "shouldShowCampfireOrNudge",
                scopeHint = "android-system-smart-shuffle",
            ),
            hookRemoteConfigBooleanFlag(
                "enable_sleeptimer_nudge",
                "shouldShowCampfireOrNudge",
                scopeHint = "android-podcastexperience-sleeptimernudge",
            ),
            hookRemoteConfigBooleanFlag(
                "onboarding_account_linking_nudge_enabled",
                "shouldShowCampfireOrNudge",
                scopeHint = "android-xr-glasses",
            ),
        ).count { it }
        if (hits == 0) {
            Logger.getLogger("SpotifyHideCampfire").warning("Campfire/nudge RemoteConfig flags not found in this build.")
        }
    }
}
