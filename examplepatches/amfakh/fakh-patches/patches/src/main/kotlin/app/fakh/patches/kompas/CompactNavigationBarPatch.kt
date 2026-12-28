/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.kompas

import app.fakh.patches.kompas.shared.Constants.COMPATIBILITY_KOMPAS
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

/** Sets compact dimensions on the main navigation bar while letting labels and system insets determine its final height. */
@Suppress("unused")
val compactNavigationBarPatch = patch(
    name = "Compact navigation bar",
    description = "Reduces the height, icon size and space between icons and labels in the navigation bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_KOMPAS)
    category("Navigation bar")

    execute {
        decode("res/layout/activity_main.xml")
        document("res/layout/activity_main.xml").use { layout ->
            val bars = layout.getElementsByTagName("com.google.android.material.bottomnavigation.BottomNavigationView")
            val bar = (0 until bars.length).map { bars.item(it) as Element }.singleOrNull {
                it.getAttribute("android:id") == "@id/bottom_nav"
            } ?: throw PatchException("Kompas: main navigation bar not found.")
            bar.setAttribute("android:minHeight", "54dp")
            bar.setAttribute("app:itemIconSize", "22dp")
            bar.setAttribute("app:itemPaddingTop", "6dp")
            bar.setAttribute("app:itemPaddingBottom", "6dp")
            bar.setAttribute("app:activeIndicatorLabelPadding", "0dp")
        }
    }
}
