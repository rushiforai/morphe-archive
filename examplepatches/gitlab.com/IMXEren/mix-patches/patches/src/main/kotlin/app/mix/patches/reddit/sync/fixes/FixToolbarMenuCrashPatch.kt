/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.fixes

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val TOOLBAR_MENU_STYLE = "MaterialTopSheet"
private const val EDGE_TO_EDGE = "enableEdgeToEdge"

/** Sync removes the sheet behavior from its toolbar menus, which the edge-to-edge insets listener needs. */
@Suppress("unused")
val fixToolbarMenuCrashPatch = patch(
    name = "Fix toolbar menu crash",
    description = "Fixes the crash when opening the sort and More actions menus from the toolbar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        document("res/values/styles.xml").use { document ->
            val styles = document.getElementsByTagName("style")
            val menuStyle = (0 until styles.length).map { styles.item(it) as Element }
                .single { it.getAttribute("name") == TOOLBAR_MENU_STYLE }
            menuStyle.appendChild(document.createElement("item").apply {
                setAttribute("name", EDGE_TO_EDGE)
                textContent = "false"
            })
        }
    }
}
