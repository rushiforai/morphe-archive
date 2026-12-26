package app.template.patches.foodmandu.update

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FOODMANDU

@Suppress("unused")
val disableInAppUpdatePromptPatch = patch(
    name = "Disable Foodmandu in-app update prompt",
    description = "Ignores Play Core in-app update results so forced or suggested update prompts are not shown by the client.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOODMANDU)

    execute {
        RequestUpdateFlowOnSuccessFingerprint.method.returnEarly()
    }
}
