/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.splitwise.patches.theme

import app.splitwise.patches.shared.Constants.COMPATIBILITY_SPLITWISE
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val splitwiseLiquidGlassPatch = bytecodePatch(
    name = "Liquid Glass (Splitwise)",
    description = "The bottom bar floats as glass that blurs and bends the list behind it, shrinks on scroll, with sliders.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPLITWISE)
    dependsOn(
        app.loki.patches.universal.menuPatch,
        app.loki.patches.universal.menuFlagPatch("app.loki.menu.liquidglass"),
    )
}
