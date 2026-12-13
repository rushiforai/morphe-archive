/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/CustomAppNamePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Customize Netflix launcher label

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import org.w3c.dom.Element

@Suppress("unused")
val customAppNamePatch = patch(
    name = "Netflix custom app name",
    description = "[Opt-In] • Changes Netflix's launcher display label (default: Netflix Aurora) at patch time",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val appName by stringOption(
        key = "appName",
        default = "Netflix Aurora",
        title = "App name",
        description = "Custom application label shown in the Android launcher.",
        required = true,
    ) { !it.isNullOrBlank() }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.CUSTOM_APP_NAME)
        val label = appName?.trim()?.takeUnless { it.isEmpty() } ?: "Netflix Aurora"

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Netflix: AndroidManifest.xml missing <application> element.")
            application.setAttribute("android:label", label)
        }
    }
}
