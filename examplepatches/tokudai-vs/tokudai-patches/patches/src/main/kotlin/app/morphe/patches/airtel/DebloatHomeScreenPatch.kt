/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.morphe.patches.airtel

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

private val airtelCompatibility = Compatibility(
    packageName = "com.myairtelapp",
    name = "Airtel",
)

@Suppress("unused")
val debloatHomeScreenPatch = patch(
    name = "Debloat home screen",
    description = "Removes promotional cards, finance/loan widgets, OTT banners, and loan/FD/card search hints from the home screen.",
) {
    compatibleWith(airtelCompatibility)
    dependsOn(layoutSanitizerPatch)

    execute {
        AirtelLayoutSanitizer.debloatHome = true
    }
}
