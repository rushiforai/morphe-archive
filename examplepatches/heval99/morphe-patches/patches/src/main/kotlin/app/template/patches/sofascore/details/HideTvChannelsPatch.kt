package app.template.patches.sofascore.details

import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.previewPicturesPatch
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls

internal val HIDE_TV_CHANNELS = HevalFeature(
    id = "sofascore.hide_tv_channels",
    name = "Hide TV channels",
    description = "Hides where to watch a match and the TV schedule link.",
    category = SofascoreControlsCategory.MATCH_PAGE,
    default = false,
    icon = "eye_off",
)

// A Heval Controls feature, off by default (2026-11-29). The Details tab's TV_CHANNELS module and the
// TV_SCHEDULE quick link are dropped by enum constant name at the two shared hooks (DetailHooks.kt);
// the hooks check the names exist in the app's enums and answer the stock list while the switch is off.
@Suppress("unused")
val hideTvChannelsPatch = sofascoreControls.featurePatch(
    HIDE_TV_CHANNELS,
    name = "Hide TV channels",
    description = "Hides where to watch a match and the TV schedule link.",
    default = true,
    dependencies = setOf(detailModulesHookPatch, quickLinksHookPatch, previewPicturesPatch("sofascore", "hide_tv_channels")),
) {
    // The hooks do the work; nothing to edit here.
}
