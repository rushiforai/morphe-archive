package dev.jason.gboardpatches.patches.gboard.features.keyeffects

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release

internal val gboardCustomKeySoundsFeatureMarkerPatch = resourcePatch(
    description = "Adds the Custom Key Sounds settings marker.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    finalize {
        applyFeatureMarker(CUSTOM_KEY_SOUNDS_FEATURE_MARKER_NAME)
    }
}

private const val CUSTOM_KEY_SOUNDS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.custom_key_sounds"

