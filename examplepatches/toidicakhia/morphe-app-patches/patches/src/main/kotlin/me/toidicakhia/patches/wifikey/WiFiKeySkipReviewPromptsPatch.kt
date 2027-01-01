package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeySkipReviewPromptsPatch = patch(
    name = "Skip rating and in-app review prompts",
    description = "Suppresses the automatic Play Store rating / in-app review prompt after connecting.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    extendWith("extensions/extension.mpe")

    execute {
        WiFiKeyReviewPromptFingerprint.matchSingle().method.addVoidSwitchGate(
            "skipReviewPrompts",
            "wifikey_extra_review_continue",
        )
    }
}
