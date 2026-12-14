package dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3

internal const val EMOJI_KITCHEN_BROWSE_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.emoji_kitchen_browse"

internal val gboardEmojiKitchenBrowseFeatureMarkerPatch = resourcePatch(
    description = "Mark the independently selected Emoji Kitchen browse feature.",
) {
    compatibleWith(gboardCompatibility18_8_3())

    finalize {
        applyFeatureMarker(EMOJI_KITCHEN_BROWSE_FEATURE_MARKER)
    }
}
