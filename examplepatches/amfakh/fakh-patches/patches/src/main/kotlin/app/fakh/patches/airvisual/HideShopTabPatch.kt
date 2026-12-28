/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.airvisual

import app.fakh.patches.airvisual.shared.Constants.COMPATIBILITY_AIRVISUAL
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

@Suppress("unused")
val hideShopTabPatch = resourcePatch(
    name = "Hide Shop tab",
    description = "Removes the Shop tab from the navigation bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_AIRVISUAL)
    category("Navigation bar")

    execute {
        decode("res/menu/menu_bottom_navigation.xml")
        document("res/menu/menu_bottom_navigation.xml").use { xml ->
            val items = xml.getElementsByTagName("item")
            val shop = (0 until items.length).map { items.item(it) as Element }
                .singleOrNull { it.getAttribute("android:id") == "@id/menu_shop" }
                ?: throw PatchException("AirVisual: Shop navigation item not found.")
            shop.parentNode.removeChild(shop)
        }
    }
}
