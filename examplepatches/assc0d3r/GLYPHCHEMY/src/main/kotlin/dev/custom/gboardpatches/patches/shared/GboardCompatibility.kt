package dev.custom.gboardpatches.patches.shared

import app.morphe.patcher.patch.Compatibility
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release

/**
 * Encarnian patches compatibility for Gboard 18.8.x.
 *
 * Delegates to GLYPHCHEMY's [gboardCompatibility18_8Release] which covers both
 * 18.8.1 and 18.8.3 release uploads. This keeps encarnian patches gated to the same
 * audited target set as other 18.8-line features.
 */
internal val GBOARD_COMPATIBILITY: Compatibility = gboardCompatibility18_8Release()
