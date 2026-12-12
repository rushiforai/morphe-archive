package dev.jason.gboardpatches.patches.gboard.features.customsettings

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardCustomSettingsFeatureMarkerPatch = resourcePatch(
    description = "Mark the Custom Settings screen as available in the Gboard Patches settings.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(CUSTOM_SETTINGS_FEATURE_MARKER)
    }
}

internal const val CUSTOM_SETTINGS_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.custom_settings"
