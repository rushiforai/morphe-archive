/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/HorizontalSwipeSeekPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / MX-Player-style horizontal drag-to-seek gesture

package app.zaxor.patches.netflix.playback

import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.morphe.patcher.patch.patch

@Suppress("unused")
val horizontalSwipeSeekPatch = patch(
    name = "Horizontal Swipe-to-Seek Scrubbing",
    description = "Adds MX-Player-style horizontal drag-to-seek scrubbing with accidental-tap guard.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch, playerSwipeGesturesPatch, playerABLoopPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.HORIZONTAL_SWIPE_SEEK)
    }
}
