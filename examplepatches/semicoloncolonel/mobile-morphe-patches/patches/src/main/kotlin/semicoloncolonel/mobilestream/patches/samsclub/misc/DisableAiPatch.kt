package semicoloncolonel.mobilestream.patches.samsclub.misc

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.samsclub.shared.Constants
import semicoloncolonel.mobilestream.patches.walmart.shared.disableWalmartAi

// Sam's Club 26.11.50 reads the same Sparky and AI search keys as Walmart.
// See WalmartAi.kt.
@Suppress("unused")
val disableAiPatch = bytecodePatch(
    name = "Disable AI",
    description = "Turns off the Sparky AI assistant and the AI features on item and search pages.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute { disableWalmartAi() }
}
