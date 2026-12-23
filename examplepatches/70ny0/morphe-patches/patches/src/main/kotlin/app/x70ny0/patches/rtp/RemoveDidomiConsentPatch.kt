package app.x70ny0.patches.rtp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val removeDidomiConsentPatch = patch(
    name = "Remove Didomi consent screen",
    description = "Skips the first-run Didomi privacy consent and preferences screens, so the app " +
        "opens straight to its content with no consent prompt and no Didomi network traffic.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_TV)

    execute {
        // initialize, setupUI and both showPreferences overloads return immediately.
        DidomiInitializeFingerprint.method.addInstructions(0, "return-void")
        DidomiSetupUiFingerprint.method.addInstructions(0, "return-void")
        DidomiShowPreferencesFingerprint.method.addInstructions(0, "return-void")
        DidomiShowPreferencesWithViewFingerprint.method.addInstructions(0, "return-void")

        // isError() true and isReady() true send IntroActivity down its existing no-notice path.
        DidomiIsErrorFingerprint.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        DidomiIsReadyFingerprint.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")

        // No notice is visible and user status is never collected.
        DidomiIsNoticeVisibleFingerprint.method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        DidomiShouldUserStatusBeCollectedFingerprint.method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
}
