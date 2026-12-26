package app.template.patches.meroshare.integrity

import app.morphe.patcher.Fingerprint

/*
 * okhttp3 CertificatePinner.check(String, List) is the client-side TLS pin
 * enforcement point. The class and method names are stable library symbols in
 * this build, so the method signature is a sufficient anchor.
 */
object CertificatePinnerCheckFingerprint : Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "check",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
)
