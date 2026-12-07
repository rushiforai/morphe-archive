package app.artur9010.patches.eufymake.popups

import app.artur9010.patches.eufymake.shared.DartSnapshot
import app.artur9010.patches.shared.Constants.COMPATIBILITY_EUFYMAKE
import app.morphe.patcher.patch.patch

/**
 * The CMS popups Anker Make shows over the home screen after launch are fetched from
 * `app/news/get_popups` and reported back through `app/news/popup_record`.
 *
 * The endpoint literal is patched to a path the backend does not serve, so the fetch fails and
 * there is nothing to display. That is deliberately the smallest possible change: the popup
 * model, the dismissal logic and the rest of the CMS traffic (materials, templates, home content)
 * are untouched, and the app already tolerates a failed popup fetch.
 *
 * Verified against `libapp.so` of Anker Make 5.1.0_9454, where the literal occurs exactly once.
 */
private const val POPUP_ENDPOINT = "app/news/get_popups"

/**
 * Same byte length as [POPUP_ENDPOINT], so the AOT snapshot layout stays valid. The backend
 * answers 404 and the app renders no popup.
 */
private const val POPUP_ENDPOINT_REPLACEMENT = "app/news/off_popups"

@Suppress("unused")
val disablePromoPopupsPatch = patch(
    name = "Remove promotional popups",
    description = "Stops the CMS popups the app shows over the home screen after launch. " +
        "The news center, firmware notices and the rest of the CMS content keep working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EUFYMAKE)

    execute {
        DartSnapshot.replaceLiterals(
            appName = "Anker Make",
            version = "5.1.0_9454",
            replacements = mapOf(POPUP_ENDPOINT to POPUP_ENDPOINT_REPLACEMENT),
        )
    }
}
