package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val gboardRowSwipeUndoPatch = bytecodePatch(
    name = "Row Swipe Undo & Redo",
    description = "Adds horizontal left/right swipe gestures on the 2nd (A-L) and 3rd (Z-M) " +
        "keyboard rows to Undo (or Delete previous word, Flexboard style) and Redo via Gboard's " +
        "native Undo engine with Android editor fallback. Leaves Top-Row Swipe, Shift, " +
        "Backspace, Spacebar, and long-press popups untouched. Verified on Gboard 18.5.4 " +
        "(current GboardWu target); newer versions are best-effort and unverified.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        gboardRowSwipeUndoResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.ROW_SWIPE_UNDO)
    }
}
