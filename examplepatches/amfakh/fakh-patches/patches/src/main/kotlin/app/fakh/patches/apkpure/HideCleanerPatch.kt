/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.apkpure.shared.Constants.COMPATIBILITY_APKPURE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

@Suppress("unused")
val hideCleanerPatch = resourcePatch(
    name = "Hide cleaner",
    description = "Removes the junk cleaner card and the Battery Saver, App Cleaner, Large Files and More Functions shortcuts from the Me page.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APKPURE)
    category("Ads")

    execute {
        // The card and the four shortcuts are siblings in one container, so hiding it removes them together. The page
        // makes the container visible again in code, so it is also given no height, which clips what it holds.
        val paths = listOf("res/layout/my_page_header.xml", "res/layout-v22/my_page_header.xml")
        paths.forEach { decode(it) }
        paths.forEach { path ->
            document(path).use { xml ->
                val cleaner = xml.getElementsByTagName("*").let { nodes ->
                    (0 until nodes.length).map { nodes.item(it) as Element }
                        .singleOrNull { it.getAttribute("android:id") == "@id/my_clean_root" }
                } ?: throw PatchException("APKPure: the cleaner container was not found in $path.")
                cleaner.setAttribute("android:visibility", "gone")
                cleaner.setAttribute("android:layout_height", "0dp")
            }
        }
    }
}
