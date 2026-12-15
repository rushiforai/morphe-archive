package app.template.patches.flashscore.misc.broadcasting

import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.flashscore.shared.ForcedConfigValue
import app.template.patches.flashscore.shared.forceRemoteConfigValues
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch

private const val TV_LISTINGS_HELPER_NAME = "morpheTvListingsGet"

// The app's own switch for the TV listings on match pages (a "1"/"0" boolean; in
// 26.12.1 the match-detail configuration's broadcastingEnabled).
private const val DETAIL_BROADCASTING_ENABLE = "DETAIL_BROADCASTING_ENABLE"

internal val HIDE_TV_LISTINGS = HevalFeature(
    id = "flashscore.hide_tv_listings",
    name = "Hide TV listings",
    description = "Hides TV listings on match pages.",
    category = FlashscoreControlsCategory.MATCH_PAGE,
    // The config value is read once when the app builds its config.
    restartRequired = true,
)

/**
 * The app's own broadcasting switch answers false while the Patch settings switch is on. Manager
 * default off like Hide match polls; the registered default stays on, so the switch starts on once
 * the patch is selected.
 */
@Suppress("unused")
val hideTvListingsPatch = flashscoreControls.featurePatch(HIDE_TV_LISTINGS, default = false) {
    forceRemoteConfigValues(
        patchName = "Hide TV listings",
        helperName = TV_LISTINGS_HELPER_NAME,
        forced = mapOf(DETAIL_BROADCASTING_ENABLE to ForcedConfigValue.FALSE),
        required = setOf(DETAIL_BROADCASTING_ENABLE),
        gates = mapOf(DETAIL_BROADCASTING_ENABLE to HIDE_TV_LISTINGS.id),
    )
}
