package app.morphe.patches.ltlk

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val removeCaptchaPatch = bytecodePatch(
    name = "Remove captcha",
    description = "Removes the pattern captcha shown on the ending screen, including its loading delay.",
    default = true,
) {
    compatibleWith(ltlkCompatibility)

    execute {
        // The ending screen only shows the captcha while he.j.C() (the pattern key the server
        // sent through he.j.X) is not empty. Always storing an empty key keeps it hidden.
        CaptchaPatternKeySetterFingerprint.method.addInstructions(
            0,
            """
                const-string p1, ""
            """,
        )

        // Where the captcha used to appear the app showed a loading overlay (BaseBindingActivity.J0)
        // and waited for patternCaptchaSet to return the pattern image. Nothing is shown with the
        // captcha removed, so skip the request and the loading overlay.
        EndingRequestCaptchaPatternFingerprint.method.addInstructions(0, "return-void")
    }
}
