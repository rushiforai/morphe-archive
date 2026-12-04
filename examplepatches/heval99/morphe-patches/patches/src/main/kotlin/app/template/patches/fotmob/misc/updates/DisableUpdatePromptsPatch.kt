package app.template.patches.fotmob.misc.updates

import app.morphe.patcher.patch.PatchException
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.remoteconfig.AppUpdateConfigFingerprint
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.fotmob.controls.hevalNullConfigObject

internal val DISABLE_UPDATE_PROMPTS = HevalFeature(
    id = "fotmob.disable_update_prompts",
    name = "Disable update prompts",
    description = "Stops FotMob from asking you to update the app.",
    category = FotMobControlsCategory.POPUPS,
)

// A Patch settings feature (2026-11-29, 242): on by default. The Remote Config reader of the
// "app_update_android" value answers null, FotMob's own "no app update object, not checking for
// updates" path (MainActivity.onCreate is its only caller). Off, the reader runs its stock code.
@Suppress("unused")
val disableUpdatePromptsPatch = fotMobControls.featurePatch(DISABLE_UPDATE_PROMPTS) {
    val reader = AppUpdateConfigFingerprint.method
    if (reader.implementation == null) {
        throw PatchException("FotMob app update config reader has no implementation")
    }
    reader.hevalNullConfigObject(DISABLE_UPDATE_PROMPTS.id, "Lcom/fotmob/models/AppUpdate;")
}
