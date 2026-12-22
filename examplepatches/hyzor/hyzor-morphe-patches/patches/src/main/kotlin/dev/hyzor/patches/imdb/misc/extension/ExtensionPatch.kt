/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.misc.extension

import app.morphe.patcher.patch.patch
import dev.hyzor.patches.imdb.shared.Constants.EXTENSION_FILE

/** Folds the IMDb extension DEX into the app before the GmsCore support patch runs. */
internal val imdbExtensionPatch = patch {
    extendWith(EXTENSION_FILE)
}
