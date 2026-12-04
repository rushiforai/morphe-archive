package dev.jason.gboardpatches.patches.gboard.features.keyeffects

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardCustomSoundsFeatureMarkerPatch = resourcePatch(
    description = "Marks Custom Key Press Sounds (Keys Cafe-inspired) as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(CUSTOM_SOUNDS_FEATURE_MARKER_NAME)
    }
}

private const val CUSTOM_SOUNDS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.custom_key_sounds"
