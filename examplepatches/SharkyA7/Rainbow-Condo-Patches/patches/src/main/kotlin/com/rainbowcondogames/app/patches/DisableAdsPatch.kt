package com.rainbowcondogames.app.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.rainbowcondogames.app.patches.shared.Constants.COMPATIBILITY_RAINBOW_CONDO

/**
 * Patch 1: Disable ads entirely by making getsAds() always return false
 *
 * This patches the static method GameAds.getsAds(String, String) to immediately
 * return false (0), meaning "no ads for anyone".
 *
 * This is the cleanest approach - the ad system initializes but getsAds()
 * returns false so show() is never called.
 */
@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable Ads Completely",
    description = "Makes GameAds.getsAds() always return false. No ads for any user.",
    default = true
) {
    compatibleWith(COMPATIBILITY_RAINBOW_CONDO)

    execute {
        GetsAdsFingerprint.method.addInstructions(
            0, // Insert at the very beginning of the method
            """iconst_0
ireturn""".trimIndent()
        )
    }
}