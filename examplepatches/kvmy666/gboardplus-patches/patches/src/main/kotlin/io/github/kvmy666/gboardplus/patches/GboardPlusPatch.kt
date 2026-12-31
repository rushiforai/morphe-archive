package io.github.kvmy666.gboardplus.patches

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import io.github.kvmy666.gboardplus.patches.shared.Constants

/**
 * The single user-facing Gboard+ patch.
 *
 * It executes nothing itself: it is the umbrella that pulls in every internal stage patch, so a
 * Morphe host lists one "Gboard+" entry instead of the internal implementation split.
 */
val gboardPlusPatch: Patch = patch(
    name = "Gboard+",
    description = "Adds Gboard+ to Gboard: a row of toolbar buttons, clipboard history, a trackpad, " +
        "select tools, undo, and a Gboard+ settings screen inside Gboard's settings.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(
        p0ExtensionPatch,
        p0ShapeValidationPatch,
        p0SignatureBypassPatch,
        p0ImeOverridesPatch,
        p1LifecyclePatch,
        p1SettingsPatch,
        p1SettingsHostPatch,
        p2IconsPatch,
    )
}
