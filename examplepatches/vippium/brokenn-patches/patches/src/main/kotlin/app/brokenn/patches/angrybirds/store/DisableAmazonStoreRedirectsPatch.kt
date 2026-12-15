package app.brokenn.patches.angrybirds.store

import app.brokenn.patches.angrybirds.shared.Constants.COMPATIBILITY_ANGRY_BIRDS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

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

        PromptHelpIntentFingerprint.method.addInstructions(0, """
            const/4 v0, 0x0

            return-object v0
        """)
    }
}
