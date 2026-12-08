package dev.jason.gboardpatches.patches.gboard.features.keyeffects

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release

internal val gboardKeyEffectsFeatureMarkerPatch = resourcePatch(
    description = "Adds the Key Press Visual Effects settings marker.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    finalize {
        applyFeatureMarker(KEY_EFFECTS_FEATURE_MARKER_NAME)
    }
}

private const val KEY_EFFECTS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.key_press_effects"

