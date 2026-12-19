package com.rainbowcondogames.app.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.rainbowcondogames.app.patches.shared.Constants.COMPATIBILITY_RAINBOW_CONDO

/**
 * Patch 2: Prevent ad loading by making mightShow() always return false
 *
 * This patches the static method GameAds.mightShow(Context, String, String) to immediately
 * return false (0), meaning "ads will never be shown".
 *
 * This is even earlier than Patch 1 - it prevents the ad system from even initializing.
 * The getsAds() HTTP call is never made.
 */
@Suppress("unused")
val preventAdLoadingPatch = patch(
    name = "Prevent Ad Loading",
    description = "Makes GameAds.mightShow() always return false. Ad system never initializes.",
    default = false
) {
    compatibleWith(COMPATIBILITY_RAINBOW_CONDO)

    execute {
        MightShowFingerprint.method.addInstructions(
            0, // Insert at the very beginning of the method
            """iconst_0
ireturn""".trimIndent()
        )
    }
}