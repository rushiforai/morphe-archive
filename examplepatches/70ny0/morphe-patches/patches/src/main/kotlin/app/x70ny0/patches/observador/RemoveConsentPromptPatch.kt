package app.x70ny0.patches.observador

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.PROMISE
import app.x70ny0.patches.shared.READABLE_MAP
import app.x70ny0.patches.shared.resolveNull

// Observador uses Google's User Messaging Platform through the React Native consent module. The
// form is requested and shown from JavaScript, so resolving those calls with null stops the
// consent notice from ever appearing and collects no consent state.
private const val CONSENT_MODULE =
    "Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsConsentModule;"

@Suppress("unused")
val removeConsentPromptPatch = patch(
    name = "Remove consent prompt",
    description = "Stops the Google User Messaging Platform consent form from being requested or " +
        "shown, so the notice never appears and no consent state is collected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OBSERVADOR)

    execute {
        resolveNull(CONSENT_MODULE, "requestInfoUpdate", READABLE_MAP, PROMISE)
        resolveNull(CONSENT_MODULE, "loadAndShowConsentFormIfRequired", PROMISE)
        resolveNull(CONSENT_MODULE, "showForm", PROMISE)
        resolveNull(CONSENT_MODULE, "showPrivacyOptionsForm", PROMISE)
    }
}
