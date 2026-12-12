package dev.jason.gboardpatches.patches.gboard.features.customsettings

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

// undo_max_chunk is a Long Phenotype flag; the runtime returns 0 with the stock result's type so
// Lomn;->g() does not throw ClassCastException. Upstream dropped undo_suppress_app_pattern in
// v1.0.48: setting undo_max_chunk alone hides the Undo/Redo chips without a second flag.
internal val gboardCustomSettingsUndoFlagPatch = gboardFlagFamilyFeaturePatch(
    description = "Apply the undo_max_chunk override through the audited flag-family getter.",
    feature = GboardFlagFamilyFeature.CUSTOMSETTINGS_UNDO_MAX_CHUNK,
)

internal val gboardCustomSettingsEmojiColumnsFlagPatch = gboardFlagFamilyFeaturePatch(
    description = "Apply the emoji_picker_columns override through the audited flag-family getter.",
    feature = GboardFlagFamilyFeature.CUSTOMSETTINGS_EMOJI_PICKER_COLUMNS,
)

