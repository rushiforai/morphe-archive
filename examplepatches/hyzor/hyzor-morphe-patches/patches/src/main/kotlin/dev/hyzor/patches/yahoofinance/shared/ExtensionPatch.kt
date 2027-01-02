/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0.
 */

package dev.hyzor.patches.yahoofinance.shared

import app.morphe.patcher.patch.patch
import dev.hyzor.patches.yahoofinance.shared.Constants.EXTENSION_FILE

/**
 * Folds the Yahoo Finance extension DEX into the app before the feature patches run. All
 * feature patches call into it, and the file is merged once even when several are selected.
 */
internal val yahoofinanceExtensionPatch = patch {
    extendWith(EXTENSION_FILE)
}
