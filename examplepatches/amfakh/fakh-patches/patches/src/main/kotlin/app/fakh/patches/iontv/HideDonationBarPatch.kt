/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.iontv

import app.fakh.patches.iontv.shared.Constants.COMPATIBILITY_IONTV
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Element

/**
 * `ad_sidebar_container` sits under the channel list and holds the Gabung and Saweria buttons plus the promo banner
 * (`img_banner_ad`). The code sets its visibility and its children's on every playlist refresh, so the layout is
 * what stays: a height of 0dp (a plain LinearLayout child, not a ConstraintLayout) clips the children, and
 * `blocksDescendants` keeps the D-pad on a TV from landing on the clipped buttons.
 */
@Suppress("unused")
val hideDonationBarPatch = patch(
    name = "Hide community and donation bar",
    description = "Removes the Gabung and Saweria buttons and the promo banner under the channel list.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IONTV)
    category("Feature")

    execute {
        val layouts = decode("res/layout*/*.xml")
        var edited = 0
        layouts.filter { resourceFile(it).readText().contains("@id/ad_sidebar_container") }.forEach { path ->
            document(path).use { layout ->
                val views = layout.getElementsByTagName("*")
                for (i in 0 until views.length) {
                    val view = views.item(i) as Element
                    if (view.getAttribute("android:id") != "@id/ad_sidebar_container") continue
                    view.setAttribute("android:layout_height", "0.0dip")
                    view.setAttribute("android:descendantFocusability", "blocksDescendants")
                    edited++
                }
            }
        }
        if (edited == 0) throw PatchException("Ion TV: ad_sidebar_container not found in the layouts.")
    }
}
