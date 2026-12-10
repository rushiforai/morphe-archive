package app.jc3901.patches.expedia.home

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.homeCardsPatch
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAiAssistantBannerPatch = bytecodePatch(
    name = "Hide AI assistant banner",
    description = "Takes the AI trip planning assistant's banner off the home screen. Can be switched off in " +
            "Patch settings.",
    default = true
) {
    category("Shopping")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(homeCardsPatch)

    execute {
        // The banner is taken out of the home screen's list (homeCardsPatch).
        addSetting("hide_ai_banner")
    }
}
