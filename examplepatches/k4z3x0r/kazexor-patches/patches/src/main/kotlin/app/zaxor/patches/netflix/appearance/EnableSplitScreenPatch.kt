/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/EnableSplitScreenPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Allow Android split-screen multi-window

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import org.w3c.dom.Element

@Suppress("unused")
val enableSplitScreenPatch = patch(
    name = "Enable split-screen multi-window",
    description = "Sets android:resizeableActivity=\"true\" on Netflix's application and player activities so split-screen and freeform windows work on all devices. [Patch-time]",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.ENABLE_SPLIT_SCREEN)

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Netflix: AndroidManifest.xml missing <application> element.")
            application.setAttribute("android:resizeableActivity", "true")

            val activities = application.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val act = activities.item(i) as? Element ?: continue
                val name = act.getAttribute("android:name")
                val cur = act.getAttribute("android:resizeableActivity")
                if (cur == "false" || name.contains("PlayerActivity", ignoreCase = true)) {
                    act.setAttribute("android:resizeableActivity", "true")
                }
            }
        }
    }
}
