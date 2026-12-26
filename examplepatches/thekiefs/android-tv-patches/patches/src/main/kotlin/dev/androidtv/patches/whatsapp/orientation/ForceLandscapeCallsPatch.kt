package dev.androidtv.patches.whatsapp.orientation

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import dev.androidtv.patches.whatsapp.shared.Constants

/**
 * Keep the call screen in landscape so calls use the full width of the TV.
 *
 * `VoipActivityV2.A0W()` treats a TV as a non-large-screen device and requests portrait. Replace the
 * result of the orientation mapping with `SCREEN_ORIENTATION_LANDSCAPE` (0) so the call activity
 * stays landscape for the whole call. App code is otherwise unchanged.
 *
 * The patch is intentionally limited to WhatsApp 2.27.1.71 (version code 270107149).
 */
@Suppress("unused")
val forceLandscapeCallsPatch = patch(
    name = "Use landscape in calls",
    description = "Forces the WhatsApp call screen to landscape so calls fill the width of Android TV instead of rotating to portrait.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val orientationResultIndex = VoipActivityOrientationFingerprint.instructionMatches[0].index + 1
        VoipActivityOrientationFingerprint.method.replaceInstruction(
            orientationResultIndex,
            "const/4 v1, 0x0",
        )
    }
}
