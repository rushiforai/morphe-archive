/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.prompts

import app.morphe.patcher.patch.patch
import dev.hyzor.patches.imdb.shared.Constants.IMDB
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.util.returnEarly

/**
 * Hides the "Like the IMDb app?" dialog that asks the user to rate the app on Google Play.
 * Both conditions `show()` checks are forced false, so it takes its own "not now" branch
 * (`onDismissed`) and the remaining startup dialogs still run.
 */
@Suppress("unused")
val hideRatingPromptPatch = patch(
    name = "Hide rating prompt",
    description = "Hides the \"Like the IMDb app?\" dialog that asks you to rate the app on Google Play.",
    default = true,
) {
    compatibleWith(IMDB)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        // Take show()'s own "not now" branch: it calls onDismissed and the startup carries on.
        ShouldAlwaysShowFingerprint.method.returnEarly(false)
        WantToShowFingerprint.method.returnEarly(false)
    }
}
