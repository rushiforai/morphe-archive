package dev.jason.gboardpatches.patches.gboard.features.expressivekeyboard

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal const val EXPRESSIVE_KEYBOARD_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.expressive_keyboard"

internal val gboardExpressiveKeyboardFeatureMarkerPatch = resourcePatch(
    description = "Marks that Expressive Keyboard support is patched into the target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { applyFeatureMarker(EXPRESSIVE_KEYBOARD_FEATURE_MARKER) }
}
