/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/DisablePauseTimeoutPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor pause-timeout guard

package app.zaxor.patches.netflix.playback

import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder.VoidGuardSpec
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder.bindMatchingVoidMethods
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.stringConstants
import app.morphe.patcher.patch.patch

@Suppress("unused")
val disablePauseTimeoutPatch = patch(
    name = "Disable Player Pause Timeout",
    description = "Prevents the player from exiting back to browse after being paused for a long time.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DISABLE_PAUSE_TIMEOUT)
        bindMatchingVoidMethods(
            description = "Pause-timeout cleanupExit runnable",
            spec = VoidGuardSpec(
                runtimePredicateMethod = "shouldDisablePauseTimeout",
                bypassLabel = "kazexor_keep_pause_timeout",
            ),
        ) { _, method ->
            method.name == "run" &&
                method.parameterTypes.isEmpty() &&
                "pauseTimeout calling cleanupExit" in method.stringConstants()
        }
    }
}
