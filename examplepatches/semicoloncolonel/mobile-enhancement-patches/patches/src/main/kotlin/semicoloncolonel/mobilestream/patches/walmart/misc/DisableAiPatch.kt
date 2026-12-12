package semicoloncolonel.mobilestream.patches.walmart.misc

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.walmart.shared.Constants
import semicoloncolonel.mobilestream.patches.walmart.shared.disableWalmartAi

// Disable AI (OPT-IN, default OFF). See WalmartAi.kt for what this changes.

@Suppress("unused")
val disableAiPatch = bytecodePatch(
    name = "Disable AI",
    description = "Turns off Sparky, Walmart's AI assistant, and the AI features on item and search pages.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute { disableWalmartAi() }
}
