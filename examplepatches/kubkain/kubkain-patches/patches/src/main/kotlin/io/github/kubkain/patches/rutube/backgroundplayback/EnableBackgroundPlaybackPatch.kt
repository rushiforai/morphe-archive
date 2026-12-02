package io.github.kubkain.patches.rutube.backgroundplayback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import io.github.kubkain.patches.rutube.shared.Constants.COMPATIBILITY_RUTUBE

@Suppress("unused")
val enableBackgroundPlaybackPatch = bytecodePatch(
    name = "Enable background playback",
    description = "Keeps audio and video playing after the app leaves the " +
        "foreground, which the app otherwise reserves for paying subscribers.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_RUTUBE)

    execute {
        // Make the availability check say background playback is allowed.
        //
        // Think of this as the targeted version of "Unlock subscription features":
        // instead of claiming the whole account is subscribed, it overrides just this
        // single check. The method weighs both the user's own setting and the
        // subscription flag, and forcing its result covers both, so you do not have to
        // be signed in or flip anything in the app settings.
        //
        // If backgrounding still halts playback after this, the rule is enforced on
        // the server and nothing done here on the client will move it.
        BackgroundPlaybackAvailableFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
