package dev.jason.gboardpatches.patches.gboard.features.textshortcuts

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardTextShortcutsFeatureMarkerPatch = resourcePatch(
    description = "Marks Text Shortcuts as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(TEXT_SHORTCUTS_FEATURE_MARKER_NAME)
    }
}

private const val TEXT_SHORTCUTS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.text_shortcuts"
