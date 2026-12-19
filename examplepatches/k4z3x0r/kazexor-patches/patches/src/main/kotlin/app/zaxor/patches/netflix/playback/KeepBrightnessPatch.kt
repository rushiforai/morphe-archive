/*
 * Portions derived from https://github.com/semicoloncolonel/mobile-morphe-patches (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/KeepBrightnessPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / KazeXor brightness override guard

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

internal fun applyKeepBrightness() {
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
