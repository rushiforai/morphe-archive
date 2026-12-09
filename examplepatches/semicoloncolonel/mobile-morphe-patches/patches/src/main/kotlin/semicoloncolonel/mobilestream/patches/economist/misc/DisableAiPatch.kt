package semicoloncolonel.mobilestream.patches.economist.misc

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.economist.shared.Constants
import semicoloncolonel.mobilestream.patches.economist.shared.offFlags

// The Economist 4.114.0 shows AI article summaries when the remote flag
// ai_article_summaries_enabled is on, and introduces them with a tooltip
// (ai_summary_tooltip_enabled). Both now read as off (EconomistFlags.AI_FLAGS).
// The AI-narrated audio of articles is not changed.

@Suppress("unused")
val disableAiPatch = bytecodePatch(
    name = "Disable AI",
    description = "Turns off the AI article summaries.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute { offFlags("aiOff") }
}
