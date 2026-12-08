package dev.hyzor.patches.notesnook.misc.extension

import app.morphe.patcher.patch.patch
import dev.hyzor.patches.notesnook.shared.Constants.EXTENSION_FILE

/**
 * Folds the extension DEX into the app before the feature patches run. Both features call
 * into it, and the file is merged once even when both are selected.
 */
internal val notesnookExtensionPatch = patch {
    extendWith(EXTENSION_FILE)
}
