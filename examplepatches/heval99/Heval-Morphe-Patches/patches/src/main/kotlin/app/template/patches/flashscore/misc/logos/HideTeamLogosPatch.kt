package app.template.patches.flashscore.misc.logos

import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.flashscore.shared.ForcedConfigValue
import app.template.patches.flashscore.shared.forceRemoteConfigValues
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch

private const val LOGOS_HELPER_NAME = "morpheTeamLogosGet"

// The app's own participant-logo switch: a "1"/"0" boolean whose default is the resource
// config_participant_logo_enabled ("1"), which the server value overrides (26.12.1). Its readers are
// the ImageLoaderView participant ("team") image loader and one image-request constructor.
private const val PARTICIPANT_LOGO_ENABLED = "PARTICIPANT_LOGO_ENABLED"

internal val HIDE_TEAM_LOGOS = HevalFeature(
    id = "flashscore.hide_team_logos",
    name = "Hide team logos",
    description = "Hides team logos and player photos.",
    category = FlashscoreControlsCategory.LISTS,
    // The config value is read once when the app builds its config.
    restartRequired = true,
)

/**
 * The app's own participant-logo switch answers false while the Patch settings switch is on. Manager
 * default off: the logos stay unless the user picks the patch; the registered default stays on, so
 * the switch starts on once the patch is selected.
 */
@Suppress("unused")
val hideTeamLogosPatch = flashscoreControls.featurePatch(HIDE_TEAM_LOGOS, default = false) {
    forceRemoteConfigValues(
        patchName = "Hide team logos",
        helperName = LOGOS_HELPER_NAME,
        forced = mapOf(PARTICIPANT_LOGO_ENABLED to ForcedConfigValue.FALSE),
        required = setOf(PARTICIPANT_LOGO_ENABLED),
        gates = mapOf(PARTICIPANT_LOGO_ENABLED to HIDE_TEAM_LOGOS.id),
    )
}
