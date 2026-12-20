/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Allow multi-window mode (split-screen / pop-up) for Locket.

package me.toidicakhia.patches.locket.fixes

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.shared.option.choiceOption
import org.w3c.dom.Document
import org.w3c.dom.Element

internal val VALID_MULTI_WINDOW_ORIENTATIONS = setOf("portrait", "sensorPortrait", "unspecified")

/** Config flags an activity must declare to survive multi-window resizes and fold/density changes without being recreated. */
internal val MULTI_WINDOW_CONFIG_CHANGES = listOf(
    "screenSize",
    "smallestScreenSize",
    "screenLayout",
    "orientation",
    "density",
    "fontScale",
)

internal fun isValidMultiWindowOrientation(value: String?): Boolean =
    value?.trim() in VALID_MULTI_WINDOW_ORIENTATIONS

/** Unions [existing] configChanges with the multi-window flags, preserving order and dropping duplicates. */
internal fun mergeMultiWindowConfigChanges(existing: String?): String {
    val merged = linkedSetOf<String>()
    existing.orEmpty().split("|").map { it.trim() }.filter { it.isNotEmpty() }.forEach { merged += it }
    merged += MULTI_WINDOW_CONFIG_CHANGES
    return merged.joinToString("|")
}

private fun isLocketMainActivity(name: String?): Boolean =
    name == "com.locket.app.MainActivity" || name == "MainActivity" || name?.endsWith(".MainActivity") == true

/**
 * Marks the app and every activity resizeable, and configures the main activity for
 * multi-window: applies [orientation] (keeping portrait by default so Locket's in-place
 * camera rotation works without OS landscape recreation), drops its aspect-ratio caps,
 * and unions the config changes needed so resizing (split-screen divider drags, pop-up
 * windows, fold/density changes) does not recreate the activity. Returns true when a
 * main activity was updated.
 */
internal fun applyMultiWindowToManifest(doc: Document, orientation: String): Boolean {
    val normalized = orientation.trim()
    require(normalized in VALID_MULTI_WINDOW_ORIENTATIONS) { "Invalid orientation '$orientation'." }

    (doc.getElementsByTagName("application").item(0) as? Element)
        ?.setAttribute("android:resizeableActivity", "true")

    var updated = false
    for (tag in listOf("activity", "activity-alias")) {
        val elements = doc.getElementsByTagName(tag)
        for (i in 0 until elements.length) {
            val element = elements.item(i) as? Element ?: continue
            element.setAttribute("android:resizeableActivity", "true")

            val isMain = isLocketMainActivity(element.getAttribute("android:name")) ||
                    isLocketMainActivity(element.getAttribute("android:targetActivity"))
            if (!isMain) continue

            element.setAttribute("android:screenOrientation", normalized)
            element.removeAttribute("android:maxAspectRatio")
            element.removeAttribute("android:minAspectRatio")
            element.setAttribute(
                "android:configChanges",
                mergeMultiWindowConfigChanges(element.getAttribute("android:configChanges")),
            )
            updated = true
        }
    }
    return updated
}

@Suppress("unused")
val locketMultiWindowPatch = resourcePatch(
    name = "Allow multi-window mode",
    description = "Enables split-screen and pop-up/freeform windows for Locket by marking the app " +
            "resizeable in AndroidManifest.xml, removing MainActivity's aspect-ratio caps, and " +
            "handling resize and density configuration changes without restarting the activity. " +
            "Keeps MainActivity in portrait by default while allowing split-screen/pop-up resizing " +
            "(switch Orientation to follow system Auto-Rotate if you want landscape). Camera " +
            "layouts may look cramped in very small windows. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.SYSTEM)

    val orientationMode by choiceOption(
        key = "orientationMode",
        default = "portrait",
        values = mapOf(
            "Keep portrait (Recommended)" to "portrait",
            "Sensor portrait (allows upside-down)" to "sensorPortrait",
            "Follow system Auto-Rotate (landscape)" to "unspecified",
        ),
        title = "Orientation",
        description = "Android screenOrientation value applied to MainActivity.",
        validator = { isValidMultiWindowOrientation(it) },
    )

    execute {
        val mode = orientationMode.trim()
        val updated = document("AndroidManifest.xml").use { manifest ->
            applyMultiWindowToManifest(manifest, mode)
        }

        if (!updated) {
            throw PatchException("Could not find MainActivity in AndroidManifest.xml to update for multi-window mode.")
        }
    }
}
