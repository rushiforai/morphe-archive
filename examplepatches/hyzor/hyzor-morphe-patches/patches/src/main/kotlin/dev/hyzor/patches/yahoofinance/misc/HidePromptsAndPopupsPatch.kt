/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0.
 */

package dev.hyzor.patches.yahoofinance.misc

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.yahoofinance.shared.Constants.YAHOO_FINANCE

// The app's prompts and pop-ups, one option each. Each part is a dependency that runs only
// when its option is on.
@Suppress("unused")
val hidePromptsAndPopupsPatch: Patch = patch(
    name = "Hide prompts and pop-ups",
    description = "Hides the prompts and pop-ups you choose in the patch options.",
) {
    compatibleWith(YAHOO_FINANCE)
    dependsOn(hidePopupsPatch, spoofCertificateHeaderPatch)

    booleanOption(
        key = "popUps",
        default = true,
        title = "Pop-ups",
        description = "Removes the rating and feedback requests, announcements, tours, coach marks, and " +
            "tooltips. Privacy and consent screens still show.",
    )
}
