package app.template.patches.onecricket.misc.icon

import app.template.patches.shared.Constants.COMPATIBILITY_ONECRICKET
import app.template.patches.shared.misc.icon.themedIconPatch

// Themed icon pilot (2026-12-19): the launcher icon's foreground is a one-colour vector, so it doubles as the
// monochrome layer. See themedIconPatch.
@Suppress("unused")
val oneCricketThemedIconPatch = themedIconPatch(COMPATIBILITY_ONECRICKET)
