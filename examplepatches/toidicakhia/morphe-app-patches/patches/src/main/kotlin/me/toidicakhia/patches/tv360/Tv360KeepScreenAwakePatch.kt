package me.toidicakhia.patches.tv360

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.TV360_COMPATIBILITY

private const val HELPER = "Lme/toidicakhia/extension/tv360/Tv360Helper;"

/**
 * Adds FLAG_KEEP_SCREEN_ON whenever `HomeBoxActivity` resumes so browsing
 * and playback are not interrupted by the display timeout. The call is
 * prepended to the real onResume body restored by the PairIP bypass patch.
 */
@Suppress("unused")
val tv360KeepScreenAwakePatch = patch(
    name = "Keep screen awake",
    description = "Keeps the screen on while TV360 is open so playback is not interrupted by the display timeout.",
    default = true,
) {
    compatibleWith(TV360_COMPATIBILITY)
    dependsOn(tv360PairIpBypassPatch)
    extendWith("extensions/extension.mpe")

    execute {
        HomeBoxActivityOnResumeFingerprint.matchSingle().method.addInstructions(
            0,
            "invoke-static {p0}, $HELPER->keepScreenOn(Landroid/app/Activity;)V",
        )
    }
}
