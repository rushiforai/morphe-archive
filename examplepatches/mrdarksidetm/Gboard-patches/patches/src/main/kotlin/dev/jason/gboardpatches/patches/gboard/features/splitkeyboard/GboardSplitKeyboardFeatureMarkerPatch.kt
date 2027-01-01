package dev.jason.gboardpatches.patches.gboard.features.splitkeyboard

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardSplitKeyboardFeatureMarkerPatch = resourcePatch(
    description = "Mark the Split keyboard feature as applied to the target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(SPLIT_KEYBOARD_FEATURE_MARKER)
    }
}

internal const val SPLIT_KEYBOARD_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.split_keyboard"
