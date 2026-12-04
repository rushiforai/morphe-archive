package app.template.patches.mp3tagger.nags

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MP3TAGGER

@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Hides the rate-the-app prompt.",
) {
    compatibleWith(COMPATIBILITY_MP3TAGGER)

    execute {
        // The review request returns before it stores the time or starts the Play review flow.
        ReviewRequestFingerprint.method.returnEarly()
    }
}
