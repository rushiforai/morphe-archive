/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.voidcaller.patches.menu

import app.morphe.patcher.patch.*
import app.voidcaller.patches.shared.Constants

val voidcallerMenuPatch = bytecodePatch(
    name = "Voidcaller menu integration",
    description = "Registers Voidcaller menu flags for Jigar Morphe status reporting.",
) {
    compatibleWith(Constants.COMPATIBILITY_VOIDCALLER)
    execute {
        // Menu flags are recorded by dependent feature patches.
    }
}
