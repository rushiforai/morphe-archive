package dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8And18_8_3

internal val gboardHideLongPressAccentsFeatureMarkerPatch = resourcePatch(
    description = "Mark Hide Long-Press Accents as included for the shared settings page.",
) {
    // Follows the patch itself, which advertises 18.8.3: a dependency declared for 18.8.1 alone
    // would leave the published patch depending on a build its marker never claims.
    compatibleWith(gboardCompatibility18_8And18_8_3())

    finalize {
        applyFeatureMarker(HIDE_LONG_PRESS_ACCENTS_FEATURE_MARKER)
    }
}

internal const val HIDE_LONG_PRESS_ACCENTS_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.hide_long_press_accents"
