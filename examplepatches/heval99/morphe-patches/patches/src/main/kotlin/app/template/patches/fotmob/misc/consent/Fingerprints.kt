package app.template.patches.fotmob.misc.consent

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

// UMP's loadAndShowConsentFormIfRequired, renamed by R8 with canRequestAds() inlined: that reads both of these UMP
// preferences. The other readers of "is_pub_misconfigured" and "consent_status" are no static void with both.
internal object LoadAndShowConsentFormFingerprint : Fingerprint(
    returnType = "V",
    isStatic = true,
    filters = listOf(
        string("is_pub_misconfigured"),
        string("consent_status"),
    ),
)
