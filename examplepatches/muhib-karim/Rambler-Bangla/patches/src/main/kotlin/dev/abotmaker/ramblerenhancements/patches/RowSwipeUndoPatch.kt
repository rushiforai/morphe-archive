package dev.abotmaker.ramblerenhancements.patches

@Suppress("unused")
val gboardRowSwipeUndoPatch = ramblerFeaturePatch(
    name = "Row Swipe Undo & Redo",
    description = "Adds horizontal left/right swipe gestures on the 2nd (A-L) and 3rd (Z-M) " +
        "keyboard rows to Undo (or Delete previous word, Flexboard style) and Redo via Gboard's " +
        "native Undo engine with Android editor fallback. Leaves Top-Row Swipe, Shift, " +
        "Backspace, Spacebar, and long-press popups untouched. Verified on Gboard 18.5.4 " +
        "(current GboardWu target); newer versions are best-effort and unverified.",
    feature = RamblerFeature.ROW_SWIPE_UNDO,
    gboardRowSwipeUndoResourcePatch,
)
