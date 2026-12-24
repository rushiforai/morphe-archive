package semicoloncolonel.mobilestream.patches.seveneleven.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.seveneleven.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// ─────────────────────────────────────────────────────────────────────────────
// Suppress the "rate this app" prompt.
//
// AppReviewPromptManager drives Google's in-app review flow. displayInAppReviewFlow()
// shows it, and canShowReviewFlow() reports whether it is ready. The display
// method is made a no-op and canShowReviewFlow() is forced to false, so the
// prompt never appears. Both are kept public names.
// ─────────────────────────────────────────────────────────────────────────────

private const val MANAGER = "Lcom/sei/android/secommon/managers/AppReviewPromptManager;"

internal object DisplayReviewFlowFingerprint : Fingerprint(
    definingClass = MANAGER,
    name = "displayInAppReviewFlow",
    returnType = "V",
)

internal object CanShowReviewFlowFingerprint : Fingerprint(
    definingClass = MANAGER,
    name = "canShowReviewFlow",
    returnType = "Z",
)

@Suppress("unused")
val suppressReviewPromptPatch = bytecodePatch(
    name = "Suppress rating prompt (experimental)",
    description = "Experimental. Stops the in-app \"rate this app\" prompt from appearing.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val display = DisplayReviewFlowFingerprint.methodOrNull
            ?: throw PatchException("displayInAppReviewFlow was not found.")
        display.returnEarly("return-void")
        CanShowReviewFlowFingerprint.methodOrNull?.returnEarly(
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
    }
}
