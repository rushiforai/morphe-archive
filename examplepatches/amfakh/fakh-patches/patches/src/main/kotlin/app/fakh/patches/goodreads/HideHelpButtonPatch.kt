/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.goodreads

import app.fakh.patches.goodreads.shared.Constants.COMPATIBILITY_GOODREADS
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

@Suppress("unused")
val hideHelpButtonPatch = resourcePatch(
    name = "Hide Help button",
    description = "Removes the Help button from the More menu.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOODREADS)
    category("Layout")

    execute {
        // Phones and tablets have their own copy of the sheet.
        val layouts = decode("res/layout*/more_menu_sheet_dialog.xml")
        if (layouts.isEmpty()) throw PatchException("Goodreads: the More menu layout was not found.")
        layouts.forEach { path ->
            document(path.toString()).use { document ->
                val elements = document.getElementsByTagName("*")
                val all = (0 until elements.length).map { elements.item(it) as Element }
                // The button stays in the layout, out of the grid that places the others.
                val button = all.firstOrNull { it.getAttribute("android:id").endsWith("/btn_help") }
                    ?: throw PatchException("Goodreads: the Help button was not found in $path.")
                button.setAttribute("android:visibility", "gone")

                val grid = all.firstOrNull { "btn_help" in it.getAttribute("app:constraint_referenced_ids") }
                    ?: throw PatchException("Goodreads: the Help button is not in the grid of $path.")
                grid.setAttribute(
                    "app:constraint_referenced_ids",
                    grid.getAttribute("app:constraint_referenced_ids")
                        .split(",")
                        .map(String::trim)
                        .filter { it != "btn_help" }
                        .joinToString(","),
                )
            }
        }
    }
}
