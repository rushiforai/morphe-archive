package app.template.patches.qfxcinemas.integrity

import app.morphe.patcher.Fingerprint

/*
 * OkHttp's real pin check throws SSLPeerUnverifiedException. check(String,List)
 * delegates here, so this covers all pinning paths.
 */
object CertificatePinnerCheckFingerprint : Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "check\$okhttp",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
)
