package app.template.patches.fotmob.misc.consent

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.fotmob.ads.disableAdsPatch
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.misc.ads.neverShowRequiredConsentForm

// MainActivity asks for the form from the second launch on, and nothing waits for it. FotMob's own listener then reads
// the consent state as after any closed form: without an answer "User has *not* consented to use identifiers". The privacy
// row in the settings loads its form with another UMP call (loadConsentForm), so it still opens.
@Suppress("unused")
val skipAdConsentFormPatch = bytecodePatch(
    name = "Skip ad consent form",
    description = "Skips the ad consent form and turns off ads.",
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    // Not proven that FotMob's ads wait for an answer, so without the form there must be no ads either.
    dependsOn(disableAdsPatch)

    execute {
        LoadAndShowConsentFormFingerprint.method.neverShowRequiredConsentForm()
    }
}
