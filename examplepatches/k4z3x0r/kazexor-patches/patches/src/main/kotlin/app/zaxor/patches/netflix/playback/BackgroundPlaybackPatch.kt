/*
 * Portions derived from https://github.com/semicoloncolonel/mobile-morphe-patches (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/BackgroundPlaybackPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / KazeXor background playback policy

package app.zaxor.patches.netflix.playback

import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder.bindTrailingBooleanFieldInConstructors
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.morphe.patcher.patch.patch

@Suppress("unused")
val backgroundPlaybackPatch = patch(
    name = "Background Audio Playback",
    description = "Keeps audio playing in the background with optional Auto-Pause on Screen Off.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.BACKGROUND_PLAYBACK)
        bindTrailingBooleanFieldInConstructors(
            toStringMarker = ", allowBackgroundPlayback=",
            runtimeTransformMethod = "shouldAllowBackgroundPlayback",
            description = "EntrypointConfiguration.allowBackgroundPlayback",
        )
    }
}
