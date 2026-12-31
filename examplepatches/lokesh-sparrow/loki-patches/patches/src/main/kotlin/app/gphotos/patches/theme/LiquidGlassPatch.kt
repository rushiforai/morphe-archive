/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gphotos.patches.theme

import app.gphotos.patches.shared.Constants.COMPATIBILITY_GPHOTOS
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val photosLiquidGlassPatch = bytecodePatch(
    name = "Liquid Glass (Google Photos)",
    description = "The bottom bar as glass that blurs and bends the photos behind it, shrinks on scroll, with sliders.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GPHOTOS)
    category("Appearance")
    dependsOn(
        app.loki.patches.universal.menuPatch,
        app.loki.patches.universal.menuFlagPatch("app.loki.menu.liquidglass"),
    )
}
