package dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardHideLongPressAccentsFeatureMarkerPatch = resourcePatch(
    description = "Mark Hide Long-Press Accents as included for the shared settings page.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(HIDE_LONG_PRESS_ACCENTS_FEATURE_MARKER)
    }
}

internal const val HIDE_LONG_PRESS_ACCENTS_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.hide_long_press_accents"
