/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/DisplayAndRefreshSuitePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Consolidated display, refresh rate & typography suite

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val displayAndRefreshSuitePatch = patch(
    name = "120Hz Refresh, Thermal Governor & Browse Typography",
    description = "Locks 120Hz refresh rate with thermal throttling governor, late-night grayscale browse filter, and custom browse typography scale.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.APP_REFRESH_RATE)
        markNetflixFeatureApplied(NetflixFeatureId.NF_THERMAL_PLAYBACK_GOVERNOR)
        markNetflixFeatureApplied(NetflixFeatureId.GRAYSCALE_BROWSE_MODE)
        markNetflixFeatureApplied(NetflixFeatureId.CUSTOM_BROWSE_FONT_SCALE)
    }
}
