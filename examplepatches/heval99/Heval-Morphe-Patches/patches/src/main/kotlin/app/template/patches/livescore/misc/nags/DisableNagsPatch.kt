package app.template.patches.livescore.misc.nags

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_LIVESCORE

private const val CHOREOGRAPHER = "Lcom/livescore/features/tooltips/PopupChoreographer;"

/**
 * The automatic pop-ups, by their kept class and method names. Each one only queues its sheet on the
 * popup choreographer and returns void; no caller waits for a result, so returning at once just means
 * the sheet is never queued (and the next pop-up in line is not held up).
 */
internal val LIVESCORE_NAG_HOOKS: List<Triple<String, String, List<String>>> = listOf(
    // Feedback / rating sheet (MainActivity's pending-feedback lambda and the use case's own retry).
    Triple("Lcom/livescore/feedback/FeedbackPopupUseCase;", "handlePopup", listOf(CHOREOGRAPHER)),
    // Sign-in prompt: returns before the "flow in progress" flag is set and before the entry whose
    // coroutine awaits the sign-in outcome is created, so nothing is left waiting.
    Triple("Lcom/livescore/features/welcome_login_dialog/LoginPromptPopupUseCase;", "handlePopup", listOf(CHOREOGRAPHER)),
    // What's new modal on the Scores screen (the Settings "What's new" row keeps its own dialog).
    Triple("Lcom/livescore/whats_new_modal/WhatsNewDialogExtKt;", "showWhatsNewMEVDialog", listOf(CHOREOGRAPHER)),
    // Recommended content education sheet shown on the screen's first open (opening it from the
    // screen's own entry point is a separate call and stays).
    Triple(
        "Lcom/livescore/architecture/recommended_content/educate_sheet/EducateUserPopupUseCase;",
        "handlePopup",
        listOf(CHOREOGRAPHER, "Lcom/livescore/domain/base/Sport;", "Lcom/livescore/architecture/AppRouter;"),
    ),
    // The only Play in-app review request in the app (the embedded sportsbook's).
    Triple("Lgamesys/corp/sportsbook/client/SystemReviewFlowProvider;", "requestSystemReview", listOf("Landroid/app/Activity;")),
)

// Left alone on purpose: PopupChoreographer.showPopup (tooltips use it), the Language sheet
// (functional), the sync-app sheet (opened by a tap on its banner) and the ecosystem education
// dialog (a step of the deep-link state machine that only advances when the dialog closes).
@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Stops the rating, sign-in, what's new and education pop-ups.",
) {
    compatibleWith(COMPATIBILITY_LIVESCORE)

    execute {
        // Every target is found before the first edit.
        val targets = LIVESCORE_NAG_HOOKS.map { (type, name, parameters) ->
            val methods = mutableClassDefByOrNull(type)?.methods
                ?: throw PatchException("Disable nags: $type not found")
            methods.singleOrNull {
                it.name == name && it.returnType == "V" && it.implementation != null &&
                    it.parameterTypes.map(CharSequence::toString) == parameters
            } ?: throw PatchException("Disable nags: no single concrete void $type->$name(${parameters.joinToString("")})")
        }
        targets.forEach { it.returnEarly() }
    }
}
