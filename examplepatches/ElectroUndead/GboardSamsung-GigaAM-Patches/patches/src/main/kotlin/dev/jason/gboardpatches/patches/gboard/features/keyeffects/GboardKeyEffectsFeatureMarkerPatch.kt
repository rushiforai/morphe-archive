package dev.jason.gboardpatches.patches.gboard.features.keyeffects

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardKeyEffectsFeatureMarkerPatch = resourcePatch(
    description = "Marks Key Press Visual Effects (Keys Cafe-inspired) as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(KEY_EFFECTS_FEATURE_MARKER_NAME)
    }
}

private const val KEY_EFFECTS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.key_press_effects"
