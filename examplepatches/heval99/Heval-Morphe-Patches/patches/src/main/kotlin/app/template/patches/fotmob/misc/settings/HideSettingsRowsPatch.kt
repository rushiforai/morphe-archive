package app.template.patches.fotmob.misc.settings

import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobActivityHooksPatch
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch

internal const val SETTINGS_ROWS = "Lapp/template/extension/fotmob/SettingsRows;"

internal val HIDE_SETTINGS_ROWS = HevalFeature(
    id = "fotmob.hide_settings_rows",
    name = "Hide social and advertising rows",
    description = "Hides the social media and advertising rows on FotMob's Settings screen.",
    category = FotMobControlsCategory.DISPLAY,
)

// A Patch settings feature (2026-11-29, 242), extension-only: the activity hooks (registered from
// FotMobApp.onCreate by fotMobActivityHooksPatch) call SettingsRows.onResumed, which sets the
// settings rows with the ids layout_social and layout_advertise_with_us (resolved by name) to GONE
// while the switch is on. The registered switch is what turns it on.
@Suppress("unused")
val hideSettingsRowsPatch = fotMobControls.featurePatch(
    HIDE_SETTINGS_ROWS,
    dependencies = setOf(fotMobActivityHooksPatch),
) {
    // Loud failure when extensions/fotmob.mpe lacks the class.
    classDefBy(SETTINGS_ROWS)
}
