/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/** The promo blocks of the Me page, as the layout that holds each one and its id. */
private val promoBlocks = listOf(
    "my_page_business.xml" to "@id/my_page_game_loop_ll",
).flatMap { (file, id) -> listOf("res/layout", "res/layout-v22").map { "$it/$file" to id } }

internal val hideMePromosPatch = resourcePatch {
    execute {
        // The page may show a block again in code, so it is also given no height, which clips what it holds.
        promoBlocks.forEach { (path, id) ->
            decode(path)
            document(path).use { xml ->
                val nodes = xml.getElementsByTagName("*")
                val block = (0 until nodes.length).map { nodes.item(it) as Element }
                    .singleOrNull { it.getAttribute("android:id") == id }
                    ?: throw PatchException("APKPure: $id was not found in $path.")
                block.setAttribute("android:visibility", "gone")
                block.setAttribute("android:layout_height", "0dp")
            }
        }
    }
}
