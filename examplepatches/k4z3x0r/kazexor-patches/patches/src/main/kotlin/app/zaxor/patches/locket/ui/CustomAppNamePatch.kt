/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/ui/CustomAppNamePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Opt-in custom launcher app label for Locket

package app.zaxor.patches.locket.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import org.w3c.dom.Element

/**
 * Sets a custom launcher display name on `AndroidManifest.xml`'s `<application android:label>`
 * without altering the package name or breaking Firebase requests. Opt-in (`default = false`).
 */
@Suppress("unused")
val customAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes Locket's home-screen launcher name (for example 'Locket X0R' or 'Locket Gold') without changing the package ID. [Patch-time opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val appName by stringOption(
        key = "appName",
        default = "Locket X0R",
        title = "Launcher app name",
        description = "Custom display name shown under the Locket icon on your home screen.",
        required = true,
    ) { value -> !value.isNullOrBlank() && value.trim().length <= 40 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CUSTOM_APP_NAME)

        val resolved = appName?.trim()
            ?.takeIf { it.isNotEmpty() && it.length <= 40 }
            ?: throw PatchException("App name must be between 1 and 40 characters.")

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application> element.")
            application.setAttribute("android:label", resolved)
            // Also rewrite explicit android:label on launcher <activity> and <activity-alias> entries
            // so custom app icons / launchers never display the stock "Locket" label instead.
            for (tag in listOf("activity", "activity-alias")) {
                val nodes = application.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    if (el.hasAttribute("android:label")) {
                        el.setAttribute("android:label", resolved)
                    }
                }
            }
        }
    }
}
