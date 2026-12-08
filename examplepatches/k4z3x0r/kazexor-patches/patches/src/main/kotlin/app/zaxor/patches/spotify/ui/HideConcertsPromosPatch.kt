// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/HideConcertsPromosPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Declutter Concerts & Live Events carousels/nudges via native RemoteConfig flags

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

@Suppress("unused")
val hideConcertsPromosPatch = bytecodePatch(
    name = "Hide Concerts & Live Events cards",
    description = "Declutters concert carousels, event-day banners, ConcertCampaign/LiveEvent Home shelves, and concert share-card nudges via native RemoteConfig flags and HomeStructure filtering (opt-in).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_CONCERTS_PROMOS)
        ensureHomeSectionFilterHooked()
        hookRemoteConfigBooleanFlag("enable_carousel_element", "shouldShowConcertsPromos", scopeHint = "android-libs-concerts-properties")
        hookRemoteConfigBooleanFlag("purchased_event_day_card_enabled", "shouldShowConcertsPromos", scopeHint = "android-libs-concerts-properties")
        hookRemoteConfigBooleanFlag("reserved_share_card_nudge_enabled", "shouldShowConcertsPromos", scopeHint = "android-libs-concerts-properties")
    }
}
