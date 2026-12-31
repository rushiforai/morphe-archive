/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gphotos.patches.theme

import app.gphotos.patches.shared.Constants.COMPATIBILITY_GPHOTOS
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * The dark theme's page and bar colours, by their Material names: the fixed ones and the wallpaper ("dynamic") ones
 * newer Android uses. Each has "dark" in its name, so the light theme never reads them. Cards use the "high" surface
 * colours, which are left alone and stay a shade lighter than the black.
 */
private val DARK_SURFACE = Regex(
    "(gm|gm3|m3|google)_" +
        "(sys_color_(dynamic_)?dark|legacy_sys_color_dark|dark_default_color|dark_legacy_color)_" +
        "(background|surface|surface_dim|surface_container|surface_container_low|surface_container_lowest)",
)

private const val BLACK = "#ff000000"

@Suppress("unused")
val photosAmoledBlackPatch = resourcePatch(
    name = "AMOLED black (Google Photos)",
    description = "Pure black instead of dark grey in dark mode; cards stay a shade lighter. The light theme is " +
        "not changed.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GPHOTOS)
    category("Appearance")
    dependsOn(
        app.loki.patches.universal.menuPatch,
        app.loki.patches.universal.menuFlagPatch("app.loki.menu.photosamoled"),
    )

    execute {
        val directories = get("res").listFiles { file -> file.isDirectory && file.name.startsWith("values") }
            ?: emptyArray()
        var changed = 0
        for (directory in directories) {
            // Some configurations are decoded on demand, so the file is opened rather than asked whether it exists.
            runCatching {
                document("res/${directory.name}/colors.xml").use { document ->
                    val colors = document.getElementsByTagName("color")
                    for (index in 0 until colors.length) {
                        val color = colors.item(index) as? Element ?: continue
                        if (!DARK_SURFACE.matches(color.getAttribute("name"))) continue
                        color.textContent = BLACK
                        changed++
                    }
                }
            }
        }
        if (changed == 0) throw PatchException("Google Photos' dark colours were not found - unsupported version")
    }
}
