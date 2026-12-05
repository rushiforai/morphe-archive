package app.hagiahaya.patches.jakdojade.consent

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_JAKDOJADE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch

@Suppress("unused")
val skipConsentFormPatch = patch(
    name = "Skip consent form",
    description = "Skips the consent form that Jakdojade opens on start until a choice is saved, and " +
        "continues as if no consent was given. Where the page of the form cannot load, such as on " +
        "networks that block ad domains, the form shows only a loading spinner for 10 seconds or more " +
        "on every start. Opening the consent settings from the app still shows the form.",
    default = true
) {
    compatibleWith(COMPATIBILITY_JAKDOJADE)

    execute {
        // Answer that the consents are up to date before the SDK keeps the listener, so its pending
        // start-up requests cannot answer later that the form is due. The app then goes on as after a
        // saved choice: it reads that no vendor got consent and denies the consent mode of Firebase.
        ShouldShowConsentFormFingerprint.method.addInstructionsWithLabels(
            0,
            """
                if-eqz p1, :no_listener
                invoke-interface/range { p1 .. p1 }, Lcom/ringpublishing/gdpr/ConsentFormListener;->onConsentsUpToDate()V
                :no_listener
                return-void
            """
        )
    }
}
