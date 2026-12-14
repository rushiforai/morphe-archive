/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/PlayerGesturesSuitePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Consolidated player gestures, seek & touch lock

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val playerGesturesSuitePatch = patch(
    name = "MX Brightness/Volume Swipes, Seek & Touch Lock",
    description = "Vertical brightness/volume swipes, horizontal swipe-to-seek, custom double-tap & volume-key seek, and 1-tap child touch lock.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.PLAYER_SWIPE_GESTURES)
        markNetflixFeatureApplied(NetflixFeatureId.HORIZONTAL_SWIPE_SEEK)
        applyCustomSeekStep(15)
        markNetflixFeatureApplied(NetflixFeatureId.VOLUME_KEY_SEEK)
        markNetflixFeatureApplied(NetflixFeatureId.PLAYER_TOUCH_LOCK)
    }
}
