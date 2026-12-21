package dev.jason.gboardpatches.patches.gboard.features.typingstats

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardTypingStatsFeatureMarkerPatch = resourcePatch(
    description = "Marks Typing Statistics & Typo Analyze as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(TYPING_STATS_FEATURE_MARKER_NAME)
    }
}

private const val TYPING_STATS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.typing_stats"
