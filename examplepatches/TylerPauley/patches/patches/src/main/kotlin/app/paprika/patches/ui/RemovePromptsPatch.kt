package app.paprika.patches.ui

import app.morphe.patcher.patch.patch
import app.paprika.patches.shared.Constants
import app.paprika.patches.shared.IlKit

/**
 * Two prompts interrupt normal use:
 *
 * - `SalePrompt.ShowIfDue` runs on every activity resume and, when Play reports a sale
 *   phase, opens the full-screen offer sheet. With the premium patch the sheet is already
 *   unreachable because the prompt bails out unless the plan is Free, so this patch is
 *   what keeps the prompt away when only the UI patches are selected.
 * - `PurchaseManager.ShouldShowReviewPrompt` opens the in-app review banner after a saved
 *   web import. It is rewritten to return false.
 */
@Suppress("unused")
val removePromptsPatch = patch(
    name = "Remove promo and review prompts",
    description = "Skips the sale prompt and the in-app review prompt.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_PAPRIKA4)

    execute {
        IlKit.patchAssemblies(
            listOf(
                IlKit.replaceBody(
                    assembly = Constants.APP_ASSEMBLY,
                    namespace = "Paprika.Android.Billing",
                    type = "SalePrompt",
                    method = "ShowIfDue",
                    code = IlKit.returnVoid,
                ),
                IlKit.replaceBody(
                    assembly = Constants.APP_ASSEMBLY,
                    namespace = "Paprika.Android.Billing",
                    type = "PurchaseManager",
                    method = "ShouldShowReviewPrompt",
                    code = IlKit.returnFalse,
                ),
            ),
        )
    }
}
