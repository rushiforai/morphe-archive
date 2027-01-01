/*
 * Copyright 2026 Save Instants contributors
 *
 * Standalone patch derived from HushGram (https://github.com/SysAdminDoc/HushGram), GPL-3.0.
 */
package app.morphe.patches.instagram.misc.settings

/**
 * The descriptor prefix of this patch's extension. The class index leaves every class under it out
 * of a search, so a finder never matches the extension's own code. (HushGram keeps this constant
 * next to its settings code; here it stands alone.)
 */
internal const val EXTENSION_ROOT = "Lapp/saveinstants/extension/"