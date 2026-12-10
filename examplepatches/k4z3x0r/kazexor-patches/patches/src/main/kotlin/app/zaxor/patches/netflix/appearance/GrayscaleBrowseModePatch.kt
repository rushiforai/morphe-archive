/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/GrayscaleBrowseModePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Widevine-L1-safe late-night grayscale browse filter

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.ensureApplicationOnCreateHooked
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val grayscaleBrowseModePatch = bytecodePatch(
    name = "Grayscale late-night browse mode",
    description = "Applies a GPU hardware-layer monochrome filter on Netflix browse screens for calmer late-night scrolling, automatically disabled in PlayerActivity so cinema colors and Widevine L1 video surfaces remain 100% untouched. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.GRAYSCALE_BROWSE_MODE)
        ensureApplicationOnCreateHooked()
    }
}
