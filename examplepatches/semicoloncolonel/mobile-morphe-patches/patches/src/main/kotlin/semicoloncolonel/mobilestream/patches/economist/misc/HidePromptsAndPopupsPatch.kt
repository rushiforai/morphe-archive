package semicoloncolonel.mobilestream.patches.economist.misc

import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.economist.shared.Constants
import semicoloncolonel.mobilestream.patches.economist.shared.replaceTextFlags
import semicoloncolonel.mobilestream.patches.shared.misc.disableAirshipInAppMessages
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn

// The app's prompts and pop-ups, one option each.
//
// Update prompt: the remote flag app_update lists the app versions that get an
//   "update the app" sheet, with its text. The list now reads as empty
//   (EconomistFlags.updatePromptValue), so no version matches and no sheet is
//   shown. Updating through Morphe is not affected.
// Marketing pop-ups: Airship in-app messages and automations; see
//   AirshipInAppMessages.kt. Airship push is not affected.

@Suppress("unused")
val hidePromptsAndPopupsPatch: BytecodePatch = bytecodePatch(
    name = "Hide prompts and pop-ups",
    description = "Hides the prompts and pop-ups you choose in the patch options.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    booleanOption(
        key = "updatePrompt",
        default = true,
        title = "Update prompt",
        description = "Stops the sheet that asks you to update the app.",
    )
    booleanOption(
        key = "marketingPopUps",
        default = true,
        title = "Marketing pop-ups",
        description = "Stops in-app marketing messages, but not push notifications or the paywall.",
    )

    execute {
        if (isOptionOn(hidePromptsAndPopupsPatch, "updatePrompt")) replaceTextFlags("updatePromptValue")
        if (isOptionOn(hidePromptsAndPopupsPatch, "marketingPopUps")) disableAirshipInAppMessages()
    }
}
