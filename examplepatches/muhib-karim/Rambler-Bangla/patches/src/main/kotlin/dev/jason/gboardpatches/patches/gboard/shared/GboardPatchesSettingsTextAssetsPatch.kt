package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardPatchesSettingsTextAssetsPatch = resourcePatch(
    description = "複製 Patches settings 二進位多語系字串表到 target APK。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { copyIndexedBundledAssets("gboard-settings-text", "assets/gboard-settings-text", "Settings text") }
}
