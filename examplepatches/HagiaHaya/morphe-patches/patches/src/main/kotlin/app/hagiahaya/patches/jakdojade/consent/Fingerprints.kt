package app.hagiahaya.patches.jakdojade.consent

import app.morphe.patcher.Fingerprint

/**
 * shouldShowConsentForm(ConsentFormListener) of the consent SDK of Ring Publishing, which is not
 * obfuscated. The main screen and the onboarding call it on start. It keeps the listener and answers
 * once the requests the SDK starts with the app are done: onReadyToShowForm() while no consent choice
 * is saved, then the app opens the form, or onConsentsUpToDate().
 */
internal object ShouldShowConsentFormFingerprint : Fingerprint(
    definingClass = "Lcom/ringpublishing/gdpr/RingPublishingGDPR;",
    name = "shouldShowConsentForm",
    returnType = "V",
    parameters = listOf("Lcom/ringpublishing/gdpr/ConsentFormListener;"),
)
