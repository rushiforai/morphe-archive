package dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardHideLongPressAccentsFeatureMarkerPatch = resourcePatch(
    description = "Marks Hide Long-Press Accents as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(HIDE_LONG_PRESS_ACCENTS_FEATURE_MARKER_NAME)
    }
}

private const val HIDE_LONG_PRESS_ACCENTS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.hide_long_press_accents"
