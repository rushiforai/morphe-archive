/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/KeepBrightnessPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor brightness override guard

package app.zaxor.patches.netflix.playback

import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder.VoidGuardSpec
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder.bindMatchingVoidMethods
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.morphe.patcher.patch.patch

private const val LAYOUT_PARAMS_TYPE = "Landroid/view/WindowManager\$LayoutParams;"

@Suppress("unused")
val keepBrightnessPatch = patch(
    name = "Preserve System Screen Brightness",
    description = "Prevents Netflix from overriding your system brightness level.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.KEEP_BRIGHTNESS)
        bindMatchingVoidMethods(
            description = "WindowManager.LayoutParams.screenBrightness writer",
            spec = VoidGuardSpec(
                runtimePredicateMethod = "shouldKeepBrightness",
                bypassLabel = "kazexor_allow_brightness",
            ),
        ) { _, method ->
            method.paramTypeStrings() == listOf("Landroid/content/Context;", "F") &&
                NetflixPolicyBinder.writesInstanceField(method, LAYOUT_PARAMS_TYPE, "screenBrightness")
        }
    }
}
