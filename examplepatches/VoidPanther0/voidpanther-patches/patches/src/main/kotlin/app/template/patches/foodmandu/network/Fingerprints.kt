package app.template.patches.foodmandu.network

import app.morphe.patcher.Fingerprint

/*
 * OkHttp CertificatePinner.a(String, Function0) performs the pin check and throws
 * on mismatch. Returning early bypasses client-side certificate pinning.
 */
object CertificatePinnerCheckFingerprint : Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
)
