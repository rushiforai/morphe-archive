package app.template.patches.myworldlink.integrity

import app.morphe.patcher.Fingerprint

/*
 * okhttp3 CertificatePinner.check(String, List) is the client-side TLS pin
 * enforcement point. In this build the method name is obfuscated, so match by
 * defining class + signature only (no obfuscated name).
 */
object CertificatePinnerCheckFingerprint : Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
)
