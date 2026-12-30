package app.template.patches.ztnnotepad.misc.icon

import app.template.patches.shared.Constants.COMPATIBILITY_ZTNNOTEPAD
import app.template.patches.shared.misc.icon.themedIconPatch

// The launcher icon's foreground is a one-colour vector (checked 2026-12-24), so it doubles as the monochrome
// layer. See themedIconPatch.
@Suppress("unused")
val ztnNotepadThemedIconPatch = themedIconPatch(COMPATIBILITY_ZTNNOTEPAD)
