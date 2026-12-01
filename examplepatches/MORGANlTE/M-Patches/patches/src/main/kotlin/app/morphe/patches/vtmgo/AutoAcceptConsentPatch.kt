package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val autoAcceptConsentPatch = patch(
    name = "Auto-accept consent",
    description = "Skips the privacy/cookies popup when you first open the app, as if you " +
            "answered \"no to everything\". You can still change this later in the app's " +
            "privacy settings."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)

    execute {
        // ConsentService.collectConsent() fetches ConsentCacheInfo and opens the consent
        // WebView modal when hasValidConsent is false, suspending until the user picks an
        // option. Returning Unit immediately skips the modal entirely.
        //
        // The method returns Object (suspend function), so we must return the Unit object,
        // not return-void (that would fail dex verification). The SDK's refreshConsent()
        // then simply hands back its consent provider, whose reads yield no consent.
        ConsentServiceCollectConsentFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
            """
        )
    }
}
