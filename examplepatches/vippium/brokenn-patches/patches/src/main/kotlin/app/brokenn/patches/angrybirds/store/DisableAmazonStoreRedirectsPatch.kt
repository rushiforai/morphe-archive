package app.brokenn.patches.angrybirds.store

import app.brokenn.patches.angrybirds.shared.Constants.COMPATIBILITY_ANGRY_BIRDS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/**
 * When the game cannot reach the Amazon Appstore it shows "update required"/"connection
 * failed"/"help" prompts whose only action opens the Appstore error page. `doAction()` on the
 * prompt model is that click handler, and `prompt.e.a(Context)` is what builds the
 * `amazon.com/appstore-error-help` intent behind it.
 *
 * Stubbing the first makes the prompt button do nothing; returning null from the second means
 * the intent cannot be constructed at all, so no prompt can navigate the player out of the
 * game to the store.
 */
internal object IapPromptDoActionFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/device/iap/internal/b/b;",
    name = "doAction",
    parameters = listOf(),
    returnType = "V",
)

internal object PromptHelpIntentFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/android/framework/prompt/e;",
    name = "a",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Landroid/content/Intent;",
)

@Suppress("unused")
val disableAmazonStoreRedirectsPatch = bytecodePatch(
    name = "Disable Amazon Appstore redirects",
    description = "Prevents update, connection, and help prompts from redirecting to the " +
        "Amazon Appstore.",
) {
    compatibleWith(COMPATIBILITY_ANGRY_BIRDS)

    execute {
        IapPromptDoActionFingerprint.method.addInstructions(0, "return-void")

        // `const/4 v0, 0x0` needs one local; the intent builder declares six.
        PromptHelpIntentFingerprint.method.addInstructions(0, """
            const/4 v0, 0x0

            return-object v0
        """)
    }
}
