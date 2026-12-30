package app.template.patches.bookly.misc.consent

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private const val UMP = "Lcom/google/android/ump/UserMessagingPlatform;"

// UMP keeps its public names in Bookly.
internal object LoadAndShowConsentFormFingerprint : Fingerprint(
    definingClass = UMP,
    name = "loadAndShowConsentFormIfRequired",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Lcom/google/android/ump/ConsentForm\$OnConsentFormDismissedListener;"),
)

// GoogleAdsConsentManager's answer to the consent check at start. The class is renamed, the UMP listener method is not.
internal object ConsentCheckedFingerprint : Fingerprint(
    name = "onConsentInfoUpdateSuccess",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = UMP, name = "showPrivacyOptionsForm")),
)
